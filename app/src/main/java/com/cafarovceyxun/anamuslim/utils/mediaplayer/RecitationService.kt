package com.cafarovceyxun.anamuslim.utils.mediaplayer

import android.app.PendingIntent
import android.content.Context
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.PlayerMessage
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import com.cafarovceyxun.anamuslim.R
import com.cafarovceyxun.anamuslim.activities.MainActivity
import com.cafarovceyxun.anamuslim.api.models.mediaplayer.ChapterTimingMetadata
import com.cafarovceyxun.anamuslim.api.models.mediaplayer.RecitationAudioKind
import com.cafarovceyxun.anamuslim.api.models.mediaplayer.RecitationAudioTrack
import com.cafarovceyxun.anamuslim.api.models.mediaplayer.ResolvedAudioResult
import com.cafarovceyxun.anamuslim.components.reader.ChapterVersePair
import com.cafarovceyxun.anamuslim.compose.components.player.dialogs.AudioEndBehaviour
import com.cafarovceyxun.anamuslim.compose.components.player.dialogs.AudioOption
import com.cafarovceyxun.anamuslim.compose.utils.appLocale
import com.cafarovceyxun.anamuslim.compose.utils.formatString
import com.cafarovceyxun.anamuslim.compose.utils.preferences.RecitationPreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.RecitationPreferences.RECITATION_MIN_REPEAT_COUNT
import com.cafarovceyxun.anamuslim.db.DatabaseProvider
import com.cafarovceyxun.anamuslim.utils.IntentUtils.INTENT_ACTION_OPEN_READER
import com.cafarovceyxun.anamuslim.utils.Log
import com.cafarovceyxun.anamuslim.utils.quran.QuranMeta
import com.cafarovceyxun.anamuslim.utils.reader.factory.ReaderFactory
import com.cafarovceyxun.anamuslim.utils.univ.ErrorEvent
import com.cafarovceyxun.anamuslim.utils.univ.EventBus
import com.cafarovceyxun.anamuslim.utils.univ.FileUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(UnstableApi::class)
class RecitationService : MediaLibraryService() {

    companion object {
        const val MILLIS_MULTIPLIER = 100L
        const val ACTION_SEEK_LEFT = -2L
        const val ACTION_SEEK_RIGHT = -1L

        const val EXTRA_CHAPTER = "chapter"
        const val EXTRA_VERSE = "verse"
        const val EXTRA_FROM_VERSE = "from_verse"
        const val EXTRA_TO_VERSE = "to_verse"
        const val EXTRA_JUZ = "juz"
        const val EXTRA_AUDIO_OPTION = "audio_option"
        const val EXTRA_SPEED = "speed"
        const val EXTRA_REPEAT = "repeat"
        const val EXTRA_CONTINUE = "continue"
        const val EXTRA_SYNC = "sync"
        const val EXTRA_SEEK_AMOUNT = "seek_amount"
        const val EXTRA_FROM_USER = "from_user"

        /**
         * How far before a clip's end the single-verse stop is armed, covering the thread hop and
         * the audio sink's buffer so the pause lands on the boundary rather than past it.
         */
        private const val CLIP_STOP_LEAD_MS = 100L

        /** Max bytes for HTTP chapter audio in [SimpleCache] (LRU evicted when full). */
        private const val RECITATION_CACHE_MAX_BYTES = 512L * 1024 * 1024

        @Volatile
        private var recitationSimpleCache: SimpleCache? = null

        private val recitationCacheLock = Any()

        /**
         * Process-wide cache for streamed `https` chapter audio. Persists across [RecitationService]
         * instances; not cleared on service destroy.
         */
        private fun recitationCache(context: Context): SimpleCache {
            synchronized(recitationCacheLock) {
                recitationSimpleCache?.let { return it }

                val appCtx = context.applicationContext
                val dir = File(appCtx.cacheDir, "exo_recitation_cache")

                if (!dir.exists()) {
                    dir.mkdirs()
                }

                val evictor = LeastRecentlyUsedCacheEvictor(RECITATION_CACHE_MAX_BYTES)

                val dbProvider = StandaloneDatabaseProvider(appCtx)

                return SimpleCache(dir, evictor, dbProvider).also { recitationSimpleCache = it }
            }
        }

        val sharedState = MutableStateFlow(RecitationServiceState.EMPTY)
    }

    private var mediaLibrarySession: MediaLibrarySession? = null
    private lateinit var player: SessionPlayer

    private lateinit var audioRepository: RecitationAudioRepository
    private lateinit var fileUtils: FileUtils

    private val headsetReceiver = RecitationHeadsetReceiver(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    var forceManifestFetch = false
    var forceTranslationManifestFetch = false

    @Volatile
    private var _repository = serviceScope.async {
        DatabaseProvider.getQuranRepository(applicationContext)
    }

    private var _singleTrackTimingMetadata = MutableStateFlow<ChapterTimingMetadata?>(null)
    internal var _verseClipPlan = MutableStateFlow<VerseClipPlan?>(null)

    private val singleTrackTimingMetadata get() = _singleTrackTimingMetadata.value

    private var verseTrackingJob: Job? = null
    private var latestPlaybackRequestId: Long = 0L
    private val chapterResolutionRequests =
        mutableMapOf<AudioResolutionRequest, Deferred<ResolvedAudioResult>>()

    private var repeatMessage: PlayerMessage? = null
    private var repeatRemainingPlaysForCurrentItem: Int = 0
    private var repeatScheduleGeneration: Long = 0L

    /**
     * Set while "recite only this verse" is armed: playback pauses at that verse's end instead of
     * continuing. Cleared by every other playback command, and once the stop has fired.
     */
    /**
     * Which audio option the loaded chapter was resolved with. "Recite only this verse" forces
     * Quran-only, so what is loaded no longer has to match the user's setting — without this, a
     * chapter loaded as "Quran + translation" would simply be seeked into and the tapped verse
     * would still recite its translation.
     */
    private var loadedAudioOption: AudioOption? = null

    private var singleVerseStopAt: ChapterVersePair? = null

    /**
     * Whether the loaded playback was started as a single-verse burst, published so the UI can tell
     * it apart from a normal recitation and keep the mini player out of the way.
     *
     * Deliberately outlives [singleVerseStopAt]: the arm clears the instant the stop fires, a beat
     * before playback actually reports itself paused, and flipping this there would let the burst's
     * own ending pop the player open. Only a new, ordinary playback command clears it.
     */
    private var isSingleVersePlayback: Boolean = false
        set(value) {
            field = value
            updateState { copy(isSingleVersePlayback = value) }
        }

    val _state: MutableStateFlow<RecitationServiceState> get() = sharedState
    val state: StateFlow<RecitationServiceState> get() = sharedState

    // ==================== Lifecycle ====================

    override fun onCreate() {
        super.onCreate()
        fileUtils = FileUtils.newInstance(this)
        audioRepository = RecitationAudioRepository(this)

        initializePlayer()
        initializeMediaSession()
        registerHeadsetReceiver()

        scoped {
            initializeStateFromPreferences()

            launch {
                combine(
                    _verseClipPlan,
                    _singleTrackTimingMetadata,
                ) { plan, timing ->
                    plan != null || (timing != null && timing.hasVerseTiming)
                }.collectLatest { isAvailable ->
                    if (state.value.isVerseSyncAvailable == isAvailable) return@collectLatest
                    updateState { copy(isVerseSyncAvailable = isAvailable) }
                }
            }

            launch {
                state.map { it.currentVerse }
                    .distinctUntilChanged()
                    .collectLatest { verse ->
                        if (verse.isValid) {
                            updateSessionActivity(verse)
                            RecitationPreferences.setLastPlayedVerse(
                                verse.chapterNo,
                                verse.verseNo,
                            )
                        }
                    }
            }

            launch {
                state.collectLatest { newState ->
                    mediaLibrarySession?.setSessionExtras(newState.toBundle())
                }
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = mediaLibrarySession

    override fun onDestroy() {
        unregisterReceiver(headsetReceiver)
        audioRepository.cancelAll()
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        serviceScope.cancel()
        sharedState.value = RecitationServiceState.EMPTY
        super.onDestroy()
    }

    private fun initializePlayer() {
        val loadControl = DefaultLoadControl.Builder().setBufferDurationsMs(
            15_000,
            30_000,
            1_500,
            3_000,
        ).build()

        val cache = recitationCache(this)
        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val dataSourceFactory = DefaultDataSource.Factory(this, cacheDataSourceFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)

        val basePlayer = ExoPlayer.Builder(this)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            // Holds a partial wake lock + a WiFi lock for as long as the player wants to play.
            // Without it recitation stops a few minutes after the screen goes off: the foreground
            // service keeps the *process* alive, but nothing keeps the CPU and the radio awake, so
            // the next network read for a streamed chapter never completes and playback stalls
            // silently — no error, no notification change, and it never happens with the screen on,
            // which is why it looks like "the app stops playing in the background".
            // WAKE_MODE_NETWORK (not WAKE_MODE_LOCAL) because chapters can stream; the locks are
            // released by ExoPlayer itself the moment playback pauses or ends. WAKE_LOCK is already
            // declared in the manifest.
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build().apply {
                setAudioAttributes(
                    AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(),
                    true,
                )
                addListener(playerListener)
            }

        player = SessionPlayer(this, basePlayer)
    }

    private fun initializeMediaSession() {
        mediaLibrarySession = MediaLibrarySession.Builder(this, player, mediaSessionCallback)
            .setId("RecitationService")
            .setSessionActivity(buildReaderPendingIntent(state.value.currentVerse))
            .build()
    }

    private fun updateSessionActivity(verse: ChapterVersePair) {
        mediaLibrarySession?.setSessionActivity(buildReaderPendingIntent(verse))
    }

    private fun buildReaderPendingIntent(verse: ChapterVersePair): PendingIntent {
        val launchIntent = if (verse.isValid) {
            ReaderFactory.prepareSingleVerseIntent(verse.chapterNo, verse.verseNo)
        } else {
            ReaderFactory.prepareChapterIntent(1)
        }.apply {
            setClass(this@RecitationService, MainActivity::class.java)
            action = INTENT_ACTION_OPEN_READER
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        return PendingIntent.getActivity(this, 0, launchIntent, flags)
    }

    private fun registerHeadsetReceiver() {
        ContextCompat.registerReceiver(
            this,
            headsetReceiver,
            IntentFilter(AudioManager.ACTION_HEADSET_PLUG).apply {
                addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            },
            ContextCompat.RECEIVER_EXPORTED,
        )
    }

    private suspend fun repository() = _repository.await()

    private suspend fun initializeStateFromPreferences() {
        val initialSettings = PlayerSettings(
            speed = RecitationPreferences.getSpeed(),
            repeatCount = RecitationPreferences.getRepeatCount(),
            audioEndBehaviour = RecitationPreferences.getAudioEndBehaviour(),
            audioOption = RecitationPreferences.getAudioOption(),
            reciter = RecitationPreferences.getReciterId(),
            translationReciter = RecitationPreferences.getTranslationReciterId(),
        )

        val lastVerse = RecitationPreferences.getLastPlayedVerse() ?: ChapterVersePair(1, 1)
        val hasSession = RecitationPreferences.hasRecitationSession()

        updateState {
            copy(settings = initialSettings, currentVerse = lastVerse, hasSession = hasSession)
        }
        player.setPlaybackSpeed(initialSettings.speed)
        invalidateRepeatSchedule()
    }

    // ==================== State helpers ====================

    private fun setResolving(chapterNo: Int?) {
        _state.value = state.value.copy(
            resolvingChapterNo = chapterNo,
            downloadProgress = null,
        )
    }

    private fun emitEvent(event: Any) {
        scoped { EventBus.send(event) }
    }

    private fun updateState(block: RecitationServiceState.() -> RecitationServiceState) {
        _state.value = state.value.block()
    }

    private fun updatePlaybackSnapshot(
        isPlaying: Boolean = player.isPlaying,
        isBuffering: Boolean = state.value.isBuffering,
    ) {
        updateState {
            copy(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
            )
        }
    }

    // ==================== Playback controls ====================

    fun playMedia() {
        player.play()
        updateState { copy(pausedByHeadset = false) }
    }

    fun pauseMedia(source: PlayerInterationSource = PlayerInterationSource.USER) {
        player.pause()
        updateState { copy(pausedByHeadset = source == PlayerInterationSource.HEADSET) }
    }

    fun playControl() {
        val duration = player.duration
        val position = player.currentPosition

        if (duration > 0 && position < duration) {
            if (player.isPlaying) pauseMedia() else playMedia()
        } else {
            restartVerse()
        }
    }

    fun stopMedia() {
        player.pause()
        player.stop()
        player.clearMediaItems()

        stopTrackings()

        _singleTrackTimingMetadata.value = null
        _verseClipPlan.value = null

        repeatRemainingPlaysForCurrentItem = 0
        singleVerseStopAt = null
        isSingleVersePlayback = false
        chapterResolutionRequests.values.forEach { it.cancel() }
        chapterResolutionRequests.clear()

        updatePlaybackSnapshot(isPlaying = false, isBuffering = false)
    }

    private fun seek(amountOrDirection: Long) {
        player.seekTo(amountOrDirection)
    }

    // Not a user seek: its only caller is [trySeekToVerseInLoadedChapter], i.e. the fast path of
    // starting a verse, so it must not clear an armed single-verse stop.
    fun seekToVerse(verseNo: Int) {
        invalidateRepeatSchedule()

        val plan = _verseClipPlan.value

        if (plan != null && !plan.isEmpty) {
            player.seekTo(plan.firstIndexForVerse(verseNo), 0L)
        } else {
            val timing = singleTrackTimingMetadata?.getVerseTiming(verseNo) ?: return
            
            // Safe seek: Ensure we don't seek exactly to or past the duration 
            // to avoid immediate STATE_ENDED triggers.
            val duration = player.duration
            val target = if (duration > 0) timing.startMs.coerceAtMost(duration - 200L) else timing.startMs
            player.seekTo(target.coerceAtLeast(0L))
        }

        updateState {
            copy(currentVerse = ChapterVersePair(currentVerse.chapterNo, verseNo))
        }

        updateNotificationMetadata(state.value.currentVerse.chapterNo, verseNo)
    }

    fun restartVerse() {
        val cv = state.value.currentVerse
        if (!cv.isValid) return
        playVerse(cv.chapterNo, cv.verseNo)
    }

    fun recitePreviousVerse() {
        singleVerseStopAt = null
        isSingleVersePlayback = false
        scoped {
            val prev = state.value.getPreviousVerse(repository()) ?: return@scoped
            playChapter(prev.chapterNo, prev.verseNo)
        }
    }

    fun reciteNextVerse() {
        singleVerseStopAt = null
        isSingleVersePlayback = false
        scoped {
            val next = state.value.getNextVerse(repository()) ?: return@scoped
            playChapter(next.chapterNo, next.verseNo)
        }
    }

    /**
     * Cancels WorkManager chapter downloads
     */
    fun cancelLoading() {
        audioRepository.cancelAll()
        setResolving(null)
    }

    // ==================== Chapter playback ====================

    fun playVerse(chapterNo: Int, verseNo: Int, quranOnly: Boolean = false) {
        scoped {
            playChapter(chapterNo, verseNo, quranOnly)
        }
    }

    /**
     * Loads and plays [fromVerse] in [chapterNo], or seeks within the current chapter media
     * when the same chapter is already loaded and verse-level seeking is available.
     */
    private suspend fun playChapter(chapterNo: Int, fromVerse: Int, quranOnly: Boolean = false) {
        val repository = repository()

        // [quranOnly] forces the Arabic recitation for this play whatever the audio option says —
        // what the verse number's own play button asks for. The stored setting is untouched.
        val effectiveOption =
            if (quranOnly) AudioOption.ONLY_QURAN else state.value.settings.audioOption

        if (!repository.isVerseValid4Chapter(chapterNo, fromVerse)) {
            return
        }

        // The one place every play request funnels through, so it is where "this install has a
        // recitation session" becomes true — see RecitationPreferences.markRecitationSession.
        // The store write is launched, not awaited: everything below is what actually starts the
        // audio, and it must not wait on a file write.
        if (!state.value.hasSession) {
            updateState { copy(hasSession = true) }
            scoped { RecitationPreferences.markRecitationSession() }
        }

        val requestId = ++latestPlaybackRequestId

        if (trySeekToVerseInLoadedChapter(chapterNo, fromVerse, effectiveOption)) {
            if (requestId == latestPlaybackRequestId) {
                setResolving(null)
            }
            return
        }

        awaitChapterResolution(requestId, chapterNo, effectiveOption) {
            startChapterPlayback(it, chapterNo, startVerse = fromVerse, audioOption = effectiveOption)
        }
    }

    private suspend fun awaitChapterResolution(
        requestId: Long,
        chapterNo: Int,
        audioOption: AudioOption,
        action: suspend (ResolvedAudioResult.Resoved) -> Unit
    ) {
        setResolving(chapterNo)

        try {
            when (val result = resolveChapterAudio(chapterNo, audioOption)) {
                is ResolvedAudioResult.Downloading -> {
                    // Terminal resolver output is always Error or Resolved.
                }

                is ResolvedAudioResult.Error -> {
                    emitEvent(ErrorEvent(result.error.message))

                    if (requestId != latestPlaybackRequestId) return
                    setResolving(null)
                }

                is ResolvedAudioResult.Resoved -> {
                    if (requestId != latestPlaybackRequestId) return
                    setResolving(null)

                    action(result)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (requestId != latestPlaybackRequestId) return
            setResolving(null)
            Log.saveError(e, "RecitationService.loadChapterVerse")
            emitEvent(ErrorEvent(e.message))
        }
    }

    /**
     * Reuses an in-flight chapter resolution when available; otherwise starts a new one.
     * This keeps same-chapter requests efficient while allowing different chapters to
     * continue downloading in parallel.
     */
    private suspend fun resolveChapterAudio(
        chapterNo: Int,
        audioOption: AudioOption = state.value.settings.audioOption,
    ): ResolvedAudioResult {
        // The cache key carries the settings, so a forced Quran-only resolution never hands back
        // the "Quran + translation" result for the same chapter.
        val settings = state.value.settings.copy(audioOption = audioOption)
        val req = AudioResolutionRequest(chapterNo, settings)

        val inFlight = chapterResolutionRequests[req]
        if (inFlight != null && inFlight.isActive) {
            return inFlight.await()
        }

        val deferred = serviceScope.async {
            try {
                var terminal: ResolvedAudioResult? = null

                audioRepository.resolveAudioUris(
                    chapterNo = chapterNo,
                    settings = settings
                ).collect { result ->
                    when (result) {
                        is ResolvedAudioResult.Downloading -> {
                            // Playback resolution no longer emits this; bulk/explicit downloads use WorkManager UI.
                        }

                        is ResolvedAudioResult.Error -> terminal = result
                        is ResolvedAudioResult.Resoved -> terminal = result
                    }
                }

                terminal ?: ResolvedAudioResult.Error(
                    IllegalStateException("Audio resolution ended without terminal result")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResolvedAudioResult.Error(e)
            }
        }

        chapterResolutionRequests[req] = deferred

        return try {
            deferred.await()
        } finally {
            if (chapterResolutionRequests[req] == deferred && deferred.isCompleted) {
                chapterResolutionRequests.remove(req)
            }
        }
    }

    /**
     * Returns true if playback was adjusted in place (seek + play) without re-resolving audio.
     */
    private fun trySeekToVerseInLoadedChapter(
        chapterNo: Int, verseNo: Int, audioOption: AudioOption
    ): Boolean {
        if (loadedAudioOption != audioOption) return false

        if (
            state.value.resolvingChapterNo != null ||
            state.value.currentVerse.chapterNo != chapterNo ||
            player.mediaItemCount == 0 ||
            this@RecitationService.player.playbackState == Player.STATE_IDLE
        ) return false

        val timingMeta = singleTrackTimingMetadata ?: return false
        if (timingMeta.chapterNo != chapterNo) return false

        val plan = _verseClipPlan.value
        val canSeekWithPlan = plan != null && !plan.isEmpty
        val canSeekWithTiming = timingMeta.getVerseTiming(verseNo) != null
        if (!canSeekWithPlan && !canSeekWithTiming) return false

        seekToVerse(verseNo)
        playMedia()

        // When playback was already running there is no isPlaying transition to (re)start verse
        // tracking, so the verse we just jumped to would get no boundary message of its own.
        rescheduleRepeatForCurrentPosition()

        return true
    }

    private suspend fun startChapterPlayback(
        result: ResolvedAudioResult.Resoved,
        chapterNo: Int,
        startVerse: Int,
        audioOption: AudioOption = state.value.settings.audioOption,
    ) {
        val settings = state.value.settings
        loadedAudioOption = audioOption

        val plan = if (audioOption == AudioOption.BOTH) {
            buildMultiTrackVerseClipPlan(chapterNo = chapterNo, result = result)
        } else null

        _verseClipPlan.value = plan

        val updatedSettings = settings.copy(
            reciter = result.quran?.reciterId,
            translationReciter = result.translation?.reciterId,
        )

        player.stop()
        player.clearMediaItems()

        if (plan != null) {
            // Multi-track clipped playlist: verse boundaries are encoded in the clips themselves,
            // so per-track timing metadata is not needed at the service level.
            _singleTrackTimingMetadata.value = null
            player.setMediaItems(plan.items)
            
            val initialIndex = plan.firstIndexForVerse(startVerse)
            if (initialIndex >= 0) {
                player.seekTo(initialIndex, 0L)
            }
        } else {
            // Single file fallback — store the timing of the track we actually load,
            // so verse seeking / tracking works against its positions.
            val primary = result.quran ?: result.translation ?: run {
                emitEvent(ErrorEvent("No audio for this chapter"))
                return
            }

            _singleTrackTimingMetadata.value = primary.timingMetadata

            // Başlanğıc mövqe media elementinin **özü ilə** verilir, ondan sonra ayrıca `seekTo`
            // ilə yox: burada pleyer hələ `prepare()` olunmayıb, yəni uzunluğu bilinmir və
            // `SessionPlayer.seekTo` kimi qırxan hər yol mövqeyi sıfıra endirə bilir. Bu qol
            // **yeni** surə üçün işləyir (artıq yüklənmiş surə yuxarıda seek ilə həll olunur),
            // ona görə səhv burada birbaşa «ayə nömrəsinin ▷-si surəni başdan oxuyur» kimi çıxırdı.
            val startMs = primary.timingMetadata
                ?.getVerseTiming(startVerse)
                ?.startMs
                ?.coerceAtLeast(0L)
                ?: 0L

            player.setMediaItem(
                buildFullChapterMediaItem(primary, chapterNo, startVerse),
                startMs,
            )
        }

        player.repeatMode = Player.REPEAT_MODE_OFF

        invalidateRepeatSchedule()

        player.prepare()
        player.play()

        updateState {
            copy(
                settings = updatedSettings,
                currentVerse = ChapterVersePair(chapterNo, startVerse),
                pausedByHeadset = false,
            )
        }
    }

    // ==================== Playlist building ====================
    /**
     * Determines which audio sources to include as separate tracks in the clipped playlist.
     * Result already contains resolved URIs and timing metadata based on current settings,
     * so this just maps to internal TrackSource objects.
     */
    private suspend fun resolveTrackSources(
        result: ResolvedAudioResult.Resoved,
    ): List<RecitationAudioTrack>? {
        val sources = mutableListOf<RecitationAudioTrack>()

        // Local vals: the tracks are `commonMain` properties, so they do not smart-cast here.
        val quranTrack = result.quran
        val translationTrack = result.translation

        if (quranTrack != null) {
            if (quranTrack.hasVerseTiming) {
                sources.add(quranTrack)
            } else {
                emitEvent(
                    ErrorEvent(
                        getString(R.string.missingTimingData, quranTrack.getReciterName())
                    )
                )
            }
        }

        if (translationTrack != null) {
            if (translationTrack.hasVerseTiming) {
                sources.add(translationTrack)
            } else {
                emitEvent(
                    ErrorEvent(
                        getString(R.string.missingTimingData, translationTrack.getReciterName())
                    )
                )
            }
        }

        return if (sources.isEmpty()) {
            null
        } else {
            sources.sortedBy { track ->
                when (track.kind) {
                    RecitationAudioKind.QURAN -> 0
                    RecitationAudioKind.TRANSLATION -> 1
                }
            }
        }
    }

    /**
     * Builds a clipped playlist for verse-level playback for multiple audio tracks (Quran + translation).
     * Returns null when timing is unavailable; caller falls back to single unclipped file.
     */
    private suspend fun buildMultiTrackVerseClipPlan(
        chapterNo: Int,
        result: ResolvedAudioResult.Resoved,
    ): VerseClipPlan? {
        val tracks = resolveTrackSources(result) ?: return null

        // Order and windows come from `commonMain` so iOS plays the exact same sequence;
        // this method only dresses each clip up as a media3 item.
        val clips = VerseClipPlanner.build(
            chapterNo = chapterNo,
            verseCount = repository().getChapterVerseCount(chapterNo),
            tracks = tracks,
            groupSize = RecitationPreferences.getVerseGroupSize(),
        )

        if (clips.isEmpty()) return null

        val metadataBuilder = buildMediaMetadata(chapterNo, 1)

        val items = clips.map { clip ->
            MediaItem.Builder()
                .setMediaId("${clip.chapterNo}:${clip.verseNo}")
                .setUri(clip.uri)
                .setMediaMetadata(
                    metadataBuilder
                        .setTitle(buildTitle(clip.chapterNo, clip.verseNo))
                        .build()
                )
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(clip.startMs)
                        // Last verse of the chapter: run to the end of the file so nothing is
                        // clipped off when the manifest's final boundary is short.
                        .setEndPositionMs(
                            if (clip.openEnded) C.TIME_END_OF_SOURCE else clip.endMs
                        )
                        .build(),
                )
                .build()
        }

        return VerseClipPlan.from(items)
    }

    /**
     * Single unclipped MediaItem used when no verse timing is available.
     */
    private suspend fun buildFullChapterMediaItem(
        audio: RecitationAudioTrack,
        chapterNo: Int,
        startVerse: Int
    ): MediaItem {
        return MediaItem.Builder()
            .setMediaId("chapter_$chapterNo")
            .setUri(audio.audioUri)
            .setMediaMetadata(buildMediaMetadata(chapterNo, startVerse).build())
            .build()
    }

    // ==================== Metadata ====================

    private suspend fun buildTitle(chapterNo: Int, verseNo: Int?): String {
        val repository = repository()
        val chapterName = repository.getChapterName(chapterNo)
        return if (verseNo != null) getString(
            R.string.strLabelVerseWithChapNameAndNo,
            chapterName,
            chapterNo,
            verseNo
        ) else chapterName
    }

    private suspend fun buildArtist(): String? {
        val manager = RecitationModelManager
        return manager.getCurrentReciterNameForAudioOption()
    }

    private suspend fun buildMediaMetadata(
        chapterNo: Int,
        verseNo: Int
    ): MediaMetadata.Builder {

        return MediaMetadata.Builder()
            .setAlbumTitle(getString(R.string.strTitleHolyQuran))
            .setTitle(buildTitle(chapterNo, verseNo))
            .setArtist(buildArtist())
            .setArtworkUri(
                RecitationChapterArtwork.getChapterArtworkUri(
                    this,
                    chapterNo
                )
            )
    }

    // ==================== Verse tracking ====================

    /**
     * Starts position-based verse tracking for single-track mode.
     * Clip-plan mode does not need polling — verse changes are detected
     * via [checkVerseChanged] on media item transitions, and each clip
     * already has per-verse MediaMetadata baked in.
     */
    private fun startVerseTracking() {
        verseTrackingJob?.cancel()

        if (_verseClipPlan.value != null) {
            // Clip mode needs no polling, but a single-verse play still wants a sample-accurate
            // stop rather than the item transition, which only lands once the next clip has begun.
            scheduleSingleVerseClipStop()
            return
        }

        val timing = singleTrackTimingMetadata
        if (timing == null || !timing.hasVerseTiming) {
            return
        }

        verseTrackingJob = serviceScope.launch {
            // The verse playback started on gets no boundary from the loop below (it never
            // "changes"), so arm it here — that is the one a single-verse play has to stop at.
            rescheduleRepeatForCurrentPosition()

            while (isActive && player.isPlaying) {
                val vt = timing.getVerseAtPosition(player.currentPosition)
                val current = state.value.currentVerse

                if (vt != null) {
                    if (vt.verseNo != current.verseNo) {
                        val newVerse = ChapterVersePair(timing.chapterNo, vt.verseNo)
                        updateState { copy(currentVerse = newVerse) }
                        updateNotificationMetadata(timing.chapterNo, vt.verseNo)
                        invalidateRepeatSchedule()
                        scheduleVerseBoundary(vt.startMs, vt.endMs)
                    }
                }

                delay(200)
            }
        }
    }

    private fun stopTrackings() {
        verseTrackingJob?.cancel()
        verseTrackingJob = null

        // only cancel the job without resetting state of repeat schedule
        repeatMessage?.cancel()
        repeatMessage = null
    }


    /**
     * Rebuilds the current chapter queue after settings changes that impact resolved sources
     * or clip construction, restoring the user's virtual position afterwards.
     */
    private suspend fun invalidateChapterPlayback() {
        if (state.value.resolvingChapterNo != null) return
        if (player.mediaItemCount == 0 || this@RecitationService.player.playbackState == Player.STATE_IDLE) return

        val current = state.value.currentVerse

        val chapterNo = current.chapterNo
        val verseNo = current.verseNo

        if (player.isPlaying) {
            player.pause()
        }

        val shouldResumePlaying = player.isPlaying

        val requestId = ++latestPlaybackRequestId

        // A settings change rebuilds with the user's own option, never a forced Quran-only one.
        awaitChapterResolution(requestId, chapterNo, state.value.settings.audioOption) {
            startChapterPlayback(it, chapterNo, startVerse = verseNo)

            if (!shouldResumePlaying) {
                pauseMedia()
            }
        }
    }

    fun invalidateRepeatSchedule() {
        repeatScheduleGeneration++
        repeatMessage?.cancel()
        repeatMessage = null
        repeatRemainingPlaysForCurrentItem =
            state.value.settings.repeatCount.coerceAtLeast(RECITATION_MIN_REPEAT_COUNT)
    }

    /**
     * Arms a player message at the current verse's end, which either replays the verse (repeat
     * budget left) or pauses playback ("recite only this verse"). Sample-accurate, unlike the
     * 200 ms tracking poll, so neither case bleeds into the next verse.
     */
    private fun scheduleVerseBoundary(startMs: Long, endMs: Long) {
        repeatMessage?.cancel()

        if (!isSingleTrackRepeatEligible() && !isSingleVerseStopEligible()) return

        val myGeneration = repeatScheduleGeneration

        val message = player.exoPlayer.createMessage { _, _ ->
            if (myGeneration != repeatScheduleGeneration) return@createMessage

            // "Recite only this verse" means once, so it is checked before the repeat budget:
            // the playback count belongs to continuous listening, and with "5x" set a tapped verse
            // used to recite five times before stopping.
            if (isSingleVerseStopEligible()) {
                singleVerseStopAt = null
                pauseMedia()
                return@createMessage
            }

            if (isSingleTrackRepeatEligible()) {
                repeatRemainingPlaysForCurrentItem--

                this@RecitationService.player.seekTo(startMs)

                // reschedule for next repeat
                scheduleVerseBoundary(startMs, endMs)
            }
        }

        // Offset by 100ms to account for thread-hopping and audio-sink buffer
        // which prevents bleeding of the next verse.
        message
            .setPosition((endMs - 100).coerceAtLeast(0))
            .setLooper(Looper.getMainLooper())
            .setDeleteAfterDelivery(true)
            .send()

        repeatMessage = message
    }

    /**
     * Arms the "recite only this verse" stop against the end of the current clip. Clip mode has no
     * chapter-level timing to schedule against, but each item *is* the verse, so its own duration is
     * the boundary — and stopping there keeps the next verse from bleeding through, which waiting
     * for the media item transition does not.
     */
    private fun scheduleSingleVerseClipStop() {
        repeatMessage?.cancel()
        repeatMessage = null

        val armed = singleVerseStopAt ?: return
        val current = state.value.currentVerse
        if (!armed.doesEqual(current.chapterNo, current.verseNo)) return

        // The clip's own length, straight from the player: SessionPlayer.getDuration() deliberately
        // reports the whole chapter's virtual duration for the notification's progress bar, which
        // would put this message hours past the boundary it is meant to guard.
        // Unset right after a seek; the media item transition remains the fallback stop.
        val duration = player.exoPlayer.duration
        if (duration <= 0L) return

        val myGeneration = repeatScheduleGeneration
        val index = player.exoPlayer.currentMediaItemIndex

        val message = player.exoPlayer.createMessage { _, _ ->
            if (myGeneration != repeatScheduleGeneration) return@createMessage
            if (singleVerseStopAt == null) return@createMessage

            singleVerseStopAt = null
            pauseMedia()
        }

        message
            .setPosition(index, (duration - CLIP_STOP_LEAD_MS).coerceAtLeast(0L))
            .setLooper(Looper.getMainLooper())
            .setDeleteAfterDelivery(true)
            .send()

        repeatMessage = message
    }

    private fun rescheduleRepeatForCurrentPosition() {
        val timing = singleTrackTimingMetadata ?: return
        if (!timing.hasVerseTiming) return

        val vt = timing.getVerseAtPosition(player.currentPosition) ?: return

        scheduleVerseBoundary(vt.startMs, vt.endMs)
    }

    private fun isSingleTrackRepeatEligible(): Boolean {
        return state.value.settings.audioOption == AudioOption.ONLY_QURAN &&
                repeatRemainingPlaysForCurrentItem > 0 &&
                singleTrackTimingMetadata != null
    }

    private fun isSingleVerseStopEligible(): Boolean {
        val armed = singleVerseStopAt ?: return false
        val current = state.value.currentVerse

        return singleTrackTimingMetadata != null &&
                armed.doesEqual(current.chapterNo, current.verseNo)
    }

    /**
     * Updates the current media item's metadata so the notification reflects the current verse.
     * Only needed for single-track mode where one media item spans the whole chapter.
     */
    private fun updateNotificationMetadata(chapterNo: Int, verseNo: Int) {
        scoped {
            val meta = buildMediaMetadata(chapterNo, verseNo).build()

            val realPlayer = player.exoPlayer
            val updated = realPlayer.currentMediaItem?.buildUpon()
                ?.setMediaMetadata(meta)
                ?.build()
                ?: return@scoped

            realPlayer.replaceMediaItem(realPlayer.currentMediaItemIndex, updated)
        }
    }

    /**
     * Called on media item transitions and seek discontinuities.
     * Parses the mediaId ("chapterNo:verseNo") to update the current verse.
     * Only meaningful for clip-plan playlists where each item is a verse.
     *
     * [isAutoAdvance] separates playback rolling off the end of a clip on its own from the player
     * being moved — a seek, or the jump to index 0 that setting a fresh playlist reports. Only the
     * former ends a "recite only this verse" play; the latter two are how such a play *starts*.
     */
    private fun checkVerseChanged(isAutoAdvance: Boolean) {
        val mediaId = player.exoPlayer.currentMediaItem?.mediaId ?: return
        val parts = mediaId.split(':')
        if (parts.size != 2) return

        val chapter = parts[0].toIntOrNull() ?: return
        val verse = parts[1].toIntOrNull() ?: return

        val resolved = ChapterVersePair(chapter, verse)
        if (resolved != state.value.currentVerse) {
            val armed = singleVerseStopAt

            updateState { copy(currentVerse = resolved) }
            updateNotificationMetadata(chapter, verse)

            // Clip-plan mode has no single-track timing to arm a boundary message against, so the
            // "recite only this verse" stop lands on the transition off that verse's clip instead.
            // Single-track mediaIds name the chapter's load-time verse, not the playing one, so
            // this must never run there — the boundary message covers that mode.
            if (isAutoAdvance && _verseClipPlan.value != null && armed != null && armed != resolved) {
                singleVerseStopAt = null
                pauseMedia()
            }
        }
    }

    private fun handlePlaybackEnded() {
        // A "recite only this verse" play landing on a chapter's last verse ends the media itself,
        // so there is no transition to stop on — the end *is* the stop, and it must not roll on
        // into the next chapter.
        if (singleVerseStopAt != null) {
            singleVerseStopAt = null
            return
        }

        when (state.value.settings.audioEndBehaviour) {
            AudioEndBehaviour.STOP_PLAYBACK -> {
                // do nothing - playback has already ended, so just leave it at that.
            }

            AudioEndBehaviour.NEXT_CHAPTER -> scoped {
                // next verse logic will handle chapter transitions as well, so just try to go to the next verse.
                reciteNextVerse()
            }

            AudioEndBehaviour.REPEAT_CHAPTER -> scoped {
                val currentChapterNo = state.value.currentVerse.chapterNo

                if (repository().isVerseValid4Chapter(currentChapterNo, 1)) {
                    playChapter(currentChapterNo, 1)
                }
            }
        }
    }

    fun refreshLibrary() {
        mediaLibrarySession?.notifyChildrenChanged(AutoMediaId.ROOT, Int.MAX_VALUE, null)
    }

    // ==================== Session callback & command dispatch ====================
    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            checkVerseChanged(
                isAutoAdvance = reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO
            )
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) {
            if (reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION || reason == Player.DISCONTINUITY_REASON_SEEK) {
                checkVerseChanged(
                    isAutoAdvance = reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION
                )
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            updatePlaybackSnapshot(isBuffering = playbackState == Player.STATE_BUFFERING)

            // Duration is unset until the item is ready, which is typically after playback (and so
            // startVerseTracking) has already begun — this is the arm that actually catches.
            if (playbackState == Player.STATE_READY && _verseClipPlan.value != null) {
                scheduleSingleVerseClipStop()
            }

            if (playbackState == Player.STATE_ENDED) {
                // Ensure current verse is updated to the absolute last one before handling end.
                // This prevents the "restart from beginning" if the system tries to resume.
                scoped {
                    val count = repository().getChapterVerseCount(state.value.currentVerse.chapterNo)
                    if (state.value.currentVerse.verseNo < count) {
                        val finalVerse = state.value.currentVerse.copy(verseNo = count)
                        updateState { copy(currentVerse = finalVerse) }
                        RecitationPreferences.setLastPlayedVerse(finalVerse.chapterNo, finalVerse.verseNo)
                    }
                    handlePlaybackEnded()
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updateState {
                copy(
                    isPlaying = isPlaying,
                    pausedByHeadset = if (isPlaying) false else pausedByHeadset,
                )
            }

            if (isPlaying) {
                startVerseTracking()
            } else {
                stopTrackings()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.saveError(error, "RecitationService.ExoPlayer")
            error.printStackTrace()
        }
    }

    private val mediaSessionCallback = object : MediaLibrarySession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val connectionResult = super.onConnect(session, controller)
            val sessionCommands = connectionResult.availableSessionCommands.buildUpon()
                .apply {
                    ALL_PLAYER_ACTIONS.forEach { add(SessionCommand(it, Bundle.EMPTY)) }
                }.build()

            val resultBuilder = MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(sessionCommands)
                .setAvailablePlayerCommands(connectionResult.availablePlayerCommands)

            return resultBuilder.build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            command: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            dispatchCommand(command.customAction, args)

            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<MediaItem>> {
            return Futures.immediateFuture(LibraryResult.ofItem(rootItem(), params))
        }

        private fun rootItem(): MediaItem = MediaItem.Builder()
            .setMediaId(AutoMediaId.ROOT)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                    .setIsPlayable(false)
                    .setIsBrowsable(true)
                    .build()
            )
            .build()

        private fun browsableItem(
            mediaId: String,
            title: String,
            mediaType: Int,
        ): MediaItem = MediaItem.Builder()
            .setMediaId(mediaId)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setMediaType(mediaType)
                    .setIsPlayable(false)
                    .setIsBrowsable(true)
                    .build()
            )
            .build()

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            val future = SettableFuture.create<LibraryResult<ImmutableList<MediaItem>>>()
            serviceScope.launch {
                try {
                    val children = mutableListOf<MediaItem>()
                    when (parentId) {
                        AutoMediaId.ROOT -> {
                            children.add(
                                browsableItem(
                                    mediaId = AutoMediaId.CHAPTERS,
                                    title = getString(R.string.strTitleReaderChapters),
                                    mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
                                )
                            )
                            children.add(
                                browsableItem(
                                    mediaId = AutoMediaId.RECITERS,
                                    title = getString(R.string.strTitleSelectReciter),
                                    mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_ARTISTS,
                                )
                            )
                        }

                        AutoMediaId.CHAPTERS -> {
                            buildItems(children, withArtist = true) { AutoMediaId.chapter(it) }
                        }

                        AutoMediaId.RECITERS -> {
                            val reciters = RecitationModelManager
                                .getAllQuranModel()?.reciters.orEmpty()

                            reciters.forEach { reciter ->
                                children.add(
                                    browsableItem(
                                        mediaId = AutoMediaId.reciter(reciter.id),
                                        title = reciter.getReciterName(),
                                        mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
                                    )
                                )
                            }
                        }

                        else -> {
                            val reciterId = AutoMediaId.reciterIdOf(parentId)

                            if (reciterId != null) {
                                buildItems(children, withArtist = false) {
                                    AutoMediaId.chapterOfReciter(it, reciterId)
                                }
                            }
                        }
                    }

                    // Browsers may subscribe page by page: without slicing, every page would
                    // repeat all 114 chapters.
                    future.set(LibraryResult.ofItemList(children.pageSlice(page, pageSize), null))
                } catch (e: CancellationException) {
                    // Service is going away: complete the browser's future rather than leave it
                    // pending forever, then let the cancellation through.
                    future.cancel(false)
                    throw e
                } catch (e: Exception) {
                    future.setException(e)
                }
            }
            return future
        }

        suspend fun buildItems(
            children: MutableList<MediaItem>,
            withArtist: Boolean,
            idBuilder: (Int) -> String
        ) =
            withContext(Dispatchers.IO) {
                val artist = if (withArtist) buildArtist() else null

                for (i in QuranMeta.chapterRange) {
                    children.add(chapterItem(i, idBuilder(i), artist))
                }
            }

        private suspend fun chapterItem(
            chapterNo: Int,
            mediaId: String,
            artist: String?,
        ): MediaItem {
            val name = repository().getChapterName(chapterNo)

            return MediaItem.Builder()
                .setMediaId(mediaId)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(
                            formatString(
                                this@RecitationService,
                                appLocale(),
                                $$"%1$d. %2$s",
                                chapterNo,
                                getString(R.string.strLabelSurah, name)
                            )
                        )
                        .apply {
                            if (artist != null) {
                                setArtist(artist)
                            }
                        }
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .setIsPlayable(true)
                        .setIsBrowsable(false)
                        .setArtworkUri(
                            RecitationChapterArtwork.getChapterArtworkUri(
                                this@RecitationService,
                                chapterNo
                            )
                        )
                        .build()
                )
                .build()
        }

        override fun onGetItem(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            mediaId: String
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val future = SettableFuture.create<LibraryResult<MediaItem>>()

            serviceScope.launch {
                try {
                    val item = resolveBrowseItem(mediaId)

                    future.set(
                        if (item != null) {
                            LibraryResult.ofItem(item, null)
                        } else {
                            LibraryResult.ofError(LibraryResult.RESULT_ERROR_BAD_VALUE)
                        }
                    )
                } catch (e: CancellationException) {
                    // Service is going away: complete the browser's future rather than leave it
                    // pending forever, then let the cancellation through.
                    future.cancel(false)
                    throw e
                } catch (e: Exception) {
                    future.setException(e)
                }
            }

            return future
        }

        private suspend fun resolveBrowseItem(mediaId: String): MediaItem? {
            when (mediaId) {
                AutoMediaId.ROOT -> return rootItem()

                AutoMediaId.CHAPTERS -> return browsableItem(
                    mediaId = mediaId,
                    title = getString(R.string.strTitleReaderChapters),
                    mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
                )

                AutoMediaId.RECITERS -> return browsableItem(
                    mediaId = mediaId,
                    title = getString(R.string.strTitleSelectReciter),
                    mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_ARTISTS,
                )
            }

            AutoMediaId.reciterIdOf(mediaId)?.let { reciterId ->
                val reciter = RecitationModelManager.getAllQuranModel()
                    ?.reciters
                    ?.firstOrNull { it.id == reciterId }
                    ?: return null

                return browsableItem(
                    mediaId = mediaId,
                    title = reciter.getReciterName(),
                    mediaType = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
                )
            }

            val request = AutoMediaId.parseChapterRequest(mediaId) ?: return null

            return chapterItem(request.chapterNo, mediaId, buildArtist())
        }

        /**
         * Android Auto plays a browse item by sending its media id back to the session (legacy
         * `playFromMediaId`). Those items carry no URI, so media3's default implementation fails
         * the request and the session drops it without a word — a browse-tree id only ever becomes
         * playback if it is resolved here.
         *
         * Resolving a chapter is asynchronous (manifest lookup, cache or download), so no playlist
         * is handed back to media3: playback is started through the ordinary command path and this
         * future is failed on purpose. Returning an empty list instead would make media3 call
         * `setMediaItems(emptyList())` on the player, wiping the playlist we are about to fill and
         * reporting `STATE_ENDED` — the audio-ended behaviour would then start a *different*
         * chapter on top of the one that was just selected.
         */
        override fun onSetMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
            startIndex: Int,
            startPositionMs: Long
        ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
            val request = mediaItems.firstNotNullOfOrNull {
                AutoMediaId.parseChapterRequest(it.mediaId)
            } ?: return super.onSetMediaItems(
                mediaSession,
                controller,
                mediaItems,
                startIndex,
                startPositionMs,
            )

            playBrowseRequest(request)

            return Futures.immediateFailedFuture(UnsupportedOperationException())
        }

        /**
         * Play pressed while nothing is loaded — a head unit right after connecting, or the system's
         * resumption notification. Without this, media3 refuses the request and the button does
         * nothing; the future is failed for the same reason as in [onSetMediaItems].
         */
        override fun onPlaybackResumption(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo
        ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
            val verse = state.value.currentVerse.takeIf { it.isValid } ?: ChapterVersePair(1, 1)

            reduce(StartCommand(verse))

            return Futures.immediateFailedFuture(UnsupportedOperationException())
        }
    }

    /**
     * Starts a browse-tree selection: switches the reciter first when the id names one, then plays
     * the chapter from its first verse through the ordinary start command, so an armed
     * "recite only this verse" stop is cleared like it is for any other new playback.
     */
    private fun playBrowseRequest(request: AutoChapterRequest) = scoped {
        val reciterId = request.reciterId

        if (reciterId != null) {
            RecitationPreferences.setReciterId(reciterId)
            RecitationPreferences.setAudioOption(AudioOption.ONLY_QURAN)

            updateState {
                copy(
                    settings = settings.copy(
                        reciter = reciterId,
                        audioOption = AudioOption.ONLY_QURAN,
                    )
                )
            }
        }

        reduce(StartCommand(ChapterVersePair(request.chapterNo, 1)))
    }

    private fun dispatchCommand(action: String, args: Bundle) {
        when (action) {
            StartCommand.ACTION -> StartCommand.fromBundle(args)?.let { reduce(it) }

            StartSingleVerseCommand.ACTION -> StartSingleVerseCommand.fromBundle(args)
                ?.let { reduce(it) }

            SetAudioOptionCommand.ACTION -> SetAudioOptionCommand.fromBundle(args)
                ?.let { reduce(it) }

            SetVerseGroupSizeCommand.ACTION -> SetVerseGroupSizeCommand.fromBundle(args)
                ?.let { reduce(it) }

            SetPlaybackSpeedCommand.ACTION -> SetPlaybackSpeedCommand.fromBundle(args)
                ?.let { reduce(it) }

            SetRepeatCommand.ACTION -> SetRepeatCommand.fromBundle(args)?.let { reduce(it) }

            SetAudioEndBehaviourCommand.ACTION -> SetAudioEndBehaviourCommand.fromBundle(args)
                ?.let { reduce(it) }

            SetReciterCommand.ACTION -> SetReciterCommand.fromBundle(args)?.let { reduce(it) }

            SeekToPositionCommand.ACTION -> SeekToPositionCommand.fromBundle(args)
                ?.let { reduce(it) }

            StopCommand.ACTION -> reduce(StopCommand)
            PreviousVerseCommand.ACTION -> reduce(PreviousVerseCommand)
            NextVerseCommand.ACTION -> reduce(NextVerseCommand)
        }
    }

    private fun <T : BasePlayerCommand> reduce(cmd: T) = scoped {
        when (cmd) {
            is StartCommand -> {
                singleVerseStopAt = null
                isSingleVersePlayback = false
                val verse = cmd.verse ?: state.value.currentVerse
                playVerse(verse.chapterNo, verse.verseNo)
            }

            is StartSingleVerseCommand -> {
                singleVerseStopAt = cmd.verse
                isSingleVersePlayback = true
                playVerse(cmd.verse.chapterNo, cmd.verse.verseNo, quranOnly = true)
            }

            is SetAudioOptionCommand -> {
                updateState { copy(settings = settings.copy(audioOption = cmd.audioOption)) }
                invalidateChapterPlayback()
                refreshLibrary()
            }

            is SetVerseGroupSizeCommand -> {
                invalidateChapterPlayback()
            }

            is SetPlaybackSpeedCommand -> {
                updateState { copy(settings = settings.copy(speed = cmd.speed)) }
                player.setPlaybackSpeed(cmd.speed)

                invalidateRepeatSchedule()
                rescheduleRepeatForCurrentPosition()
            }

            is SetRepeatCommand -> {
                updateState {
                    copy(settings = settings.copy(repeatCount = cmd.repeatCount))
                }

                player.repeatMode = Player.REPEAT_MODE_OFF
                invalidateRepeatSchedule()
                rescheduleRepeatForCurrentPosition()
            }

            is SetAudioEndBehaviourCommand -> {
                updateState { copy(settings = settings.copy(audioEndBehaviour = cmd.behaviour)) }
            }

            is SeekToPositionCommand -> {
                singleVerseStopAt = null
                isSingleVersePlayback = false
                seek(cmd.positionMs)
            }

            is StopCommand -> stopMedia()
            is PreviousVerseCommand -> recitePreviousVerse()
            is NextVerseCommand -> reciteNextVerse()

            is SetReciterCommand -> {
                updateState {
                    copy(
                        settings = settings.copy(
                            reciter = if (cmd.kind == RecitationAudioKind.QURAN) cmd.reciter else settings.reciter,
                            translationReciter = if (cmd.kind == RecitationAudioKind.TRANSLATION) cmd.reciter else settings.translationReciter,
                        )
                    )
                }

                invalidateChapterPlayback()
                refreshLibrary()
            }
        }
    }

    private fun scoped(action: suspend CoroutineScope.() -> Unit) {
        serviceScope.launch { action() }
    }
}

/** A playable browse-tree id taken apart: which chapter, and whose recitation of it. */
internal data class AutoChapterRequest(
    val chapterNo: Int,
    val reciterId: String?,
)

/**
 * Media ids of the Android Auto browse tree.
 *
 * Every playable id built here has to round-trip through [parseChapterRequest]: a car plays an item
 * by sending its id back to the session, and an id the parser does not recognise is dropped by
 * media3 without any error — the item simply does nothing when tapped. Build ids only through these
 * helpers so the two sides cannot drift apart again.
 *
 * The chapter prefix also matches the id `SessionPlayer` reports for the playing item, which is how
 * a car highlights the current entry in the browsed list.
 */
internal object AutoMediaId {
    const val ROOT = "root"
    const val CHAPTERS = "surahs_root"
    const val RECITERS = "reciters_root"

    private const val RECITER_PREFIX = "auto_reciter_"
    private const val CHAPTER_PREFIX = "chapter_"
    private const val RECITER_INFIX = "_reciter_"

    /** Ids handed out by older versions carried this in front; still accepted when parsing. */
    private const val LEGACY_PREFIX = "auto_"

    fun chapter(chapterNo: Int) = "$CHAPTER_PREFIX$chapterNo"

    fun chapterOfReciter(chapterNo: Int, reciterId: String) =
        "$CHAPTER_PREFIX$chapterNo$RECITER_INFIX$reciterId"

    fun reciter(reciterId: String) = "$RECITER_PREFIX$reciterId"

    fun reciterIdOf(mediaId: String): String? =
        if (mediaId.startsWith(RECITER_PREFIX)) {
            mediaId.removePrefix(RECITER_PREFIX).ifEmpty { null }
        } else {
            null
        }

    fun parseChapterRequest(mediaId: String): AutoChapterRequest? {
        val id = mediaId.removePrefix(LEGACY_PREFIX)
        if (!id.startsWith(CHAPTER_PREFIX)) return null

        val body = id.removePrefix(CHAPTER_PREFIX)

        // Reciter ids contain underscores of their own ("ad_dussary"), so split on the first
        // separator only and keep the rest verbatim.
        val separator = body.indexOf(RECITER_INFIX)

        val chapterPart = if (separator < 0) body else body.substring(0, separator)
        val chapterNo = chapterPart.toIntOrNull() ?: return null
        if (chapterNo !in QuranMeta.chapterRange) return null

        val reciterId = if (separator < 0) {
            null
        } else {
            body.substring(separator + RECITER_INFIX.length).ifEmpty { null }
        }

        return AutoChapterRequest(chapterNo, reciterId)
    }
}

/**
 * The [page]-th slice of [pageSize] items, for browsers that subscribe page by page.
 * Returns the whole list when the browser did not ask for a specific page.
 */
private fun <T> List<T>.pageSlice(page: Int, pageSize: Int): List<T> {
    if (page < 0 || pageSize <= 0) return this

    val from = page.toLong() * pageSize
    if (from >= size) return emptyList()

    return subList(from.toInt(), minOf(from + pageSize, size.toLong()).toInt())
}
