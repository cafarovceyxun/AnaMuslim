package com.cafarovceyxun.anamuslim.compose.components.prayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.utils.preferences.PrayerPreferences
import com.cafarovceyxun.anamuslim.utils.prayer.LunarCalendar
import com.cafarovceyxun.anamuslim.utils.prayer.LunarMonth
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import com.cafarovceyxun.anamuslim.utils.supabase.LunarAnnouncement
import com.cafarovceyxun.anamuslim.viewModels.LunarAnnouncementViewModel

/** Hicri bu gün: namaz ekranındakı düymə də, ana səhifədəki bölmə də eyni gündən oxuyur. */
@Immutable
data class LunarToday(
    /** Hicri bu günün anı — axşamdan sonra (ayar açıqdırsa) sabahkı miladi günə düşür. */
    val anchor: Long,
    /** Ayın neçəsidir, 1-dən. */
    val day: Int,
    val span: LunarMonth.Span,
    /** Bu günün həftəsi, bazar ertəsindən. Kənar günlər qonşu qəməri aya aid ola bilər. */
    val week: List<LunarDay>,
    val announcements: List<LunarAnnouncement>,
)

@Immutable
data class LunarDay(val lunarDay: Int, val dateIso: String)

/** Platforma qəməri çevirməni dəstəkləmirsə null. */
@Composable
fun rememberLunarToday(nowMillis: Long): LunarToday? {
    val settings = PrayerPreferences.observeSettings()

    // ViewModel `init`-də elanı sinxronlaşdırır. Hekayə zolağı gizlədilə bilər, qəməri tarix isə
    // burada hər halda görünür — sinxron yalnız zolağa bağlı olsaydı tarix köhnə qalardı.
    val announcements by viewModel { LunarAnnouncementViewModel() }.announcements.collectAsState()

    return remember(nowMillis / 60_000L, settings, announcements) {
        val anchor = nowMillis + settings.hijriShiftDays(nowMillis) * 86_400_000L
        val today = PrayerDay.localDateOfDevice(anchor)
        val span = LunarCalendar.monthAt(anchor, settings, announcements)
        val index = span?.days?.indexOfFirst { PrayerDay.localDateOfDevice(it) == today } ?: -1

        if (span == null || index < 0) {
            null
        } else {
            LunarToday(
                anchor = anchor,
                day = index + 1,
                span = span,
                week = LunarCalendar.weekAt(anchor, settings, announcements)
                    .map { (date, day) -> LunarDay(day, date) },
                announcements = announcements,
            )
        }
    }
}
