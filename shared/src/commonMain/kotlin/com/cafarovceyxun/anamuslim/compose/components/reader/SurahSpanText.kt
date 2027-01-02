package com.cafarovceyxun.anamuslim.compose.components.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.formatNumber
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.repository.SurahSpan
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.surahSpanJuz
import com.cafarovceyxun.anamuslim.resources.surahSpanPages
import com.cafarovceyxun.anamuslim.resources.surahSpanVerses
import com.cafarovceyxun.anamuslim.utils.reader.rememberQuranMushafId
import org.jetbrains.compose.resources.stringResource

/**
 * «286 ayə · Səhifə 2–49 · Cüz 1–3» — surənin həcmi və yeri. Səhifələr seçilmiş Quran xəttinin mushafına görədir.
 * Bazadan oxunana qədər `null`.
 */
@Composable
internal fun surahSpanText(chapterNo: Int, separator: String = " · "): String? {
    val mushafId = rememberQuranMushafId()
    val repository = remember { RepositoryProvider.quranRepository }
    val loaded by produceState<SurahSpan?>(null, chapterNo, mushafId) {
        value = repository.getSurahSpan(chapterNo, mushafId)
    }
    val span = loaded ?: return null
    return listOfNotNull(
        stringResource(Res.string.surahSpanVerses, numerals(span.verses..span.verses)),
        span.pages?.let { stringResource(Res.string.surahSpanPages, numerals(it)) },
        span.juzs?.let { stringResource(Res.string.surahSpanJuz, numerals(it)) },
    ).joinToString(separator) { it.replace(' ', NO_BREAK_SPACE) }
}

/** Dar yerdə sətir «Cüz» ilə rəqəminin arasından yox, hissələrin arasından bölünür. */
private const val NO_BREAK_SPACE = '\u00A0'

@Composable
private fun numerals(range: IntRange): String {
    val system = LocalAppLocale.current.numeralSystem
    val first = system.formatNumber(range.first)
    return if (range.first == range.last) first else "$first–${system.formatNumber(range.last)}"
}
