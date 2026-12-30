package com.cafarovceyxun.anamuslim.compose.components.homepage

import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeColors
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeCorners
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeGuidesStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeListStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeLunarStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePrayerStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreset
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeReadingStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeStoriesStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSurface
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeVerseStyle
import com.cafarovceyxun.anamuslim.resources.*
import org.jetbrains.compose.resources.StringResource

/** Seçimlərin istifadəçiyə göstərilən adları — ayarlar ekranı üçün. */
internal fun HomePreset.titleRes(): StringResource = when (this) {
    HomePreset.SKY -> Res.string.homePresetSky
    HomePreset.MUSHAF -> Res.string.homePresetMushaf
    HomePreset.SENTENCE -> Res.string.homePresetSentence
    HomePreset.TILE -> Res.string.homePresetTile
    HomePreset.PANEL -> Res.string.homePresetPanel
    HomePreset.PLAIN -> Res.string.homePresetPlain
    HomePreset.READING -> Res.string.homePresetReading
}

internal fun HomeSection.titleRes(): StringResource = when (this) {
    HomeSection.STORIES -> Res.string.homeSectionStories
    HomeSection.PRAYER -> Res.string.prayerTimesTitle
    HomeSection.LUNAR -> Res.string.lunarCalendarTitle
    HomeSection.DUA -> Res.string.homeSectionGuides
    HomeSection.VERSE -> Res.string.strTitleVOTD
    HomeSection.READ_HISTORY -> Res.string.strTitleReadHistory
    HomeSection.HADITH_READ_HISTORY -> Res.string.strTitleReadHistoryHadith
    HomeSection.BOOKMARKS -> Res.string.strTitleBookmarks
    HomeSection.SUGGESTIONS -> Res.string.suggestionsTitle
}

internal fun HomeStyle.titleRes(): StringResource = when (this) {
    is HomeColors -> when (this) {
        HomeColors.NEUTRAL -> Res.string.homeColorsNeutral
        HomeColors.WHITE -> Res.string.homeColorsWhite
        HomeColors.SKY -> Res.string.homeColorsSky
        HomeColors.PAPER -> Res.string.homeColorsPaper
        HomeColors.EMERALD -> Res.string.homeColorsEmerald
        HomeColors.TILE -> Res.string.homeColorsTile
    }

    is HomeSurface -> when (this) {
        HomeSurface.CARDS -> Res.string.homeSurfaceCards
        HomeSurface.FLAT -> Res.string.homeSurfaceFlat
    }

    is HomeCorners -> when (this) {
        HomeCorners.SHARP -> Res.string.homeCornersSharp
        HomeCorners.SOFT -> Res.string.homeCornersSoft
        HomeCorners.ROUND -> Res.string.homeCornersRound
    }

    is HomeStoriesStyle -> when (this) {
        HomeStoriesStyle.CIRCLE -> Res.string.homeStoriesCircle
        HomeStoriesStyle.SQUARE -> Res.string.homeStoriesSquare
        HomeStoriesStyle.TITLED -> Res.string.homeStoriesTitled
    }

    is HomePrayerStyle -> when (this) {
        HomePrayerStyle.SUNDIAL -> Res.string.homePrayerSundial
        HomePrayerStyle.MOSQUE -> Res.string.homePrayerMosque
        HomePrayerStyle.GLOBE -> Res.string.homePrayerGlobe
        HomePrayerStyle.COLUMNS -> Res.string.homePrayerColumns
        HomePrayerStyle.BANDS -> Res.string.homePrayerBands
        HomePrayerStyle.TIMELINE -> Res.string.homePrayerTimeline
        HomePrayerStyle.SENTENCE -> Res.string.homeStyleSentence
        HomePrayerStyle.TILES -> Res.string.homeStyleTiles
        HomePrayerStyle.CARD -> Res.string.homePrayerSky
        HomePrayerStyle.RING -> Res.string.homePrayerRing
        HomePrayerStyle.BAR -> Res.string.homeStyleBar
    }

    is HomeLunarStyle -> when (this) {
        HomeLunarStyle.WEEK -> Res.string.homeLunarWeek
        HomeLunarStyle.MONTH -> Res.string.homeLunarMonth
    }

    is HomeVerseStyle -> when (this) {
        HomeVerseStyle.OPEN -> Res.string.homeVerseOpen
        HomeVerseStyle.FRAME -> Res.string.homeVerseFrame
        HomeVerseStyle.SENTENCE -> Res.string.homeStyleSentence
        HomeVerseStyle.ARABIC -> Res.string.homeVerseArabic
        HomeVerseStyle.BRAND -> Res.string.homeStyleBrandCard
        HomeVerseStyle.CARD -> Res.string.homeStyleCard
        HomeVerseStyle.BAR -> Res.string.homeStyleBar
    }

    is HomeGuidesStyle -> when (this) {
        HomeGuidesStyle.STRIP -> Res.string.homeGuidesStrip
        HomeGuidesStyle.MEDALLIONS -> Res.string.homeGuidesMedallions
        HomeGuidesStyle.LIST -> Res.string.homeStyleList
        HomeGuidesStyle.TILES -> Res.string.homeStyleTiles
        HomeGuidesStyle.SHORTCUTS -> Res.string.homeGuidesShortcuts
        HomeGuidesStyle.GRID -> Res.string.homeGuidesGrid
        HomeGuidesStyle.CARDS -> Res.string.homeStyleCards
    }

    is HomeReadingStyle -> when (this) {
        HomeReadingStyle.LEDGER -> Res.string.homeReadingLedger
        HomeReadingStyle.SPLIT -> Res.string.homeReadingSplit
        HomeReadingStyle.SENTENCE -> Res.string.homeStyleSentence
        HomeReadingStyle.TILES -> Res.string.homeStyleTiles
        HomeReadingStyle.LIST -> Res.string.homeStyleList
        HomeReadingStyle.CAROUSEL -> Res.string.homeReadingCarousel
        HomeReadingStyle.HERO -> Res.string.homeReadingHero
    }

    is HomeListStyle -> when (this) {
        HomeListStyle.LINK -> Res.string.homeListLink
        HomeListStyle.PREVIEW -> Res.string.homeListPreview
    }
}
