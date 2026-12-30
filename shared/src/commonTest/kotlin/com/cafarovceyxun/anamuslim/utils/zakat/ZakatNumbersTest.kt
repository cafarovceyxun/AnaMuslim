package com.cafarovceyxun.anamuslim.utils.zakat

import kotlin.test.Test
import kotlin.test.assertEquals

class ZakatNumbersTest {

    private val nbsp = '\u00A0'

    @Test
    fun inputKeepsDigitsAndOneSeparator() {
        assertEquals("1250", ZakatNumbers.sanitize("1 250 AZN", decimals = 2))
        assertEquals("12,5", ZakatNumbers.sanitize("12.5", decimals = 2))
        assertEquals("12,53", ZakatNumbers.sanitize("12,5.39", decimals = 2))
        assertEquals("0,5", ZakatNumbers.sanitize(",5", decimals = 2))
        assertEquals("7", ZakatNumbers.sanitize("007", decimals = 2))
        assertEquals("125", ZakatNumbers.sanitize("12,5", decimals = 0))
        assertEquals("123", ZakatNumbers.sanitize("١٢٣", decimals = 0))
        assertEquals("", ZakatNumbers.sanitize("abc", decimals = 2))
    }

    @Test
    fun unfinishedInputIsStillANumber() {
        assertEquals(0.0, ZakatNumbers.parse(""))
        assertEquals(12.0, ZakatNumbers.parse("12,"))
        assertEquals(12.5, ZakatNumbers.parse("12,5"))
        assertEquals(0, ZakatNumbers.parseCount(""))
    }

    @Test
    fun moneyShowsCentsOnlyWhenThereAreAny() {
        assertEquals("131", ZakatNumbers.money(13_100))
        assertEquals("62,50", ZakatNumbers.money(6_250))
        assertEquals("16${nbsp}750,05", ZakatNumbers.money(1_675_005))
        assertEquals("1${nbsp}234${nbsp}567", ZakatNumbers.money(123_456_700))
        assertEquals("0", ZakatNumbers.money(0))
    }

    @Test
    fun decimalsDropTrailingZeros() {
        assertEquals("9,6", ZakatNumbers.decimal(9.6))
        assertEquals("72", ZakatNumbers.decimal(72.0))
        assertEquals("197,06", ZakatNumbers.decimal(197.056))
        assertEquals("1${nbsp}200,05", ZakatNumbers.decimal(1200.05))
    }

    @Test
    fun numbersStayWithTheirSignAndUnit() {
        assertEquals("(№${nbsp}644) təxminən 2,4${nbsp}kq", ZakatNumbers.keepTogether("(№ 644) təxminən 2,4 kq"))
        assertEquals("4${nbsp}hiqqə və ya 5${nbsp}bint ləbun", ZakatNumbers.keepTogether("4 hiqqə və ya 5 bint ləbun"))
        assertEquals("Zəkat yoxdur", ZakatNumbers.keepTogether("Zəkat yoxdur"))
    }

    @Test
    fun groupingMatchesTheCursorOffsets() {
        assertEquals("1${nbsp}234${nbsp}567,891", ZakatNumbers.group("1234567,891"))
        assertEquals("123", ZakatNumbers.group("123"))
        assertEquals("", ZakatNumbers.group(""))

        val raw = "1234567,89"
        val grouped = ZakatNumbers.group(raw)
        for (offset in 0 until raw.length) {
            // Rəqəmin öz yeri: kursor ondan əvvəl neçə ayırıcı varsa, o qədər sürüşür.
            val shown = offset + ZakatNumbers.groupsBefore(raw, offset + 1)
            assertEquals(raw[offset], grouped[shown], "ofset $offset")
        }
        assertEquals(grouped.length, raw.length + ZakatNumbers.groupsBefore(raw, raw.length))
    }
}
