package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.ui.graphics.Color
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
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
}
