package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.formatNumber
import com.cafarovceyxun.anamuslim.resources.*
import com.cafarovceyxun.anamuslim.resources.Res
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Çipdə görünən say: Fatihə 2-nin bazadakı hədisləri. */
private const val LINKED_HADITHS = 6
private const val LINKED_HADITH_NO = 24
private const val LINKED_VERSE = "1:2"

private val fade = fadeIn() togetherWith fadeOut()

/** Ayədən hədisə, hədisdən ayəyə, sonra surənin öz səhifəsi. */
@Composable
internal fun TourStageState.VerseHadithStage() {
    val page = if (after(3)) 2 else if (after(2)) 1 else 0

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(page, transitionSpec = { fade }) { shown ->
            when (shown) {
                0 -> LinkedVersePage()
                1 -> LinkedHadithPage()
                else -> SurahInfoPage()
            }
        }

        StageSheet(touched(0) && page == 0) {
            AnimatedContent(touched(1), transitionSpec = { fade }) { opened ->
                if (opened) FullHadith() else LinkedList(stringResource(Res.string.hadithLinksVerseTitle), "linked")
            }
        }
        StageSheet(touched(2) && page == 1) {
            StageBadge(LINKED_VERSE)
            QuranLine(verseText(1), size = 28f, align = TextAlign.Center)
            TextBars(0.9f, 0.5f)
        }
        StageSheet(touched(3)) {
            LinkedList(stringResource(Res.string.hadithLinksSurahTitle))
        }
    }
}

@Composable
private fun TourStageState.LinkedVersePage() {
    val count = LocalAppLocale.current.numeralSystem.formatNumber(LINKED_HADITHS)
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StageCard {
            StageBadge(LINKED_VERSE)
            QuranLine(verseText(1), size = 29f)
            TextBars(0.85f, 0.5f)
            Row(
                Modifier
                    .tourTarget("chip")
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorScheme.primary.alpha(if (held(0)) 0.25f else 0.1f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(painterResource(Res.drawable.ic_book_copy), null, Modifier.size(18.dp), tint = colorScheme.primary)
                Text(
                    stringResource(Res.string.hadithLinksChip, count),
                    style = typography.titleSmall,
                    color = colorScheme.primary,
                )
            }
        }
        StageCard {
            StageBadge("1:3")
            QuranLine(verseText(2), size = 29f)
            TextBars(0.7f)
        }
    }
}

@Composable
private fun TourStageState.LinkedHadithPage() {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StageCard {
            StageBadge("$LINKED_HADITH_NO")
            TextBars(1f, 0.92f, 0.6f, arabic = true)
            Spacer(Modifier.height(2.dp))
            TextBars(1f, 0.95f, 0.45f)
            Text(
                LINKED_VERSE,
                Modifier
                    .tourTarget("verse")
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorScheme.primary.alpha(if (held(2)) 0.25f else 0.1f))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                style = typography.titleSmall,
                color = colorScheme.primary,
            )
        }
        StageCard {
            StageBadge("${LINKED_HADITH_NO + 1}")
            TextBars(1f, 0.7f, arabic = true)
        }
    }
}

@Composable
private fun TourStageState.SurahInfoPage() {
    Column(Modifier.fillMaxSize()) {
        StageBar {
            Text(stringResource(Res.string.strTitleAboutSurah), style = typography.titleMedium, color = colorScheme.onSurface)
        }
        Column(Modifier.weight(1f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            listOf(0.4f, 0.3f).forEach { heading ->
                TextBar(heading, height = 12.dp, color = colorScheme.primary.alpha(0.45f))
                TextBars(1f, 0.94f, 0.98f, 0.55f)
            }
        }
        Row(
            Modifier
                .tourTarget("surah")
                .fillMaxWidth()
                .background(if (held(3)) colorScheme.surfaceContainerHighest else colorScheme.surfaceContainer)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(Res.drawable.ic_book_copy), null, Modifier.size(22.dp), tint = colorScheme.primary)
            Text(stringResource(Res.string.hadithLinksSurahTitle), style = typography.titleSmall, color = colorScheme.onSurface)
        }
    }
}

/** Vərəqdəki siyahı; [target] verilsə birinci sətir barmağın hədəfidir. */
@Composable
private fun TourStageState.LinkedList(title: String, target: String? = null) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = typography.titleMedium, color = colorScheme.onSurface, textAlign = TextAlign.Center)
        listOf(0.5f, 0.62f, 0.44f).forEachIndexed { index, width ->
            Column(
                (if (index == 0 && target != null) Modifier.tourTarget(target) else Modifier)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceContainer)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextBar(width, height = 7.dp, color = colorScheme.primary.alpha(0.35f))
                TextBars(1f, width + 0.25f)
            }
        }
    }
}

@Composable
private fun FullHadith() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StageBadge("$LINKED_HADITH_NO")
        TextBars(1f, 0.95f, 0.9f, 0.5f, arabic = true)
        TextBars(1f, 0.92f, 0.98f, 0.96f, 0.4f)
    }
}
