@file:OptIn(ExperimentalCoroutinesApi::class)

package com.cafarovceyxun.anamuslim.compose.utils.preferences

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.stringPreferencesKey
import com.cafarovceyxun.anamuslim.compose.components.reader.PageTurnAnimation
import com.cafarovceyxun.anamuslim.compose.theme.AppTextScale
import com.cafarovceyxun.anamuslim.utils.app.ResourceDownloadProxy
import com.cafarovceyxun.anamuslim.utils.reader.ReaderScrollStep
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

object AppPreferences {
    val KEY_DOWNLOAD_PROXY =
        PrefKey(stringPreferencesKey("resource_download_proxy"), ResourceDownloadProxy.DEFAULT.value)

    /**
     * Off by default: the volume buttons belong to the system until the user hands them to the
     * reader. Turning it on costs one tap in settings; leaving it on by default silently takes
     * volume control away from every reader who never asked for page keys.
     */
    val KEY_VOLUME_KEY_NAVIGATION =
        PrefKey(androidx.datastore.preferences.core.booleanPreferencesKey("volume_key_navigation"), false)

    /**
     * On by default, because that is what the reader and hadith screens have always done — the
     * toggle exists to let a reader hand the screen back to the system timeout, not to make them
     * opt in to behaviour they already have.
     */
    val KEY_KEEP_SCREEN_ON =
        PrefKey(androidx.datastore.preferences.core.booleanPreferencesKey("keep_screen_on"), true)

    /**
     * İnterfeys mətnlərinin ümumi ölçüsü, faizlə. Bax [AppTextScale] — Quran və hədis mətnləri
     * bundan asılı deyil, onların öz sürüşdürücüləri var.
     */
    val KEY_APP_TEXT_SCALE_PERCENT = PrefKey(
        androidx.datastore.preferences.core.intPreferencesKey("app_text_scale_percent"),
        AppTextScale.DEFAULT_PERCENT,
    )

    /**
     * Telefonun şrift miqyası, faizlə (`130` = 1.3×), [followSystemFontScale] onu sonuncu dəfə
     * gördüyü kimi. `0` = hələ görülməyib. Cihaza bağlıdır (`PreferenceBackup.DEVICE_LOCAL_KEYS`):
     * başqa telefonun dəyəri burada «şrift dəyişdi» kimi oxunub ayarı silərdi.
     */
    val KEY_SYSTEM_FONT_SCALE_SEEN = PrefKey(
        androidx.datastore.preferences.core.intPreferencesKey("app_text_scale_system_seen"),
        0,
    )

    /** How far one key press scrolls, as a share of the viewport. See [ReaderScrollStep]. */
    val KEY_READER_SCROLL_STEP_PERCENT = PrefKey(
        androidx.datastore.preferences.core.intPreferencesKey("reader_scroll_step_percent"),
        ReaderScrollStep.DEFAULT_PERCENT,
    )

    /**
     * Oxuma ekranlarında barmaqla mətn ölçüsü — iki barmaq tərcüməni, üç barmaq ərəbcəni.
     * Bax [com.cafarovceyxun.anamuslim.compose.components.reader.ReaderTextZoom].
     *
     * Default **açıqdır**: jest sürüşməyə mane olmur (yalnız iki barmaq düşəndə işə düşür), amma
     * söndürmək lazım gələ bilər — məsələn titrəyən əl və ya ekran qoruyucusu yanlış toxunuş verirsə.
     */
    val KEY_READER_PINCH_ZOOM = PrefKey(
        androidx.datastore.preferences.core.booleanPreferencesKey("reader_pinch_zoom"),
        true,
    )

    /**
     * Oxuma ekranlarında səhifə dəyişməsinin görünüş effekti — bax [PageTurnAnimation].
     *
     * Quran oxucusunun üç vərəqləyicisi ilə hədis oxucusunun bab keçidi **eyni** açarı oxuyur, ona
     * görə burada, oxucuların öz ayarlarında yox: birində seçilən effekt o birində də işləyir.
     *
     * Default [PageTurnAnimation.Zoom]-dur; effekti tam söndürmək üçün [PageTurnAnimation.Standard]
     * seçimi var.
     */
    val KEY_READER_PAGE_TURN_ANIMATION = PrefKey(
        stringPreferencesKey("reader_page_turn_animation"),
        PageTurnAnimation.DEFAULT.value,
    )

    private val KEY_SCROLL_STEP_MIGRATED =
        PrefKey(androidx.datastore.preferences.core.booleanPreferencesKey("reader_scroll_step_migrated"), false)

    /**
     * Which version of onboarding the user has finished — see
     * `com.cafarovceyxun.anamuslim.compose.screens.onboarding.OnboardingGate`.
     *
     * A version rather than a flag so a release can require the screens again. Both platforms read
     * it: Android's older `SPAppActions` boolean cannot express "seen, but not this version".
     */
    val KEY_ONBOARDING_COMPLETED_VERSION =
        PrefKey(androidx.datastore.preferences.core.intPreferencesKey("onboarding_completed_version"), 0)

    /**
     * Admin son dəfə nə vaxt məzmun yedəyi aldı (epoxa ms, 0 = heç vaxt).
     *
     * Ana ekrandakı xatırlatma buna baxır. Cihaza bağlıdır — `DEVICE_LOCAL_KEYS`-dədir: yedəyi
     * hansı cihazdan aldığın başqa telefona köçsə xatırlatma səhv susardı.
     */
    val KEY_CONTENT_BACKUP_AT =
        PrefKey(androidx.datastore.preferences.core.longPreferencesKey("content_backup_at"), 0L)

    /**
     * The last `UpdateSnapshot` fetched (this channel's published builds + policy), so the banner and
     * the forced update are right on a cold start without a network round trip. See `AppUpdateChecker`.
     */
    val KEY_APP_UPDATE_INFO =
        PrefKey(stringPreferencesKey("app_update_info_json"), "")

    /**
     * This install's staged-rollout bucket, 0–99 (−1 = not drawn yet): a release reaches it when its
     * `rollout_percent` is above the number. Device-bound (`DEVICE_LOCAL_KEYS`) — a backup restored
     * on another phone must not drag that phone's bucket along.
     */
    val KEY_UPDATE_ROLLOUT_BUCKET =
        PrefKey(androidx.datastore.preferences.core.intPreferencesKey("update_rollout_bucket"), -1)

    /**
     * İcazə sistem dialoqunun **ən azı bir dəfə** göstərildiyini bildirir.
     *
     * Yalnız Android üçündür və yalnız bir səbəbə görə var: `shouldShowRequestPermissionRationale`
     * «hələ soruşulmayıb» ilə «daimi rədd» hallarını ayıra bilmir (hər ikisində `false`). Bu bayraq
     * olmadan təmiz quruluşda istifadəçi sistem dialoqunu **heç vaxt görmür** — çağıran onu «daimi
     * rədd» kimi oxuyub birbaşa tətbiq ayarlarına atırdı.
     *
     * iOS bu bayrağı oxumur: orada `UNAuthorizationStatus` / `CLAuthorizationStatus` «hələ
     * soruşulmayıb» halını özü bildirir.
     *
     * ⚠️ Hər ikisi cihaza bağlıdır — [com.cafarovceyxun.anamuslim.utils.univ.PreferenceBackup.DEVICE_LOCAL_KEYS]
     * daxilindədir: yeni telefonda sistem heç nə soruşmayıb, köçürülən bayraq isə tətbiqi «artıq
     * soruşduq» sanaraq dialoqu bloklayardı.
     */
    val KEY_NOTIFICATION_PERMISSION_ASKED = PrefKey(
        androidx.datastore.preferences.core.booleanPreferencesKey("permission.notifications_asked"),
        false,
    )

    /** Bax [KEY_NOTIFICATION_PERMISSION_ASKED] — yerləşmə icazəsinin eyni bayrağı. */
    val KEY_LOCATION_PERMISSION_ASKED = PrefKey(
        androidx.datastore.preferences.core.booleanPreferencesKey("permission.location_asked"),
        false,
    )

    /**
     * İcazə bayraqlarını yazan proses-ömürlü scope.
     *
     * `request()` suspend deyil və onu çağıran kompozisiya sistem dialoqu açılanda dayana bilər, ona
     * görə `rememberCoroutineScope()` burada etibarsızdır (docs/DEVELOPMENT.md — çox addımlı iş üçün proses
     * ömürlü scope). Yazının bir neçə millisaniyə gecikməsi problem deyil: actual eyni anda
     * kompozisiya daxilindəki nüsxəni də qaldırır, bu davamlı yazı yalnız proses ölümündən sonrası
     * üçündür.
     */
    private val permissionScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun getNotificationPermissionAsked(): Boolean =
        DataStoreManager.read(KEY_NOTIFICATION_PERMISSION_ASKED)

    fun getLocationPermissionAsked(): Boolean =
        DataStoreManager.read(KEY_LOCATION_PERMISSION_ASKED)

    fun markNotificationPermissionAsked() {
        permissionScope.launch { DataStoreManager.write(KEY_NOTIFICATION_PERMISSION_ASKED, true) }
    }

    fun markLocationPermissionAsked() {
        permissionScope.launch { DataStoreManager.write(KEY_LOCATION_PERMISSION_ASKED, true) }
    }

    fun getResourceDownloadProxy(): ResourceDownloadProxy {
        return DataStoreManager.read(KEY_DOWNLOAD_PROXY).let { ResourceDownloadProxy.fromValue(it) }
    }

    suspend fun setResourceDownloadProxy(src: ResourceDownloadProxy) {
        DataStoreManager.write(KEY_DOWNLOAD_PROXY, src.value)
    }

    @Composable
    fun observeResourceDownloadProxy(): ResourceDownloadProxy {
        return DataStoreManager.observe(KEY_DOWNLOAD_PROXY)
            .let { ResourceDownloadProxy.fromValue(it) }
    }

    suspend fun setReaderPinchZoomEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_READER_PINCH_ZOOM, enabled)
    }

    @Composable
    fun observeReaderPinchZoomEnabled(): Boolean {
        return DataStoreManager.observe(KEY_READER_PINCH_ZOOM)
    }

    suspend fun setReaderPageTurnAnimation(animation: PageTurnAnimation) {
        DataStoreManager.write(KEY_READER_PAGE_TURN_ANIMATION, animation.value)
    }

    @Composable
    fun observeReaderPageTurnAnimation(): PageTurnAnimation {
        return PageTurnAnimation.fromValue(
            DataStoreManager.observe(KEY_READER_PAGE_TURN_ANIMATION)
        )
    }

    /** Tanıtım mövzularından cihazın tanıdıqları — bax `WhatsNew`. */
    val KEY_TOUR_KNOWN = PrefKey(
        androidx.datastore.preferences.core.stringSetPreferencesKey("tour.known"),
        emptySet<String>(),
    )

    /** Sonuncu güncəlləmədə göstərilən mövzular: siyahıda «Yeniliklər» başlığı altında qalırlar. */
    val KEY_TOUR_LATEST = PrefKey(
        androidx.datastore.preferences.core.stringSetPreferencesKey("tour.latest"),
        emptySet<String>(),
    )

    /** Axıra qədər baxılmış mövzular. */
    val KEY_TOUR_WATCHED = PrefKey(
        androidx.datastore.preferences.core.stringSetPreferencesKey("tour.watched"),
        emptySet<String>(),
    )

    fun getTourKnown(): Set<String> = DataStoreManager.read(KEY_TOUR_KNOWN)

    suspend fun setTourKnown(known: Set<String>, latest: Set<String>) {
        DataStoreManager.edit {
            this[KEY_TOUR_KNOWN.key] = known
            this[KEY_TOUR_LATEST.key] = latest
        }
    }

    @Composable
    fun observeTourLatest(): Set<String> = DataStoreManager.observe(KEY_TOUR_LATEST)

    @Composable
    fun observeTourWatched(): Set<String> = DataStoreManager.observe(KEY_TOUR_WATCHED)

    suspend fun markTourWatched(key: String) {
        val watched = DataStoreManager.readFirst(KEY_TOUR_WATCHED)
        if (key !in watched) DataStoreManager.write(KEY_TOUR_WATCHED, watched + key)
    }

    fun getOnboardingCompletedVersion(): Int {
        return DataStoreManager.read(KEY_ONBOARDING_COMPLETED_VERSION)
    }

    suspend fun setOnboardingCompletedVersion(version: Int) {
        DataStoreManager.write(KEY_ONBOARDING_COMPLETED_VERSION, version)
    }

    fun getCachedAppUpdateInfo(): String {
        return DataStoreManager.read(KEY_APP_UPDATE_INFO)
    }

    suspend fun setCachedAppUpdateInfo(json: String) {
        DataStoreManager.write(KEY_APP_UPDATE_INFO, json)
    }

    fun getUpdateRolloutBucket(): Int = DataStoreManager.read(KEY_UPDATE_ROLLOUT_BUCKET)

    suspend fun setUpdateRolloutBucket(bucket: Int) {
        DataStoreManager.write(KEY_UPDATE_ROLLOUT_BUCKET, bucket)
    }

    fun contentBackupAtFlow() = DataStoreManager.flow(KEY_CONTENT_BACKUP_AT)

    fun getContentBackupAt(): Long = DataStoreManager.read(KEY_CONTENT_BACKUP_AT)

    suspend fun setContentBackupAt(epochMillis: Long) {
        DataStoreManager.write(KEY_CONTENT_BACKUP_AT, epochMillis)
    }

    fun getVolumeKeyNavigationEnabled(): Boolean {
        return DataStoreManager.read(KEY_VOLUME_KEY_NAVIGATION)
    }

    suspend fun setVolumeKeyNavigationEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_VOLUME_KEY_NAVIGATION, enabled)
    }

    @Composable
    fun observeVolumeKeyNavigationEnabled(): Boolean {
        return DataStoreManager.observe(KEY_VOLUME_KEY_NAVIGATION)
    }

    fun getKeepScreenOnEnabled(): Boolean {
        return DataStoreManager.read(KEY_KEEP_SCREEN_ON)
    }

    suspend fun setKeepScreenOnEnabled(enabled: Boolean) {
        DataStoreManager.write(KEY_KEEP_SCREEN_ON, enabled)
    }

    @Composable
    fun observeKeepScreenOnEnabled(): Boolean {
        return DataStoreManager.observe(KEY_KEEP_SCREEN_ON)
    }

    fun getAppTextScalePercent(): Int {
        return DataStoreManager.read(KEY_APP_TEXT_SCALE_PERCENT)
    }

    suspend fun setAppTextScalePercent(percent: Int) {
        DataStoreManager.write(
            KEY_APP_TEXT_SCALE_PERCENT,
            percent.coerceIn(AppTextScale.MIN_PERCENT, AppTextScale.MAX_PERCENT),
        )
    }

    /**
     * Telefonun şrift ölçüsü dəyişibsə interfeys yazı ölçüsünü ona uyğunlaşdırır.
     *
     * Tətbiq sistem miqyasını özü tətbiq etmir (Android-də Activity-lər onu 1-ə kilidləyir — yoxsa
     * sürüşdürücü telefonun miqyasına vurulur və böyük şriftdə kiçiltmə işləmirdi). Əvəzində telefon
     * dəyişəndə **sürüşdürücünün özü** telefonun yeni ölçüsünə keçir: 130% → 130%, istifadəçinin
     * əvvəlki əl seçimi ləğv olunur, sonra yenə istədiyi qədər dəyişə bilər.
     *
     * Dəyişikliyi yalnız **əvvəlki** görülmüş dəyərlə müqayisə edir — tətbiq bağlı ikən edilən
     * dəyişiklik də növbəti açılışda tutulur. İlk dəfə (görülmüş dəyər yoxdursa) yalnız yadda
     * saxlayır: yeniləmədən sonra istifadəçinin mövcud seçimi toxunulmaz qalır.
     *
     * Vidcetlərin yazı ölçüsü də eyni redaktədə hər növ üçün telefonun ölçüsünə keçir
     * ([WidgetAppearancePreferences.applySystemFontScale]) — bir açar, bir müqayisə: ayrı-ayrı
     * yoxlansaydı, birincisi «görüldü» yazandan sonra ikincisi dəyişikliyi heç vaxt görməzdi.
     *
     * @param systemScale telefonun şrift miqyası (`1.3f`). Android: `Resources.getSystem()`.
     * @return ayarlar telefonun ölçüsünə keçirildisə `true` — çağıran yerləşdirilmiş vidcetləri
     *   yenidən çəkməlidir.
     */
    suspend fun followSystemFontScale(systemScale: Float): Boolean {
        val systemPercent = (systemScale * 100f).roundToInt()
        val seen = DataStoreManager.read(KEY_SYSTEM_FONT_SCALE_SEEN)
        if (seen == systemPercent) return false

        DataStoreManager.edit {
            this[KEY_SYSTEM_FONT_SCALE_SEEN.key] = systemPercent
            if (seen != 0) {
                this[KEY_APP_TEXT_SCALE_PERCENT.key] = AppTextScale.fromSystemFontScale(systemScale)
                with(WidgetAppearancePreferences) { applySystemFontScale(systemScale) }
            }
        }

        return seen != 0
    }

    @Composable
    fun observeAppTextScalePercent(): Int {
        return DataStoreManager.observe(KEY_APP_TEXT_SCALE_PERCENT)
    }

    fun getReaderScrollStepPercent(): Int {
        return DataStoreManager.read(KEY_READER_SCROLL_STEP_PERCENT)
    }

    suspend fun setReaderScrollStepPercent(percent: Int) {
        DataStoreManager.write(
            KEY_READER_SCROLL_STEP_PERCENT,
            percent.coerceIn(ReaderScrollStep.MIN_PERCENT, ReaderScrollStep.MAX_PERCENT),
        )
    }

    @Composable
    fun observeReaderScrollStepPercent(): Int {
        return DataStoreManager.observe(KEY_READER_SCROLL_STEP_PERCENT)
    }

    /**
     * One-shot fold of the hadith reader's old three-step scroll distance (small / medium / large,
     * 400 / 800 / 1400px) into the shared percentage step, so a reader who had picked a distance
     * keeps it now that the two settings are one.
     *
     * Guarded by its own flag rather than by "is the new key still absent": without it every launch
     * would overwrite a step the user has since moved back to the legacy choice. Medium maps onto
     * the new default, so the overwhelming majority of installs migrate to exactly what they had.
     *
     * Call once at startup, after [DataStoreManager.warmUp] — Android from `QuranApp.onCreate()`,
     * iOS from the bootstrap the composition root awaits.
     */
    suspend fun migrateLegacyScrollStep() {
        if (DataStoreManager.readFirst(KEY_SCROLL_STEP_MIGRATED)) return

        val percent = when (DataStoreManager.readFirst(HadithPreferences.SCROLL_AMOUNT_MODE)) {
            0 -> 45
            2 -> 95
            else -> ReaderScrollStep.DEFAULT_PERCENT
        }

        DataStoreManager.write(KEY_READER_SCROLL_STEP_PERCENT, percent)
        DataStoreManager.write(KEY_SCROLL_STEP_MIGRATED, true)
    }
}
