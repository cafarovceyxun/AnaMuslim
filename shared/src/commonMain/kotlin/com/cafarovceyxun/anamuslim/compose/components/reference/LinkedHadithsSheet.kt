package com.cafarovceyxun.anamuslim.compose.components.reference

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.reader.dialogs.quickReferenceSwipe
import com.cafarovceyxun.anamuslim.compose.components.search.HadithQuickReferenceContent
import com.cafarovceyxun.anamuslim.compose.components.search.HadithQuickReferenceData
import com.cafarovceyxun.anamuslim.compose.extensions.bottomBorder
import com.cafarovceyxun.anamuslim.compose.screens.hadith.HadithShareSheet
import com.cafarovceyxun.anamuslim.compose.screens.hadith.hadithDisplayName
import com.cafarovceyxun.anamuslim.compose.screens.hadith.isArabicAppLanguage
import com.cafarovceyxun.anamuslim.compose.screens.hadith.withScriptDirection
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.theme.arabicFontFamily
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.formatNumber
import com.cafarovceyxun.anamuslim.db.entities.hadith.toModel
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.repository.loadHadithLocation
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.hadithLinkChapter
import com.cafarovceyxun.anamuslim.resources.hadithLinkQuote
import com.cafarovceyxun.anamuslim.resources.hadithLinkRevelation
import com.cafarovceyxun.anamuslim.resources.hadithLinkSurah
import com.cafarovceyxun.anamuslim.resources.hadithLinksByVerse
import com.cafarovceyxun.anamuslim.resources.hadithLinksCount
import com.cafarovceyxun.anamuslim.resources.hadithLinksSurahTitle
import com.cafarovceyxun.anamuslim.resources.hadithLinksVerseTitle
import com.cafarovceyxun.anamuslim.utils.hadith.displayArabic
import com.cafarovceyxun.anamuslim.utils.hadith.HadithVerseLink
import com.cafarovceyxun.anamuslim.utils.hadith.HadithVerseLinkKind
import com.cafarovceyxun.anamuslim.utils.hadith.findHadithCitation
import com.cafarovceyxun.anamuslim.utils.hadith.hadithListSnippet
import com.cafarovceyxun.anamuslim.utils.hadith.rememberHadithTurkish
import com.cafarovceyxun.anamuslim.utils.hadith.rememberHadithVerseLinks
import com.cafarovceyxun.anamuslim.utils.reader.ReaderUiHooks
import com.cafarovceyxun.anamuslim.utils.supabase.Hadith
import com.cafarovceyxun.anamuslim.utils.supabase.HadithBook
import com.cafarovceyxun.anamuslim.utils.supabase.HadithChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithLocation
import com.cafarovceyxun.anamuslim.utils.supabase.HadithVolume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Hansı ayənin, yaxud ([verseNo] `null`-dursa) bütöv surənin hədisləri göstərilir. */
data class LinkedHadithsTarget(
    val chapterNo: Int,
    val verseNo: Int?,
    val chapterName: String,
)

/** Siyahının bir sətri: hədis, onun kitabdakı yeri və bu ayəyə (surəyə) niyə bağlı olduğu. */
private data class LinkedHadithRow(
    val hadith: Hadith,
    val volume: HadithVolume?,
    val book: HadithBook?,
    val chapter: HadithChapter?,
    val kind: HadithVerseLinkKind,
    /** Surə siyahısında hədisin ayələri; bütöv surədən danışan hədisdə boşdur. */
    val verses: List<IntRange>,
)

/**
 * Ayənin (surənin) hədisləri: siyahı və toxunulan hədisin tam mətni — **eyni vərəqdə**.
 *
 * İki vərəq üst-üstə yığılmır: hədis açılanda siyahı onunla əvəzlənir, «bağla» düyməsi siyahıya qaytarır, sağa-sola
 * sürüşdürmə isə siyahının qonşu hədisinə aparır (axtarışdakı `ReferencePeek` ilə eyni jest).
 *
 * @param target `null` = vərəq bağlıdır.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedHadithsSheet(
    target: LinkedHadithsTarget?,
    onDismiss: () -> Unit,
) {
    // Paylaşma vərəqi də `ModalBottomSheet`-dir: əvvəl bu bağlanır, sonra o açılır, ona görə vəziyyəti burada qalır.
    var sharingHadith by remember { mutableStateOf<Hadith?>(null) }
    var shareLocation by remember { mutableStateOf(HadithLocation()) }
    LaunchedEffect(sharingHadith) {
        shareLocation = sharingHadith?.let { loadHadithLocation(it) } ?: HadithLocation()
    }
    HadithShareSheet(
        hadith = sharingHadith,
        location = shareLocation,
        onDismiss = { sharingHadith = null },
    )

    if (target == null) return

    val index = rememberHadithVerseLinks()
    val turkish = rememberHadithTurkish()
    val links = remember(index, target) {
        target.verseNo?.let { index.forVerse(target.chapterNo, it) } ?: index.forChapter(target.chapterNo)
    }
    val rows by produceState<List<LinkedHadithRow>?>(null, links, turkish) { value = loadRows(links, turkish) }
    var openedAt by rememberSaveable(target.chapterNo, target.verseNo) { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
        scrimColor = colorScheme.scrim.alpha(0.5f),
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Top) },
    ) {
        val list = rows
        val opened = openedAt?.let { list?.getOrNull(it) }

        if (list == null) {
            Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (opened != null) {
            val at = list.indexOf(opened)
            val step: (Int) -> Unit = { direction ->
                val next = at + direction
                if (next in list.indices) openedAt = next
            }
            HadithQuickReferenceContent(
                data = HadithQuickReferenceData(
                    hadith = opened.hadith,
                    // İstinadın adı işarələnir və vərəq həmin yerə enir: uzun hədisdə ayəni gözlə axtarmaq lazım olmasın.
                    query = opened.citation(target)?.name.orEmpty(),
                    volume = opened.volume,
                    book = opened.book,
                    chapter = opened.chapter,
                ),
                onOpen = { data ->
                    onDismiss()
                    data.hadith.id?.let { ReaderUiHooks.openHadith?.invoke(it) }
                },
                onShare = { hadith ->
                    onDismiss()
                    sharingHadith = hadith
                },
                onClose = { openedAt = null },
                position = if (list.size > 1) "${at + 1} / ${list.size}" else null,
                modifier = Modifier.quickReferenceSwipe(step),
            )
        } else {
            LinkedHadithsHeader(target, list.size)
            LazyColumn(state = listState, modifier = Modifier.fillMaxWidth()) {
                val sections = list.groupBy { it.section(target) }
                sections.forEach { (title, members) ->
                    item(key = title.key) { SectionTitle(stringResource(title)) }
                    items(members, key = { it.hadith.id ?: it.hashCode().toLong() }) { row ->
                        LinkedHadithItem(
                            row = row,
                            target = target,
                            onClick = { openedAt = list.indexOf(row) },
                        )
                        HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.4f))
                    }
                }
            }
        }
    }
}

/** Ayə siyahısında bölmə hədisin **növüdür**, surə siyahısında isə «surə haqqında» və «ayələr üzrə». */
private fun LinkedHadithRow.section(target: LinkedHadithsTarget): StringResource = when {
    kind == HadithVerseLinkKind.SURAH -> Res.string.hadithLinkSurah
    target.verseNo == null -> Res.string.hadithLinksByVerse
    kind == HadithVerseLinkKind.REVELATION -> Res.string.hadithLinkRevelation
    kind == HadithVerseLinkKind.QUOTE -> Res.string.hadithLinkQuote
    else -> Res.string.hadithLinkChapter
}

private fun LinkedHadithRow.citation(target: LinkedHadithsTarget) =
    (target.verseNo?.let { it..it } ?: verses.firstOrNull())?.let { findHadithCitation(hadith.text_az, it) }

private suspend fun loadRows(links: List<HadithVerseLink>, turkish: Boolean): List<LinkedHadithRow> =
    withContext(Dispatchers.IO) {
        val dao = RepositoryProvider.hadithDatabase.hadithDao()
        val byHadith = links.groupBy { it.hadithId }
        val hadiths = dao.getHadithsByIds(byHadith.keys.toList()).associateBy { it.id }
        val chapters = dao.getChaptersBySlugs(hadiths.values.mapNotNull { it.chapter_slug }.distinct())
            .associateBy { it.slug }
        val books = dao.getAllBooks().associateBy { it.slug }
        val volumes = dao.getAllVolumes().associateBy { it.slug }

        byHadith.mapNotNull { (id, hadithLinks) ->
            val hadith = hadiths[id] ?: return@mapNotNull null
            val chapter = chapters[hadith.chapter_slug]
            val book = books[chapter?.book_slug]
            LinkedHadithRow(
                hadith = hadith.toModel(turkish),
                volume = volumes[book?.volume_slug]?.toModel(turkish),
                book = book?.toModel(turkish),
                chapter = chapter?.toModel(turkish),
                kind = hadithLinks.first().kind,
                verses = hadithLinks.mapNotNull { it.verses },
            )
        }
    }

@Composable
private fun LinkedHadithsHeader(target: LinkedHadithsTarget, count: Int) {
    val numerals = LocalAppLocale.current.numeralSystem
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bottomBorder()
            .padding(horizontal = 16.dp)
            .padding(bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(
                if (target.verseNo == null) Res.string.hadithLinksSurahTitle else Res.string.hadithLinksVerseTitle,
            ),
            style = typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        val place = target.chapterName + " " + numerals.formatNumber(target.chapterNo) +
            target.verseNo?.let { ":" + numerals.formatNumber(it) }.orEmpty()
        Text(
            text = stringResource(Res.string.hadithLinksCount, place, numerals.formatNumber(count)),
            style = typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 6.dp),
    )
}

@Composable
private fun LinkedHadithItem(
    row: LinkedHadithRow,
    target: LinkedHadithsTarget,
    onClick: () -> Unit,
) {
    val arabicUi = isArabicAppLanguage()
    val place = remember(row, arabicUi) {
        listOfNotNull(
            row.volume?.let { hadithDisplayName(it.name, it.name_ar, arabicUi).text },
            row.book?.let { hadithDisplayName(it.name, it.name_ar, arabicUi).text },
        ).joinToString(" › ")
    }
    // Hədisin tərcüməsi azərbaycancadır: ərəb interfeysində sətir ərəbcə mətnin özündən qurulur.
    val showArabic = arabicUi && row.hadith.text_ar.isNotBlank()
    val snippet = remember(row, showArabic) {
        if (showArabic) hadithListSnippet(row.hadith.displayArabic, citation = null)
        else hadithListSnippet(row.hadith.text_az, row.citation(target))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (target.verseNo == null && row.verses.isNotEmpty()) VerseNumbers(row.verses)
            Text(
                text = place,
                style = typography.labelMedium.withScriptDirection(arabic = arabicUi),
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = snippet,
            style = if (showArabic) {
                typography.titleMedium.withScriptDirection(arabic = true, arabicFontFamily = arabicFontFamily())
            } else {
                typography.bodyMedium.withScriptDirection(arabic = false)
            },
            color = colorScheme.onSurface.alpha(0.9f),
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun VerseNumbers(verses: List<IntRange>) {
    val numerals = LocalAppLocale.current.numeralSystem
    val text = verses.take(3).joinToString(", ") { range ->
        numerals.formatNumber(range.first) +
            if (range.last > range.first) "–" + numerals.formatNumber(range.last) else ""
    } + if (verses.size > 3) "…" else ""

    Text(
        text = text,
        style = typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = colorScheme.primary,
        modifier = Modifier
            .clip(shapes.small)
            .background(colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
