package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.screens.hadith.withScriptDirection
import com.cafarovceyxun.anamuslim.compose.theme.hadithArabicFontFamily
import com.cafarovceyxun.anamuslim.compose.theme.uthmaniFontFamily
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HadithPreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeVerseStyle
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_read_quran
import com.cafarovceyxun.anamuslim.resources.homeHadithSentence
import com.cafarovceyxun.anamuslim.resources.homeVerseSentence
import com.cafarovceyxun.anamuslim.resources.strTitleDailyHadith
import com.cafarovceyxun.anamuslim.resources.strTitleVOTD
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.supabase.DailyContent
import com.cafarovceyxun.anamuslim.utils.verse.DailyContentFactory
import com.cafarovceyxun.anamuslim.utils.verse.versePrefixPattern
import com.cafarovceyxun.anamuslim.viewModels.DailyContentViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Immutable
internal data class HomeVerse(
    val arabic: String,
    val translation: String,
    val reference: String,
    val isHadith: Boolean,
)

/**
 * Günün ayəsi/hədisi səhifənin özündə ([HomeVerseStyle]). Gündə bir neçə element olanda sonuncu
 * **vaxtı çatmış** element göstərilir — bildirişi gələnlə eyni. Hamısı hekayədədir.
 *
 * Şəbəkə və keş boşdursa bölmə görünmür.
 */
@Composable
fun HomeSectionVerse(style: HomeVerseStyle) {
    val actions = LocalHomeActions.current
    val items by viewModel { DailyContentViewModel() }.todayItems.collectAsStateWithLifecycle()
    val content = remember(items) {
        val now = currentEpochMillis()
        items.lastOrNull { it.isPast(now) } ?: items.firstOrNull()
    } ?: return
    val verse = rememberHomeVerse(content) ?: return

    HomeVerseContent(style, verse) {
        val chapterNo = content.chapter_no
        val verseNo = content.verse_no

        if (content.isHadith) {
            actions.onOpenHadithById(content.hadith_id)
        } else if (chapterNo != null && verseNo != null) {
            actions.onOpenVerse(chapterNo, verseNo)
        }
    }
}

@Composable
private fun rememberHomeVerse(content: DailyContent): HomeVerse? {
    val verse by produceState<HomeVerse?>(null, content) {
        val display = DailyContentFactory.display(content)
        // Tək ayədə «-5: » prefiksi artıqdır — nömrə istinad sətrindədir. Aralıqda qalır, çünki
        // orada ayələri bir-birindən yalnız o ayırır.
        val translation = if (!content.isHadith && content.verseNumbers.size == 1) {
            versePrefixPattern.replace(display.translation, "")
        } else {
            display.translation
        }
        value = HomeVerse(display.arabic, translation, display.reference, content.isHadith)
    }
    return verse
}

/** Seçimlər ekranındakı nümunə: mətn cihazdakı Quran bazasından oxunur (İnşirah 94:5). */
@Composable
internal fun rememberPreviewVerse(): HomeVerse? {
    val verse by produceState<HomeVerse?>(null) {
        value = DailyContentFactory.verseContent(chapterNo = 94, verseStart = 5, verseEnd = null)
            ?.let {
                HomeVerse(
                    arabic = it.text_ar,
                    translation = versePrefixPattern.replace(it.text_az, ""),
                    reference = it.source.orEmpty(),
                    isHadith = false,
                )
            }
    }
    return verse
}

@Composable
internal fun HomeVerseContent(style: HomeVerseStyle, verse: HomeVerse, onOpen: () -> Unit) {
    when (style) {
        HomeVerseStyle.OPEN -> VerseOpen(verse, onOpen)
        HomeVerseStyle.FRAME -> VerseFrame(verse, onOpen)
        HomeVerseStyle.SENTENCE -> VerseSentence(verse, onOpen)
        HomeVerseStyle.ARABIC -> VerseArabic(verse, onOpen)
        HomeVerseStyle.BRAND -> VerseBrand(verse, onOpen)
        HomeVerseStyle.CARD -> VerseCard(verse, onOpen)
        HomeVerseStyle.BAR -> VerseBar(verse, onOpen)
    }
}

@Composable
private fun verseTitle(verse: HomeVerse): String =
    stringResource(if (verse.isHadith) Res.string.strTitleDailyHadith else Res.string.strTitleVOTD)

@Composable
internal fun HomeArabicText(
    text: String,
    isHadith: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    size: Int = 28,
    align: TextAlign = TextAlign.Center,
    maxLines: Int = 6,
) {
    val family = if (isHadith) {
        hadithArabicFontFamily(HadithPreferences.observeArabicFont())
    } else {
        uthmaniFontFamily()
    }

    Text(
        text = text,
        // Uzun ayə və hədis eyni yerə sığsın deyə ölçü mətnin uzunluğundan asılıdır.
        style = homeText(
            size = if (text.length > 160) size - 7 else size,
            line = if (text.length > 160) size + 15 else size + 24,
        ).withScriptDirection(arabic = true, arabicFontFamily = family),
        color = color,
        textAlign = align,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun TranslationText(
    verse: HomeVerse,
    color: Color,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
) {
    Text(
        text = verse.translation,
        style = homeText(16, 25).withScriptDirection(arabic = false),
        color = color,
        textAlign = align,
        maxLines = 8,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ReferenceText(
    verse: HomeVerse,
    color: Color,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
) {
    Text(
        text = "${verseTitle(verse)}, ${verse.reference}",
        style = homeText(14, 20),
        color = color,
        textAlign = align,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Kartsız, sağa söykənən iri ərəbcə. */
@Composable
private fun VerseOpen(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = HOME_FLAT_PADDING, vertical = 22.dp),
    ) {
        // Start ərəbcə üçün sağdır: istiqamət mətnin öz yazısından gəlir.
        HomeArabicText(verse.arabic, verse.isHadith, palette.ink, size = 32, align = TextAlign.Start)
        TranslationText(verse, palette.ink, Modifier.padding(top = 12.dp))
        ReferenceText(verse, palette.muted, Modifier.padding(top = 12.dp))
    }
}

/** Mihrab çərçivəsi içində. */
@Composable
private fun VerseFrame(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = HOME_FLAT_PADDING, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 250.dp)
                .drawBehind { drawMihrab(palette) }
                .padding(start = 40.dp, end = 40.dp, top = 92.dp, bottom = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            HomeArabicText(verse.arabic, verse.isHadith, palette.ink, size = 30)
        }
        TranslationText(verse, palette.ink, Modifier.padding(top = 16.dp), TextAlign.Center)
        ReferenceText(verse, palette.muted, Modifier.padding(top = 8.dp), TextAlign.Center)
    }
}

private fun DrawScope.drawMihrab(palette: HomePalette) {
    drawPath(mihrabPath(0.dp), palette.soft)
    drawPath(mihrabPath(1.dp), palette.hero, style = Stroke(3.dp.toPx()))
    drawPath(mihrabPath(9.dp), palette.mark, style = Stroke(1.4.dp.toPx()))
}

/** Sivri tağ: yan divarlar, çiyindən təpəyə iki əyri. */
private fun DrawScope.mihrabPath(inset: Dp): Path {
    val gap = inset.toPx()
    val left = gap
    val right = size.width - gap
    val bottom = size.height - gap
    val top = gap * 1.6f
    val shoulder = 92.dp.toPx()
    val middle = size.width / 2

    return Path().apply {
        moveTo(left, bottom)
        lineTo(left, shoulder)
        cubicTo(left, shoulder * 0.5f, middle - 46.dp.toPx(), shoulder * 0.46f, middle, top)
        cubicTo(middle + 46.dp.toPx(), shoulder * 0.46f, right, shoulder * 0.5f, right, shoulder)
        lineTo(right, bottom)
        close()
    }
}

@Composable
private fun VerseSentence(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    var open by rememberSaveable { mutableStateOf(false) }

    HomeSentenceBox {
        HomeSentence(
            sentence = if (verse.isHadith) Res.string.homeHadithSentence else Res.string.homeVerseSentence,
            values = listOf(verse.reference),
            onClick = { open = !open },
        )
        AnimatedVisibility(open) {
            Column(Modifier.clickable(onClick = onOpen).padding(vertical = 8.dp)) {
                HomeArabicText(
                    verse.arabic,
                    verse.isHadith,
                    palette.ink,
                    align = TextAlign.Start,
                )
                TranslationText(verse, palette.ink, Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** Yalnız ərəbcə; tərcümə toxunanda açılır. */
@Composable
private fun VerseArabic(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    var open by rememberSaveable { mutableStateOf(false) }

    HomeSurfaceBox {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { open = !open }
                .padding(horizontal = homeInnerPadding(), vertical = 24.dp),
        ) {
            HomeArabicText(verse.arabic, verse.isHadith, palette.ink, size = 36)
            AnimatedVisibility(open) {
                Column(Modifier.clickable(onClick = onOpen).padding(top = 14.dp)) {
                    TranslationText(verse, palette.ink, align = TextAlign.Center)
                    ReferenceText(
                        verse,
                        palette.muted,
                        Modifier.padding(top = 8.dp),
                        TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Dolu rəngli kart. */
@Composable
private fun VerseBrand(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp)
            .clip(homeShape(20.dp))
            .background(palette.hero)
            .clickable(onClick = onOpen)
            .padding(horizontal = 22.dp, vertical = 24.dp),
    ) {
        HomeArabicText(verse.arabic, verse.isHadith, palette.onHero, size = 30)
        TranslationText(verse, palette.onHero, Modifier.padding(top = 14.dp), TextAlign.Center)
        ReferenceText(
            verse,
            palette.onHeroMuted,
            Modifier.padding(top = 12.dp),
            TextAlign.Center,
        )
    }
}

@Composable
private fun VerseCard(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(horizontal = homeInnerPadding(), vertical = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = verseTitle(verse),
                    style = homeText(17, 23, FontWeight.SemiBold),
                    color = palette.ink,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = verse.reference,
                    style = homeText(14, 20),
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HomeArabicText(
                verse.arabic,
                verse.isHadith,
                palette.ink,
                Modifier.padding(top = 14.dp),
                align = TextAlign.Start,
            )
            TranslationText(verse, palette.ink, Modifier.padding(top = 8.dp))
        }
    }
}

/** Bir sətir; toxunanda mətn açılır. */
@Composable
private fun VerseBar(verse: HomeVerse, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    var open by rememberSaveable { mutableStateOf(false) }

    HomeSurfaceBox {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { open = !open }
                    .heightIn(min = 60.dp)
                    .padding(horizontal = homeInnerPadding(), vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_read_quran),
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = verseTitle(verse),
                    style = homeText(17, 23, FontWeight.SemiBold),
                    color = palette.ink,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                )
                Text(
                    text = verse.reference,
                    style = homeText(15, 20),
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 12.dp),
                )
                HomeFoldArrow(open)
            }
            AnimatedVisibility(open) {
                Column(
                    Modifier
                        .clickable(onClick = onOpen)
                        .padding(horizontal = homeInnerPadding())
                        .padding(bottom = 18.dp),
                ) {
                    HomeArabicText(
                        verse.arabic,
                        verse.isHadith,
                        palette.ink,
                        align = TextAlign.Start,
                    )
                    TranslationText(verse, palette.ink, Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}
