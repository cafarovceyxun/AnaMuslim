package com.cafarovceyxun.anamuslim.utils.zakat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MetalRatesTest {

    /** Mərkəzi Bankın 29.12.2026 bülletenindən parça — boş sətirlər və «100 rubl» nominalı orada olduğu kimidir. */
    private val bulletin = """
        <?xml version="1.0" encoding="UTF-8"?>
        <ValCurs Date="29.12.2026" Name="AZN məzənnələri" Description="…">
            <ValType Type="Bank metalları">
                <Valute Code="XAG"><Nominal>1 t.u.</Nominal><Name>Gümüş</Name><Value>72.2084</Value></Valute>
                <Valute Code="XAU"><Nominal>1 t.u.</Nominal><Name>Qızıl</Name><Value>6129.129</Value></Valute>
            </ValType>
            <ValType Type="Xarici valyutalar">
                                <Valute Code="USD">


                            <Nominal>1</Nominal>

                            <Name>1 ABŞ dolları</Name>

                        <Value>1.7</Value>
                    </Valute>
                <Valute Code="RUB"><Nominal>100</Nominal><Name>100 Rusiya rublu</Name><Value>2.0738</Value></Valute>
            </ValType>
        </ValCurs>
    """.trimIndent()

    @Test
    fun ouncePriceBecomesGramPrice() {
        val rates = assertNotNull(MetalRates.parse(bulletin))
        assertEquals("29.12.2026", rates.date)

        val manat = assertNotNull(rates.pricesIn(ZakatCurrency.AZN))
        assertEquals(2.32155, manat.silver, 1e-4)
        assertEquals(197.0560, manat.gold, 1e-3)
    }

    @Test
    fun otherCurrenciesUseTheirNominal() {
        val rates = assertNotNull(MetalRates.parse(bulletin))
        assertEquals(2.32155 / 1.7, rates.pricesIn(ZakatCurrency.USD)!!.silver, 1e-4)
        assertEquals(2.32155 / 0.020738, rates.pricesIn(ZakatCurrency.RUB)!!.silver, 1e-2)
        assertNull(rates.pricesIn(ZakatCurrency.TRY)) // bülletendə yoxdur
    }

    @Test
    fun anythingElseIsNotABulletin() {
        assertNull(MetalRates.parse("<html><body>503</body></html>"))
        assertNull(MetalRates.parse("<ValCurs Date=\"29.12.2026\"></ValCurs>"))
        assertNull(MetalRates.parse(""))
    }

    @Test
    fun aBulletinGetsOldAfterTwoWeeks() {
        val rates = MetalRates(date = "18.03.2026", silverOunce = 1.0, goldOunce = 1.0)
        assertFalse(rates.isOld("2026-03-30")) // Novruz tətili
        assertFalse(rates.isOld("2026-04-01"))
        assertTrue(rates.isOld("2026-04-02"))
    }
}
