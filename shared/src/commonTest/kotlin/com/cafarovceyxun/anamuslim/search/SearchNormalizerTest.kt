package com.cafarovceyxun.anamuslim.search

import kotlin.test.Test
import kotlin.test.assertEquals

class SearchNormalizerTest {

    @Test
    fun harakatAndAlifFormsAreReduced() {
        assertEquals("انما الاعمال بالنيات", SearchNormalizer.arabicNormalize("إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ"))
        assertEquals("الرحمن الرحيم", SearchNormalizer.arabicNormalize("ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ"))
        assertEquals("علي", SearchNormalizer.arabicNormalize("عَلَىٰ"))
    }

    @Test
    fun whitespaceCollapsesEvenAroundARemovedMark() {
        assertEquals("قال رسول الله", SearchNormalizer.arabicNormalize("  قَالَ \r\n\n رَسُولُ\tاللَّهِ  "))
        assertEquals("a b", SearchNormalizer.arabicNormalize("a \u064B b \u0640 "))
        assertEquals("Ömər ibn Xattab", SearchNormalizer.arabicNormalize("Ömər ibn Xattab"))
    }

    /** Tək keçidli yazılış əvvəlki regex zənciri ilə hər ərəb simvolunda eyni nəticəni verməlidir. */
    @Test
    fun everyArabicCharacterIsTreatedAsBefore() {
        fun before(text: String) = text
            .replace("[\\u064B-\\u065F\\u0670]".toRegex(), "")
            .replace("\u0640", "")
            .replace("[\\u0623\\u0625\\u0622\\u0671]".toRegex(), "\u0627")
            .replace("\u0649", "\u064A")
            .replace("\\s+".toRegex(), " ")
            .trim()

        for (code in (0x0600..0x06FF) + (0x20..0x7E) + (0xFD3E..0xFDFF)) {
            for (text in listOf("x${code.toChar()}y", " ${code.toChar()} ", "ب${code.toChar()}${code.toChar()} ت")) {
                assertEquals(before(text), SearchNormalizer.arabicNormalize(text), "U+${code.toString(16)}")
            }
        }
    }
}
