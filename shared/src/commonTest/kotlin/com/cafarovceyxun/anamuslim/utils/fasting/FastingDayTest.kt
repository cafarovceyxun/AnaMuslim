package com.cafarovceyxun.anamuslim.utils.fasting

import com.cafarovceyxun.anamuslim.utils.IsoDate
import com.cafarovceyxun.anamuslim.utils.prayer.Fx
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import com.cafarovceyxun.anamuslim.utils.supabase.LunarAnnouncement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FastingDayTest {

    /** 2027-02-08 — 1 Ramazan sayılan sadə təqvim: aylar növbə ilə 30 və 29 gündür. */
    private fun dateOf(iso: String): LunarDate {
        var left = (IsoDate.toEpochDay(iso)!! - IsoDate.toEpochDay("2027-02-08")!!).toInt()
        var month = 9
        var year = 1448
        fun length(m: Int) = if (m % 2 == 1) 30 else 29
        while (left < 0) {
            month = if (month == 1) 12.also { year-- } else month - 1
            left += length(month)
        }
        while (left >= length(month)) {
            left -= length(month)
            month = if (month == 12) 1.also { year++ } else month + 1
        }
        return LunarDate(left + 1, month, year)
    }

    private fun rulings(iso: String) = FastingDay.rulings(iso, ::dateOf)

    private fun isoOf(day: Int, month: Int): String =
        generateSequence("2027-02-08") { IsoDate.plusDays(it, 1) }
            .first { dateOf(it).day == day && dateOf(it).month == month }

    @Test
    fun ramadanIsObligatoryEvenOnFriday() {
        assertEquals(LunarDate(5, 9, 1448), dateOf("2027-02-12"))
        assertEquals(IsoDate.FRIDAY, IsoDate.dayOfWeek("2027-02-12"))
        assertEquals(listOf(FastingRuling.RAMADAN), rulings("2027-02-12"))
    }

    @Test
    fun festivalsAreClosed() {
        assertEquals(listOf(FastingRuling.EID_FITR), rulings(isoOf(1, 10)))
        assertEquals(listOf(FastingRuling.EID_ADHA), rulings(isoOf(10, 12)))
        (11..13).forEach { assertEquals(listOf(FastingRuling.TASHRIQ), rulings(isoOf(it, 12))) }
        assertFalse(rulings(isoOf(14, 12)).any { it.isClosed })
    }

    @Test
    fun lastTwoDaysBeforeRamadan() {
        assertEquals(listOf(FastingRuling.BEFORE_RAMADAN), rulings("2027-02-07"))
        assertEquals(listOf(FastingRuling.BEFORE_RAMADAN), rulings("2027-02-06"))
        // 27 Şaban cümədir: xəbərdarlıq əvvəl, ayın öz sözü sonra.
        assertEquals(listOf(FastingRuling.FRIDAY, FastingRuling.SHABAN), rulings("2027-02-05"))
    }

    @Test
    fun specialVoluntaryDays() {
        assertTrue(FastingRuling.ARAFAH in rulings(isoOf(9, 12)))
        assertTrue(FastingRuling.ASHURA_NINTH in rulings(isoOf(9, 1)))
        assertTrue(FastingRuling.ASHURA in rulings(isoOf(10, 1)))
    }

    @Test
    fun unknownLunarDateStillKnowsFriday() {
        assertEquals(listOf(FastingRuling.FRIDAY), FastingDay.rulings("2027-02-12") { null })
        assertEquals(listOf(FastingRuling.OPEN), FastingDay.rulings("2027-02-11") { null })
        assertNull(FastingDay.daysUntilRamadan("2027-02-11") { null })
    }

    @Test
    fun countsDaysUntilRamadan() {
        assertEquals(1, FastingDay.daysUntilRamadan("2027-02-07", ::dateOf))
        assertNull(FastingDay.daysUntilRamadan("2027-02-08", ::dateOf))
        assertNotNull(FastingDay.daysUntilRamadan(isoOf(1, 10), ::dateOf))
    }

    @Test
    fun announcedThirtiethDayIsStillRamadan() {
        // Platforma ayı 29 gün sayır, admin 30 elan edib: 30-cu gün bayram kimi görünməməlidir.
        val announced = listOf(
            LunarAnnouncement(id = 1, hijri_year = 1448, hijri_month = 9, start_date = "2027-02-08", length_days = 30),
        )
        val platform = { _: Long -> Triple(1, 10, 1448) }
        fun date(iso: String) = FastingDay.lunarDate(iso, 0, announced, platform)

        assertEquals(LunarDate(30, 9, 1448), date("2027-03-09"))
        assertEquals(LunarDate(1, 10, 1448), date("2027-03-10"))
        assertEquals(LunarDate(29, 10, 1448), date("2027-04-07"))
        // Elan köhnələndə yenə platformanın təqvimi işləyir.
        assertEquals(LunarDate(1, 10, 1448), date("2027-06-01"))
        // Elandan əvvəlki gün də platformanındır.
        assertEquals(LunarDate(1, 10, 1448), date("2027-02-07"))
    }

    @Test
    fun announcedLastMonthRollsIntoTheNewYear() {
        val announced = listOf(
            LunarAnnouncement(id = 1, hijri_year = 1448, hijri_month = 12, start_date = "2027-05-08", length_days = 29),
        )
        assertEquals(LunarDate(1, 1, 1449), FastingDay.lunarDate("2027-06-06", 0, announced) { null })
    }

    @Test
    fun windowRunsFromSunsetToSunset() {
        // Bakı, UTC+4: saxta qurşaq ki, nəticə maşının saatından asılı olmasın.
        val localDate = { millis: Long -> IsoDate.fromEpochDay(PrayerDay.floorDiv(millis + 4 * 3_600_000L, Fx.MILLIS_PER_DAY)) }
        val midnight = IsoDate.toEpochDay("2027-02-10")!! * Fx.MILLIS_PER_DAY - 4 * 3_600_000L
        fun at(hour: Int) = midnight + hour * 3_600_000L
        fun window(hour: Int) = assertNotNull(FastingDay.windowAt(at(hour), Fx.BAKU, Fx.DEFAULT, localDate))

        val noon = window(12)
        assertEquals("2027-02-10", noon.dateIso)
        assertTrue(noon.isFastingAt(at(12)))
        assertEquals(noon.maghrib.atMillis - at(12), noon.remainingAt(at(12)))

        val beforeDawn = window(3)
        assertEquals("2027-02-10", beforeDawn.dateIso)
        assertFalse(beforeDawn.isFastingAt(at(3)))
        assertEquals(beforeDawn.fajr.atMillis - at(3), beforeDawn.remainingAt(at(3)))

        val evening = window(21)
        assertEquals("2027-02-11", evening.dateIso)
        assertEquals(noon.maghrib.atMillis, evening.nightStart)
        assertTrue(evening.fractionAt(at(21)) in 0f..0.5f)
    }
}
