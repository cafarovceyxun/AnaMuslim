package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.cafarovceyxun.anamuslim.compose.components.common.FullScreenSurface
import com.cafarovceyxun.anamuslim.compose.screens.GreetingState
import com.cafarovceyxun.anamuslim.compose.screens.onboarding.OnboardingGate
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.preferences.AppPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.strLabelWhatsNew
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Güncəlləmədən sonra yeni funksiyaların nümunəsini kimə və nəyi göstərməyi seçir.
 *
 * Müqayisə **versiya nömrəsi ilə aparılmır**: cihaz tanıdığı mövzuların siyahısını saxlayır və [TourScene]-də
 * olub həmin siyahıda olmayan hər mövzu yenidir. Ona görə nə buraxılış nömrəsini kodda yazmaq, nə də Android və
 * iOS versiyalarını uyğunlaşdırmaq lazımdır; bir neçə buraxılışı ötürən istifadəçi də hamısını birdən görür.
 */
internal object WhatsNew {

    /**
     * Bu mexanizmdən **əvvəl** mağazada olan funksiyalar (2026.12.15.4). Siyahısı hələ olmayan köhnə istifadəçi
     * bunları tanıyır sayılır, yalnız sonra gələnləri görür.
     *
     * ⚠️ Bura heç vaxt yeni mövzu əlavə etmə: əlavə olunan mövzu heç kimə göstərilməz.
     */
    val BASELINE: Set<String> = setOf(
        "navigate@1", "modes@1", "book@1", "verse@1", "word@1", "zoom@1", "scroll@1", "player@1", "scripts@1",
        "share@1", "resume@1", "hadith@1", "search@1", "prayer@1", "qibla@1", "dua@1", "asma@1", "guides@1",
        "stories@1", "presets@1", "home@1", "widgets@1", "look@1", "offline@1", "suggest@1",
    )

    val allKeys: Set<String> get() = TourScene.entries.mapTo(mutableSetOf()) { it.key }

    /** [known] boşdursa cihaz bu mexanizmi ilk dəfə görür. */
    fun pending(known: Set<String>, language: String): List<TourScene> {
        val seen = known.ifEmpty { BASELINE }
        return TourScene.offered(language).filter { it.key !in seen }
    }

    /**
     * Pəncərə bağlananda tanış sayılanlar. Bu dildə görünməyən yeni mövzu siyahıya düşmür: istifadəçi sonra həmin
     * dilə keçəndə onu görsün.
     */
    fun knownAfterClosing(known: Set<String>, language: String): Set<String> =
        known.ifEmpty { BASELINE } + TourScene.offered(language).map { it.key }

    /** Yazı proses ömürlü scope-dadır: pəncərə bağlananda kompozisiyanınkı ləğv olunur. */
    fun markKnown(known: Set<String>, announced: List<TourScene>) {
        scope.launch { AppPreferences.setTourKnown(known, announced.mapTo(mutableSetOf()) { it.key }) }
    }

    /**
     * Onboarding bitəndə, versiyası **yazılmazdan əvvəl** çağırılır: ilk quraşdırmanı ondan tanıyır. İlk dəfə quraşdıran
     * üçün hər şey yenidir, ona «yenilik» göstərmək mənasızdır.
     *
     * [firstLaunch] yaddaşdadır, çünki iOS-da ana ekran yazı bitməmiş qurulur və köhnə siyahını oxuyardı.
     */
    fun onOnboardingFinished() {
        if (AppPreferences.getOnboardingCompletedVersion() != OnboardingGate.NOT_COMPLETED) return
        firstLaunch = true
        markKnown(allKeys, announced = emptyList())
    }

    internal var firstLaunch = false
        private set

    /** Pəncərə açıqdır — mağaza rəyi sorğusu onun üstünə çıxmasın. */
    var isShowing by mutableStateOf(false)
        internal set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

/**
 * Güncəlləmədən sonra ilk açılışda yeni funksiyaların canlı nümunəsi. Hər iki platformanın kökündə durur.
 *
 * [onHome] false olanda gözləyir: bildirişdən və ya linkdən ayəyə gələn adamın qarşısını kəsmir.
 */
@Composable
fun WhatsNewHost(onHome: Boolean) {
    val language = LocalAppLocale.current.language
    var scenes by remember(language) {
        mutableStateOf(
            if (WhatsNew.firstLaunch) emptyList() else WhatsNew.pending(AppPreferences.getTourKnown(), language),
        )
    }
    if (scenes.isEmpty()) return
    // Bir dəfə açılandan sonra bağlanana qədər qalır; salamlama isə yarıda kəsilmir.
    var opened by remember { mutableStateOf(false) }
    val ready = onHome && GreetingState.isDone
    LaunchedEffect(ready) { if (ready) opened = true }
    if (!opened) return

    DisposableEffect(Unit) {
        WhatsNew.isShowing = true
        onDispose { WhatsNew.isShowing = false }
    }

    val close = {
        WhatsNew.markKnown(WhatsNew.knownAfterClosing(AppPreferences.getTourKnown(), language), announced = scenes)
        scenes = emptyList()
    }

    FullScreenSurface(onDismiss = close) {
        TourPlayer(
            scenes = scenes,
            startAt = 0,
            title = stringResource(Res.string.strLabelWhatsNew),
            onBack = close,
            onSkip = close,
            onFinish = close,
        )
    }
}
