package com.cafarovceyxun.anamuslim.utils.prayer

import com.cafarovceyxun.anamuslim.utils.IsoDate
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DayMarksTest {

    private val minute = 60_000L
    private val hour = 60 * minute
    private val dates = listOf("2026-03-29", "2026-06-21", "2026-10-25", "2026-12-30")

    private fun List<DayMarkTime>.at(mark: DayMark): Long =
        assertNotNull(firstOrNull { it.mark == mark }, "$mark yoxdur").atMillis

    @Test
    fun nightIsSplitBetweenMaghribAndTheNextFajr() {
        for (point in listOf(Fx.BAKU, Fx.PARIS, Fx.JAKARTA, Fx.SYDNEY)) for (date in dates) {
            val maghrib = Fx.times(date, point)[Prayer.MAGHRIB]!!.atMillis
            val fajr = Fx.times(IsoDate.plusDays(date, 1)!!, point)[Prayer.FAJR]!!.atMillis
            val marks = DayMarks.calculate(date, point, Fx.DEFAULT)

            val half = marks.at(DayMark.MIDNIGHT)
            val third = marks.at(DayMark.LAST_THIRD)

            assertTrue(abs((half - maghrib) - (fajr - half)) <= minute, "$date yarı")
            assertTrue(abs((third - maghrib) - 2 * (fajr - third)) <= 3 * minute, "$date üçdə bir")
        }
    }

    @Test
    fun duhaFollowsSunriseByTheChosenMinutes() {
        val sunrise = Fx.times("2026-12-30", Fx.BAKU)[Prayer.SUNRISE]!!.atMillis

        assertEquals(
            sunrise + 20 * minute,
            DayMarks.calculate("2026-12-30", Fx.BAKU, Fx.DEFAULT, 20).at(DayMark.DUHA),
        )
    }

    @Test
    fun userOffsetsMoveTheNight() {
        val shifted = Fx.DEFAULT.copy(offsetMinutes = mapOf(Prayer.FAJR to 10))
        val base = DayMarks.calculate("2026-12-30", Fx.BAKU, Fx.DEFAULT).at(DayMark.MIDNIGHT)

        assertEquals(base + 5 * minute, DayMarks.calculate("2026-12-30", Fx.BAKU, shifted).at(DayMark.MIDNIGHT))
    }

    @Test
    fun nightStaysOrderedEverywhereIncludingTheDateLine() {
        val points = listOf(
            Fx.MOSCOW, Fx.ST_PETERSBURG, Fx.MURMANSK, Fx.EQUATOR,
            GeoPoint(-18.1, 178.4), GeoPoint(-13.8, -171.8), GeoPoint(52.0, 179.9), GeoPoint(52.0, -179.9),
        )
        for (point in points) for (day in 0..364 step 7) {
            val date = IsoDate.plusDays("2026-01-01", day)!!
            val maghrib = Fx.times(date, point)[Prayer.MAGHRIB]!!.atMillis
            val marks = DayMarks.calculate(date, point, Fx.DEFAULT)

            assertTrue(
                maghrib < marks.at(DayMark.MIDNIGHT) && marks.at(DayMark.MIDNIGHT) < marks.at(DayMark.LAST_THIRD),
                "$point $date",
            )
            assertTrue(marks.at(DayMark.LAST_THIRD) - maghrib < 20 * hour, "$point $date")
        }
    }

    @Test
    fun beforeFajrTheCurrentNightIsShownAndAfterItTheComingOne() {
        val today = Fx.times("2026-12-30", Fx.BAKU)
        val fajr = today[Prayer.FAJR]!!.atMillis

        val during = DayMarks.around(fajr - hour, Fx.BAKU, Fx.DEFAULT, today = today)
        val after = DayMarks.around(fajr + hour, Fx.BAKU, Fx.DEFAULT, today = today)

        assertEquals(DayMarks.calculate("2026-12-29", Fx.BAKU, Fx.DEFAULT).at(DayMark.LAST_THIRD), during.at(DayMark.LAST_THIRD))
        assertEquals(DayMarks.calculate("2026-12-30", Fx.BAKU, Fx.DEFAULT).at(DayMark.LAST_THIRD), after.at(DayMark.LAST_THIRD))
    }

    @Test
    fun marksArePlannedWithoutPrayerNotifications() {
        val now = Fx.times("2026-12-30", Fx.BAKU)[Prayer.DHUHR]!!.atMillis
        val settings = Fx.settings(enabled = false, dayMarks = DayMark.entries.toSet())
        val refs = PrayerNotificationPlan.upcoming(settings, now, limit = 9)

        assertEquals(9, refs.size)
        assertEquals(listOf(DayMark.MIDNIGHT, DayMark.LAST_THIRD, DayMark.DUHA), refs.take(3).map { it.dayMark })
        assertEquals("2026-12-30#MARK_MIDNIGHT", refs.first().key)
        assertEquals(refs.size, refs.map { it.key }.toSet().size)
        assertTrue(PrayerNotificationPlan.upcoming(settings, now, 9, setOf(refs[0].key)).none { it.key == refs[0].key })
    }

    @Test
    fun aMissedMarkIsStillDue() {
        val midnight = DayMarks.calculate("2026-12-30", Fx.BAKU, Fx.DEFAULT).at(DayMark.MIDNIGHT)
        val settings = Fx.settings(enabled = false, dayMarks = setOf(DayMark.MIDNIGHT))

        assertEquals(
            listOf("2026-12-30#MARK_MIDNIGHT"),
            PrayerNotificationPlan.due(settings, midnight + 5 * minute, hour).map { it.key },
        )
    }

    @Test
    fun marksCountTowardsTheDailyBudget() {
        assertEquals(5 + 2, Fx.settings(dayMarks = setOf(DayMark.DUHA, DayMark.MIDNIGHT)).notificationsPerDay)
    }

    @Test
    fun hijriDayMovesAtSunsetOnlyWhenAsked() {
        val baku = Fx.fakeLocalDate(4)
        val maghrib = Fx.times("2026-12-30", Fx.BAKU)[Prayer.MAGHRIB]!!.atMillis
        val on = Fx.settings(hijriAtSunset = true)

        assertEquals(0, on.hijriShiftDays(maghrib - minute, baku))
        assertEquals(1, on.hijriShiftDays(maghrib, baku))
        assertEquals(0, on.hijriShiftDays(maghrib + 8 * hour, baku), "00:00-dan sonra mülki gün özü keçir")
        assertEquals(0, Fx.settings().hijriShiftDays(maghrib + hour, baku))
        assertEquals(0, on.copy(point = null).hijriShiftDays(maghrib + hour, baku))
    }
}
