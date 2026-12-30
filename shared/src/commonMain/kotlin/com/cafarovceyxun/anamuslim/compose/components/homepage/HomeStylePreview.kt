package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarToday
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeListStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreset
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeStoriesStyle
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_feature
import com.cafarovceyxun.anamuslim.resources.dr_icon_heart_filled
import com.cafarovceyxun.anamuslim.resources.dr_icon_lunar
import com.cafarovceyxun.anamuslim.resources.ic_bookmark_added
import com.cafarovceyxun.anamuslim.resources.lunarCalendarTitle
import com.cafarovceyxun.anamuslim.resources.storyAnnouncementsTitle
import com.cafarovceyxun.anamuslim.resources.strTitleBookmarks
import com.cafarovceyxun.anamuslim.resources.strTitleVOTD
import com.cafarovceyxun.anamuslim.resources.suggestionsTitle
import com.cafarovceyxun.anamuslim.resources.suggestionsWhatsNew
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Nümunələrin məzmunu — bir dəfə oxunur, bütün görünüşlər eyni məlumatı göstərir. */
@Immutable
internal data class HomePreviewData(
    val prayer: HomePrayerState?,
    val lunar: LunarToday?,
    val verse: HomeVerse?,
    val reading: HomeReading,
)

@Composable
internal fun rememberHomePreviewData(): HomePreviewData = HomePreviewData(
    prayer = rememberHomePrayerState(preview = true),
    lunar = rememberHomeLunar(),
    verse = rememberPreviewVerse(),
    reading = rememberPreviewReading(),
)

/** Bir bölmənin [appearance] ilə görünüşü — ana ekrandakı kodun özü, yalnız toxunuşsuz. */
@Composable
internal fun HomeSectionPreview(
    section: HomeSection,
    appearance: HomeAppearance,
    data: HomePreviewData,
) {
    when (section) {
        HomeSection.STORIES -> StoriesPreview(appearance.stories)
        HomeSection.PRAYER -> data.prayer?.let { HomePrayerContent(appearance.prayer, it) {} }
        HomeSection.LUNAR -> data.lunar?.let { HomeLunarContent(appearance.lunar, it) {} }
        HomeSection.DUA -> HomeGuidesContent(appearance.guides, homeGuides())
        HomeSection.VERSE -> data.verse?.let { HomeVerseContent(appearance.verse, it) {} }
        HomeSection.READ_HISTORY, HomeSection.HADITH_READ_HISTORY ->
            HomeReadingContent(appearance.reading, data.reading)

        HomeSection.BOOKMARKS -> when (appearance.bookmarks) {
            HomeListStyle.LINK -> HomeLinkCard(
                Res.drawable.ic_bookmark_added,
                stringResource(Res.string.strTitleBookmarks),
                onClick = {},
            )

            HomeListStyle.PREVIEW -> HomeSectionBookmarks(HomeListStyle.PREVIEW, false, false)
        }

        HomeSection.SUGGESTIONS -> when (appearance.suggestions) {
            HomeListStyle.LINK -> HomeLinkCard(
                Res.drawable.dr_icon_feature,
                stringResource(Res.string.suggestionsTitle),
                onClick = {},
            )

            HomeListStyle.PREVIEW -> HomeSectionSuggestions(HomeListStyle.PREVIEW, false, false)
        }
    }
}

/** Hekayələr nümunədə şəkilsizdir — burada seçilən forma və başlıqdır. */
@Composable
private fun StoriesPreview(style: HomeStoriesStyle) {
    val palette = LocalHomePalette.current
    val shape = if (style == HomeStoriesStyle.SQUARE) homeShape(18.dp) else CircleShape
    val items = listOf(
        Res.drawable.dr_icon_heart_filled to stringResource(Res.string.strTitleVOTD),
        Res.drawable.dr_icon_lunar to stringResource(Res.string.lunarCalendarTitle),
        Res.drawable.dr_icon_feature to stringResource(Res.string.storyAnnouncementsTitle),
        Res.drawable.dr_icon_feature to stringResource(Res.string.suggestionsWhatsNew),
    )

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.forEach { (icon, label) ->
            Column(
                modifier = Modifier.weight(1f, fill = false).width(StoryCircleWidth),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (style == HomeStoriesStyle.TITLED) {
                    StoryPreviewLabel(label, FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .border(2.5.dp, palette.accent, shape)
                        .padding(5.dp)
                        .clip(shape)
                        .background(palette.soft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(icon), null, Modifier.size(26.dp), tint = palette.accent)
                }
                StoryPreviewLabel(label, FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun StoryPreviewLabel(text: String, weight: FontWeight) {
    Text(
        text = text,
        style = homeText(11, 15, weight),
        color = LocalHomePalette.current.muted,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private val PREVIEW_PAGE_WIDTH = 360.dp

/** Bütöv ana ekranın kiçildilmiş nüsxəsi: 360dp enində qurulur və [width]-ə sıxılır. */
@Composable
internal fun HomePresetPreview(
    preset: HomePreset,
    data: HomePreviewData,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val scale = width / PREVIEW_PAGE_WIDTH
    val sections = remember(preset) {
        preset.layoutFrom(HomePreferences.parse(""))
            .filter { it.visible && it.section != HomeSection.HADITH_READ_HISTORY }
            .map { it.section }
    }

    HomeTheme(preset.appearance) {
        Box(
            modifier
                .size(width, height)
                .clipToBounds()
                .background(LocalHomePalette.current.page),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .wrapContentSize(AbsoluteAlignment.TopLeft, unbounded = true)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
                    .size(PREVIEW_PAGE_WIDTH, height / scale)
                    .inert(),
            ) {
                Column(Modifier.wrapContentHeight(Alignment.Top, unbounded = true)) {
                    sections.forEach { HomeSectionPreview(it, preset.appearance, data) }
                }
            }
        }
    }
}

/**
 * Nümunənin içini ekran oxuyucusundan gizlədir. Toxunuşu isə çağıran bağlayır: nümunənin
 * **üstünə** seçən qat qoyur, altdakı düymələrə heç nə çatmır.
 */
internal fun Modifier.inert(): Modifier = clearAndSetSemantics { }
