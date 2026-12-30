package com.cafarovceyxun.anamuslim.compose.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.IndexMenuActions
import com.cafarovceyxun.anamuslim.compose.components.LocalIndexMenuActions
import com.cafarovceyxun.anamuslim.compose.components.mainBottomNavContentPaddingWithPlayer
import com.cafarovceyxun.anamuslim.compose.components.common.ReadableWidthColumn
import com.cafarovceyxun.anamuslim.compose.components.homepage.AppUpdateBanner
import com.cafarovceyxun.anamuslim.compose.components.homepage.ContentBackupBanner
import com.cafarovceyxun.anamuslim.compose.components.homepage.FeatureStoriesRow
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeActions
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionBookmarks
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionGettingStarted
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionGuides
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionLunar
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionPrayer
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionReading
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionSuggestions
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionVerse
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeStyleSheet
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeTheme
import com.cafarovceyxun.anamuslim.compose.components.homepage.LocalHomePalette
import com.cafarovceyxun.anamuslim.compose.components.homepage.LocalHomeActions
import com.cafarovceyxun.anamuslim.compose.components.homepage.LocalPrayerResize
import com.cafarovceyxun.anamuslim.compose.components.homepage.ReorderableHomeSection
import com.cafarovceyxun.anamuslim.compose.components.homepage.appBackgroundColor
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberHomeReorderState
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberPrayerResizeState
import com.cafarovceyxun.anamuslim.compose.navigation.MainTab
import com.cafarovceyxun.anamuslim.compose.utils.SystemBarsOverride
import com.cafarovceyxun.anamuslim.compose.utils.ThemeUtils
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeListStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.navigation.TabReselectState
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSectionState

/**
 * The homepage. Both action seams are parameters rather than being built here: on Android they are
 * `Intent` launchers over the hosting Activity, on iOS they are `AppNavHost` destinations — the
 * host decides, the screen stays platform-neutral.
 */
@Composable
fun HomeScreen(
    modifier: Modifier,
    homeActions: HomeActions,
    indexMenuActions: IndexMenuActions,
) {
    val appearance = HomePreferences.observeAppearance()

    HomeTheme(appearance) {
        HomeContent(modifier, appearance, homeActions, indexMenuActions)
    }
}

@Composable
private fun HomeContent(
    modifier: Modifier,
    appearance: HomeAppearance,
    homeActions: HomeActions,
    indexMenuActions: IndexMenuActions,
) {
    val page = LocalHomePalette.current
    val appDark = ThemeUtils.observeDarkTheme()
    val barsFollowPage = SystemBarsOverride(isDark = page.isDark, appIsDark = appDark)
    val statusStrip = if (barsFollowPage) page.page else appBackgroundColor()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val layout = HomePreferences.observeLayout()

    // Hoisted out of the `verticalScroll` call below so re-tapping the Home tab can drive it.
    val scrollState = rememberScrollState()

    TabReselectState.OnTabReselect(MainTab.HOME) {
        scope.launch { scrollState.animateScrollTo(0) }
    }

    // Bölmənin üstünə basılı saxlayıb sürükləmək. Buraxanda düzən dərhal yazılır — ekran onsuz da
    // eyni axını müşahidə etdiyi üçün nəticə özü qayıdır.
    // ⚠️ Cütlük **saxlanılan** düzəndən hesablanır, sürükləmə nüsxəsindən yox: sürükləmə boyu sıra
    // dəyişir və cütlük ortada dağılsaydı, gizli qalan bölmə birdən ölçülü olub sürükləmə hesabını
    // pozardı.
    val pairedAway = rememberHistoryPairPartner(layout)
    val pairedAwayNow = rememberUpdatedState(pairedAway)

    // Cüt sıradakı ikinci bölmə çəkilmədiyi üçün hündürlüyü sıfırdır və sürükləmə onu **keçir** —
    // yəni sürüklənən qonşu onun o biri tərəfinə düşür və cüt dağılırdı. Ona görə yazmazdan əvvəl
    // partnyor yenidən öz cütünün yanına qaytarılır.
    val reorder = rememberHomeReorderState { committed ->
        HomePreferences.setLayout(regluePair(committed, pairedAwayNow.value))
    }

    // Sürükləmə gedərkən sıra işlək nüsxədən oxunur; qalan vaxt saxlanılan düzəndən.
    val sections = if (reorder.dragging != null) reorder.order else layout

    // Ardıcıl keçid sətirləri bir kart kimi görünür.
    val links = remember(sections, pairedAway, appearance) {
        LinkNeighbours(
            sections = sections.filter { it.visible && it.section != pairedAway }.map { it.section },
            appearance = appearance,
        )
    }

    val appearanceNow = rememberUpdatedState(appearance)

    // «Dəyişdir» ilə açılan bölmə: vərəq aşağıdan çıxır, bölmə isə yuxarı qalxır ki, seçilən
    // görünüş arxada tam görünsün.
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    val editingSection = editing?.let(HomeSection::fromKey)
    val editTopGap = with(density) { 8.dp.toPx() }

    LaunchedEffect(editingSection) {
        if (editingSection == null) return@LaunchedEffect
        // Aşağıdakı əlavə boşluq ölçülsün — sonuncu bölmə də yuxarı qalxa bilsin.
        repeat(2) { withFrameNanos { } }
        scrollState.animateScrollBy(reorder.offsetInViewport(editingSection) - editTopGap)
    }

    val resize = rememberPrayerResizeState(appearance.prayerSize) {
        HomePreferences.setAppearance(appearanceNow.value.copy(prayerSize = it))
    }

    val autoScrollEdge = with(density) { 96.dp.toPx() }
    val autoScrollStep = with(density) { 14.dp.toPx() }

    // Kənara çatanda səhifə özü sürüşür — uzun ana ekranda kartı ekranın altından yuxarı aparmaq
    // başqa cür mümkün olmazdı.
    LaunchedEffect(reorder.dragging) {
        if (reorder.dragging == null) return@LaunchedEffect

        while (true) {
            withFrameNanos { }

            val delta = reorder.autoScrollDelta(autoScrollStep)
            if (delta != 0f) reorder.scrolled(scrollState.scrollBy(delta))
        }
    }

    CompositionLocalProvider(
        LocalIndexMenuActions provides indexMenuActions,
        LocalHomeActions provides homeActions,
        LocalPrayerResize provides resize,
    ) {
        // Başlıq barı yoxdur: səhifə birbaşa hekayə zolağı ilə başlayır. `Scaffold` bar olmayanda
        // status zolağının boşluğunu `paddingValues`-ə özü qoyur, ona görə məzmun kəsikin altında
        // qalmır.
        Scaffold(
            containerColor = page.page,
            contentColor = page.ink,
            modifier = modifier
        ) { paddingValues ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(paddingValues.calculateTopPadding())
                    .background(statusStrip),
            )

            // Görünüş sahəsini sürüşən sütun deyil, onu saxlayan qutu ölçür: sürüşən sütunun öz
            // sərhədləri məzmunla birlikdə hərəkət edir, avto-sürüşmə isə **ekrandakı** kənarı
            // bilməlidir.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .onGloballyPositioned {
                        reorder.setViewport(
                            topInRoot = it.positionInRoot().y,
                            height = it.size.height.toFloat(),
                            edge = autoScrollEdge,
                        )
                    }
                    // «Dəyişdir» düyməsi açıq ikən başqa yerə toxunmaq onu bağlayır; toxunuş udulmur.
                    .pointerInput(reorder) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            reorder.deselectOutside(reorder.rootY(down.position.y))
                        }
                    },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        // Sürükləmə gedərkən səhifə jestlə sürüşmür: kart barmağın altındadır, sürüşmə
                        // isə yalnız avto-sürüşmə ilə, proqramla baş verir.
                        .verticalScroll(scrollState, enabled = reorder.dragging == null && !resize.dragging)
                        .padding(
                            bottom = mainBottomNavContentPaddingWithPlayer() +
                                if (editingSection != null) STYLE_SHEET_ROOM else 0.dp,
                        ),
                ) {
                    // Capped inside the full-width scroll container: every section header carries a
                    // trailing "see all" chip, and left to the window width those two ended up ~900dp
                    // apart on a 13" iPad. A no-op on phones, where the window is narrower than the cap.
                    ReadableWidthColumn {
                        Column {
                            // Düzəndən kənardadır: bu, məzmun bölməsi deyil, güncəlləmə xəbərdarlığıdır
                            // və onsuz da yalnız yeni buraxılış olanda görünür. Gizlədilə bilsəydi
                            // istifadəçi güncəlləməni səssizcə itirərdi.
                            AppUpdateBanner()

                            // Yalnız admin girişi olanda və son yedəkdən 3 gün keçəndə görünür.
                            ContentBackupBanner()

                            // Bölmələrin sırası və görünüşü Ayarlar → «Ana ekranı düzənlə»-dən gəlir.
                            // Hər bölmə onsuz da boş olanda özünü çəkmir; buradakı seçim isə **dolu**
                            // bölməni də gizlədə bilir.
                            // Quran və hədis tarixçəsi düzəndə **qonşu** və ikisi də görünəndirsə
                            // bir sırada, yan-yana çəkilir; aralarına başqa bölmə düşəndə (və ya
                            // biri gizlədiləndə) hərəsi öz yerində, tam enlə qalır. Ayarlardakı
                            // iki bənd olduğu kimi saxlanılır — istifadəçi onları ayrıca gizlədə
                            // bilir.
                            //
                            // ⚠️ Cüt sıra **birinci** bölmənin sürükləmə qutusunda çəkilir, ikinci
                            // bölmənin yuvası isə ötürülür: `ReorderableHomeSection` şaquli
                            // siyahıya görə qurulub və bir sırada iki müstəqil sürüklənən element
                            // eyni üst/hündürlüyü bildirərdi. Ötürülən bölmə `onDispose` ilə
                            // hündürlüyünü sıfır yazır, sürükləmə isə sıfır hündürlüklü bölməni
                            // onsuz da keçir (bax `HomeReorder`).
                            sections.forEach { state ->
                                if (!state.visible) return@forEach
                                if (state.section == pairedAway) return@forEach

                                // `key` olmasa sıra dəyişəndə Compose bölmələri **yerinə görə**
                                // uyğunlaşdırır: yerini dəyişən iki bölmə bir-birinin vəziyyətini
                                // (zolaqların sürüşmə mövqeyi, açılmış hekayə) miras alır.
                                key(state.section) {
                                    ReorderableHomeSection(
                                        state = reorder,
                                        section = state.section,
                                        layout = sections,
                                        onChange = { editing = state.section.key },
                                        resize = resize.takeIf {
                                            state.section == HomeSection.PRAYER && appearance.prayer.resizable
                                        },
                                    ) {
                                        when (state.section) {
                                            // Günün ayəsi/hədisi və əlavə olunmuş funksiyaların hekayə
                                            // zolağı.
                                            HomeSection.STORIES -> FeatureStoriesRow(appearance.stories)
                                            HomeSection.PRAYER -> HomeSectionPrayer(appearance.prayer)
                                            HomeSection.LUNAR -> HomeSectionLunar(appearance.lunar)
                                            HomeSection.DUA -> HomeSectionGuides(appearance.guides)
                                            HomeSection.VERSE -> HomeSectionVerse(appearance.verse)
                                            HomeSection.READ_HISTORY -> HomeSectionReading(
                                                style = appearance.reading,
                                                showQuran = true,
                                                showHadith = pairedAway == HomeSection.HADITH_READ_HISTORY,
                                            )

                                            HomeSection.HADITH_READ_HISTORY -> HomeSectionReading(
                                                style = appearance.reading,
                                                showQuran = pairedAway == HomeSection.READ_HISTORY,
                                                showHadith = true,
                                            )

                                            HomeSection.BOOKMARKS -> HomeSectionBookmarks(
                                                style = appearance.bookmarks,
                                                joinsAbove = links.joinsAbove(state.section),
                                                joinsBelow = links.joinsBelow(state.section),
                                            )

                                            HomeSection.SUGGESTIONS -> HomeSectionSuggestions(
                                                style = appearance.suggestions,
                                                joinsAbove = links.joinsAbove(state.section),
                                                joinsBelow = links.joinsBelow(state.section),
                                            )
                                        }
                                    }
                                }
                            }

                            // Last on purpose: it renders only while all of the sections above are
                            // empty, so on a fresh install it is the whole page, and it disappears once
                            // anything is read or saved.
                            HomeSectionGettingStarted()
                        }
                    }
                }
            }
        }
    }

    editingSection?.let { section ->
        HomeStyleSheet(
            section = section,
            appearance = appearance,
            onSelect = { scope.launch { HomePreferences.setAppearance(it) } },
            onDismiss = { editing = null },
        )
    }
}

/** Seçim vərəqinin təxmini hündürlüyü — səhifənin sonundakı bölmə onun üstünə qalxa bilsin. */
private val STYLE_SHEET_ROOM = 360.dp

/**
 * Cüt sırada **çəkilməyən** (partnyorunun qutusunda göstərilən) bölməni verir, cüt yoxdursa `null`.
 *
 * Şərt qonşuluqdur: görünən bölmələr arasında Quran və hədis tarixçəsi ardıcıl gəlirsə cüt yaranır.
 * Aralarına başqa bölmə düşəndə istifadəçi onları qəsdən ayırıb — hərəsi öz yerində qalır.
 */
@Composable
private fun rememberHistoryPairPartner(layout: List<HomeSectionState>): HomeSection? =
    remember(layout) {
        val visible = layout.filter { it.visible }.map { it.section }
        val quran = visible.indexOf(HomeSection.READ_HISTORY)
        val hadith = visible.indexOf(HomeSection.HADITH_READ_HISTORY)

        when {
            quran < 0 || hadith < 0 -> null
            hadith == quran + 1 -> HomeSection.HADITH_READ_HISTORY
            quran == hadith + 1 -> HomeSection.READ_HISTORY
            else -> null
        }
    }

/** [pairedAway] bölməsini cütünün **dərhal ardına** qaytarır; cüt yoxdursa siyahı olduğu kimi qalır. */
private fun regluePair(
    layout: List<HomeSectionState>,
    pairedAway: HomeSection?,
): List<HomeSectionState> {
    if (pairedAway == null) return layout

    val anchor = if (pairedAway == HomeSection.READ_HISTORY) {
        HomeSection.HADITH_READ_HISTORY
    } else {
        HomeSection.READ_HISTORY
    }

    val partner = layout.firstOrNull { it.section == pairedAway } ?: return layout
    val without = layout.filterNot { it.section == pairedAway }
    val anchorIndex = without.indexOfFirst { it.section == anchor }
    if (anchorIndex < 0) return layout

    return without.toMutableList().apply { add(anchorIndex + 1, partner) }
}

/** Hansı bölmələr tək sətirlik keçiddir və qonşusu da belədir. */
private class LinkNeighbours(
    private val sections: List<HomeSection>,
    private val appearance: HomeAppearance,
) {
    fun joinsAbove(section: HomeSection): Boolean = isLink(sections.getOrNull(sections.indexOf(section) - 1))

    fun joinsBelow(section: HomeSection): Boolean = isLink(sections.getOrNull(sections.indexOf(section) + 1))

    private fun isLink(section: HomeSection?): Boolean = when (section) {
        HomeSection.BOOKMARKS -> appearance.bookmarks == HomeListStyle.LINK
        HomeSection.SUGGESTIONS -> appearance.suggestions == HomeListStyle.LINK
        else -> false
    }
}
