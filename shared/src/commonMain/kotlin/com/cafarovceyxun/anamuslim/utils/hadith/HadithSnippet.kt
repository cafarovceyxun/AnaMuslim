package com.cafarovceyxun.anamuslim.utils.hadith

/** Hədis mətnindəki ayə istinadı: «(Bəqərə, 187)» → [name] = «Bəqərə», [range] = istinadın mətndəki yeri. */
data class HadithCitation(val name: String, val range: IntRange)

/**
 * «(Bəqərə, 187)», «(Leyl 5-10)», «(Mutaffifin surəsi, 6-cı ayətini)».
 *
 * Mənbə nişanları («(Buxari-4981)») bura düşmür: onlarda nömrədən əvvəl defis var, ayədə isə boşluq və ya vergül.
 */
private val CITATION = Regex("""\(\s*([^()\d,"«»{}]{2,24}?)(?:\s+(?:surəsi|suresi|surəsinin))?\s*[,\s]\s*(\d{1,3})(?:\s*[-–]\s*(\d{1,3}))?""")

/** [verses]-dən birinə aid ilk istinad; mətndə istinad yoxdursa (ayə yalnız ərəbcə keçir) `null`. */
fun findHadithCitation(text: String, verses: IntRange): HadithCitation? =
    CITATION.findAll(text).firstOrNull { match ->
        val first = match.groupValues[2].toInt()
        val last = match.groupValues[3].toIntOrNull()?.coerceAtLeast(first) ?: first
        first <= verses.last && last >= verses.first
    }?.let { HadithCitation(it.groupValues[1].trim(), it.range) }

/** Hədis sözünün başladığı yer: isnad («Bizə … danışdı, … dedi:») siyahı sətrində mənalı heç nə demir. */
private val BODY_START = Regex("""\{\{|«|[\r\n]\s*["“{]""")

private const val BEFORE_CITATION = 170
private const val SNIPPET_LENGTH = 420

/**
 * Hədisin siyahıda görünən parçası: istinad varsa onun ətrafı, yoxdursa isnaddan sonrakı hissə.
 *
 * Mötərizə işarələri (`{{ }}`) atılır, sətirlər bir abzasa yığılır. Kəsilmiş tərəfdə «…» qalır.
 */
fun hadithListSnippet(text: String, citation: HadithCitation?): String {
    val body = BODY_START.find(text)?.let { it.range.last } ?: 0
    var start = body
    if (citation != null && citation.range.first - BEFORE_CITATION > body) {
        // Söz ortasından başlamasın.
        start = text.indexOfAny(charArrayOf(' ', '\n'), citation.range.first - BEFORE_CITATION)
            .takeIf { it in 0 until citation.range.first } ?: (citation.range.first - BEFORE_CITATION)
    }
    val end = (start + SNIPPET_LENGTH).coerceAtMost(text.length)
    val piece = text.substring(start, end).replace(Regex("[{}]"), " ").replace(Regex("\\s+"), " ").trim()
    return buildString {
        if (start > 0) append("… ")
        append(piece)
        if (end < text.length) append(" …")
    }
}
