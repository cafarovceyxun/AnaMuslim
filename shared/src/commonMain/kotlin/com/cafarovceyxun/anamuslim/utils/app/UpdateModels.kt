package com.cafarovceyxun.anamuslim.utils.app

import kotlinx.serialization.Serializable

/**
 * One build in `app_builds` — every release is its own row (draft → published → halted), so a
 * release can be rolled out to part of the installs, pulled back, and published again.
 *
 * Server: `docs/supabase/SCHEMA.md` → `app_builds`. The admin fields ([id], [status],
 * [signer_sha256], …) are only ever filled for the admin; installs see published rows only (RLS).
 */
@Serializable
data class ReleaseBuild(
    val id: Long? = null,
    val platform: String = "",
    val version_code: Long = 0,
    val version_name: String = "",
    /** `anamuslim-<versionCode>.apk` in the public `apk` bucket; null for the store channels. */
    val apk_path: String? = null,
    val apk_size: Long? = null,
    val apk_sha256: String? = null,
    val signer_sha256: String? = null,
    val min_sdk: Int = 24,
    /** Language code → lines, e.g. `{"az": ["..."], "en": ["..."]}`. */
    val release_notes: Map<String, List<String>> = emptyMap(),
    val status: String = STATUS_PUBLISHED,
    val rollout_percent: Int = 100,
    val published_at: String? = null,
    val created_at: String? = null,
) {
    /** The notes in the first of [languageCodes] that has any, then `az`, then `en`. */
    fun releaseNotesFor(languageCodes: Sequence<String>): List<String> =
        (languageCodes + sequenceOf("az", "en"))
            .mapNotNull { release_notes[it]?.filter(String::isNotBlank)?.takeIf(List<String>::isNotEmpty) }
            .firstOrNull()
            ?: emptyList()

    companion object {
        const val STATUS_DRAFT = "draft"
        const val STATUS_PUBLISHED = "published"
        const val STATUS_HALTED = "halted"
    }
}

/** `app_update_policy`: one row per channel. */
@Serializable
data class UpdatePolicy(
    val platform: String = "",
    /** Builds below this must update before they can be used (when a published build reaches it). */
    val min_supported_version_code: Long = 0,
    /** Language code → the explanation on the blocking screen; empty = the standard text. */
    val message: Map<String, String> = emptyMap(),
    /** Where a store channel's button goes; null falls back to the app's own listing. */
    val store_url: String? = null,
    val updated_at: String? = null,
) {
    fun messageFor(languageCodes: Sequence<String>): String? =
        (languageCodes + sequenceOf("az", "en"))
            .mapNotNull { message[it]?.trim()?.takeIf(String::isNotEmpty) }
            .firstOrNull()
}

/** One read of the server for one channel — also the shape of the on-disk cache. */
@Serializable
data class UpdateSnapshot(
    val channel: String = "",
    val releases: List<ReleaseBuild> = emptyList(),
    val policy: UpdatePolicy = UpdatePolicy(),
)

/** What the app should say about updates right now. */
data class UpdateDecision(
    val status: AppUpdateStatus,
    /** The build to update to; null exactly when [status] is [AppUpdateStatus.NONE]. */
    val release: ReleaseBuild? = null,
) {
    companion object {
        val NONE = UpdateDecision(AppUpdateStatus.NONE)
    }
}

/**
 * Which build, if any, this install is offered — pure, so it is unit-tested (`UpdateDecisionTest`).
 *
 * - [rolloutBucket] is 0–99, fixed per install. A release reaches this install when its
 *   `rollout_percent` is above the bucket — a staged rollout. While the newest release has not reached
 *   it yet, the previous (fully rolled-out) one is offered instead.
 * - A required update ignores the rollout. If no published build reaches the minimum (an admin
 *   mistake), nothing is required: the user is never left on a screen with no way forward.
 * - On the APK channel ([isApkChannel]) a release needs its file and a `min_sdk` this device meets.
 *   Store channels leave both to the store.
 */
fun decideUpdate(
    currentVersionCode: Long,
    snapshot: UpdateSnapshot,
    rolloutBucket: Int,
    isApkChannel: Boolean,
    sdkInt: Int,
): UpdateDecision {
    if (currentVersionCode <= 0) return UpdateDecision.NONE

    val newer = snapshot.releases
        .filter { it.status == ReleaseBuild.STATUS_PUBLISHED && it.version_code > currentVersionCode }
        .filter { !isApkChannel || (!it.apk_path.isNullOrBlank() && (it.apk_size ?: 0) > 0 && it.min_sdk <= sdkInt) }
        .sortedByDescending { it.version_code }
    if (newer.isEmpty()) return UpdateDecision.NONE

    val minSupported = snapshot.policy.min_supported_version_code
    if (currentVersionCode < minSupported) {
        newer.firstOrNull { it.version_code >= minSupported }?.let {
            return UpdateDecision(AppUpdateStatus.REQUIRED, it)
        }
    }

    val bucket = rolloutBucket.coerceIn(0, 99)
    val pick = newer.firstOrNull { bucket < it.rollout_percent.coerceIn(0, 100) }
        ?: return UpdateDecision.NONE
    return UpdateDecision(AppUpdateStatus.AVAILABLE, pick)
}

/**
 * Why a forced-update minimum must not be saved, or null when it may: a minimum no published build of
 * the channel reaches would block nobody ([decideUpdate] never strands a user) and only look like it
 * works — the admin is told instead. 0 always passes (it turns the block off).
 */
fun policyRejection(minSupported: Long, channelBuilds: List<ReleaseBuild>): String? {
    if (minSupported <= 0) return null
    val reaches = channelBuilds.any {
        it.status == ReleaseBuild.STATUS_PUBLISHED && it.version_code >= minSupported
    }
    return if (reaches) null
    else "Minimum $minSupported-ə çatan dərc olunmuş build yoxdur — əvvəl həmin build-i dərc edin."
}
