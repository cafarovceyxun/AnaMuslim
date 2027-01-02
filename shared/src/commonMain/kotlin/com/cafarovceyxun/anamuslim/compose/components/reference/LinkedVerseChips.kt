package com.cafarovceyxun.anamuslim.compose.components.reference

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.reader.dialogs.QuickReference
import com.cafarovceyxun.anamuslim.compose.components.reader.dialogs.QuickReferenceData
import com.cafarovceyxun.anamuslim.compose.components.reader.dialogs.QuickReferenceVerses
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.formatNumber
import com.cafarovceyxun.anamuslim.db.relations.VerseWithDetails
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.hadithLinkedVerses
import com.cafarovceyxun.anamuslim.resources.hadithLinksChip
import com.cafarovceyxun.anamuslim.resources.ic_book_copy
import com.cafarovceyxun.anamuslim.utils.hadith.HadithVerseLink
import com.cafarovceyxun.anamuslim.utils.hadith.rememberHadithVerseLinks
import com.cafarovceyxun.anamuslim.utils.reader.LocalVerseActions
import com.cafarovceyxun.anamuslim.utils.reader.ReaderUiHooks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * «Hədislər: 3» — ayənin altındakı düymə. Kart və kitab görünüşü eyni düyməni çağırır.
 *
 * Ayənin hədisi yoxdursa və ya ekran siyahını aça bilmirsə (`onVerseHadiths` verilməyib) heç nə çəkilmir.
 */
@Composable
fun VerseHadithsChip(verse: VerseWithDetails, modifier: Modifier = Modifier) {
    val onVerseHadiths = LocalVerseActions.current.onVerseHadiths ?: return
    val count = rememberHadithVerseLinks().countForVerse(verse.chapterNo, verse.verseNo)
    if (count == 0) return

    val label = stringResource(Res.string.hadithLinksChip, LocalAppLocale.current.numeralSystem.formatNumber(count))
    Row(
        modifier = modifier
            .clip(shapes.small)
            .background(colorScheme.surfaceContainer)
            .clickable { onVerseHadiths(verse) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_book_copy),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = colorScheme.primary,
        )
        Text(text = label, style = typography.labelMedium, color = colorScheme.primary)
    }
}

/** Kartda birdən göstərilən ayə sayı: peyğəmbər bablarında müəllif bir baba iyirmi ayə qoyur. */
private const val COLLAPSED_CHIPS = 6

/**
 * Hədisin ayələri: toxunanda ayə sürətli baxış vərəqində, bütöv surə isə oxucuda açılır.
 *
 * Bağlantısı olmayan hədisdə heç nə çəkilmir.
 */
@Composable
fun LinkedVerseChips(hadithId: Long?, modifier: Modifier = Modifier) {
    val index = rememberHadithVerseLinks()
    val links = remember(index, hadithId) { hadithId?.let(index::forHadith).orEmpty() }
    if (links.isEmpty()) return

    val names by produceState(emptyMap<Int, String>(), links) {
        value = withContext(Dispatchers.IO) {
            RepositoryProvider.quranRepository
                .getSurahsWithLocalizationsByChapterNos(links.map { it.chapterNo }.distinct())
                .mapValues { it.value.getCurrentName() }
        }
    }
    if (names.isEmpty()) return

    var expanded by rememberSaveable(hadithId) { mutableStateOf(false) }
    var opened by remember { mutableStateOf<HadithVerseLink?>(null) }
    val label = stringResource(Res.string.hadithLinkedVerses)
    val numerals = LocalAppLocale.current.numeralSystem

    FlowRow(
        modifier = modifier.semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        (if (expanded) links else links.take(COLLAPSED_CHIPS)).forEach { link ->
            val name = names[link.chapterNo].orEmpty()
            val verses = link.verses
            VerseChip(
                text = when {
                    verses == null -> name
                    verses.first == verses.last ->
                        "$name ${numerals.formatNumber(link.chapterNo)}:${numerals.formatNumber(verses.first)}"
                    else -> "$name ${numerals.formatNumber(link.chapterNo)}:" +
                        "${numerals.formatNumber(verses.first)}–${numerals.formatNumber(verses.last)}"
                },
                onClick = {
                    if (verses == null) ReaderUiHooks.openChapter?.invoke(link.chapterNo) else opened = link
                },
            )
        }
        if (!expanded && links.size > COLLAPSED_CHIPS) {
            VerseChip(
                text = "+" + numerals.formatNumber(links.size - COLLAPSED_CHIPS),
                onClick = { expanded = true },
            )
        }
    }

    QuickReference(
        data = opened?.let { link ->
            val verses = link.verses ?: return@let null
            QuickReferenceData(
                slugs = emptySet(),
                chapterNo = link.chapterNo,
                parsedVerses = QuickReferenceVerses.Range(link.chapterNo, verses),
            )
        },
        onOpenInReader = { chapterNo, range ->
            opened = null
            ReaderUiHooks.openVerseRange?.invoke(chapterNo, range.first, range.last)
        },
        onClose = { opened = null },
    )
}

@Composable
private fun VerseChip(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = typography.labelSmall,
        color = colorScheme.primary,
        modifier = Modifier
            .clip(shapes.small)
            .background(colorScheme.primary.alpha(0.1f))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    )
}
