package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTab
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTabIcon
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTabStrip
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeGuidesContent
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeRow
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeTheme
import com.cafarovceyxun.anamuslim.compose.components.homepage.homeGuides
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberPreviewReading
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeGuidesStyle
import com.cafarovceyxun.anamuslim.resources.*
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.utils.text.TextHighlightYellow
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val fade = fadeIn() togetherWith fadeOut()

/** Ana ekrandakı oxuma tarixçəsi və ona toxunanda açılan yer. */
@Composable
internal fun TourStageState.ResumeStage() {
    val reading = rememberPreviewReading()
    val opened = touched(0)

    Box(Modifier.fillMaxSize()) {
        HomeTheme(HomeAppearance()) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorScheme.surface)
                        .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), RoundedCornerShape(16.dp)),
                ) {
                    (reading.quran + reading.hadith).forEachIndexed { index, item ->
                        Box(Modifier.tourTarget("row$index")) {
                            HomeRow(
                                icon = if (item.isHadith) Res.drawable.ic_mode_book else Res.drawable.dr_icon_read_quran,
                                title = if (item.isHadith) {
                                    stringResource(Res.string.strLabelHadithNo, RESUME_HADITH_NO)
                                } else {
                                    item.title
                                },
                                subtitle = item.date,
                                onClick = {},
                                boxedIcon = true,
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(opened, enter = slideInVertically { it / 3 } + fadeIn(), exit = fadeOut()) {
            val verse = reading.quran[1]
            Column(Modifier.fillMaxSize().background(colorScheme.background)) {
                StageBar { Text(verse.title, style = typography.titleMedium, color = colorScheme.onSurface) }
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(verse.verseNo, verse.verseNo + 1).forEachIndexed { index, number ->
                        StageCard(active = index == 0) {
                            StageBadge("${verse.chapterNo}:$number")
                            TextBars(0.95f, 0.6f, arabic = true)
                            TextBars(0.85f, 0.5f)
                        }
                    }
                }
            }
        }
    }
}

private const val RESUME_HADITH_NO = 24

/** Cilddən baba, babdan hədisə; hədisin səs və paylaş düymələri. */
@Composable
internal fun TourStageState.HadithStage() {
    val inVolume = touched(0)
    val inChapter = touched(1)
    val speaking = touched(2) && !touched(3)
    val sharing = touched(3)
    val level = if (inChapter) 2 else if (inVolume) 1 else 0

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(level, transitionSpec = { fade }) { shown ->
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (shown) {
                    0 -> listOf(0.7f, 0.5f, 0.62f, 0.45f).forEachIndexed { index, width ->
                        EntryRow("${index + 1}", width, Modifier.tourTarget("volume$index"), icon = Res.drawable.ic_book_copy)
                    }

                    1 -> listOf(0.6f, 0.75f, 0.5f, 0.68f).forEachIndexed { index, width ->
                        EntryRow("${index + 1}", width, Modifier.tourTarget("chapter$index"))
                    }

                    else -> {
                        StageCard(active = speaking) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StageBadge("$DEMO_HADITH_NO")
                                Spacer(Modifier.weight(1f))
                                StageIcon(
                                    Res.drawable.ic_volume_up,
                                    Modifier.tourTarget("listen"),
                                    on = speaking,
                                    pressed = held(2),
                                )
                                StageIcon(Res.drawable.dr_icon_share, Modifier.tourTarget("share"), pressed = held(3))
                                StageIcon(Res.drawable.ic_bookmark)
                            }
                            TextBars(1f, 0.92f, 0.6f, arabic = true)
                            Spacer(Modifier.height(2.dp))
                            SpokenBars(speaking)
                        }
                        StageCard {
                            StageBadge("${DEMO_HADITH_NO + 1}")
                            TextBars(1f, 0.7f, arabic = true)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            speaking,
            Modifier.align(Alignment.BottomCenter).padding(12.dp),
            enter = slideInVertically { it * 2 },
            exit = slideOutVertically { it * 2 },
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colorScheme.surface)
                    .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(Res.string.strLabelHadithNo, DEMO_HADITH_NO),
                    Modifier.weight(1f),
                    style = typography.titleSmall,
                    color = colorScheme.onSurface,
                )
                StageIcon(Res.drawable.ic_skip_back)
                StageIcon(Res.drawable.ic_pause, on = true)
                StageIcon(Res.drawable.ic_skip_forward)
            }
        }

        StageSheet(sharing) {
            Text(stringResource(Res.string.hadithShareTitle), style = typography.titleMedium, color = colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                StageOption(Res.drawable.icon_font_size, stringResource(Res.string.shareAsText))
                StageOption(Res.drawable.dr_icon_aspect_ratio, stringResource(Res.string.shareAsImage))
            }
        }
    }
}

private const val DEMO_HADITH_NO = 7

/** Səsləndirilən sətir öz rəngi ilə dolur. */
@Composable
private fun TourStageState.SpokenBars(speaking: Boolean) {
    val line by remember(this) { derivedStateOf { (during(1, 1500, 6000) * 5).toInt() } }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0.97f, 1f, 0.9f, 1f, 0.55f).forEachIndexed { index, width ->
            TextBar(width, color = if (speaking && index == line) colorScheme.primary.alpha(0.7f) else null)
        }
    }
}

@Composable
private fun EntryRow(number: String, width: Float, modifier: Modifier = Modifier, icon: DrawableResource? = null) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceContainerLow)
            .border(1.dp, colorScheme.outlineVariant.alpha(0.4f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(colorScheme.primary.alpha(0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(painterResource(icon), null, Modifier.size(24.dp), tint = colorScheme.primary)
            } else {
                Text(number, style = typography.titleMedium, fontWeight = FontWeight.Bold, color = colorScheme.primary)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextBar(width, height = 11.dp, color = colorScheme.onSurface.alpha(0.28f))
            TextBar(width * 0.6f)
        }
        Icon(painterResource(Res.drawable.dr_icon_chevron_right), null, tint = colorScheme.onSurfaceVariant)
    }
}

/** Hədis məzmununun dili: başlıqdakı «TR | AZ» zolağı və tərcümə haqqında bildiriş. */
@Composable
internal fun TourStageState.TurkishStage() {
    val azerbaijani = touched(0) && !touched(1)
    val about = touched(2)

    Box(Modifier.fillMaxSize()) {
        Column {
            StageBar(arrangement = Arrangement.SpaceBetween) {
                Spacer(Modifier.size(38.dp))
                ModeTabStrip(
                    tabs = listOf(
                        ModeTab(ModeTabIcon.Text("TR"), stringResource(Res.string.hadithContentLangTurkish)),
                        ModeTab(ModeTabIcon.Text("AZ"), stringResource(Res.string.hadithContentLangAzerbaijani)),
                    ),
                    selectedIndex = if (azerbaijani) 1 else 0,
                    onSelect = {},
                    tabModifier = { Modifier.tourTarget("lang$it") },
                )
                StageIcon(Res.drawable.dr_icon_info, Modifier.tourTarget("about"), pressed = held(2))
            }
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) { index ->
                    StageCard {
                        StageBadge("${DEMO_HADITH_NO + index}")
                        TextBars(1f, 0.9f, 0.5f, arabic = true)
                        // Ərəbcə yerində qalır, yalnız tərcümə dəyişir.
                        AnimatedContent(azerbaijani, transitionSpec = { fade }) { az ->
                            if (az) TextBars(0.94f, 1f, 0.4f) else TextBars(1f, 0.88f, 0.66f)
                        }
                    }
                }
            }
        }
        StageSheet(about) {
            Text(stringResource(Res.string.hadithTrNoticeTitle), style = typography.titleMedium, color = colorScheme.onSurface)
            TextBars(1f, 0.95f, 1f, 0.5f)
        }
    }
}

/** Sözlə axtarış, sonra ayənin ünvanı ilə. */
@Composable
internal fun TourStageState.SearchStage() {
    val word = stringResource(Res.string.tourSearchWord)
    val direct = touched(1)
    val typed by remember(this, word) {
        derivedStateOf {
            if (clock.step == 0) word.take((during(0, 1400, 2700) * word.length).toInt())
            else DIRECT_VERSE.take((during(1, 1400, 2500) * DIRECT_VERSE.length).toInt())
        }
    }
    val found = after(0, 2900) && !direct
    val foundVerse = after(1, 2700)

    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier
                .tourTarget("field")
                .fillMaxWidth()
                .height(52.dp)
                .clip(CircleShape)
                .background(colorScheme.surface)
                .border(
                    1.5.dp,
                    if (touched(0)) colorScheme.primary else colorScheme.outlineVariant,
                    CircleShape,
                )
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(Res.drawable.dr_icon_search), null, Modifier.size(20.dp), tint = colorScheme.primary)
            Text(
                if (typed.isEmpty() && !touched(0)) stringResource(Res.string.strHintSearch) else typed,
                style = typography.titleMedium,
                color = if (typed.isEmpty()) colorScheme.onSurfaceVariant else colorScheme.onSurface,
                maxLines = 1,
            )
        }

        AnimatedVisibility(found, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FoundRow(stringResource(Res.string.strTitleQuran), word, 0.22f)
                FoundRow(stringResource(Res.string.strLabelNavHadith), word, 0.45f)
                FoundRow(stringResource(Res.string.strLabelNavHadith), word, 0.1f)
            }
        }

        AnimatedVisibility(foundVerse, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            StageCard(active = true) {
                StageBadge(DIRECT_VERSE)
                TextBars(1f, 0.95f, 1f, 0.5f, arabic = true)
                TextBars(0.97f, 1f, 0.6f)
            }
        }
    }
}

private const val DIRECT_VERSE = "2:255"

@Composable
private fun FoundRow(source: String, word: String, before: Float) {
    StageCard {
        Text(source, style = typography.labelMedium, color = colorScheme.primary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            TextBar(1f, Modifier.weight(before))
            Text(
                word,
                Modifier.background(TextHighlightYellow, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp),
                style = typography.bodyMedium,
                color = colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
            TextBar(1f, Modifier.weight(0.75f - before))
        }
        TextBar(0.6f)
    }
}

/** Saylı zikr: mətnə toxunduqca halqa dolur (№ 365–370-dəki 33 dəfəlik zikr). */
@Composable
internal fun TourStageState.DuaStage() {
    val first = touched(0)
    val second = touched(1)
    val third = touched(2)
    val count = DHIKR_TARGET - 3 + listOf(first, second, third).count { it }
    val filled by animateFloatAsState(count / DHIKR_TARGET.toFloat())
    val complete = count == DHIKR_TARGET

    // Birinci addımda duanın hissələri növbə ilə seçilir: ərəbcə, tərcümə, mənbə.
    val part by remember(this) {
        derivedStateOf { if (clock.step == 0) (during(0, 500, 4300) * 3).toInt().coerceAtMost(2) else -1 }
    }

    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        StageCard(Modifier.tourTarget("dhikr"), active = clock.step > 0) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { filled },
                        modifier = Modifier.size(84.dp),
                        strokeWidth = 6.dp,
                        color = colorScheme.primary,
                        trackColor = colorScheme.primary.alpha(0.15f),
                    )
                    if (complete) {
                        Icon(painterResource(Res.drawable.dr_icon_check), null, Modifier.size(38.dp), tint = colorScheme.primary)
                    } else {
                        Text(
                            stringResource(Res.string.duaCounterProgress, count, DHIKR_TARGET),
                            style = typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                        )
                    }
                }
                DuaPart(part == 0) {
                    Text(
                        "سُبْحَانَ اللَّهِ",
                        style = quranStyle(36f),
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
                DuaPart(part == 1) { TextBar(0.62f) }
                DuaPart(part == 2) { TextBar(0.36f, color = colorScheme.primary.alpha(0.5f)) }
            }
        }
    }
}

private const val DHIKR_TARGET = 33

@Composable
private fun DuaPart(chosen: Boolean, content: @Composable () -> Unit) {
    val glow by animateFloatAsState(if (chosen) 1f else 0f)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.primary.alpha(0.13f * glow))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Ana ekrandakı bələdçi nişanları, bir addımın dəlili və içindəki alətlər. */
@Composable
internal fun TourStageState.GuidesStage() {
    val page = if (after(2)) 2 else if (after(1)) 1 else 0
    val opened = touched(0)

    AnimatedContent(page, transitionSpec = { fade }) { shown ->
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            when (shown) {
                0 -> HomeTheme(HomeAppearance()) { HomeGuidesContent(HomeGuidesStyle.SHORTCUTS, homeGuides()) }

                1 -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StageCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(painterResource(Res.drawable.dr_logo_salah), null, Modifier.size(30.dp), tint = colorScheme.primary)
                            Text(
                                stringResource(Res.string.salahSectionTitle),
                                style = typography.titleMedium,
                                color = colorScheme.onSurface,
                            )
                        }
                        TextBars(1f, 0.9f, 0.55f)
                    }
                    StageCard(Modifier.tourTarget("evidence"), active = opened) {
                        TextBars(0.95f, 0.5f, arabic = true)
                        TextBars(0.9f)
                        AnimatedVisibility(opened, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                TextBars(1f, 0.97f, 0.7f, arabic = true)
                                TextBars(1f, 0.6f)
                                StageBadge(stringResource(Res.string.hadith))
                            }
                        }
                    }
                }

                else -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToolRow(Res.drawable.dr_logo_zakat, stringResource(Res.string.tourZakatCalculator), after(2, 700))
                    ToolRow(Res.drawable.dr_logo_hajj, stringResource(Res.string.hajjCounterTitle), after(2, 1700))
                    ToolRow(Res.drawable.dr_logo_fasting, stringResource(Res.string.fastingQadaTitle), after(2, 2700))
                }
            }
        }
    }
}

@Composable
private fun ToolRow(icon: DrawableResource, title: String, lit: Boolean) {
    StageCard(active = lit) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(painterResource(icon), null, Modifier.size(34.dp), tint = colorScheme.primary)
            Text(title, style = typography.titleMedium, color = colorScheme.onSurface)
        }
    }
}
