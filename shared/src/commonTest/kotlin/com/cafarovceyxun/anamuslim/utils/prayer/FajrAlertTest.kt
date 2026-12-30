package com.cafarovceyxun.anamuslim.utils.prayer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FajrAlertTest {

    private val minute = 60_000L
    private val hour = 60 * minute
    private val date = "2026-12-30"
    private val fajr = Fx.times(date, Fx.BAKU)[Prayer.FAJR]!!.atMillis
    private val both = FajrAlert.entries.toSet()

    @Test
    fun alertsRingBeforeFajrWithoutPrayerNotifications() {
        val settings = Fx.settings(enabled = false, fajrAlerts = both)
        val refs = PrayerNotificationPlan.upcoming(settings, fajr - 3 * hour, limit = 4).take(2)

        assertEquals(listOf(FajrAlert.TAHAJJUD, FajrAlert.FAJR_NEAR), refs.map { it.fajrAlert })
        assertEquals(listOf(fajr - 60 * minute, fajr - 15 * minute), refs.map { it.atMillis })
        assertEquals("$date#ALERT_TAHAJJUD#60", refs.first().key)
    }

    @Test
    fun movingTheAlertLaterRingsAgainTheSameNight() {
        val delivered = setOf(PrayerNotificationPlan.keyOf(date, FajrAlert.TAHAJJUD, 60))
        val settings = Fx.settings(
            enabled = false,
            fajrAlerts = setOf(FajrAlert.TAHAJJUD),
            fajrAlertMinutes = mapOf(FajrAlert.TAHAJJUD to 30),
        )

        assertEquals(
            fajr - 30 * minute,
            PrayerNotificationPlan.upcoming(settings, fajr - 50 * minute, 1, delivered).single().atMillis,
        )
    }

    @Test
    fun movingTheAlertEarlierIsNotAMissedAlert() {
        val delivered = setOf(PrayerNotificationPlan.keyOf(date, FajrAlert.TAHAJJUD, 60))
        val settings = Fx.settings(
            enabled = false,
            fajrAlerts = setOf(FajrAlert.TAHAJJUD),
            fajrAlertMinutes = mapOf(FajrAlert.TAHAJJUD to 70),
        )

        assertTrue(PrayerNotificationPlan.due(settings, fajr - 50 * minute, hour, delivered).isEmpty())
    }

    @Test
    fun aLateAlertIsShownOnlyUntilFajr() {
        val settings = Fx.settings(enabled = false, fajrAlerts = both)

        assertEquals(
            listOf(FajrAlert.TAHAJJUD, FajrAlert.FAJR_NEAR),
            PrayerNotificationPlan.due(settings, fajr - 5 * minute, hour).map { it.fajrAlert },
        )
        assertTrue(PrayerNotificationPlan.due(settings, fajr, hour).isEmpty())
    }

    @Test
    fun theSameMinuteIsNotAnnouncedTwice() {
        fun leads(minutes: Int) = PrayerNotificationPlan.upcoming(
            Fx.settings(
                reminderMinutes = mapOf(Prayer.FAJR to minutes),
                fajrAlerts = setOf(FajrAlert.FAJR_NEAR),
            ),
            fajr - hour,
            limit = 8,
        ).filter { it.prayer == Prayer.FAJR && it.offsetMinutes > 0 && it.dateIso == date }

        assertEquals(listOf(FajrAlert.FAJR_NEAR), leads(15).map { it.fajrAlert })
        assertEquals(2, leads(30).size)
    }

    @Test
    fun alertsCountTowardsTheDailyBudget() {
        assertEquals(5 + 2, Fx.settings(fajrAlerts = both).notificationsPerDay)
    }
}
