package com.cafarovceyxun.anamuslim.utils.prayer

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SunDirectionTest {
    private val baku = GeoPoint(40.4093, 49.8671)

    /** Səhnələrin günəşi ilə namaz cədvəli eyni astronomiyadan danışmalıdır. */
    @Test
    fun `the sun is where the prayer times say it is`() {
        listOf("2026-12-15", "2026-06-21", "2026-03-20").forEach { date ->
            val day = assertNotNull(PrayerTimes.calculate(date, baku, PrayerParams()))
            fun at(prayer: Prayer) = sunDirection(day.times.single { it.prayer == prayer }.atMillis, baku)

            assertTrue(abs(at(Prayer.SUNRISE).altitudeDeg) < 2.5, "$date ${at(Prayer.SUNRISE)}")
            assertTrue(at(Prayer.SUNRISE).east > 0.7)
            assertTrue(at(Prayer.MAGHRIB).east < -0.7)
            assertTrue(abs(at(Prayer.DHUHR).east) < 0.06, "$date ${at(Prayer.DHUHR)}")
            assertTrue(at(Prayer.DHUHR).north < 0)
            assertTrue(at(Prayer.ASR).altitudeDeg in 5.0..60.0)
            assertTrue(at(Prayer.ISHA).altitudeDeg < -8)
        }
    }

    @Test
    fun `the subsolar point stays between the tropics`() {
        repeat(24) { month ->
            val point = subsolarPoint(1_780_000_000_000L + month * 15L * 86_400_000L)
            assertTrue(point.isValid && abs(point.latitude) < 23.5, "$point")
        }
    }
}
