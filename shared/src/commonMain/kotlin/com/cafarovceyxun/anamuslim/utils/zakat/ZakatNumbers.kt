package com.cafarovceyxun.anamuslim.utils.zakat

import kotlin.math.absoluteValue
import kotlin.math.roundToLong

/** Hesablayıcının rəqəm yazısı: «16 750,50». Minliklər boşluqla, kəsr vergüllə ayrılır. */
object ZakatNumbers {

    /** Sətir sonunda qırılmayan boşluq. */
    private const val GROUP = '\u00A0'
    private const val DECIMAL = ','
    private const val MAX_WHOLE_DIGITS = 12

    /**
     * Yazılan mətnin süzgəci: rəqəmlər və bir kəsr işarəsi (nöqtə də vergülə çevrilir), kəsrdə ən çox
     * [decimals] rəqəm. Ərəb klaviaturasının rəqəmləri adi rəqəmə çevrilir.
     */
    fun sanitize(input: String, decimals: Int): String {
        val whole = StringBuilder()
        var fraction: StringBuilder? = null

        for (c in input) {
            val digit = c.digitToIntOrNull()
            val current = fraction
            when {
                digit != null && current != null -> if (current.length < decimals) current.append(digit)
                digit != null -> when {
                    whole.length >= MAX_WHOLE_DIGITS -> Unit
                    whole.toString() == "0" -> whole.setLength(0).also { whole.append(digit) }
                    else -> whole.append(digit)
                }

                (c == '.' || c == ',' || c == '٫') && decimals > 0 && current == null -> fraction = StringBuilder()
            }
        }

        val tail = fraction ?: return whole.toString()
        return (whole.ifEmpty { "0" }).toString() + DECIMAL + tail
    }

    /** [sanitize]-dən keçmiş mətn; boş və ya yarımçıq («12,») yazı da oxunur. */
    fun parse(text: String): Double =
        text.replace(DECIMAL, '.').trimEnd('.').toDoubleOrNull() ?: 0.0

    fun parseCount(text: String): Int = text.toIntOrNull() ?: 0

    /** Məbləğ, qəpiklə verilir: `1675050` → «16 750,50», `13100` → «131». */
    fun money(minor: Long): String {
        val sign = if (minor < 0) "-" else ""
        val cents = (minor.absoluteValue % 100).toInt()
        val whole = group((minor.absoluteValue / 100).toString())
        return if (cents == 0) "$sign$whole" else "$sign$whole$DECIMAL${cents.toString().padStart(2, '0')}"
    }

    /** Çəki və qiymət: ən çox [decimals] kəsr rəqəmi, sondakı sıfırlar yazılmır. */
    fun decimal(value: Double, decimals: Int = 2): String {
        var scale = 1L
        repeat(decimals) { scale *= 10 }
        val scaled = (value * scale).roundToLong()
        val whole = group((scaled / scale).toString())
        val fraction = (scaled % scale).toString().padStart(decimals, '0').trimEnd('0')
        return if (fraction.isEmpty()) whole else "$whole$DECIMAL$fraction"
    }

    /** Yazı sahəsində minlikləri ayırır; kəsr hissəsinə toxunmur. */
    fun group(raw: String): String = buildString {
        raw.forEachIndexed { index, c ->
            if (isGroupStart(raw, index)) append(GROUP)
            append(c)
        }
    }

    /** Kursor [offset]-dədirsə, ondan əvvəl neçə ayırıcı göstərilir. */
    fun groupsBefore(raw: String, offset: Int): Int = (0 until offset).count { isGroupStart(raw, it) }

    /** «№ 644» və «2,4 kq» sətir sonunda ikiyə bölünməsin deyə rəqəmdən sonrakı boşluğu bərkidir. */
    fun keepTogether(text: String): String = text.replace(SPACE_AFTER_NUMBER) { it.groupValues[1] + GROUP }

    private val SPACE_AFTER_NUMBER = Regex("([№0-9]) ")

    private fun isGroupStart(raw: String, index: Int): Boolean {
        val wholeEnd = raw.indexOf(DECIMAL).let { if (it < 0) raw.length else it }
        return index in 1 until wholeEnd && (wholeEnd - index) % 3 == 0
    }
}
