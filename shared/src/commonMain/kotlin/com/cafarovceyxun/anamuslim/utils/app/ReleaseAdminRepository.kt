package com.cafarovceyxun.anamuslim.utils.app

import com.cafarovceyxun.anamuslim.utils.supabase.ApkStorage
import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable

/**
 * The admin's reads and writes on `app_builds` / `app_update_policy`.
 *
 * Every write asks for the row back (`select()`): RLS answers a forbidden write with zero rows rather
 * than an error, so without it "blocked" and "saved" look the same (docs/DEVELOPMENT.md). A write
 * that comes back empty throws [BlockedException].
 */
object ReleaseAdminRepository {
    class BlockedException : IllegalStateException("RLS blocked the write — signed in as the admin?")

    private const val BUILDS = "app_builds"
    private const val POLICY = "app_update_policy"

    /** Every row the admin can see, all statuses, newest first. */
    suspend fun fetchBuilds(): List<ReleaseBuild> =
        SupabaseProvider.client.from(BUILDS).select {
            order("version_code", Order.DESCENDING)
            limit(500)
        }.decodeList()

    suspend fun fetchPolicies(): List<UpdatePolicy> =
        SupabaseProvider.client.from(POLICY).select().decodeList()

    /** The columns an insert sends — the server fills id, status, timestamps and created_by. */
    @Serializable
    private data class NewBuild(
        val platform: String,
        val version_code: Long,
        val version_name: String,
        val apk_path: String? = null,
        val apk_size: Long? = null,
        val apk_sha256: String? = null,
        val signer_sha256: String? = null,
        val min_sdk: Int = 24,
        val release_notes: Map<String, List<String>> = emptyMap(),
    )

    suspend fun insertDraft(
        platform: String,
        versionCode: Long,
        versionName: String,
        notes: Map<String, List<String>>,
        apk: ApkInfo? = null,
    ): ReleaseBuild {
        val row = NewBuild(
            platform = platform,
            version_code = versionCode,
            version_name = versionName,
            apk_path = apk?.let { ApkStorage.fileName(versionCode) },
            apk_size = apk?.size,
            apk_sha256 = apk?.sha256,
            signer_sha256 = apk?.signerSha256?.singleOrNull(),
            min_sdk = apk?.minSdk ?: 24,
            release_notes = notes,
        )
        return SupabaseProvider.client.from(BUILDS).insert(row) { select() }
            .decodeList<ReleaseBuild>().firstOrNull() ?: throw BlockedException()
    }

    @Serializable
    private data class StatusPatch(val status: String, val rollout_percent: Int)

    @Serializable
    private data class NotesPatch(val version_name: String, val release_notes: Map<String, List<String>>)

    suspend fun setStatus(id: Long, status: String, rolloutPercent: Int): ReleaseBuild =
        update(id, StatusPatch(status, rolloutPercent))

    suspend fun setNotes(id: Long, versionName: String, notes: Map<String, List<String>>): ReleaseBuild =
        update(id, NotesPatch(versionName, notes))

    private suspend inline fun <reified T : Any> update(id: Long, patch: T): ReleaseBuild =
        SupabaseProvider.client.from(BUILDS).update(patch) {
            select()
            filter { eq("id", id) }
        }.decodeList<ReleaseBuild>().firstOrNull() ?: throw BlockedException()

    /** Drafts only (RLS); a published build is halted instead, so its history stays. */
    suspend fun deleteDraft(id: Long) {
        SupabaseProvider.client.from(BUILDS).delete {
            select()
            filter {
                eq("id", id)
                eq("status", ReleaseBuild.STATUS_DRAFT)
            }
        }.decodeList<ReleaseBuild>().firstOrNull() ?: throw BlockedException()
    }

    @Serializable
    private data class PolicyPatch(
        val min_supported_version_code: Long,
        val message: Map<String, String>,
        val store_url: String?,
    )

    suspend fun savePolicy(policy: UpdatePolicy): UpdatePolicy =
        SupabaseProvider.client.from(POLICY).update(
            PolicyPatch(policy.min_supported_version_code, policy.message, policy.store_url)
        ) {
            select()
            filter { eq("platform", policy.platform) }
        }.decodeList<UpdatePolicy>().firstOrNull() ?: throw BlockedException()
}

