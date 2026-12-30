package com.cafarovceyxun.anamuslim.utils.prayer

/**
 * Fəcrdən əvvəlki iki xatırlatma: təhəccüdə qalxmaq və fəcrin yaxınlaşması.
 *
 * [PrayerSettings.reminderMinutes]-dən ayrıdır: ora namazın öz bildirişinə bağlıdır (Fəcr söndürülsə
 * xəbərdarlıq da itir), bunlar isə zikr kimi müstəqildir və bir gecədə ikisi birdən qurula bilər.
 *
 * [DayMark]-a da əlavə edilmir: orada hər an səma dairəsində işarələnir, bunlar isə istifadəçinin
 * seçdiyi dəqiqədir, günün öz anı deyil.
 */
enum class FajrAlert(val defaultMinutes: Int) {
    TAHAJJUD(60),
    FAJR_NEAR(15),
    ;

    companion object {
        /** Fəcrə qalan dəqiqə. Sıfır yoxdur — tam fəcr anı namazın öz bildirişidir. */
        val MINUTES_RANGE = 1..180

        fun fromName(name: String): FajrAlert? =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    }
}
