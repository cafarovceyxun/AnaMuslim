package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTab
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTabIcon
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTabStrip
import com.cafarovceyxun.anamuslim.compose.theme.AppIcons
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.resources.*
import com.cafarovceyxun.anamuslim.resources.Res
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val fade = fadeIn() togetherWith fadeOut()

/** Oxucunun üç rejimi, tətbiqin öz seçici zolağı ilə. */
@Composable
internal fun TourStageState.ModesStage() {
    val toMushaf = touched(0)
    val toTranslation = touched(1)
    val mode = if (toTranslation) 2 else if (toMushaf) 1 else 0

    Column(Modifier.fillMaxSize()) {
        StageBar {
            ModeTabStrip(
                tabs = listOf(
                    ModeTab(ModeTabIcon.Vector(AppIcons.Hadith), stringResource(Res.string.modeVerseByVerse)),
                    ModeTab(ModeTabIcon.Vector(AppIcons.Quran), stringResource(Res.string.modeMushaf)),
                    ModeTab(ModeTabIcon.Vector(AppIcons.Translation), stringResource(Res.string.labelTranslation)),
                ),
                selectedIndex = mode,
                onSelect = {},
                tabModifier = { Modifier.tourTarget("tab$it") },
            )
        }

        AnimatedContent(mode, transitionSpec = { fade }) { shown ->
            when (shown) {
                0 -> Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StageCard {
                        QuranLine(verseText(0))
                        VerseMeaning()
                    }
                    StageCard {
                        QuranLine(verseText(1))
                        TextBars(0.9f, 0.55f)
                    }
                }

                1 -> Box(Modifier.fillMaxSize().padding(horizontal = 22.dp), contentAlignment = Alignment.Center) {
                    QuranLine(fatiha.flatten().joinToString(" "), size = 31f, align = TextAlign.Center)
                }

                else -> Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    VerseMeaning()
                    TextBars(1f, 0.93f, 0.6f)
                    TextBars(0.97f, 0.4f)
                    TextBars(1f, 0.88f, 0.95f, 0.5f)
                }
            }
        }
    }
}

/** Birinci ayənin tərcüməsi — tətbiqin tərcümə önizləməsindəki mətnin özü. */
@Composable
private fun VerseMeaning(size: Float = 16f) {
    Text(
        stringResource(Res.string.onboardPreviewTranslation),
        style = typography.bodyLarge.copy(fontSize = size.sp, lineHeight = (size * 1.5f).sp),
        color = colorScheme.onSurface,
    )
}

/** Ayə kartının düymə sırası: səsləndir, yadda saxla, seçimlər. */
@Composable
internal fun TourStageState.VerseStage() {
    val playing = touched(0)
    val bookmarked = touched(1)
    val options = touched(2)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StageCard(active = playing) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StageIcon(
                        Res.drawable.dr_icon_menu,
                        Modifier.tourTarget("options"),
                        pressed = held(2),
                        rotation = 90f,
                    )
                    StageIcon(
                        if (playing) Res.drawable.ic_pause else Res.drawable.ic_play,
                        Modifier.tourTarget("play"),
                        on = playing,
                        pressed = held(0),
                    )
                    StageIcon(Res.drawable.dr_icon_share)
                    StageIcon(
                        if (bookmarked) Res.drawable.ic_bookmark_added else Res.drawable.ic_bookmark,
                        Modifier.tourTarget("bookmark"),
                        on = bookmarked,
                        pressed = held(1),
                    )
                    Spacer(Modifier.weight(1f))
                    StageBadge("1:1")
                }
                QuranLine(verseText(0), size = 29f)
                VerseMeaning()
            }
            StageCard {
                QuranLine(verseText(1), size = 29f)
                TextBars(0.85f)
            }
        }

        MiniPlayer(visible = playing && !options, verse = 1)

        StageSheet(options) {
            Row(horizontalArrangement = Arrangement.spacedBy(36.dp)) {
                StageOption(Res.drawable.ic_book_copy, stringResource(Res.string.similarVerses))
                StageOption(Res.drawable.dr_icon_report_problem, stringResource(Res.string.strLabelReport))
            }
        }
    }
}

@Composable
private fun BoxScope.MiniPlayer(visible: Boolean, verse: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    AnimatedVisibility(
        visible,
        Modifier.align(Alignment.BottomCenter).padding(12.dp),
        enter = slideInVertically { it * 2 } + fadeIn(),
        exit = slideOutVertically { it * 2 } + fadeOut(),
    ) {
        Row(
            modifier
                .fillMaxWidth()
                .shadow(8.dp, shape)
                .clip(shape)
                .background(colorScheme.surface)
                .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), shape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(Res.drawable.ic_volume_up), null, Modifier.size(20.dp), tint = colorScheme.onPrimary)
            }
            StageBadge("1:$verse")
            TextBar(0.5f, Modifier.weight(1f))
            StageIcon(Res.drawable.ic_pause, on = true)
        }
    }
}

/** Sözün mənası: sözə toxunuş, balon və ətraflı vərəq. */
@Composable
internal fun TourStageState.WordStage() {
    val asked = touched(0)
    val opened = touched(1)
    val meaning = stringResource(Res.string.tourWordMeaning)
    val appDirection = LocalLayoutDirection.current

    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                Modifier.fillMaxWidth().padding(top = 118.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                fatiha[0].dropLast(1).forEachIndexed { index, word ->
                    val chosen = index == ASKED_WORD
                    Box(contentAlignment = Alignment.TopCenter) {
                        Text(
                            word,
                            Modifier
                                .then(if (chosen) Modifier.tourTarget("word") else Modifier)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colorScheme.primary.alpha(if (chosen && asked) 0.16f else 0f))
                                .padding(horizontal = 5.dp),
                            style = quranStyle(35f),
                            color = if (chosen && asked) colorScheme.primary else colorScheme.onBackground,
                        )
                        // Balon sözün ölçüsünü dəyişməməlidir, yoxsa qonşu sözlər yana itələnər.
                        if (chosen) {
                            Box(Modifier.matchParentSize().wrapContentSize(Alignment.TopCenter, unbounded = true)) {
                                CompositionLocalProvider(LocalLayoutDirection provides appDirection) {
                                    WordBalloon(asked && !opened, meaning)
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(Modifier.fillMaxWidth().padding(top = 210.dp, start = 30.dp, end = 30.dp)) { VerseMeaning() }

        StageSheet(opened) {
            Text(fatiha[0][ASKED_WORD], style = quranStyle(46f), color = colorScheme.primary)
            Text(meaning, style = typography.titleLarge, color = colorScheme.onSurface)
            TextBars(0.95f, 0.7f, 0.85f)
        }
    }
}

@Composable
private fun TourStageState.WordBalloon(visible: Boolean, meaning: String) {
    AnimatedVisibility(
        visible,
        Modifier.offset(y = (-52).dp),
        enter = fadeIn() + scaleIn(initialScale = 0.8f),
        exit = fadeOut() + scaleOut(targetScale = 0.8f),
    ) {
        Row(
            Modifier
                .tourTarget("meaning")
                .shadow(6.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surface)
                .border(1.dp, colorScheme.primary.alpha(0.5f), RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(meaning, style = typography.titleSmall, color = colorScheme.onSurface, maxLines = 1, softWrap = false)
            Icon(painterResource(Res.drawable.dr_icon_chevron_right), null, Modifier.size(16.dp), tint = colorScheme.primary)
        }
    }
}

private const val ASKED_WORD = 2

/** İki barmaq tərcüməni, üç barmaq ərəbcəni dəyişir — oxucudakı kimi 5%-lik pillələrlə. */
@Composable
internal fun TourStageState.ZoomStage() {
    val translation by remember(this) { derivedStateOf { zoomPercent(drag(0) - drag(2)) } }
    val arabic by remember(this) { derivedStateOf { zoomPercent(drag(1)) } }
    val labelTranslation = stringResource(Res.string.labelTranslation)
    val labelArabic = stringResource(Res.string.labelArabic)

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            Box(Modifier.fillMaxWidth().height(130.dp).tourTarget("arabic"), contentAlignment = Alignment.Center) {
                QuranLine(verseText(0), size = 25f * arabic / 100f, align = TextAlign.Center)
            }
            Box(Modifier.fillMaxWidth().height(130.dp).tourTarget("translation"), contentAlignment = Alignment.TopCenter) {
                VerseMeaning(size = 16f * translation / 100f)
            }
        }

        val arabicTurn = after(1, 1300) && !after(2)
        StagePill(
            text = if (arabicTurn) "$labelArabic · $arabic%" else "$labelTranslation · $translation%",
            visible = (after(0, 1500) && !after(0, 4300)) ||
                (after(1, 1500) && !after(1, 4300)) || (after(2, 1500) && !after(2, 4300)),
            alignment = Alignment.TopCenter,
        )
    }
}

private fun zoomPercent(drag: Float): Int = 100 + (drag * 10).roundToInt() * 5

/** Avtomatik sürüşdürmə: düymə, sürət, pauza və çıxış. */
@Composable
internal fun TourStageState.ScrollStage() {
    val started = touched(0)
    val paused = touched(2)
    val left = after(3, 1900)
    val fast by remember(this) { derivedStateOf { drag(1) > 0.5f } }

    Column(Modifier.fillMaxSize()) {
        StageBar(arrangement = Arrangement.Start) {
            Box(
                Modifier
                    .tourTarget("auto")
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.primary.alpha(if (started && !left) 0.15f else 0.05f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    AppIcons.ScrollDown,
                    null,
                    tint = if (started && !left) colorScheme.primary else colorScheme.onSurface.alpha(0.75f),
                )
            }
        }

        Box(Modifier.fillMaxSize().clipToBounds()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(Alignment.Top, unbounded = true)
                    .graphicsLayer {
                        // Əvvəl yavaş, barmaq yuxarı çəkiləndən sonra sürətli, toxunuşdan sonra dayanır.
                        val slow = during(0, 1300, 4600) * 62f + during(1, 0, 1700) * 32f
                        val quick = during(1, 1700, 4600) * 165f + during(2, 0, 1050) * 60f
                        translationY = -(slow + quick).dp.toPx()
                    }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(8) { index ->
                    StageCard {
                        QuranLine(verseText(index % fatiha.size))
                        TextBars(0.9f, 0.5f)
                    }
                }
            }

            // Barmağın gəzdiyi yerlər: boş nöqtələrdir, yalnız ünvan verir.
            Box(Modifier.align(Alignment.Center).offset(y = 60.dp).size(1.dp).tourTarget("low"))
            Box(Modifier.align(Alignment.Center).offset(y = (-70).dp).size(1.dp).tourTarget("high"))
            Box(Modifier.align(Alignment.Center).size(1.dp).tourTarget("middle"))
            Box(Modifier.align(Alignment.Center).offset(x = (-90).dp).size(1.dp).tourTarget("left"))
            Box(Modifier.align(Alignment.Center).offset(x = 90.dp).size(1.dp).tourTarget("right"))

            val speed = stringResource(Res.string.autoScrollSpeedValue, if (fast) "3x" else "1x")
            StagePill(
                text = speed,
                icon = Res.drawable.ic_pause.takeIf { paused },
                visible = started && !left,
                alignment = Alignment.BottomCenter,
            )
        }
    }
}

/** Dinləmə: işıqlanan ayə, mini pleyer və tam pleyer. */
@Composable
internal fun TourStageState.PlayerStage() {
    val second = after(0, 1900)
    val third = after(0, 3700)
    val verse = if (third) 3 else if (second) 2 else 1
    val expanded = touched(0)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) { index ->
                StageCard(active = verse == index + 1) { QuranLine(verseText(index)) }
            }
        }

        MiniPlayer(visible = !expanded, verse = verse, modifier = Modifier.tourTarget("mini"))

        AnimatedVisibility(expanded, enter = slideInVertically { it }, exit = slideOutVertically { it }) {
            FullPlayer(verse)
        }
    }
}

@Composable
private fun TourStageState.FullPlayer(verse: Int) {
    val chosen = when {
        touched(3) -> 2
        touched(2) -> 1
        touched(1) -> 0
        else -> -1
    }
    val options = listOf(
        Res.drawable.ic_mic to Res.string.strTitleSelectReciter,
        Res.drawable.ic_repeat to Res.string.playbackCount,
        Res.drawable.ic_speed_gauge to Res.string.playbackSpeed,
    )
    val track = colorScheme.onSurface.alpha(0.15f)
    val done = colorScheme.primary

    Column(
        Modifier.fillMaxSize().background(colorScheme.surface).padding(horizontal = 28.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            Modifier.size(84.dp).clip(RoundedCornerShape(24.dp)).background(colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(Res.drawable.dr_icon_read_quran), null, Modifier.size(44.dp), tint = colorScheme.onPrimary)
        }
        QuranLine(verseText(verse - 1), align = TextAlign.Center)
        Box(
            Modifier.fillMaxWidth().height(5.dp).drawBehind {
                val corner = CornerRadius(size.height / 2)
                val filled = size.width * (0.35f + 0.3f * during(1, 0, 3800) + 0.25f * during(2, 0, 5600))
                val start = if (layoutDirection == LayoutDirection.Rtl) size.width - filled else 0f
                drawRoundRect(track, cornerRadius = corner)
                drawRoundRect(done, Offset(start, 0f), Size(filled, size.height), corner)
            },
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            StageIcon(Res.drawable.ic_skip_back)
            Box(
                Modifier.size(54.dp).clip(CircleShape).background(colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(Res.drawable.ic_pause), null, Modifier.size(26.dp), tint = colorScheme.onPrimary)
            }
            StageIcon(Res.drawable.ic_skip_forward)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                options.forEachIndexed { index, (icon, _) ->
                    StageIcon(icon, Modifier.tourTarget("option$index"), on = chosen == index, pressed = held(index + 1))
                }
            }
            Text(
                if (chosen >= 0) stringResource(options[chosen].second) else "",
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
        }
    }
}
