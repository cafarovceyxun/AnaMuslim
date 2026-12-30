package com.cafarovceyxun.anamuslim.utils.prayer

import com.cafarovceyxun.anamuslim.utils.IsoDate
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.hijriDate
import com.cafarovceyxun.anamuslim.utils.supabase.LunarAnnouncement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Qəməri ay sərhədləri platformanın öz təqvimindən gəlir, ona görə testlər **konkret tarixə** deyil,
 * ayın strukturuna baxır: uzunluq, ardıcıllıq və qonşu aylara keçid. Belə olanda test həm Android
 * `HijrahDate`, həm də iOS `NSCalendar` altında eyni cür mənalıdır.
 */
class LunarMonthTest {

    private val now = currentEpochMillis()

    /** Platforma çevirməni dəstəkləmirsə (Android API < 26) bütün testlər mənasızdır. */
    private val supported = hijriDate(now) != null

    @Test
    fun monthHasTwentyNineOrThirtyConsecutiveDays() {
        if (!supported) return

        val span = assertNotNull(LunarMonth.spanContaining(now, offsetDays = 0), "cari ay tapılmalıdır")
        assertTrue(span.days.size in 29..30, "qəməri ay 29 və ya 30 gündür: ${span.days.size}")

        span.days.zipWithNext().forEach { (a, b) ->
            val gap = b - a
            // Yay vaxtı keçidində fərq 23 və ya 25 saat ola bilər — günorta lövbəri buna görədir.
            assertTrue(gap in 82_800_000L..90_000_000L, "günlər ardıcıl olmalıdır: $gap")
        }
    }

    @Test
    fun everyDayBelongsToTheSameLunarMonth() {
        if (!supported) return

        val span = LunarMonth.spanContaining(now, offsetDays = 0) ?: return

        span.days.forEach { atMillis ->
            val (_, month, year) = hijriDate(atMillis) ?: return@forEach
            assertEquals(span.month, month)
            assertEquals(span.year, year)
        }
    }

    @Test
    fun steppingBackAndForwardReturnsToTheSameMonth() {
        if (!supported) return

        val span = LunarMonth.spanContaining(now, offsetDays = 0) ?: return
        val next = LunarMonth.spanContaining(span.nextAnchor, offsetDays = 0) ?: return
        val back = LunarMonth.spanContaining(next.previousAnchor, offsetDays = 0) ?: return

        assertTrue(next.month != span.month || next.year != span.year, "növbəti ay fərqli olmalıdır")
        assertEquals(span.month, back.month)
        assertEquals(span.year, back.year)
    }

    /** Düzəliş ayı bütövlükdə sürüşdürür — bir günün içində qalıb ay sərhədini pozmur. */
    @Test
    fun offsetShiftsTheWholeMonthWindow() {
        if (!supported) return

        val plain = LunarMonth.spanContaining(now, offsetDays = 0) ?: return
        val shifted = LunarMonth.spanContaining(now, offsetDays = -2) ?: return

        assertTrue(shifted.days.size in 29..30)
        assertTrue(
            shifted.days.first() != plain.days.first() || shifted.month != plain.month,
            "iki günlük düzəliş pəncərəni tərpətməlidir",
        )
    }

    /**
     * Haram aylar: Məhərrəm, Rəcəb, Zülqəədə, Zülhiccə — qalan səkkizi yox.
     *
     * Siyahı ardıcıl olmadığı üçün (Rəcəb tək durur) səhvən aralığa çevrilməsi asandır; bu test
     * məhz onu tutur.
     */
    @Test
    fun sacredMonthsAreTheFourNamedOnes() {
        val sacred = (1..12).filter { LunarMonth.isSacred(it) }

        assertEquals(listOf(1, 7, 11, 12), sacred)
        assertEquals(4, LunarMonth.SACRED_MONTHS.size)
    }


    @Test
    fun ownOffsetMovesTheAnnouncedMonthToo() {
        val announced = listOf(
            LunarAnnouncement(id = 1, hijri_year = 1448, hijri_month = 9, start_date = "2027-02-08", length_days = 30),
        )
        fun firstDay(own: Int) = LunarCalendar.monthAt(
            LunarCalendar.noonMillisOf(IsoDate.toEpochDay("2027-02-20")!!)!!,
            Fx.settings().copy(lunarOffsetDays = own),
            announced,
        )!!.let { it.month to PrayerDay.localDateOfDevice(it.days.first()) }

        assertEquals(9 to "2027-02-08", firstDay(0))
        assertEquals(9 to "2027-02-07", firstDay(1))
        assertEquals(9 to "2027-02-10", firstDay(-2))
    }

    @Test
    fun aWeekAcrossTwoMonthsReadsEachDayFromItsOwnMonth() {
        val announced = listOf(
            LunarAnnouncement(id = 2, hijri_year = 1448, hijri_month = 10, start_date = "2027-03-10", length_days = 29),
            LunarAnnouncement(id = 1, hijri_year = 1448, hijri_month = 9, start_date = "2027-02-08", length_days = 30),
        )
        val week = LunarCalendar.weekAt(
            LunarCalendar.noonMillisOf(IsoDate.toEpochDay("2027-03-11")!!)!!,
            Fx.settings(),
            announced,
        )

        assertEquals("2027-03-08", week.first().first)
        assertEquals(listOf(29, 30, 1, 2, 3, 4, 5), week.map { it.second })
    }
}
