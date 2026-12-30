package com.cafarovceyxun.anamuslim.utils.prayer

import com.cafarovceyxun.anamuslim.utils.IsoDate

/**
 * Namaz olmayan, amma günün içində yeri olan üç an: duhanın girməsi, gecənin yarısı və son üçdə biri.
 *
 * ⚠️ [Prayer]-ə **qəsdən əlavə edilmir**: orada hər şey «vaxt = namaz» sayır — geri sayım, azan səsi,
 * altı sütunlu vidcet, dəqiqə düzəlişləri. Bunlar isə yalnız göstərilir və istəyən üçün xatırladılır.
 */
enum class DayMark(
    /** Bildirişin aid olduğu cədvəl vaxtı (yalnız platforma qatı üçün lövbər). */
    val anchor: Prayer,
) {
    /** Günəş yüksələndən sonra (Muheymin № 285: «Günəş yüksələnədək namaz yoxdur»). */
    DUHA(Prayer.SUNRISE),

    /** Gecənin yarısı — Davudun namazı buradan başlayır (№ 543). */
    MIDNIGHT(Prayer.MAGHRIB),

    /** Gecənin son üçdə biri (№ 2850). */
    LAST_THIRD(Prayer.MAGHRIB),
    ;

    companion object {
        /**
         * Duhanın gün çıxandan neçə dəqiqə sonra başladığı.
         *
         * Kitab «yüksələnədək» deyir, dəqiqə vermir — ona görə rəqəm hökm deyil, ayardır.
         */
        const val DEFAULT_DUHA_MINUTES = 15
        val DUHA_RANGE = 5..60
        const val DUHA_STEP = 5

        fun fromName(name: String): DayMark? =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    }
}

data class DayMarkTime(
    val mark: DayMark,
    val atMillis: Long,
    /** Sübh təxminidirsə gecənin bölgüsü də təxminidir. */
    val source: TimeSource,
)

/**
 * Üç anın hesabı — [PrayerTimes] kimi saf və UTC mülki günü ilə açarlanır.
 *
 * **Gecə axşamdan növbəti sübhə qədərdir** (gün çıxana qədər yox). İstifadəçinin dəqiqə düzəlişləri
 * cədvəldə olduğu üçün buraya da keçir: ekranda gördüyü axşamla sübhün ortası çıxmalıdır.
 */
object DayMarks {

    private const val MILLIS_PER_DAY = 86_400_000L

    /** [dateIso] gününün duhası və həmin günün axşamından başlayan gecənin iki anı. */
    fun calculate(
        dateIso: String,
        at: GeoPoint,
        params: PrayerParams,
        duhaMinutes: Int = DayMark.DEFAULT_DUHA_MINUTES,
    ): List<DayMarkTime> {
        val day = PrayerTimes.calculate(dateIso, at, params) ?: return emptyList()
        val duha = day[Prayer.SUNRISE]?.let {
            DayMarkTime(DayMark.DUHA, it.atMillis + duhaMinutes * 60_000L, it.source)
        }
        val night = day[Prayer.MAGHRIB]?.let { maghrib ->
            fajrAfter(maghrib.atMillis, dateIso, at, params)?.let { nightMarks(maghrib, it) }
        }

        return listOfNotNull(duha) + night.orEmpty()
    }

    /**
     * Ekranda göstəriləcək üç an: duha [today]-dan, gecə isə [nowMillis]-in içində olduğu (sübhdən
     * əvvəl) və ya bu axşam başlayacaq gecədən.
     */
    fun around(
        nowMillis: Long,
        at: GeoPoint,
        params: PrayerParams,
        duhaMinutes: Int = DayMark.DEFAULT_DUHA_MINUTES,
        today: PrayerDayTimes,
    ): List<DayMarkTime> {
        val duha = today[Prayer.SUNRISE]?.let {
            DayMarkTime(DayMark.DUHA, it.atMillis + duhaMinutes * 60_000L, it.source)
        }

        // Dünəndən sabaha qədər hər gecə: sübhü hələ girməmiş ilk gecə axtardığımızdır.
        val utcDay = PrayerDay.utcEpochDay(nowMillis)
        val night = (-2..1).firstNotNullOfOrNull { offset ->
            val dateIso = IsoDate.fromEpochDay(utcDay + offset)
            val maghrib = PrayerTimes.calculate(dateIso, at, params)?.get(Prayer.MAGHRIB)
                ?: return@firstNotNullOfOrNull null
            val fajr = fajrAfter(maghrib.atMillis, dateIso, at, params)
                ?: return@firstNotNullOfOrNull null

            if (fajr.atMillis > nowMillis) nightMarks(maghrib, fajr) else null
        }

        return listOfNotNull(duha) + night.orEmpty()
    }

    private fun nightMarks(maghrib: PrayerTime, fajr: PrayerTime): List<DayMarkTime> {
        val night = fajr.atMillis - maghrib.atMillis
        val source = if (fajr.source != TimeSource.ASTRONOMICAL) fajr.source else maghrib.source

        return listOf(
            DayMarkTime(DayMark.MIDNIGHT, toMinute(maghrib.atMillis + night / 2), source),
            DayMarkTime(DayMark.LAST_THIRD, toMinute(maghrib.atMillis + night * 2 / 3), source),
        )
    }

    /**
     * Axşamdan sonrakı ilk sübh. Adətən ertəsi UTC gününündür; tarix xəttinin yanında (±180°) transit
     * UTC gününün kənarından keçəndə açar bir gün sürüşür, ona görə qonşu günlərə də baxılır.
     */
    private fun fajrAfter(
        maghribMillis: Long,
        dateIso: String,
        at: GeoPoint,
        params: PrayerParams,
    ): PrayerTime? = (0..2)
        .mapNotNull { offset -> IsoDate.plusDays(dateIso, offset) }
        .mapNotNull { PrayerTimes.calculate(it, at, params)?.get(Prayer.FAJR) }
        .firstOrNull { it.atMillis > maghribMillis && it.atMillis - maghribMillis < MILLIS_PER_DAY }

    /** Cədvəl də ən yaxın dəqiqəyə yuvarlaqlaşır — ekran və bildiriş eyni dəqiqəni göstərir. */
    private fun toMinute(atMillis: Long): Long = ((atMillis + 30_000L) / 60_000L) * 60_000L
}
