package com.cafarovceyxun.anamuslim.utils.app

import com.cafarovceyxun.anamuslim.api.ApiConfig
import com.cafarovceyxun.anamuslim.api.JsonHelper
import com.cafarovceyxun.anamuslim.api.NetworkConfig
import com.cafarovceyxun.anamuslim.compose.utils.preferences.AppPreferences
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

enum class AppUpdateStatus {
    /** Nothing to say: this build is current, or we cannot tell. */
    NONE,

    /** A newer build is published for this install. Dismissible banner. */
    AVAILABLE,

    /** This build is below the channel's minimum and must not keep running. Blocking screen. */
    REQUIRED,
}

/**
 * Whether a newer build is published for this install, read from `app_builds` (every release its
 * own row, with a staged rollout) and `app_update_policy` (the forced-update minimum) — the admin
 * writes both from Settings → Admin → "Buraxılışlar". The decision itself is [decideUpdate].
 *
 * Builds up to 2026.12.07 read the older one-row-per-platform `app_releases` instead; the server keeps
 * that table in step with these two (trigger), so they need nothing from here.
 */
object AppUpdateChecker {
    /**
     * Which channel this build reads (`app_builds.platform`).
     *
     * Defaults to [appPlatformId] (`android` = Google Play, `ios` = App Store). The Android host
     * overrides it at startup from `BuildConfig.UPDATE_PLATFORM`: the `direct` build (APK handed out
     * outside Play) reads [CHANNEL_ANDROID_APK] and installs its update itself.
     */
    var updatePlatformId: String = appPlatformId

    /** Android's `Build.VERSION.SDK_INT`, set by the host; a release's `min_sdk` is checked against it. */
    var deviceSdkInt: Int = Int.MAX_VALUE

    /** The `direct` build's channel; see [updatePlatformId]. */
    const val CHANNEL_ANDROID_APK = "android_apk"

    val isApkChannel: Boolean get() = updatePlatformId == CHANNEL_ANDROID_APK

    /** How long a successful fetch stays fresh. */
    private const val REFRESH_INTERVAL_MS = 6 * 60 * 60 * 1000L

    /** More than enough to find the newest build the rollout lets through. */
    private const val RELEASES_FETCHED = 10L

    private val _snapshot = MutableStateFlow<UpdateSnapshot?>(null)

    /** This channel's published builds and policy — from the disk cache first, replaced by each fetch. */
    val snapshot: StateFlow<UpdateSnapshot?> = _snapshot.asStateFlow()

    private val _decision = MutableStateFlow(UpdateDecision.NONE)

    /** What to tell this install, recomputed whenever [snapshot] changes. */
    val decision: StateFlow<UpdateDecision> = _decision.asStateFlow()

    private val _dismissedVersion = MutableStateFlow(0L)

    /**
     * The version the user closed the banner for, held in memory only — the banner is back on the
     * next launch and keeps asking until the update is installed.
     */
    val dismissedVersion: StateFlow<Long> = _dismissedVersion.asStateFlow()

    fun dismiss(version: Long) {
        _dismissedVersion.value = version
    }

    private val fetchMutex = Mutex()
    private var lastFetchMillis = 0L
    private var cacheLoaded = false

    /** 0–99, fixed per install (staged rollout); generated on first use. */
    private var rolloutBucket: Int? = null
    private var rolloutBucketStored = false

    private fun currentVersionCode(): Long = NetworkConfig.appVersionCode().toLongOrNull() ?: 0L

    private fun bucket(): Int {
        rolloutBucket?.let { return it }
        val stored = try {
            AppPreferences.getUpdateRolloutBucket()
        } catch (_: Exception) {
            -1
        }
        rolloutBucketStored = stored in 0..99
        return (if (rolloutBucketStored) stored else Random.nextInt(100)).also { rolloutBucket = it }
    }

    private fun decide(snapshot: UpdateSnapshot?): UpdateDecision =
        if (snapshot == null) UpdateDecision.NONE
        else decideUpdate(currentVersionCode(), snapshot, bucket(), isApkChannel, deviceSdkInt)

    /**
     * Publishes the cached snapshot, so the banner and the block are right on a cold start with no
     * network. Safe to call early — a DataStore that is not ready simply leaves the state empty.
     */
    fun loadCache() {
        if (cacheLoaded) return
        try {
            val cached = AppPreferences.getCachedAppUpdateInfo()
            if (cached.isNotBlank()) {
                // Before 2026.12.15 this key held an `app_releases` row; that has no `channel`, so it
                // decodes to another channel and is ignored like a cache from a different build type.
                val decoded = runCatching { JsonHelper.json.decodeFromString<UpdateSnapshot>(cached) }.getOrNull()
                if (decoded?.channel == updatePlatformId) {
                    _snapshot.value = decoded
                    _decision.value = decide(decoded)
                }
            }
            cacheLoaded = true
        } catch (_: Exception) {
            // A store that is not ready yet — leave it unloaded so a later call can retry.
        }
    }

    /** Refreshes at most once per [REFRESH_INTERVAL_MS], unless [force]. Never throws. */
    suspend fun refresh(force: Boolean = false) {
        loadCache()
        fetchMutex.withLock {
            val now = currentEpochMillis()
            // Range-checked rather than compared, so a clock moved backwards cannot pin the throttle.
            if (!force && lastFetchMillis != 0L && now - lastFetchMillis in 0 until REFRESH_INTERVAL_MS) return
            fetch()?.let { publish(it, now) }
        }
    }

    /**
     * Asks the server right now, ignoring the throttle — the Settings "Update" row. Returns the
     * decision, or null when the server could not be reached (the cached state is left as it was).
     */
    suspend fun checkNow(): UpdateDecision? {
        loadCache()
        return fetchMutex.withLock {
            fetch()?.let {
                publish(it, currentEpochMillis())
                _decision.value
            }
        }
    }

    private suspend fun fetch(): UpdateSnapshot? = runCatchingCancellable {
        val channel = updatePlatformId
        val client = SupabaseProvider.client
        // `status = published` explicitly: the admin's own session can read drafts too (RLS).
        val releases = client.from("app_builds").select {
            filter {
                eq("platform", channel)
                eq("status", ReleaseBuild.STATUS_PUBLISHED)
            }
            order("version_code", Order.DESCENDING)
            limit(RELEASES_FETCHED)
        }.decodeList<ReleaseBuild>()
        val policy = client.from("app_update_policy").select {
            filter { eq("platform", channel) }
        }.decodeSingleOrNull<UpdatePolicy>() ?: UpdatePolicy(platform = channel)
        UpdateSnapshot(channel = channel, releases = releases, policy = policy)
    }.getOrNull()

    private suspend fun publish(fetched: UpdateSnapshot, now: Long) {
        lastFetchMillis = now
        _snapshot.value = fetched
        _decision.value = decide(fetched)
        try {
            if (!rolloutBucketStored) {
                AppPreferences.setUpdateRolloutBucket(bucket())
                rolloutBucketStored = true
            }
            AppPreferences.setCachedAppUpdateInfo(JsonHelper.json.encodeToString(UpdateSnapshot.serializer(), fetched))
        } catch (_: Exception) {
            // Caching is an optimisation; the in-memory state above is what the UI reads.
        }
    }

    /** Status from whatever is known right now, without touching the network. */
    fun currentStatus(): AppUpdateStatus {
        loadCache()
        return _decision.value.status
    }

    /** The current channel's policy (forced-update text, store link), if known. */
    val policy: UpdatePolicy? get() = _snapshot.value?.policy

    /**
     * Where a store channel's update button sends the user, or null when there is nowhere — a button
     * that opens nothing is worse than no button. The policy's `store_url` wins; failing that the
     * platform's own listing ([AppStoreReviewProvider], with the Play constant as a last resort for
     * the Android paths that run before that seam is registered).
     *
     * The APK channel never goes to a store: that build is not from Play, and its button downloads the
     * update itself (`AppSelfUpdateProvider`).
     */
    fun actionUrl(): String? {
        if (isApkChannel) return null
        return policy?.store_url?.takeIf { it.isNotBlank() }
            ?: AppStoreReviewProvider.review.listingUrl.takeIf { it.isNotBlank() }
            ?: ApiConfig.PLAY_STORE_LISTING_URL.takeIf { appPlatformId == "android" }
    }

    /** Drops the throttle so the admin sees their own change on the next screen, not in six hours. */
    fun invalidateThrottle() {
        lastFetchMillis = 0L
    }
}
