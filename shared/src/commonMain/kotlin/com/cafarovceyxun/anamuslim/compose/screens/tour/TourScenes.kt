package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.runtime.Composable
import com.cafarovceyxun.anamuslim.compose.utils.HomeWidgetPinProvider
import com.cafarovceyxun.anamuslim.resources.*
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/** Mövzuların bölmələri — siyahıda başlıq kimi. */
internal enum class TourChapter(val title: StringResource) {
    QURAN(Res.string.strTitleQuran),
    LIBRARY(Res.string.tourChapterLibrary),
    PRAYER(Res.string.tourChapterPrayer),
    GUIDES(Res.string.homeSectionGuides),
    HOME(Res.string.tourChapterHome),
    APP(Res.string.strTitleAppSettings),
}

/** Bir addım: altdakı izah və onun nə qədər çəkdiyi. */
internal class TourStep(val text: StringResource, val lengthMs: Int)

/**
 * Tanıtımın mövzuları, göstərilmə sırası ilə.
 *
 * [place] funksiyanın tətbiqdə harada olduğunu deyir və ekranların **öz** başlıqlarından yığılır: ekranın adı
 * dəyişəndə buradakı yol da dəyişir. Yeni funksiya əlavə edəndə bura bir sətir, [TourSceneContent]-ə isə onun
 * səhnəsi yazılır; tam `when` unudulanı kompilyasiyada göstərir. Bura düşən hər yeni mövzu növbəti güncəlləmədə
 * istifadəçiyə özü göstərilir — başqa heç nə yazmaq lazım deyil.
 *
 * ⚠️ Sabitin **adı saxlanılır** ([key]): adını dəyişsən, mövzu hamıya «yeni» kimi bir də göstərilər.
 */
internal enum class TourScene(
    val chapter: TourChapter,
    val title: StringResource,
    val icon: DrawableResource,
    val place: List<StringResource>,
    val steps: List<TourStep>,
    cues: List<TourCue> = emptyList(),
    /**
     * Mövcud funksiya **dəyişəndə** artır: mövzu növbəti güncəlləmədə «Yeniliklər» pəncərəsinə yenidən düşür
     * ([WhatsNew]). Yazı düzəlişi və ya səhnənin bəzəyi üçün artırma.
     */
    revision: Int = 1,
    /** Funksiya yalnız bir interfeys dilində varsa onun kodu; başqa dildə mövzu heç yerdə görünmür. */
    private val onlyIn: String? = null,
) {
    NAVIGATE(
        TourChapter.QURAN, Res.string.tourNavigateTitle, Res.drawable.dr_icon_open,
        listOf(Res.string.strTitleQuran),
        listOf(
            TourStep(Res.string.tourNavigateTabs, 5000),
            TourStep(Res.string.tourNavigateHold, 4400),
            TourStep(Res.string.tourNavigateFilter, 4600),
            TourStep(Res.string.tourNavigateReader, 5200),
        ),
        listOf(
            TourCue(0, 1300, "list1"),
            TourCue(0, 3000, "list3"),
            TourCue(1, 1100, "surah2", TourTouch.HOLD, lastsMs = 1800),
            TourCue(2, 1000, "filter"),
            TourCue(3, 1300, "header"),
        ),
        // 2 — surəni basılı saxlayanda ayə sayı, səhifə və cüz.
        revision = 2,
    ),
    MODES(
        TourChapter.QURAN, Res.string.tourModesTitle, Res.drawable.ic_mode_mushaf,
        listOf(Res.string.strTitleQuran),
        listOf(
            TourStep(Res.string.tourModesVerse, 3600),
            TourStep(Res.string.tourModesMushaf, 4200),
            TourStep(Res.string.tourModesTranslation, 4200),
        ),
        listOf(TourCue(1, 850, "tab1"), TourCue(2, 850, "tab2")),
    ),
    BOOK(
        TourChapter.QURAN, Res.string.tourBookTitle, Res.drawable.ic_mode_book,
        listOf(Res.string.strTitleQuran, Res.string.modeVerseByVerse),
        listOf(
            TourStep(Res.string.tourBookOpen, 4400),
            TourStep(Res.string.tourBookTurn, 4800),
            TourStep(Res.string.tourBookHadith, 4000),
        ),
        listOf(
            TourCue(0, 1300, "book"),
            TourCue(1, 1200, "pageEnd", TourTouch.DRAG, lastsMs = 1400, dragTo = "pageStart"),
        ),
    ),
    VERSE(
        TourChapter.QURAN, Res.string.tourVerseTitle, Res.drawable.ic_bookmark,
        listOf(Res.string.strTitleQuran, Res.string.modeVerseByVerse),
        listOf(
            TourStep(Res.string.tourVersePlay, 4400),
            TourStep(Res.string.tourVerseBookmark, 4000),
            TourStep(Res.string.tourVerseOptions, 4800),
        ),
        listOf(TourCue(0, 1300, "play"), TourCue(1, 1100, "bookmark"), TourCue(2, 1100, "options")),
    ),
    VERSE_HADITH(
        TourChapter.QURAN, Res.string.tourLinksTitle, Res.drawable.ic_book_copy,
        listOf(Res.string.strTitleQuran, Res.string.modeVerseByVerse),
        listOf(
            TourStep(Res.string.tourLinksVerse, 4800),
            TourStep(Res.string.tourLinksOpen, 4400),
            TourStep(Res.string.tourLinksBack, 5200),
            TourStep(Res.string.tourLinksSurah, 5600),
        ),
        listOf(
            TourCue(0, 1500, "chip"),
            TourCue(1, 1100, "linked"),
            TourCue(2, 1800, "verse"),
            TourCue(3, 2000, "surah"),
        ),
    ),
    WORD(
        TourChapter.QURAN, Res.string.tourWordTitle, Res.drawable.dr_icon_translations,
        listOf(Res.string.strTitleQuran),
        listOf(TourStep(Res.string.tourWordTap, 5600), TourStep(Res.string.tourWordSheet, 4800)),
        listOf(TourCue(0, 1500, "word"), TourCue(1, 1100, "meaning")),
    ),
    ZOOM(
        TourChapter.QURAN, Res.string.tourZoomTitle, Res.drawable.icon_font_size,
        listOf(Res.string.strTitleQuran),
        listOf(
            TourStep(Res.string.tourZoomTranslation, 4800),
            TourStep(Res.string.tourZoomArabic, 4800),
            TourStep(Res.string.tourZoomShrink, 5600),
        ),
        listOf(
            TourCue(0, 1300, "translation", TourTouch.PINCH, lastsMs = 2200, fingers = 2),
            TourCue(1, 1300, "arabic", TourTouch.PINCH, lastsMs = 2200, fingers = 3),
            TourCue(2, 1300, "translation", TourTouch.PINCH, lastsMs = 2200, fingers = 2, closing = true),
        ),
        // 2 — kiçiltmə addımı; 2026.12.30.1-də elan olunur.
        revision = 2,
    ),
    SCROLL(
        TourChapter.QURAN, Res.string.autoScroll, Res.drawable.icon_scroll_down,
        listOf(Res.string.strTitleQuran),
        listOf(
            TourStep(Res.string.tourScrollStart, 4600),
            TourStep(Res.string.autoScrollGestureHintVertical, 4600),
            TourStep(Res.string.autoScrollGestureHintTap, 3400),
            TourStep(Res.string.autoScrollGestureHintHorizontal, 3600),
        ),
        listOf(
            TourCue(0, 1200, "auto"),
            TourCue(1, 1000, "low", TourTouch.DRAG, lastsMs = 1300, dragTo = "high"),
            TourCue(2, 1000, "middle"),
            TourCue(3, 1000, "left", TourTouch.DRAG, lastsMs = 1100, dragTo = "right"),
        ),
    ),
    PLAYER(
        TourChapter.QURAN, Res.string.tourPlayerTitle, Res.drawable.ic_volume_up,
        listOf(Res.string.strTitleQuran),
        listOf(
            TourStep(Res.string.tourPlayerFollow, 5400),
            TourStep(Res.string.tourPlayerExpand, 3800),
            TourStep(Res.string.tourPlayerOptions, 5600),
        ),
        listOf(
            TourCue(1, 1100, "mini"),
            TourCue(2, 1000, "option0"),
            TourCue(2, 2400, "option1"),
            TourCue(2, 3800, "option2"),
        ),
    ),
    SCRIPTS(
        TourChapter.QURAN, Res.string.tourScriptsTitle, Res.drawable.dr_icon_quran_script,
        listOf(Res.string.strTitleSettings, Res.string.strTitleQuran),
        listOf(
            TourStep(Res.string.tourScriptsChoose, 5600),
            TourStep(Res.string.tourScriptsTajweed, 4800),
        ),
        listOf(
            TourCue(0, 1300, "script1"),
            TourCue(0, 3300, "script2"),
            TourCue(1, 1300, "tajweed"),
        ),
    ),
    SHARE(
        TourChapter.QURAN, Res.string.tourShareTitle, Res.drawable.dr_icon_share,
        listOf(Res.string.strTitleQuran, Res.string.modeVerseByVerse),
        listOf(
            TourStep(Res.string.tourSharePick, 5000),
            TourStep(Res.string.tourShareStyle, 6000),
            TourStep(Res.string.tourShareSend, 4000),
        ),
        listOf(
            TourCue(0, 1200, "share"),
            TourCue(0, 3000, "image"),
            TourCue(1, 1100, "tool0"),
            TourCue(1, 2600, "tool1"),
            TourCue(1, 4100, "tool2"),
            TourCue(2, 1200, "send"),
        ),
    ),
    RESUME(
        TourChapter.LIBRARY, Res.string.tourResumeTitle, Res.drawable.dr_icon_history,
        listOf(Res.string.strLabelNavHome),
        listOf(TourStep(Res.string.tourResumeHistory, 3600), TourStep(Res.string.tourResumeOpen, 4800)),
        listOf(TourCue(1, 1100, "row1")),
    ),
    HADITH(
        TourChapter.LIBRARY, Res.string.tourHadithTitle, Res.drawable.ic_book_copy,
        listOf(Res.string.strLabelNavHadith),
        listOf(
            TourStep(Res.string.tourHadithBrowse, 5200),
            TourStep(Res.string.tourHadithListen, 6000),
            TourStep(Res.string.tourHadithShare, 4600),
        ),
        listOf(
            TourCue(0, 1300, "volume0"),
            TourCue(0, 3000, "chapter1"),
            TourCue(1, 1200, "listen"),
            TourCue(2, 1100, "share"),
        ),
    ),
    TURKISH(
        TourChapter.LIBRARY, Res.string.tourTurkishTitle, Res.drawable.dr_icon_language,
        listOf(Res.string.strLabelNavHadith),
        listOf(TourStep(Res.string.tourTurkishChoose, 5200), TourStep(Res.string.tourTurkishNotice, 5600)),
        listOf(TourCue(0, 1200, "lang1"), TourCue(0, 3000, "lang0"), TourCue(1, 1100, "about")),
        onlyIn = HadithContentLanguage.TURKISH,
    ),
    SEARCH(
        TourChapter.LIBRARY, Res.string.strLabelNavSearch, Res.drawable.dr_icon_search,
        listOf(Res.string.strLabelNavSearch),
        listOf(TourStep(Res.string.tourSearchType, 5200), TourStep(Res.string.tourSearchVerse, 5000)),
        listOf(TourCue(0, 1000, "field"), TourCue(1, 1000, "field")),
    ),
    PRAYER(
        TourChapter.PRAYER, Res.string.prayerTimesTitle, Res.drawable.dr_icon_prayer_times,
        listOf(Res.string.strLabelNavHome, Res.string.prayerTimesTitle),
        listOf(
            TourStep(Res.string.tourPrayerNext, 4200),
            TourStep(Res.string.tourPrayerDay, 5600),
            TourStep(Res.string.tourPrayerNotify, 5000),
        ),
        listOf(TourCue(1, 1000, "card"), TourCue(2, 1300, "bell0"), TourCue(2, 2800, "bell4")),
    ),
    NIGHT(
        TourChapter.PRAYER, Res.string.dayMarksTitle, Res.drawable.ic_prayer_isha,
        listOf(Res.string.strLabelNavHome, Res.string.prayerTimesTitle),
        listOf(
            TourStep(Res.string.tourNightSky, 7200),
            TourStep(Res.string.tourNightRemind, 5000),
            TourStep(Res.string.tourNightFajr, 5600),
        ),
        listOf(
            TourCue(1, 1200, "mark0"),
            TourCue(1, 2800, "mark2"),
            TourCue(2, 1100, "plus"),
            TourCue(2, 2400, "plus"),
        ),
    ),
    LUNAR(
        TourChapter.PRAYER, Res.string.lunarCalendarTitle, Res.drawable.dr_icon_lunar,
        listOf(Res.string.strLabelNavHome),
        listOf(
            TourStep(Res.string.tourLunarWeek, 4200),
            TourStep(Res.string.tourLunarMonth, 6000),
            TourStep(Res.string.tourLunarOffset, 5600),
        ),
        listOf(
            TourCue(1, 1100, "week"),
            TourCue(2, 1500, "offset"),
        ),
    ),
    QIBLA(
        TourChapter.PRAYER, Res.string.qiblaTitle, Res.drawable.dr_icon_qibla,
        listOf(Res.string.strLabelNavHome, Res.string.qiblaTitle),
        listOf(
            TourStep(Res.string.tourQiblaTurn, 4400),
            TourStep(Res.string.tourQiblaAligned, 4400),
            TourStep(Res.string.tourQiblaMap, 5400),
        ),
        listOf(TourCue(2, 1000, "map")),
    ),
    DUA(
        TourChapter.GUIDES, Res.string.duaSectionTitle, Res.drawable.dr_logo_dua,
        listOf(Res.string.strLabelNavHome, Res.string.duaSectionTitle),
        listOf(
            TourStep(Res.string.tourDuaRead, 4600),
            TourStep(Res.string.tourDuaCount, 4400),
            TourStep(Res.string.tourDuaDone, 3800),
        ),
        listOf(TourCue(1, 1100, "dhikr"), TourCue(1, 2500, "dhikr"), TourCue(2, 1100, "dhikr")),
    ),
    ASMA(
        TourChapter.GUIDES, Res.string.asmaSectionTitle, Res.drawable.dr_logo_asma,
        listOf(Res.string.strLabelNavHome, Res.string.asmaSectionTitle),
        listOf(
            TourStep(Res.string.tourAsmaList, 4000),
            TourStep(Res.string.tourAsmaOpen, 4800),
            TourStep(Res.string.tourAsmaSwipe, 4400),
        ),
        listOf(
            TourCue(1, 1100, "name0"),
            TourCue(2, 1100, "nameEnd", TourTouch.DRAG, lastsMs = 1300, dragTo = "nameStart"),
        ),
    ),
    GUIDES(
        TourChapter.GUIDES, Res.string.tourGuidesTitle, Res.drawable.dr_logo_salah,
        listOf(Res.string.strLabelNavHome),
        listOf(
            TourStep(Res.string.tourGuidesOpen, 4400),
            TourStep(Res.string.tourGuidesEvidence, 4800),
            TourStep(Res.string.tourGuidesTools, 4400),
        ),
        listOf(TourCue(1, 1700, "evidence")),
    ),
    IMAN(
        TourChapter.GUIDES, Res.string.imanSectionTitle, Res.drawable.dr_logo_iman,
        listOf(Res.string.strLabelNavHome, Res.string.imanSectionTitle),
        listOf(
            TourStep(Res.string.tourImanPillars, 5800),
            TourStep(Res.string.tourImanEvidence, 5400),
        ),
        listOf(
            TourCue(1, 1100, "pillar0"),
            TourCue(1, 3000, "proof"),
        ),
    ),
    FASTING(
        TourChapter.GUIDES, Res.string.fastingSectionTitle, Res.drawable.dr_logo_fasting,
        listOf(Res.string.strLabelNavHome, Res.string.fastingSectionTitle),
        listOf(
            TourStep(Res.string.tourFastingToday, 5200),
            TourStep(Res.string.tourFastingQada, 5200),
            TourStep(Res.string.tourFastingRules, 4600),
        ),
        listOf(
            TourCue(1, 1200, "qada"),
            TourCue(1, 2900, "qada"),
            TourCue(2, 1300, "rule0"),
        ),
    ),
    ZAKAT(
        TourChapter.GUIDES, Res.string.zakatSectionTitle, Res.drawable.dr_logo_zakat,
        listOf(Res.string.strLabelNavHome, Res.string.zakatSectionTitle),
        listOf(
            TourStep(Res.string.tourZakatEnter, 5400),
            TourStep(Res.string.tourZakatLimit, 4600),
            TourStep(Res.string.tourZakatKinds, 4600),
        ),
        listOf(
            TourCue(0, 1000, "cash"),
        ),
    ),
    STORIES(
        TourChapter.HOME, Res.string.strTitleVOTD, Res.drawable.dr_icon_heart_filled,
        listOf(Res.string.strLabelNavHome),
        listOf(
            TourStep(Res.string.tourStoriesOpen, 6400),
            TourStep(Res.string.tourStoriesRemind, 4800),
        ),
        listOf(
            TourCue(0, 1300, "story"),
            TourCue(1, 1200, "time"),
        ),
    ),
    PRESETS(
        TourChapter.HOME, Res.string.homePresetsTitle, Res.drawable.dr_icon_theme,
        listOf(Res.string.strTitleSettings, Res.string.strTitleHomeLayout),
        listOf(
            TourStep(Res.string.tourPresetsChoose, 7000),
            TourStep(Res.string.tourPresetsColors, 6000),
        ),
    ),
    HOME(
        TourChapter.HOME, Res.string.strTitleHomeLayout, Res.drawable.dr_icon_home,
        listOf(Res.string.strLabelNavHome),
        listOf(
            TourStep(Res.string.tourHomeDrag, 5400),
            TourStep(Res.string.tourHomeChange, 6000),
            TourStep(Res.string.tourHomeHide, 4400),
        ),
        listOf(
            TourCue(0, 1100, "slot2", TourTouch.DRAG, lastsMs = 2700, dragTo = "slot0"),
            TourCue(1, 1000, "slot1", TourTouch.HOLD, lastsMs = 800),
            TourCue(1, 3200, "slot1"),
            TourCue(2, 1700, "hide"),
        ),
    ),
    WIDGETS(
        TourChapter.HOME, Res.string.strTitleWidgets, Res.drawable.dr_icon_layers,
        // iOS-da vidcet tətbiqdən yox, sistemin öz siyahısından qoyulur: göstəriləcək yol yoxdur.
        if (HomeWidgetPinProvider.isAvailable) {
            listOf(Res.string.strTitleSettings, Res.string.strTitleWidgets)
        } else {
            emptyList()
        },
        listOf(
            TourStep(Res.string.tourWidgetsWhat, 5400),
            TourStep(
                if (HomeWidgetPinProvider.isAvailable) {
                    Res.string.tourWidgetsAddAndroid
                } else {
                    Res.string.tourWidgetsAddIos
                },
                5000,
            ),
        ),
        // 2 — «Səma və günəş dairəsi» vidceti.
        revision = 2,
    ),
    LOOK(
        TourChapter.APP, Res.string.tourLookTitle, Res.drawable.dr_icon_theme,
        listOf(Res.string.strTitleSettings, Res.string.strTitleAppSettings),
        listOf(
            TourStep(Res.string.tourLookTheme, 5200),
            TourStep(Res.string.tourLookSize, 4600),
            TourStep(Res.string.tourLookLanguage, 4600),
        ),
        listOf(TourCue(1, 1200, "small", TourTouch.DRAG, lastsMs = 2000, dragTo = "large")),
    ),
    OFFLINE(
        TourChapter.APP, Res.string.tourOfflineTitle, Res.drawable.dr_icon_download,
        listOf(Res.string.strTitleSettings),
        listOf(
            TourStep(Res.string.tourOfflineDownload, 5200),
            TourStep(Res.string.tourOfflineClean, 4000),
            TourStep(Res.string.tourOfflineExport, 4600),
            TourStep(Res.string.tourOfflineImport, 4600),
        ),
        listOf(TourCue(1, 1200, "clean"), TourCue(2, 1200, "export")),
    ),
    SUGGEST(
        TourChapter.APP, Res.string.suggestionsTitle, Res.drawable.dr_icon_feature,
        listOf(Res.string.strTitleSettings, Res.string.suggestionsTitle),
        listOf(
            TourStep(Res.string.tourSuggestSend, 5600),
            TourStep(Res.string.tourSuggestVote, 4200),
        ),
        listOf(
            TourCue(0, 1000, "idea"),
            TourCue(0, 3900, "submit"),
            TourCue(1, 1200, "vote"),
        ),
    ),
    ;

    val timeline: TourTimeline = TourTimeline(steps.map { it.lengthMs }, cues)

    /** Cihazda saxlanılan ad: `lunar@1`. */
    val key: String = "${name.lowercase()}@$revision"

    fun isOffered(language: String): Boolean = onlyIn == null || onlyIn == language

    companion object {
        fun offered(language: String): List<TourScene> = entries.filter { it.isOffered(language) }
    }
}

@Composable
internal fun TourStageState.TourSceneContent(scene: TourScene) {
    when (scene) {
        TourScene.MODES -> ModesStage()
        TourScene.VERSE -> VerseStage()
        TourScene.VERSE_HADITH -> VerseHadithStage()
        TourScene.WORD -> WordStage()
        TourScene.ZOOM -> ZoomStage()
        TourScene.SCROLL -> ScrollStage()
        TourScene.PLAYER -> PlayerStage()
        TourScene.RESUME -> ResumeStage()
        TourScene.HADITH -> HadithStage()
        TourScene.SEARCH -> SearchStage()
        TourScene.TURKISH -> TurkishStage()
        TourScene.PRAYER -> PrayerStage()
        TourScene.QIBLA -> QiblaStage()
        TourScene.DUA -> DuaStage()
        TourScene.GUIDES -> GuidesStage()
        TourScene.HOME -> HomeStage()
        TourScene.WIDGETS -> WidgetsStage()
        TourScene.LOOK -> LookStage()
        TourScene.OFFLINE -> OfflineStage()
        TourScene.NAVIGATE -> NavigateStage()
        TourScene.BOOK -> BookStage()
        TourScene.SCRIPTS -> ScriptsStage()
        TourScene.SHARE -> ShareStage()
        TourScene.NIGHT -> NightStage()
        TourScene.LUNAR -> LunarStage()
        TourScene.ASMA -> AsmaStage()
        TourScene.IMAN -> ImanStage()
        TourScene.FASTING -> FastingStage()
        TourScene.ZAKAT -> ZakatStage()
        TourScene.STORIES -> StoriesStage()
        TourScene.PRESETS -> PresetsStage()
        TourScene.SUGGEST -> SuggestStage()
    }
}
