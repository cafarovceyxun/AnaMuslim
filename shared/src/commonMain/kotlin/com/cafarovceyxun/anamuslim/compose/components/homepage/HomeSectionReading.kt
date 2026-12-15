package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.screens.hadith.withScriptDirection
import com.cafarovceyxun.anamuslim.compose.utils.formatDateTime
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HadithPreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeReadingStyle
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_history
import com.cafarovceyxun.anamuslim.resources.dr_icon_read_quran
import com.cafarovceyxun.anamuslim.resources.homeContinueReading
import com.cafarovceyxun.anamuslim.resources.homeReadingHadithSentence
import com.cafarovceyxun.anamuslim.resources.homeReadingQuranSentence
import com.cafarovceyxun.anamuslim.resources.homeSeeAll
import com.cafarovceyxun.anamuslim.resources.homeVerseProgress
import com.cafarovceyxun.anamuslim.resources.ic_mode_book
import com.cafarovceyxun.anamuslim.resources.prayerTimesTitle
import com.cafarovceyxun.anamuslim.resources.strLabelNavHadith
import com.cafarovceyxun.anamuslim.resources.strTitleQuran
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.verse.DailyContentFactory
import com.cafarovceyxun.anamuslim.utils.verse.versePrefixPattern
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** Tarixçədən bir yazı — Quran və hədis eyni görünüşlərdən keçir. */
@Immutable
internal data class HomeReadingItem(
    val id: String,
    val title: String,
    val date: String,
    val isHadith: Boolean,
    /** Yalnız Quranda; hədisdə 0. */
    val chapterNo: Int = 0,
    val verseNo: Int = 0,
    val onOpen: () -> Unit = {},
)

/** [quran]/[hadith] göstərilməməli və ya boşdursa siyahı boşdur. */
@Immutable
internal data class HomeReading(
    val quran: List<HomeReadingItem>,
    val hadith: List<HomeReadingItem>,
    val onAllQuran: () -> Unit = {},
    val onAllHadith: () -> Unit = {},
) {
    /** Hər tərəfdən sonuncu yazı; yalnız biri varsa ondan iki dənə. */
    val latest: List<HomeReadingItem>
        get() = if (quran.isNotEmpty() && hadith.isNotEmpty()) {
            listOf(quran.first(), hadith.first())
        } else {
            (quran + hadith).take(2)
        }
}

/** Karusel bundan çoxunu göstərmir — hamısı «Hamısı» ekranındadır. */
private const val HISTORY_LIMIT = 10

/**
 * «Oxumağa davam et» — Quran və hədis tarixçəsi.
 *
 * Ayarlarda bölmələr **ayrı** qalır; ikisi də görünən və düzəndə qonşudursa birlikdə çəkilir,
 * ona görə hansı tərəfin istəndiyi parametrlə gəlir (bax `HomeScreen`).
 */
@Composable
fun HomeSectionReading(style: HomeReadingStyle, showQuran: Boolean, showHadith: Boolean) {
    val actions = LocalHomeActions.current
    val scope = rememberCoroutineScope()
    val userRepo = remember { RepositoryProvider.userRepository }
    val quranRepo = remember { RepositoryProvider.quranRepository }

    val histories by remember { userRepo.getHistoriesFlow(HISTORY_LIMIT) }.collectAsState(emptyList())
    val hadithHistories by remember { userRepo.getHadithHistoriesFlow(HISTORY_LIMIT) }
        .collectAsState(emptyList())
    val chapterNames by produceState(emptyMap<Int, String>(), histories) {
        if (histories.isNotEmpty()) value = quranRepo.getChapterNames(histories.map { it.chapterNo })
    }

    val reading = HomeReading(
        quran = if (!showQuran) emptyList() else histories.map { history ->
            val name = chapterNames[history.chapterNo].orEmpty()
            HomeReadingItem(
                id = "q${history.id}",
                title = "$name ${history.chapterNo}:${history.fromVerseNo}".trim(),
                date = formatDateTime(history.datetime, "d MMM, HH:mm"),
                isHadith = false,
                chapterNo = history.chapterNo,
                verseNo = history.fromVerseNo,
                onOpen = { actions.onOpenReaderFromHistory(history) },
            )
        },
        hadith = if (!showHadith) emptyList() else hadithHistories.map { history ->
            HomeReadingItem(
                id = "h${history.id}",
                title = history.title,
                date = formatDateTime(history.datetime, "d MMM, HH:mm"),
                isHadith = true,
                onOpen = {
                    // Oxucu istifadəçinin ayarda seçdiyi rejimdə oyanmalıdır — rejim yazısı
                    // ekranın özündən əvvəl getsin ki, açılışda tab dəyişməsi görünməsin.
                    scope.launch {
                        HadithPreferences.applyDefaultViewMode()
                        actions.onOpenHadithItem(
                            history.volumeSlug,
                            history.bookSlug,
                            history.chapterSlug,
                            history.subChapterSlug,
                            history.title,
                        )
                    }
                },
            )
        },
        onAllQuran = actions.onOpenReadHistory,
        onAllHadith = actions.onOpenHadithReadHistory,
    )

    if (reading.quran.isEmpty() && reading.hadith.isEmpty()) return

    HomeReadingContent(style, reading)
}

/** Seçimlər ekranı üçün nümunə — tarixçə boş olanda da görünüşlər müqayisə edilsin. */
@Composable
internal fun rememberPreviewReading(): HomeReading {
    val names by produceState(emptyMap<Int, String>()) {
        value = RepositoryProvider.quranRepository.getChapterNames(listOf(36, 18))
    }
    val now = remember { currentEpochMillis() }
    val hadith = stringResource(Res.string.prayerTimesTitle)

    fun verse(chapterNo: Int, verseNo: Int) = HomeReadingItem(
        id = "q$chapterNo",
        title = "${names[chapterNo].orEmpty()} $chapterNo:$verseNo".trim(),
        date = formatDateTime(now, "d MMM, HH:mm"),
        isHadith = false,
        chapterNo = chapterNo,
        verseNo = verseNo,
    )

    return HomeReading(
        quran = listOf(verse(36, 58), verse(18, 10)),
        hadith = listOf(
            HomeReadingItem("h", hadith, formatDateTime(now, "d MMM, HH:mm"), isHadith = true),
        ),
    )
}

@Composable
internal fun HomeReadingContent(style: HomeReadingStyle, reading: HomeReading) {
    when (style) {
        HomeReadingStyle.LEDGER -> ReadingLedger(reading)
        HomeReadingStyle.SPLIT -> ReadingSplit(reading)
        HomeReadingStyle.SENTENCE -> ReadingSentence(reading)
        HomeReadingStyle.TILES -> ReadingTiles(reading)
        HomeReadingStyle.LIST -> ReadingList(reading)
        HomeReadingStyle.CAROUSEL -> ReadingCarousel(reading)
        HomeReadingStyle.HERO -> ReadingHero(reading)
    }
}

@Composable
private fun sourceLabel(item: HomeReadingItem): String =
    stringResource(if (item.isHadith) Res.string.strLabelNavHadith else Res.string.strTitleQuran)

private fun iconOf(item: HomeReadingItem) =
    if (item.isHadith) Res.drawable.ic_mode_book else Res.drawable.dr_icon_read_quran

/** Başlıq və «Hamısı». İki tarixçə də varsa hansının açılacağı soruşulur. */
@Composable
private fun ReadingHeader(reading: HomeReading) {
    val palette = LocalHomePalette.current
    val both = reading.quran.isNotEmpty() && reading.hadith.isNotEmpty()
    var menu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = HOME_FLAT_PADDING, end = 8.dp, top = 6.dp)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.homeContinueReading),
            style = homeText(19, 25, FontWeight.SemiBold),
            color = palette.ink,
            modifier = Modifier.weight(1f),
        )
        Box {
            Text(
                text = stringResource(Res.string.homeSeeAll),
                style = homeText(15, 20, FontWeight.Medium),
                color = palette.accent,
                modifier = Modifier
                    .clip(homeShape(10.dp))
                    .clickable {
                        when {
                            both -> menu = true
                            reading.quran.isNotEmpty() -> reading.onAllQuran()
                            else -> reading.onAllHadith()
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            )
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.strTitleQuran)) },
                    onClick = { menu = false; reading.onAllQuran() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.strLabelNavHadith)) },
                    onClick = { menu = false; reading.onAllHadith() },
                )
            }
        }
    }
}

@Composable
private fun ReadingRows(items: List<HomeReadingItem>) {
    HomeSurfaceBox {
        Column {
            items.forEachIndexed { index, item ->
                if (index > 0) HomeLine(Modifier.padding(start = homeInnerPadding()))
                HomeRow(
                    icon = iconOf(item),
                    title = item.title,
                    subtitle = "${sourceLabel(item)}, ${item.date}",
                    onClick = item.onOpen,
                    boxedIcon = true,
                )
            }
        }
    }
}

@Composable
private fun ReadingList(reading: HomeReading) {
    Column {
        ReadingHeader(reading)
        ReadingRows(reading.latest)
    }
}

/** Solda mənbə, sağda qaldığın yer — mündəricat kimi. */
@Composable
private fun ReadingLedger(reading: HomeReading) {
    val palette = LocalHomePalette.current

    Column {
        ReadingHeader(reading)
        HomeSurfaceBox {
            Column {
                reading.latest.forEachIndexed { index, item ->
                    if (index > 0) HomeLine()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = item.onOpen)
                            .padding(horizontal = homeInnerPadding(), vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = sourceLabel(item),
                            style = homeText(15, 23),
                            color = palette.accent,
                            modifier = Modifier.width(64.dp),
                            maxLines = 1,
                        )
                        Text(
                            text = item.title,
                            style = homeText(17, 23, FontWeight.Medium).ownDirection(),
                            color = palette.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingSentence(reading: HomeReading) {
    HomeSentenceBox {
        reading.quran.firstOrNull()?.let { item ->
            HomeSentence(
                Res.string.homeReadingQuranSentence,
                listOf(item.title),
                item.onOpen,
            )
        }
        reading.hadith.firstOrNull()?.let { item ->
            HomeSentence(
                Res.string.homeReadingHadithSentence,
                listOf(item.title),
                item.onOpen,
            )
        }
    }
}

@Composable
private fun ReadingTiles(reading: HomeReading) {
    val palette = LocalHomePalette.current
    val margin = if (isFlatHome()) HOME_FLAT_PADDING else HOME_CARD_MARGIN

    Column {
        ReadingHeader(reading)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = margin, vertical = 6.dp)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(if (isFlatHome()) 4.dp else 12.dp),
        ) {
            reading.latest.forEachIndexed { index, item ->
                val filled = index == 0
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 124.dp)
                        .clip(homeShape())
                        .background(if (filled) palette.hero else palette.card)
                        .clickable(onClick = item.onOpen)
                        .padding(16.dp),
                ) {
                    Text(
                        text = sourceLabel(item),
                        style = homeText(14, 19),
                        color = if (filled) palette.onHeroMuted else palette.muted,
                    )
                    Spacer(Modifier.heightIn(min = 14.dp).weight(1f))
                    Text(
                        text = item.title,
                        style = homeText(if (item.isHadith) 17 else 22, if (item.isHadith) 22 else 28, FontWeight.Medium).ownDirection(),
                        color = if (filled) palette.onHero else palette.ink,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Bütün son yazılar yana sürüşən kartlarda. */
@Composable
private fun ReadingCarousel(reading: HomeReading) {
    val palette = LocalHomePalette.current
    // Quran və hədis növbələşir ki, ikincisi sürüşdürmədən görünsün.
    val mixed = remember(reading.quran, reading.hadith) {
        val longest = maxOf(reading.quran.size, reading.hadith.size)
        (0 until longest).flatMap {
            listOfNotNull(reading.quran.getOrNull(it), reading.hadith.getOrNull(it))
        }
    }

    Column {
        ReadingHeader(reading)
        LazyRow(
            contentPadding = PaddingValues(horizontal = HOME_CARD_MARGIN, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(mixed, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .width(172.dp)
                        .clip(homeShape())
                        .background(palette.card)
                        .clickable(onClick = item.onOpen)
                        .padding(14.dp),
                ) {
                    Text(sourceLabel(item), style = homeText(13, 18), color = palette.accent)
                    Text(
                        text = item.title,
                        style = homeText(16, 21, FontWeight.Medium).ownDirection(),
                        color = palette.ink,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                    Text(item.date, style = homeText(13, 18), color = palette.muted, maxLines = 1)
                }
            }
        }
    }
}

/** Yan-yana iki qutu — hər tərəfdən iki yazı və öz «Hamısına bax»-ı. */
@Composable
private fun ReadingSplit(reading: HomeReading) {
    val quranTitle = stringResource(Res.string.strTitleQuran)
    val hadithTitle = stringResource(Res.string.strLabelNavHadith)

    HomeSplitRow(
        left = if (reading.quran.isEmpty()) null else {
            {
                HomeSplitBox(Res.drawable.dr_icon_history, quranTitle, reading.onAllQuran) {
                    reading.quran.take(HOME_SPLIT_BOX_PREVIEW_LIMIT).forEach {
                        HomeSplitBoxEntry(it.title, it.date, it.onOpen)
                    }
                }
            }
        },
        right = if (reading.hadith.isEmpty()) null else {
            {
                HomeSplitBox(Res.drawable.dr_icon_history, hadithTitle, reading.onAllHadith) {
                    reading.hadith.take(HOME_SPLIT_BOX_PREVIEW_LIMIT).forEach {
                        HomeSplitBoxEntry(it.title, it.date, it.onOpen)
                    }
                }
            }
        },
    )
}

@Immutable
private data class HeroVerse(val arabic: String, val translation: String, val verseCount: Int)

/** Qaldığın ayənin özü: mətn, surədəki irəliləyiş və «Oxumağa davam et». Hədis altda sətirdir. */
@Composable
private fun ReadingHero(reading: HomeReading) {
    val item = reading.quran.firstOrNull()

    if (item == null) {
        ReadingList(reading)
        return
    }

    val palette = LocalHomePalette.current
    val verse by produceState<HeroVerse?>(null, item.chapterNo, item.verseNo) {
        val content = DailyContentFactory.verseContent(item.chapterNo, item.verseNo, verseEnd = null)
        value = HeroVerse(
            arabic = content?.text_ar.orEmpty(),
            translation = versePrefixPattern.replace(content?.text_az.orEmpty(), ""),
            verseCount = RepositoryProvider.quranRepository.getChapterVerseCount(item.chapterNo),
        )
    }
    val count = verse?.verseCount ?: 0
    val progress = remember { Animatable(0f) }
    LaunchedEffect(item.verseNo, count) {
        if (count > 0) {
            progress.animateTo((item.verseNo.toFloat() / count).coerceIn(0f, 1f), tween(1000))
        }
    }

    Column {
        HomeSurfaceBox {
            Column(Modifier.fillMaxWidth().clickable(onClick = item.onOpen).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = homeText(22, 28, FontWeight.SemiBold).ownDirection(),
                        color = palette.ink,
                        modifier = Modifier.weight(1f),
                    )
                    if (count > 0) {
                        Text(
                            text = stringResource(Res.string.homeVerseProgress, item.verseNo, count),
                            style = homeText(14, 20, digits = true),
                            color = palette.muted,
                        )
                    }
                }
                Box(
                    Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.line),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(progress.value)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(palette.accent),
                    )
                }

                verse?.let { text ->
                    if (text.arabic.isNotBlank()) {
                        HomeArabicText(
                            text = text.arabic,
                            isHadith = false,
                            color = palette.ink,
                            modifier = Modifier.padding(top = 12.dp),
                            align = TextAlign.Start,
                            maxLines = 4,
                        )
                    }
                    if (text.translation.isNotBlank()) {
                        Text(
                            text = text.translation,
                            style = homeText(16, 24).withScriptDirection(arabic = false),
                            color = palette.ink,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(top = 18.dp)
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(homeCorner(12.dp)))
                        .background(palette.hero)
                        .clickable(onClick = item.onOpen),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.homeContinueReading),
                        style = homeText(16, 22, FontWeight.SemiBold),
                        color = palette.onHero,
                    )
                }
            }
        }

        if (reading.hadith.isNotEmpty()) ReadingRows(reading.hadith.take(1))
    }
}
