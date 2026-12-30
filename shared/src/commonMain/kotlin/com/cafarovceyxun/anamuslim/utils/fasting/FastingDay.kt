package com.cafarovceyxun.anamuslim.utils.fasting

import com.cafarovceyxun.anamuslim.utils.IsoDate
import com.cafarovceyxun.anamuslim.utils.hijriDate
import com.cafarovceyxun.anamuslim.utils.prayer.GeoPoint
import com.cafarovceyxun.anamuslim.utils.prayer.LunarCalendar
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerParams
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerTime
import com.cafarovceyxun.anamuslim.utils.supabase.LunarAnnouncement

/** Qəməri tarix; [month] 1–12. */
data class LunarDate(val day: Int, val month: Int, val year: Int)

/**
 * Bir gün oruc üçün hansı gündür. Bir günə bir neçəsi düşə bilər (Cümə günü Aşura) — sıra ekrandakı sıradır:
 * qadağa və fərz əvvəldə, könüllü sonda.
 */
enum class FastingRuling {
    /** Fitr günü — 1 Şəvval. */
    EID_FITR,

    /** Ədha günü — 10 Zülhiccə. */
    EID_ADHA,

    /** 11–13 Zülhiccə. */
    TASHRIQ,

    RAMADAN,

    /** Ramazana bir-iki gün qalmış. */
    BEFORE_RAMADAN,

    ASHURA,
    ASHURA_NINTH,
    ARAFAH,

    /** Təkcə tutulmur, yanına bir gün əlavə edilir. */
    FRIDAY,

    /** Rəsulullahın ən çox oruc tutduğu ay. */
    SHABAN,

    /** Ayrıca hökmü olmayan gün. */
    OPEN,
    ;

    /** Bu gün oruc tutulmur. */
    val isClosed: Boolean get() = this == EID_FITR || this == EID_ADHA || this == TASHRIQ || this == BEFORE_RAMADAN
}

/**
 * Bir gecə və ondan sonrakı oruc günü: axşamdan axşama. Oruc [fajr]-dən [maghrib]-ə qədərdir, gecə isə
 * [nightStart]-dan başlayır.
 */
data class FastingWindow(
    /** Oruc gününün yerli tarixi (`yyyy-MM-dd`). */
    val dateIso: String,
    val nightStart: Long,
    val fajr: PrayerTime,
    val maghrib: PrayerTime,
) {
    fun isFastingAt(millis: Long): Boolean = millis >= fajr.atMillis && millis < maghrib.atMillis

    /** Növbəti həddə (gecə Fəcrə, gündüz Məğribə) qalan vaxt. */
    fun remainingAt(millis: Long): Long =
        ((if (millis < fajr.atMillis) fajr.atMillis else maghrib.atMillis) - millis).coerceAtLeast(0)

    /** [millis]-in axşamdan axşama aralıqda yeri, 0..1. */
    fun fractionAt(millis: Long): Float =
        ((millis - nightStart).toDouble() / (maghrib.atMillis - nightStart)).coerceIn(0.0, 1.0).toFloat()
}

/** «Bu gün» kartının hesabı — saf, saat və qurşaq çağırandan gəlir. */
object FastingDay {

    private const val MUHARRAM = 1
    private const val SHABAN = 8
    private const val RAMADAN = 9
    private const val SHAWWAL = 10
    private const val DHUL_HIJJAH = 12

    private const val MILLIS_PER_DAY = 86_400_000L
    private const val LUNAR_YEAR_DAYS = 356

    /**
     * Hazırkı (və ya axşamdan sonra — sabahkı) oruc günü. Yer çox şimaldadırsa Fəcr və ya Məğrib tapılmaya
     * bilər — onda null, kart yalnız günün hökmünü göstərir.
     */
    fun windowAt(
        nowMillis: Long,
        at: GeoPoint,
        params: PrayerParams,
        localDateOf: (Long) -> String = PrayerDay::localDateOfDevice,
    ): FastingWindow? {
        val yesterday = IsoDate.plusDays(localDateOf(nowMillis), -1) ?: return null
        return PrayerDay.forLocalDates(yesterday, count = 3, at = at, params = params, localDateOf = localDateOf)
            .zipWithNext { night, day ->
                FastingWindow(
                    dateIso = day.dateIso,
                    nightStart = night[Prayer.MAGHRIB]?.atMillis ?: return@zipWithNext null,
                    fajr = day[Prayer.FAJR] ?: return@zipWithNext null,
                    maghrib = day[Prayer.MAGHRIB] ?: return@zipWithNext null,
                )
            }
            .firstOrNull { it != null && nowMillis >= it.nightStart && nowMillis < it.maghrib.atMillis }
    }

    /**
     * [dateIso] gününün qəməri tarixi. Adminin elanı varsa ay **ondan** sayılır, platformanın təqvimindən yox:
     * elan 30 gün deyibsə sürüşdürmə ayın 30-cu gününü 1 Şəvval göstərərdi və kart Ramazanın son günündə
     * «oruc tutulmur» yazardı (bax [LunarCalendar.overrideAt]). Elan olunmuş aydan sonrakı ay da ondan sayılır —
     * bayram günü yeni elan gəlməmiş düzgün olsun.
     */
    fun lunarDate(
        dateIso: String,
        offsetDays: Int,
        announcements: List<LunarAnnouncement> = emptyList(),
        hijriAt: (Long) -> Triple<Int, Int, Int>? = ::hijriDate,
    ): LunarDate? {
        val day = IsoDate.toEpochDay(dateIso) ?: return null

        announcements
            .mapNotNull { item -> IsoDate.toEpochDay(item.start_date)?.let { it to item } }
            .filter { (start, _) -> start <= day }
            .maxByOrNull { (start, _) -> start }
            ?.let { (start, item) ->
                val passed = (day - start).toInt()
                val next = passed - item.length_days
                if (next < 0) return LunarDate(passed + 1, item.hijri_month, item.hijri_year)
                if (next < SHORT_MONTH) {
                    val newYear = item.hijri_month == DHUL_HIJJAH
                    return LunarDate(
                        day = next + 1,
                        month = if (newYear) MUHARRAM else item.hijri_month + 1,
                        year = if (newYear) item.hijri_year + 1 else item.hijri_year,
                    )
                }
            }

        val noon = LunarCalendar.noonMillisOf(day) ?: return null
        return hijriAt(noon + offsetDays * MILLIS_PER_DAY)?.let { (d, m, y) -> LunarDate(d, m, y) }
    }

    /** [dateIso] gününün hökmləri, ən azı biri. [dateOf] günün qəməri tarixini verir. */
    fun rulings(dateIso: String, dateOf: (String) -> LunarDate?): List<FastingRuling> {
        val date = dateOf(dateIso)
        val found = buildList {
            when (date?.month) {
                SHAWWAL -> if (date.day == 1) add(FastingRuling.EID_FITR)
                DHUL_HIJJAH -> when (date.day) {
                    9 -> add(FastingRuling.ARAFAH)
                    10 -> add(FastingRuling.EID_ADHA)
                    in 11..13 -> add(FastingRuling.TASHRIQ)
                }

                RAMADAN -> add(FastingRuling.RAMADAN)
                MUHARRAM -> when (date.day) {
                    9 -> add(FastingRuling.ASHURA_NINTH)
                    10 -> add(FastingRuling.ASHURA)
                }

                SHABAN -> {
                    val near = (1..2).any { ahead ->
                        IsoDate.plusDays(dateIso, ahead)?.let(dateOf)?.month == RAMADAN
                    }
                    add(if (near) FastingRuling.BEFORE_RAMADAN else FastingRuling.SHABAN)
                }
            }
            val decided = any { it.isClosed || it == FastingRuling.RAMADAN }
            if (!decided && IsoDate.dayOfWeek(dateIso) == IsoDate.FRIDAY) add(FastingRuling.FRIDAY)
        }
        return found.sorted().ifEmpty { listOf(FastingRuling.OPEN) }
    }

    /** Növbəti Ramazanın birinə neçə gün qalıb; Ramazanın içində və qəməri tarix bilinməyəndə null. */
    fun daysUntilRamadan(dateIso: String, dateOf: (String) -> LunarDate?): Int? {
        if ((dateOf(dateIso) ?: return null).month == RAMADAN) return null
        return (1..LUNAR_YEAR_DAYS).firstOrNull { ahead ->
            IsoDate.plusDays(dateIso, ahead)?.let(dateOf)?.month == RAMADAN
        }
    }

    /** Elan olunmuş aydan sonrakı ayın elansız sayılan günləri: 29-dan sonrası bilinmir. */
    private const val SHORT_MONTH = 29
}
