package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeLunarContent
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePrayerContent
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePrayerState
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePresetPreview
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionPreview
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeTheme
import com.cafarovceyxun.anamuslim.compose.components.homepage.LocalHomePalette
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberHomeLunar
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberHomePrayerState
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberHomePreviewData
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberPreviewVerse
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarMonthGrid
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import com.cafarovceyxun.anamuslim.compose.components.reader.surahSpanText
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.ThemeUtils
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeColors
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeLunarStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePrayerStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreset
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.resources.*
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val fade = fadeIn() togetherWith fadeOut()
private const val DAY_MS = 86_400_000L

// ---------------------------------------------------------------- Quran

/** Surə, cüz, hizb və səhifə siyahıları, ad süzgəci və oxucudakı naviqator. */
@Composable
internal fun TourStageState.NavigateStage() {
    val names by produceState(emptyMap<Int, String>()) {
        value = RepositoryProvider.quranRepository.getChapterNames(listOf(1, 2, 3, 18, 36))
    }
    val list = if (after(1)) 0 else if (touched(1)) 3 else if (touched(0)) 1 else 0
    val filterWord = names[18].orEmpty()
    val typed by remember(this, filterWord) {
        derivedStateOf { filterWord.take((during(2, 1300, 2300) * filterWord.length).toInt()) }
    }
    val spanShown = touched(2) && !after(2)
    val reader = after(3)
    val navigator = touched(4)

    AnimatedContent(reader, transitionSpec = { fade }) { inReader ->
        if (inReader) {
            Box(Modifier.fillMaxSize()) {
                Column {
                    StageBar(arrangement = Arrangement.End) {
                        Row(
                            Modifier
                                .tourTarget("header")
                                .clip(CircleShape)
                                .background(colorScheme.primary.alpha(0.1f))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(painterResource(Res.drawable.dr_icon_chevron_down), null, Modifier.size(16.dp), tint = colorScheme.primary)
                            Text(names[1].orEmpty(), style = typography.titleSmall, color = colorScheme.primary)
                        }
                    }
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        repeat(2) { StageCard { QuranLine(verseText(it)); TextBars(0.85f) } }
                    }
                }
                StageSheet(navigator) { ListTabs(0); SurahRows(names, listOf(2, 18, 36)) }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ListTabs(list, Modifier.fillMaxWidth()) { Modifier.tourTarget("list$it") }
                Row(
                    Modifier
                        .tourTarget("filter")
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.surface)
                        .border(1.dp, if (touched(3)) colorScheme.primary else colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(painterResource(Res.drawable.dr_icon_search), null, Modifier.size(18.dp), tint = colorScheme.onSurfaceVariant)
                    Text(typed, style = typography.bodyLarge, color = colorScheme.onSurface, maxLines = 1)
                }
                Crossfade(list) { shown ->
                    when (shown) {
                        0 -> SurahRows(
                            names,
                            if (after(2, 2400)) listOf(18) else listOf(1, 2, 3, 18),
                            held = if (spanShown) 2 else null,
                            rowModifier = { if (it == 2) Modifier.tourTarget("surah2") else Modifier },
                        )
                        1 -> NumberRows(Res.string.strLabelJuzNo, listOf(1, 2, 3, 4))
                        else -> NumberRows(Res.string.strLabelPageNo, listOf(1, 2, 3, 4))
                    }
                }
            }
        }
    }
}

@Composable
private fun ListTabs(selected: Int, modifier: Modifier = Modifier, tabModifier: @Composable (Int) -> Modifier = { Modifier }) {
    val tabs = listOf(
        Res.string.strTitleReaderChapters,
        Res.string.strTitleReaderJuz,
        Res.string.strTitleReaderHizb,
        Res.string.strTitleChapInfoPages,
    )
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        tabs.forEachIndexed { index, tab ->
            val on = index == selected
            Text(
                stringResource(tab),
                tabModifier(index)
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (on) colorScheme.primary else colorScheme.onSurface.alpha(0.06f))
                    .padding(vertical = 9.dp, horizontal = 4.dp),
                style = typography.labelMedium,
                color = if (on) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SurahRows(
    names: Map<Int, String>,
    numbers: List<Int>,
    held: Int? = null,
    rowModifier: @Composable (Int) -> Modifier = { Modifier },
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        numbers.forEach { number ->
            Box(contentAlignment = Alignment.TopCenter) {
                NumberedRow(number, names[number].orEmpty(), rowModifier(number), lit = number == held)
                // Tətbiqdəki kimi sətrin üstündə açılır.
                if (number == held) {
                    Text(
                        surahSpanText(number).orEmpty(),
                        Modifier
                            .offset(y = (-34).dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorScheme.inverseSurface)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        style = typography.labelLarge,
                        color = colorScheme.inverseOnSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberRows(label: StringResource, numbers: List<Int>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        numbers.forEach { NumberedRow(it, stringResource(label, it)) }
    }
}

@Composable
private fun NumberedRow(number: Int, title: String, modifier: Modifier = Modifier, lit: Boolean = false, trailing: @Composable RowScope.() -> Unit = {}) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (lit) colorScheme.primary.alpha(0.12f) else colorScheme.surface)
            .border(1.dp, if (lit) colorScheme.primary.alpha(0.5f) else colorScheme.outlineVariant.alpha(0.5f), shape)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(colorScheme.primary.alpha(0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = typography.labelLarge, fontWeight = FontWeight.SemiBold, color = colorScheme.primary)
        }
        Text(title, Modifier.weight(1f), style = typography.titleSmall, color = colorScheme.onSurface, maxLines = 1)
        trailing()
    }
}

/** Kartlardan kitab səhifəsinə, sonra vərəqləmə. */
@Composable
internal fun TourStageState.BookStage() {
    val book = touched(0)
    val way = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f

    Column(Modifier.fillMaxSize()) {
        StageBar(arrangement = Arrangement.Start) {
            Box(
                Modifier
                    .tourTarget("book")
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.primary.alpha(if (book) 0.15f else 0.05f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(Res.drawable.ic_mode_book), null, Modifier.size(22.dp),
                    tint = if (book) colorScheme.primary else colorScheme.onSurface.alpha(0.75f),
                )
            }
        }
        Crossfade(book, Modifier.fillMaxSize()) { pages ->
            if (!pages) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) { StageCard { QuranLine(verseText(it)); TextBars(0.9f, 0.5f) } }
                }
            } else {
                Box(Modifier.fillMaxSize().clipToBounds()) {
                    // Üçüncü addımda eyni səhifələr hədisindir: ərəbcənin yerində də zolaqlar qalır.
                    val hadith = after(2)
                    repeat(2) { page ->
                        BookPage(
                            page, hadith,
                            Modifier.graphicsLayer {
                                translationX = way * size.width * (page - drag(1))
                            },
                        )
                    }
                    Box(Modifier.align(Alignment.Center).offset(x = 100.dp).size(1.dp).tourTarget("pageEnd"))
                    Box(Modifier.align(Alignment.Center).offset(x = (-100).dp).size(1.dp).tourTarget("pageStart"))
                }
            }
        }
    }
}

@Composable
private fun BookPage(page: Int, hadith: Boolean, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().background(colorScheme.surface).padding(horizontal = 26.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(2) { index ->
            if (hadith) {
                StageBadge("${page * 2 + index + 7}")
                TextBars(1f, 0.6f, arabic = true)
            } else {
                QuranLine(verseText(page * 2 + index), align = TextAlign.Center)
            }
            TextBars(1f, 0.93f, 0.5f)
        }
        Spacer(Modifier.weight(1f))
        Text(
            "${page + 1}",
            Modifier.fillMaxWidth(),
            style = typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Xətlərin öz önizləmə şəkilləri və təcvid açarı. */
@Composable
internal fun TourStageState.ScriptsStage() {
    val chosen = if (touched(1)) 2 else if (touched(0)) 1 else 0
    val tajweed = touched(2)
    val dark = ThemeUtils.observeDarkTheme()
    val scripts = listOf(
        Res.drawable.preview_uthmani_hafs,
        Res.drawable.preview_kfqpc_v2,
        Res.drawable.preview_dk_indopak,
    )

    AnimatedContent(after(1), transitionSpec = { fade }) { colours ->
        Column(
            Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            if (colours) {
                ScriptCard(
                    when {
                        !tajweed -> Res.drawable.preview_kfqpc_v1
                        dark -> Res.drawable.preview_kfqpc_v4_tajweed_dark
                        else -> Res.drawable.preview_kfqpc_v4_tajweed
                    },
                    on = tajweed,
                    // Önizləmə şəkli təcvid rənglərini özü daşıyır, boyanmır.
                    tinted = !tajweed,
                    height = 130,
                )
                SwitchRow(stringResource(Res.string.titleTajweedColors), tajweed, "tajweed")
            } else {
                scripts.forEachIndexed { index, script ->
                    ScriptCard(script, on = index == chosen, tinted = true, height = 100, Modifier.tourTarget("script$index"))
                }
            }
        }
    }
}

@Composable
private fun ScriptCard(image: DrawableResource, on: Boolean, tinted: Boolean, height: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(shape)
            .background(colorScheme.surface)
            .border(if (on) 2.dp else 1.dp, if (on) colorScheme.primary else colorScheme.outlineVariant.alpha(0.6f), shape)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(image),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = if (tinted) ColorFilter.tint(colorScheme.onSurface) else null,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun TourStageState.SwitchRow(title: String, on: Boolean, target: String, note: String? = null) {
    StageCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = typography.titleSmall, color = colorScheme.onSurface)
                if (note != null) Text(note, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
            Box(Modifier.tourTarget(target)) { Switch(checked = on, onCheckedChange = {}, modifier = Modifier.height(32.dp)) }
        }
    }
}

/** Ayədən şəkilə: seçim, fon, ölçü, məzmun və göndərmək. */
@Composable
internal fun TourStageState.ShareStage() {
    val editing = after(1)

    AnimatedContent(editing, transitionSpec = { fade }) { editor ->
        if (editor) ShareEditorPage() else SharePickPage()
    }
}

@Composable
private fun TourStageState.SharePickPage() {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StageCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StageIcon(Res.drawable.ic_play)
                    StageIcon(Res.drawable.dr_icon_share, Modifier.tourTarget("share"), pressed = held(0))
                    StageIcon(Res.drawable.ic_bookmark)
                    Spacer(Modifier.weight(1f))
                    StageBadge("1:1")
                }
                QuranLine(verseText(0))
                TextBars(0.8f)
            }
        }
        StageSheet(touched(0)) {
            Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                StageOption(Res.drawable.icon_font_size, stringResource(Res.string.shareAsText))
                StageOption(Res.drawable.dr_icon_aspect_ratio, stringResource(Res.string.shareAsImage), Modifier.tourTarget("image"))
            }
        }
    }
}

@Composable
private fun TourStageState.ShareEditorPage() {
    val recoloured = touched(2)
    val larger = touched(3)
    val withTranslation = touched(4)
    val sending = touched(5)
    val ground = if (recoloured) {
        listOf(Color(0xFF10243F), Color(0xFF2C5B7A))
    } else {
        listOf(Color(0xFF0B5A3C), Color(0xFF0E8A5C))
    }
    val tools = listOf(
        Res.drawable.dr_icon_theme to Res.string.shareImageBackgroundLabel,
        Res.drawable.icon_font_size to Res.string.textSizesLabel,
        Res.drawable.dr_icon_layers to Res.string.strLabelContent,
    )

    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            SentMark(after(2, 2500))
            Crossfade(ground, Modifier.fillMaxSize()) { colours ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Göndəriləndə şəkil kiçilib yuxarı gedir.
                            val gone = TourTimeline.ease(during(2, 1500, 2600))
                            scaleX = 1f - 0.55f * gone
                            scaleY = scaleX
                            translationY = -size.height * 0.7f * gone
                            alpha = 1f - gone
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(colours))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Text(verseText(0), style = quranStyle(if (larger) 34f else 25f), color = Color.White, textAlign = TextAlign.Center)
                    AnimatedVisibility(withTranslation, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                        Text(
                            stringResource(Res.string.onboardPreviewTranslation),
                            style = typography.bodyMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text("1:1", style = typography.labelMedium, color = Color.White.alpha(0.8f))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            tools.forEachIndexed { index, (icon, label) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StageIcon(icon, Modifier.tourTarget("tool$index"), on = listOf(recoloured, larger, withTranslation)[index])
                    Text(stringResource(label), style = typography.labelSmall, color = colorScheme.onSurfaceVariant)
                }
            }
        }
        StageButton(stringResource(Res.string.readyToShare), Modifier.tourTarget("send"), pressed = sending)
    }
}

/** Şəkil gedəndən sonra yerində qalan təsdiq nişanı. */
@Composable
private fun SentMark(visible: Boolean) {
    AnimatedVisibility(visible, enter = fadeIn() + scaleIn(initialScale = 0.7f), exit = fadeOut()) {
        Icon(painterResource(Res.drawable.dr_icon_check_circle), null, Modifier.size(64.dp), tint = colorScheme.primary)
    }
}

@Composable
private fun StageButton(text: String, modifier: Modifier = Modifier, pressed: Boolean = false) {
    Box(
        modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (pressed) colorScheme.primary.alpha(0.8f) else colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = typography.labelLarge, color = colorScheme.onPrimary, maxLines = 1)
    }
}

// ---------------------------------------------------------------- namaz və təqvim

/** [state] kartını günün [at] anında göstərir: günəşin yeri, səma və növbəti vaxt birlikdə dəyişir. */
private fun HomePrayerState.shownAt(at: Long): HomePrayerState {
    val next = cells.firstOrNull { it.atMillis > at }
    // İşadan sonra növbəti vaxt sabahkı fəcrdir.
    val nextAt = next?.atMillis ?: (cells.first().atMillis + DAY_MS)
    val cell = next ?: cells.first()
    return copy(
        now = at,
        cells = cells.map { it.copy(isNext = it.prayer == cell.prayer, isPast = it.atMillis <= at && it.prayer != cell.prayer) },
        nextLabel = cell.label,
        nextClock = cell.clock,
        remaining = clockLike(nextAt - at),
        remainingShort = clockLike(nextAt - at),
    )
}

/** Dilsiz geri sayım, `3:20` — sətir resursu kompozisiyadan kənarda oxunmur. */
private fun clockLike(millis: Long): String {
    val minutes = (millis / 60_000L).toInt()
    return "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"
}

/** Səma dairəsi, duha və gecə xatırlatmaları, fəcrdən əvvəlki xəbərdarlıq. */
@Composable
internal fun TourStageState.NightStage() {
    val page = if (after(2)) 2 else if (after(1)) 1 else 0

    AnimatedContent(page, transitionSpec = { fade }) { shown ->
        when (shown) {
            0 -> SkyPage()
            1 -> Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                SwitchRow(stringResource(Res.string.dayMarkDuha), touched(0), "mark0")
                SwitchRow(stringResource(Res.string.dayMarkMidnightFull), false, "mark1")
                SwitchRow(stringResource(Res.string.dayMarkLastThirdFull), touched(1), "mark2")
            }

            else -> FajrPage()
        }
    }
}

@Composable
private fun TourStageState.SkyPage() {
    val prayer = rememberHomePrayerState(preview = true) ?: return
    val index by remember(this) { derivedStateOf { (during(0, 0, 7200) * SKY_STOPS).toInt().coerceAtMost(SKY_STOPS - 1) } }
    // Gün fəcrdən başlayır, son dayanacaq gecənin axırıdır.
    val at = prayer.cells.first().atMillis + DAY_MS * (index * 2 + 1) / (SKY_STOPS * 2)

    HomeTheme(HomeAppearance()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            HomePrayerContent(HomePrayerStyle.CARD, prayer.shownAt(at)) {}
        }
    }
}

private const val SKY_STOPS = 6

@Composable
private fun TourStageState.FajrPage() {
    val minutes = 30 + (if (touched(2)) 5 else 0) + (if (touched(3)) 5 else 0)
    val unit = stringResource(Res.string.prayerReminderMinutesUnit)

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Dropdown(after(2, 3600)) {
            Icon(painterResource(Res.drawable.ic_bell_ring), null, Modifier.size(26.dp), tint = colorScheme.primary)
            Column {
                Text(stringResource(Res.string.fajrAlertNear), style = typography.titleSmall, color = colorScheme.onSurface)
                Text("$minutes $unit", style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
        }
        StageCard {
            Text(stringResource(Res.string.fajrAlertNear), style = typography.titleMedium, color = colorScheme.onSurface)
            StepperLine(stringResource(Res.string.fajrAlertMinutesTitle), "$minutes $unit", "plus")
        }
    }
}

/** «Etiket − dəyər +». */
@Composable
private fun TourStageState.StepperLine(label: String, value: String, plusTarget: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        StageIcon(Res.drawable.dr_icon_minus, size = 18.dp)
        Text(value, style = typography.titleSmall, color = colorScheme.primary, textAlign = TextAlign.Center)
        StageIcon(Res.drawable.dr_icon_add, Modifier.tourTarget(plusTarget), size = 18.dp, on = true)
    }
}

/** Yuxarıdan düşən bildiriş; yeri əvvəlcədən tutulur. */
@Composable
private fun Dropdown(visible: Boolean, content: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().height(68.dp)) {
        AnimatedVisibility(visible, enter = slideInVertically { -it } + fadeIn(), exit = fadeOut()) {
            Row(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colorScheme.surface)
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
        }
    }
}

/** Ana ekrandakı həftə, ayın cədvəli və gün düzəlişi. */
@Composable
internal fun TourStageState.LunarStage() {
    val today = rememberHomeLunar() ?: return
    val month = touched(0)
    val shifted = touched(1)
    val offset = stringResource(Res.string.lunarOffsetValue, if (shifted) "+1" else "0")

    AnimatedContent(month, transitionSpec = { fade }) { opened ->
        if (!opened) {
            HomeTheme(HomeAppearance()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    HomeLunarContent(HomeLunarStyle.WEEK, today) {}
                    Box(Modifier.size(1.dp).tourTarget("week"))
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            ) {
                Text(
                    "${stringResource(PrayerUiFormat.hijriMonthName(today.span.month))} ${today.span.year}",
                    Modifier.fillMaxWidth(),
                    style = typography.titleSmall,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                // Düzəliş tarixi bir gün qabağa çəkir: işarə növbəti xanaya keçir.
                LunarMonthGrid(
                    span = today.span,
                    todayIso = PrayerDay.localDateOfDevice(today.anchor + if (shifted) DAY_MS else 0L),
                    onPickDay = null,
                )
                if (after(2)) StepperLine(stringResource(Res.string.lunarOffsetTitle), offset, "offset")
            }
        }
    }
}

// ---------------------------------------------------------------- bələdçilər

/** Əsma siyahısı, adın səhifəsi və qonşu ada keçid. */
@Composable
internal fun TourStageState.AsmaStage() {
    val opened = touched(0)
    val way = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val names = listOf(fatiha[0][2], fatiha[0][3])
    val meaning = stringResource(Res.string.tourWordMeaning)

    AnimatedContent(opened, transitionSpec = { fade }) { detail ->
        if (!detail) {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(4) { index ->
                    NameRow(index + 1, names.getOrNull(index), meaning.takeIf { index == 0 }, Modifier.tourTarget("name$index"))
                }
            }
        } else {
            Box(Modifier.fillMaxSize().clipToBounds()) {
                names.forEachIndexed { index, name ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationX = way * size.width * (index - drag(1))
                            }
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(name, style = quranStyle(50f), color = colorScheme.primary)
                        if (index == 0) {
                            Text(meaning, style = typography.titleMedium, color = colorScheme.onSurface)
                        } else {
                            TextBar(0.35f, height = 13.dp)
                        }
                        Text(
                            stringResource(Res.string.asmaEvidenceTitle),
                            Modifier.fillMaxWidth(),
                            style = typography.labelLarge,
                            color = colorScheme.primary,
                        )
                        StageCard {
                            QuranLine(verseText(if (index == 0) 0 else 2), size = 23f)
                            TextBars(0.8f)
                            StageBadge(if (index == 0) "1:1" else "1:3")
                        }
                    }
                }
                Box(Modifier.align(Alignment.Center).offset(x = 100.dp).size(1.dp).tourTarget("nameEnd"))
                Box(Modifier.align(Alignment.Center).offset(x = (-100).dp).size(1.dp).tourTarget("nameStart"))
            }
        }
    }
}

@Composable
private fun NameRow(number: Int, name: String?, meaning: String?, modifier: Modifier) {
    StageCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StageBadge("$number")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (meaning != null) {
                    Text(meaning, style = typography.titleSmall, color = colorScheme.onSurface)
                } else {
                    TextBar(0.55f, height = 11.dp, color = colorScheme.onSurface.alpha(0.25f))
                }
                TextBar(0.35f)
            }
            if (name != null) Text(name, style = quranStyle(24f), color = colorScheme.onSurface) else TextBar(1f, Modifier.size(58.dp, 12.dp))
        }
    }
}

/** İmanın altı əsası sıra ilə, sonra birinin dəlili. */
@Composable
internal fun TourStageState.ImanStage() {
    val pillars = listOf(
        Res.string.imanAllahTitle, Res.string.imanAngelsTitle, Res.string.imanBooksTitle,
        Res.string.imanMessengersTitle, Res.string.imanLastDayTitle, Res.string.imanQadarTitle,
    )
    val lit by remember(this) { derivedStateOf { (during(0, 300, 5600) * pillars.size).toInt().coerceAtMost(pillars.lastIndex) } }

    AnimatedContent(touched(0), transitionSpec = { fade }) { opened ->
        if (!opened) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                pillars.forEachIndexed { index, title ->
                    NumberedRow(index + 1, stringResource(title), Modifier.tourTarget("pillar$index"), lit = index == lit)
                }
            }
        } else {
            RulePage(stringResource(pillars.first()), "proof", proofOpen = touched(1))
        }
    }
}

/** Bələdçinin bir səhifəsi: izah və altındakı dəlil; toxunanda dəlil bütöv açılır. */
@Composable
private fun TourStageState.RulePage(title: String, target: String, proofOpen: Boolean) {
    Column(Modifier.fillMaxSize()) {
        StageBar { Text(title, style = typography.titleMedium, color = colorScheme.onSurface) }
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StageCard { TextBars(1f, 0.92f, 0.55f) }
            StageCard(Modifier.tourTarget(target), active = proofOpen) {
                TextBars(0.95f, 0.5f, arabic = true)
                AnimatedVisibility(proofOpen, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    TextBars(1f, 0.97f, 0.7f, arabic = true)
                }
                TextBars(0.9f, 0.6f)
                StageBadge(stringResource(Res.string.strTitleQuran))
            }
        }
    }
}

/** Orucun geri sayımı, qəza sayğacı və hökmlər. */
@Composable
internal fun TourStageState.FastingStage() {
    val page = if (after(2)) 2 else if (after(1)) 1 else 0

    AnimatedContent(page, transitionSpec = { fade }) { shown ->
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            when (shown) {
                0 -> FastingDayCard()
                1 -> QadaCard()
                else -> {
                    val opened = touched(2)
                    StageCard(Modifier.tourTarget("rule0"), active = opened) {
                        Text(stringResource(Res.string.fastingValidTitle), style = typography.titleSmall, color = colorScheme.onSurface)
                        AnimatedVisibility(opened, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TextBars(1f, 0.6f)
                                TextBars(0.95f, 0.45f, arabic = true)
                                StageBadge(stringResource(Res.string.hadith))
                            }
                        }
                    }
                    StageCard { Text(stringResource(Res.string.fastingExcusedTitle), style = typography.titleSmall, color = colorScheme.onSurface) }
                    StageCard { Text(stringResource(Res.string.fastingDaysTitle), style = typography.titleSmall, color = colorScheme.onSurface) }
                }
            }
        }
    }
}

@Composable
private fun TourStageState.FastingDayCard() {
    val prayer = rememberHomePrayerState(preview = true) ?: return
    val fajr = prayer.cells.first()
    val iftar = prayer.cells[MAGHRIB_CELL]
    // Bir neçə saniyədə günün yarısından iftara yaxınlaşır; dəqiqələrlə yox, onluqlarla sayılır.
    val left by remember(this, prayer) {
        derivedStateOf {
            val day = iftar.atMillis - fajr.atMillis
            (day * (0.5f - 0.42f * during(0, 0, 5200))).toLong() / 600_000L * 600_000L
        }
    }
    val rail = colorScheme.onPrimary.alpha(0.3f)
    val done = colorScheme.onPrimary

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colorScheme.primary)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(stringResource(Res.string.prayerToday), style = typography.titleSmall, color = colorScheme.onPrimary)
        Text(
            stringResource(Res.string.fastingUntilIftar, PrayerUiFormat.remaining(left)),
            style = typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onPrimary,
        )
        Box(
            Modifier.fillMaxWidth().height(16.dp).drawBehind {
                val passed = 0.5f + 0.42f * during(0, 0, 5200)
                val rtl = layoutDirection == LayoutDirection.Rtl
                val start = Offset(if (rtl) size.width else 0f, center.y)
                val end = Offset(if (rtl) 0f else size.width, center.y)
                val here = Offset(start.x + (end.x - start.x) * passed, center.y)
                drawLine(rail, start, end, 4.dp.toPx(), StrokeCap.Round)
                drawLine(done, start, here, 4.dp.toPx(), StrokeCap.Round)
                drawCircle(done, 7.dp.toPx(), here)
            },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(fajr, iftar).forEach { cell ->
                Column {
                    Text(cell.label, style = typography.bodySmall, color = colorScheme.onPrimary)
                    Text(cell.clock, style = typography.titleMedium, color = colorScheme.onPrimary)
                }
            }
        }
    }
}

private const val MAGHRIB_CELL = 4

@Composable
private fun TourStageState.QadaCard() {
    val days = 5 - (if (touched(0)) 1 else 0) - (if (touched(1)) 1 else 0)
    StageCard {
        Text(stringResource(Res.string.fastingQadaTitle), style = typography.titleMedium, color = colorScheme.onSurface)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(5) { index ->
                val left = index < days
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary.alpha(if (left) 0.12f else 1f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!left) Icon(painterResource(Res.drawable.dr_icon_check), null, Modifier.size(18.dp), tint = colorScheme.onPrimary)
                }
            }
        }
        Text(stringResource(Res.string.fastingQadaLeft, days), style = typography.bodyLarge, color = colorScheme.onSurface)
        StageButton(stringResource(Res.string.fastingQadaDone), Modifier.tourTarget("qada"), pressed = held(0) || held(1))
    }
}

/** Məbləğ yazılır, zəkat çıxır; sonra hədd və qalan hesablayıcılar. */
@Composable
internal fun TourStageState.ZakatStage() {
    val kinds = after(2)

    AnimatedContent(kinds, transitionSpec = { fade }) { others ->
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            if (others) {
                listOf(
                    Res.string.zakatCropsTitle, Res.string.zakatSheepTitle,
                    Res.string.zakatCamelsTitle, Res.string.zakatFitrTitle,
                ).forEachIndexed { index, title ->
                    StageCard(active = after(2, 400 + index * 900)) {
                        Text(stringResource(title), style = typography.titleSmall, color = colorScheme.onSurface)
                    }
                }
            } else {
                MoneyDemo()
            }
        }
    }
}

@Composable
private fun TourStageState.MoneyDemo() {
    val typed by remember(this) {
        derivedStateOf { DEMO_CASH.take((during(0, 1300, 2700) * DEMO_CASH.length).toInt()) }
    }
    val known = after(0, 2900)
    val limit = after(1, 500)

    StageCard {
        Text(stringResource(Res.string.zakatCash), style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        Row(
            Modifier
                .tourTarget("cash")
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colorScheme.onSurface.alpha(0.06f))
                .border(1.5.dp, colorScheme.primary.alpha(if (touched(0)) 1f else 0f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(typed, Modifier.weight(1f), style = typography.titleLarge, color = colorScheme.onSurface)
            Text("AZN", style = typography.titleSmall, color = colorScheme.onSurfaceVariant)
        }
        Text(stringResource(Res.string.zakatGold), style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        Box(Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(12.dp)).background(colorScheme.onSurface.alpha(0.06f)))
    }
    Box(Modifier.fillMaxWidth().height(58.dp)) {
        AnimatedVisibility(known, enter = fadeIn() + scaleIn(initialScale = 0.94f), exit = fadeOut() + scaleOut(targetScale = 0.94f)) {
            Row(
                Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).background(colorScheme.primary).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(Res.string.zakatDueLine, "$DEMO_DUE AZN"),
                    style = typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimary,
                )
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(54.dp)) {
        AnimatedVisibility(limit, enter = fadeIn(), exit = fadeOut()) {
            StageCard(active = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(painterResource(Res.drawable.dr_icon_refresh), null, Modifier.size(20.dp), tint = colorScheme.primary)
                    Text(stringResource(Res.string.zakatPriceSilver), style = typography.titleSmall, color = colorScheme.onSurface)
                }
            }
        }
    }
}

/** Qırxda bir: 8000-in zəkatı 200-dür. */
private const val DEMO_CASH = "8000"
private const val DEMO_DUE = "200"

// ---------------------------------------------------------------- ana ekran və tətbiq

/** Günün ayəsi hekayəsi və gündəlik xatırlatma. */
@Composable
internal fun TourStageState.StoriesStage() {
    val opened = touched(0)
    val page = if (after(1)) 2 else if (opened) 1 else 0
    val verse = rememberPreviewVerse()

    AnimatedContent(page, transitionSpec = { fade }) { shown ->
        when (shown) {
            0 -> Column(Modifier.fillMaxSize()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf(Res.drawable.dr_icon_heart_filled, Res.drawable.dr_icon_lunar, Res.drawable.dr_icon_feature)
                        .forEachIndexed { index, icon ->
                            Box(
                                Modifier
                                    .then(if (index == 0) Modifier.tourTarget("story") else Modifier)
                                    .size(72.dp)
                                    .border(2.5.dp, if (index < 2) colorScheme.primary else colorScheme.outlineVariant, CircleShape)
                                    .padding(6.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primary.alpha(0.1f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(painterResource(icon), null, Modifier.size(28.dp), tint = colorScheme.primary)
                            }
                        }
                }
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) { StageCard { TextBars(0.6f, 0.9f) } }
                }
            }

            1 -> Column(
                Modifier.fillMaxSize().background(colorScheme.primary).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                val rail = colorScheme.onPrimary
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(2) { index ->
                        Box(
                            Modifier.weight(1f).height(4.dp).clip(CircleShape).background(rail.alpha(0.3f)).drawBehind {
                                val filled = (during(0, 1500, 6300) * 2 - index).coerceIn(0f, 1f) * size.width
                                val from = if (layoutDirection == LayoutDirection.Rtl) size.width - filled else 0f
                                drawRect(rail, Offset(from, 0f), Size(filled, size.height))
                            },
                        )
                    }
                }
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    val second = after(0, 3900)
                    if (second) {
                        Text(stringResource(Res.string.strTitleDailyHadith), style = typography.titleMedium, color = rail)
                        TextBars(1f, 0.92f, 1f, 0.6f, color = rail.alpha(0.45f))
                    } else {
                        Text(stringResource(Res.string.strTitleVOTD), style = typography.titleMedium, color = rail)
                        Text(verse?.arabic.orEmpty(), style = quranStyle(30f), color = rail, textAlign = TextAlign.Center)
                        Text(verse?.reference.orEmpty(), style = typography.labelLarge, color = rail.alpha(0.85f))
                    }
                }
            }

            else -> Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                val set = touched(1)
                Dropdown(after(1, 2800)) {
                    Icon(painterResource(Res.drawable.ic_bell_ring), null, Modifier.size(26.dp), tint = colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(Res.string.strTitleVOTD), style = typography.titleSmall, color = colorScheme.onSurface)
                        TextBar(0.7f)
                    }
                }
                StageCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(Res.string.strTitleVOTD),
                            Modifier.weight(1f),
                            style = typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        StageBadge(if (set) "08:00" else "--:--", Modifier.tourTarget("time"))
                    }
                }
            }
        }
    }
}

/** Hazır görünüşlər — ayarlardakı önizləmənin özü; sonra yalnız rənglər. */
@Composable
internal fun TourStageState.PresetsStage() {
    val data = rememberHomePreviewData()
    val presets = HomePreset.entries
    val preset by remember(this) { derivedStateOf { (during(0, 0, 7000) * presets.size).toInt().coerceAtMost(presets.lastIndex) } }
    val colours = HomeColors.entries
    val colour by remember(this) { derivedStateOf { (during(1, 0, 6000) * colours.size).toInt().coerceAtMost(colours.lastIndex) } }

    AnimatedContent(after(1), transitionSpec = { fade }) { colouring ->
        if (!colouring) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Crossfade(preset) { shown ->
                    HomePresetPreview(
                        preset = presets[shown],
                        data = data,
                        width = 190.dp,
                        height = 350.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .border(2.dp, colorScheme.primary, RoundedCornerShape(22.dp)),
                    )
                }
            }
        } else {
            Crossfade(colour) { shown ->
                val appearance = remember(shown) { HomeAppearance(colors = colours[shown]) }
                HomeTheme(appearance) {
                    Column(
                        Modifier.fillMaxSize().background(LocalHomePalette.current.page).clipToBounds(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        HomeSectionPreview(HomeSection.DUA, appearance, data)
                        HomeSectionPreview(HomeSection.READ_HISTORY, appearance, data)
                    }
                }
            }
        }
    }
}

/** Təklif yazmaq və başqasınınkına səs vermək. */
@Composable
internal fun TourStageState.SuggestStage() {
    AnimatedContent(after(1), transitionSpec = { fade }) { voting ->
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            if (!voting) {
                val sent = touched(1)
                StageCard(Modifier.tourTarget("idea"), active = touched(0) && !sent) {
                    Text(stringResource(Res.string.suggestionsBodyLabel), style = typography.labelLarge, color = colorScheme.primary)
                    WrittenBars()
                }
                StageButton(stringResource(Res.string.suggestionsSubmit), Modifier.tourTarget("submit"), pressed = held(1))
                Box(Modifier.fillMaxWidth().height(40.dp)) { SentNote(sent) }
            } else {
                val voted = touched(2)
                listOf(12, 7, 3).forEachIndexed { index, votes ->
                    val mine = index == 0 && voted
                    StageCard(active = mine) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextBars(0.95f, 0.6f, modifier = Modifier.weight(1f))
                            Column(
                                Modifier.then(if (index == 0) Modifier.tourTarget("vote") else Modifier),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    painterResource(Res.drawable.ic_arrow_up), null, Modifier.size(22.dp),
                                    tint = if (mine) colorScheme.primary else colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    "${if (mine) votes + 1 else votes}",
                                    style = typography.titleSmall,
                                    color = if (mine) colorScheme.primary else colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Yazılan mətn: sətirlər bir-birinin ardınca uzanır. */
@Composable
private fun TourStageState.WrittenBars() {
    val ink = colorScheme.onSurface.alpha(0.3f)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(0.95f, 1f, 0.55f).forEachIndexed { index, width ->
            Box(
                Modifier.fillMaxWidth().height(10.dp).drawBehind {
                    val written = (during(0, 1300, 2900) * 3 - index).coerceIn(0f, 1f) * width * size.width
                    if (written < size.height) return@drawBehind
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    val from = if (rtl) size.width - size.height / 2 else size.height / 2
                    val to = if (rtl) size.width - written + size.height / 2 else written - size.height / 2
                    drawLine(ink, Offset(from, center.y), Offset(to, center.y), size.height, StrokeCap.Round)
                },
            )
        }
    }
}

@Composable
private fun BoxScope.SentNote(visible: Boolean) {
    AnimatedVisibility(visible, Modifier.align(Alignment.Center), enter = fadeIn(), exit = fadeOut()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(painterResource(Res.drawable.dr_icon_check_circle), null, Modifier.size(20.dp), tint = colorScheme.primary)
            Text(stringResource(Res.string.suggestionsSent), style = typography.bodyMedium, color = colorScheme.onSurface)
        }
    }
}
