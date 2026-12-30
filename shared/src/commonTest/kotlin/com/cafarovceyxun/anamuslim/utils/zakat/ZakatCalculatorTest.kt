package com.cafarovceyxun.anamuslim.utils.zakat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Sərhədlər № 639–644, 650, 672–673 hədislərindəndir. */
class ZakatCalculatorTest {

    /** Bir qram gümüş 2 manat: hədd 595 q × 2 = 1190 manat. */
    private val prices = MetalPrices(silver = 2.0, gold = 200.0)

    @Test
    fun silverNisabIsTwoHundredDirhams() {
        assertEquals(200, ZakatMeasures.SILVER_NISAB_DIRHAMS)
        assertEquals(595.0, ZakatMeasures.SILVER_NISAB_GRAMS, 1e-9)
        assertEquals(119_000, ZakatCalculator.nisab(prices))
    }

    @Test
    fun oneHundredNinetyDirhamsOweNothing() {
        val silver = Wealth(silver = listOf(MetalLot(190 * ZakatMeasures.DIRHAM_GRAMS, 1000)))
        val result = ZakatCalculator.wealth(silver, prices)!!
        assertFalse(result.reached)
        assertEquals(0, result.due)
        assertEquals(result.nisab - result.total, result.shortage)
    }

    @Test
    fun exactlyTwoHundredDirhamsOweAFortieth() {
        val silver = Wealth(silver = listOf(MetalLot(200 * ZakatMeasures.DIRHAM_GRAMS, 1000)))
        val result = ZakatCalculator.wealth(silver, prices)!!
        assertTrue(result.reached)
        assertEquals(119_000 / 40, result.due) // 5 dirhəm
        assertEquals(0, result.shortage)
    }

    @Test
    fun allKindsAreAddedTogetherByValue() {
        val wealth = Wealth(
            cash = 500.0,
            silver = listOf(MetalLot(100.0, 925)),                       // 92,5 q → 185
            gold = listOf(MetalLot(10.0, 585), MetalLot(4.0, 750)),      // 5,85 q + 3 q → 1770
            goods = 45.0,
        )
        val result = ZakatCalculator.wealth(wealth, prices)!!
        assertEquals(250_000, result.total)
        assertEquals(6_250, result.due)
    }

    @Test
    fun shareIsNeverRoundedDown() {
        assertEquals(2_976, ZakatCalculator.wealth(Wealth(cash = 1190.01), prices)!!.due) // 29,75025 → 29,76
        assertEquals(34, ZakatCalculator.treasure(1.66)) // 0,332 → 0,34
    }

    @Test
    fun withoutPriceThereIsNoAnswer() {
        assertNull(ZakatCalculator.wealth(Wealth(cash = 5000.0), MetalPrices(0.0, 200.0)))
        assertNull(ZakatCalculator.wealth(Wealth(gold = listOf(MetalLot(10.0, 585))), MetalPrices(2.0, 0.0)))
        // Qızıl yazılmayıbsa onun qiyməti lazım deyil.
        assertEquals(12_500, ZakatCalculator.wealth(Wealth(cash = 5000.0), MetalPrices(2.0, 0.0))!!.due)
    }

    @Test
    fun treasureIsOneFifthWithoutThreshold() {
        assertEquals(10_000, ZakatCalculator.treasure(500.0))
        assertEquals(0, ZakatCalculator.treasure(0.0))
    }

    @Test
    fun cropsStartAtFiveWasqs() {
        assertFalse(ZakatCalculator.crops(719.9, Watering.NATURAL).reached)
        assertEquals(72.0, ZakatCalculator.crops(720.0, Watering.NATURAL).dueKg, 1e-9)
        assertEquals(36.0, ZakatCalculator.crops(720.0, Watering.IRRIGATED).dueKg, 1e-9)
    }

    @Test
    fun sheepBracketsFollowTheHadith() {
        val expected = mapOf(
            0 to 0, 39 to 0, 40 to 1, 120 to 1, 121 to 2, 200 to 2, 201 to 3, 300 to 3, 301 to 3, 399 to 3, 400 to 4, 1050 to 10,
        )
        expected.forEach { (count, sheep) -> assertEquals(sheep, ZakatCalculator.sheep(count), "$count baş") }
    }

    @Test
    fun camelBracketsFollowTheHadith() {
        assertFalse(ZakatCalculator.camels(4).isDue)
        mapOf(5 to 1, 9 to 1, 10 to 2, 14 to 2, 15 to 3, 19 to 3, 20 to 4, 24 to 4).forEach { (count, sheep) ->
            assertEquals(CamelZakat(sheep = sheep), ZakatCalculator.camels(count), "$count baş")
        }
        val camels = mapOf(
            25 to (CamelAge.BINT_MAKHAD to 1), 35 to (CamelAge.BINT_MAKHAD to 1),
            36 to (CamelAge.BINT_LABUN to 1), 45 to (CamelAge.BINT_LABUN to 1),
            46 to (CamelAge.HIQQAH to 1), 60 to (CamelAge.HIQQAH to 1),
            61 to (CamelAge.JADHAAH to 1), 75 to (CamelAge.JADHAAH to 1),
            76 to (CamelAge.BINT_LABUN to 2), 90 to (CamelAge.BINT_LABUN to 2),
            91 to (CamelAge.HIQQAH to 2), 120 to (CamelAge.HIQQAH to 2),
            121 to (CamelAge.BINT_LABUN to 3), 129 to (CamelAge.BINT_LABUN to 3),
            150 to (CamelAge.HIQQAH to 3), 160 to (CamelAge.BINT_LABUN to 4),
        )
        camels.forEach { (count, due) ->
            assertEquals(listOf(mapOf(due)), ZakatCalculator.camels(count).options, "$count baş")
        }
    }

    @Test
    fun aboveOneHundredTwentyEveryTenIsCoveredByFortiesAndFifties() {
        val twoWays = ZakatCalculator.camels(200).options
        assertEquals(listOf(mapOf(CamelAge.HIQQAH to 4), mapOf(CamelAge.BINT_LABUN to 5)), twoWays)
        assertEquals(
            listOf(mapOf(CamelAge.BINT_LABUN to 2, CamelAge.HIQQAH to 1)),
            ZakatCalculator.camels(130).options,
        )

        for (count in 121..1000) {
            val options = ZakatCalculator.camels(count).options
            assertTrue(options.isNotEmpty(), "$count baş")
            options.forEach { option ->
                val covered = (option[CamelAge.BINT_LABUN] ?: 0) * 40 + (option[CamelAge.HIQQAH] ?: 0) * 50
                assertEquals(count / 10 * 10, covered, "$count baş")
            }
        }
    }

    @Test
    fun fitrIsOneSaPerPerson() {
        assertEquals(9.6, ZakatCalculator.fitrKg(4), 1e-9)
    }
}
