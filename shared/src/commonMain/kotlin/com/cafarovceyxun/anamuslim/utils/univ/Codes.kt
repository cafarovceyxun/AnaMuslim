package com.cafarovceyxun.anamuslim.utils.univ

object Codes {
    const val APP_UPDATE = 0x100
    const val SETTINGS_LAUNCHER_RESULT_CODE = 112
    const val SETTINGS_TRANSLATION_DOWNLOAD_CODE = 116
    const val OPEN_REFERENCE_RESULT_CODE = 113
    const val PICK_IMAGE = 0x114
    const val VOICE_INPUT_ACTIVITY = 114
    const val NOTIF_ID_VOTD = 0x0001
    const val NOTIF_ID_REC_PLAYER = 0x0002
    const val NOTIF_ID_VERSE_REMINDER = 0x0003

    /**
     * Günün ayəsi bildirişlərinin baza id-si: gündə beş yuva var, hər biri **öz** bildirişini
     * göstərir (`BASE + slot`). Ona görə baza qonşu id-lərdən uzaqdır — `NOTIF_ID_VOTD + slot`
     * pleyer və ayə xatırlatması ilə toqquşurdu.
     */
    const val NOTIF_ID_VOTD_SLOT_BASE = 0x0400

    /**
     * Namaz bildirişləri: `BASE + Prayer.ordinal` (altı ədəd).
     *
     * ⚠️ VOTD yuvalarından (0x0400…0x0404) uzaqdır. Eyni id iki funksiyada işlədilsə biri
     * digərinin bildirişini əvəz edər; `PendingIntent`-in requestCode-u da bu id-dir, ona görə
     * toqquşma `FLAG_UPDATE_CURRENT` ilə **extra-ları da** əzərdi.
     */
    const val NOTIF_ID_PRAYER_BASE = 0x0500

    /**
     * Əvvəlcədən xəbərdarlıqlar: `BASE + Prayer.ordinal`, [NOTIF_ID_PRAYER_BASE]-dən **ayrı**.
     *
     * Eyni id işlədilsəydi «15 dəqiqə qaldı» ilə «vaxt girdi» eyni sətri əvəz edərdi — istifadəçi
     * bildirişi görməmiş olsa ikisindən yalnız birini görərdi.
     */
    const val NOTIF_ID_PRAYER_REMINDER_BASE = 0x0510

    /**
     * Vaxtdan **sonrakı** xatırlatmalar: `BASE + Prayer.ordinal`, hər ikisindən ayrı.
     *
     * Üç ayrı baza şərtdir: bir namaz üçün «15 dəqiqə qaldı», «vaxt girdi» və «10 dəqiqə keçdi»
     * eyni gün ərzində yan-yana dura bilər; id paylaşsaydılar sonuncu əvvəlkini əvəz edərdi.
     */
    const val NOTIF_ID_PRAYER_FOLLOW_UP_BASE = 0x0520

    /**
     * Səhər/axşam zikri xatırlatmaları: `BASE + AdhkarSlot.ordinal` (iki ədəd).
     *
     * Namaz bazalarından ayrıdır, baxmayaraq ki zikr lövbəri namaz vaxtıdır: eyni id işlədilsəydi
     * gün çıxmamışdan əvvəlki zikr xatırlatması Günəş bildirişini (və ya əksinə) əvəz edərdi.
     */
    const val NOTIF_ID_ADHKAR_BASE = 0x0530

    /** Duha / gecə yarısı / son üçdə bir: `BASE + DayMark.ordinal` (üç ədəd). */
    const val NOTIF_ID_DAY_MARK_BASE = 0x0550

    /** Təhəccüd / fəcr yaxınlaşır: `BASE + FajrAlert.ordinal` (iki ədəd). */
    const val NOTIF_ID_FAJR_ALERT_BASE = 0x0560

    /**
     * Namaz `setAlarmClock` siqnalının «göstər» intent-i (kilid ekranındakı növbəti siqnal sətri).
     * Namaz bazalarından kənardadır: bildirişlərin content intent-i də `ActivityPrayerTimes`-i
     * `BASE + ordinal` kodu ilə açır, eyni kod eyni `PendingIntent`-i paylaşardı.
     */
    const val REQ_CODE_PRAYER_ALARM_SHOW = 0x0540
    const val REQ_CODE_REC_PLAYER = 0x0100
    const val REQ_CODE_LOG_IN = 0x0200
    const val REQ_CODE_PROFILE_UPDATE = 0x0210
    const val REQ_CODE_PERMISSION_STORAGE_EXTERNAL = 0x0310
}
