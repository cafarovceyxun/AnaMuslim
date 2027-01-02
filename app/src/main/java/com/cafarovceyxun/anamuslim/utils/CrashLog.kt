package com.cafarovceyxun.anamuslim.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Yadda saxlanmış çökmə. Pəncərə onu növbəti açılışlarda göstərir, ona görə vaxtı da görünməlidir:
 * vaxtsız köhnə çökmə yenisi kimi oxunur.
 */
data class CrashLog(val stackTrace: String, val atMillis: Long) {
    private val time: String
        get() = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date(atMillis))

    /** Pəncərə üçün: vaxt və izin əvvəli. */
    val preview: String
        get() {
            val hidden = stackTrace.length - PREVIEW_LENGTH
            val trace = if (hidden > 0) "${stackTrace.take(PREVIEW_LENGTH)}... $hidden more chars" else stackTrace
            return "$time\n\n$trace"
        }

    /** Kopyalamaq üçün: vaxt və izin hamısı — səbəbi göstərən sətirlər adətən aşağıdadır. */
    val fullText: String
        get() = "$time\n\n$stackTrace"

    private companion object {
        const val PREVIEW_LENGTH = 300
    }
}
