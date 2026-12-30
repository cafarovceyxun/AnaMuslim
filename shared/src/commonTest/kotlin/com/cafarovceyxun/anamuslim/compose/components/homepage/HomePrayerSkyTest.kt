package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.ui.graphics.Color
import com.cafarovceyxun.anamuslim.utils.IsoDate
import com.cafarovceyxun.anamuslim.utils.prayer.DayMarks
import com.cafarovceyxun.anamuslim.utils.prayer.GeoPoint
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerParams
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerTimes
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomePrayerSkyTest {
    private val minute = 60_000L
    private val sunrise = 1_000_000_000_000L
    private val sunset = sunrise + 557 * minute

    @Test
    fun `sunrise and sunset sit on the horizon and noon on top`() {
        assertEquals(0f, sunTurn(sunrise, sunrise, sunset))
        assertEquals(0.25f, sunTurn((sunrise + sunset) / 2, sunrise, sunset), 0.001f)
        assertEquals(0.5f, sunTurn(sunset, sunrise, sunset), 0.001f)
    }

    @Test
    fun `the night is below the horizon on both sides of midnight`() {
        val isha = sunTurn(sunset + 65 * minute, sunrise, sunset)
        val fajrBeforeSunrise = sunTurn(sunrise - 65 * minute, sunrise, sunset)

        assertTrue(isha in 0.5f..0.6f, "isha $isha")
        assertTrue(fajrBeforeSunrise in 0.9f..1f, "fajr $fajrBeforeSunrise")
    }

    @Test
    fun `the glow of sunrise gives way to the day sky`() {
        assertEquals(Prayer.SUNRISE, skyPhase(Prayer.SUNRISE, 0.02f))
        assertEquals(Prayer.DHUHR, skyPhase(Prayer.SUNRISE, 0.15f))
        assertEquals(Prayer.ISHA, skyPhase(null, 0.8f))
    }

    @Test
    fun `white text stays readable on every sky`() {
        val themes = listOf(Color(0xFF006E45), Color(0xFF9C3B33), Color(0xFF6B5A00), Color(0xFF555555))

        Prayer.entries.forEach { phase ->
            themes.forEach { theme ->
                skyColors(phase, theme).forEach { color ->
                    val ratio = contrast(Color.White, color)
                    assertTrue(ratio >= 4.5f, "$phase: $ratio")
                }
            }
        }
    }

    /** Bakıda qış/yay, Moskvada yay (işa ilə gecə yarısı yan-yana) və ekvator — dar və enli kartda. */
    @Test
    fun `labels around the circle never cover each other`() {
        val places = listOf(GeoPoint(40.4, 49.87), GeoPoint(55.75, 37.6), GeoPoint(59.9, 30.3), GeoPoint(0.0, 20.0))

        for (place in places) for (day in 0..364 step 13) for (halfWidth in listOf(165f, 190f, 230f)) {
            val date = IsoDate.plusDays("2026-01-01", day)!!
            val times = PrayerTimes.calculate(date, place, PrayerParams())!!
            val rise = times[Prayer.SUNRISE]!!.atMillis
            val set = times[Prayer.MAGHRIB]!!.atMillis
            val marks = DayMarks.calculate(date, place, PrayerParams())
            val turns = (times.times.map { it.atMillis } + marks.map { it.atMillis }).map { sunTurn(it, rise, set) }
            val sizes = times.times.map { 58f to 50f } + marks.map { 66f to 27f }

            val boxes = placeSunLabels(turns, sizes, radius = 60f, gap = 9f, spacing = 6f, halfWidth = halfWidth)

            boxes.forEach {
                val x = (abs(it.x) - it.width / 2f).coerceAtLeast(0f)
                val y = (abs(it.y) - it.height / 2f).coerceAtLeast(0f)
                assertTrue(x * x + y * y >= 59f * 59f, "$place $date en=$halfWidth: ad halqanın üstündədir")
            }
            for (i in boxes.indices) for (k in i + 1 until boxes.size) {
                val a = boxes[i]
                val b = boxes[k]
                val apart = abs(a.x - b.x) >= (a.width + b.width) / 2f - 2f ||
                    abs(a.y - b.y) >= (a.height + b.height) / 2f - 2f
                assertTrue(apart, "$place $date en=$halfWidth: $i və $k")
            }
        }
    }
}
