package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePrayerStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.PrayerPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_prayer_times
import com.cafarovceyxun.anamuslim.resources.prayerHomeCardEmpty
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.prayer.DayMarks
import com.cafarovceyxun.anamuslim.utils.prayer.GeoPoint
import com.cafarovceyxun.anamuslim.utils.prayer.NextPrayer
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import com.cafarovceyxun.anamuslim.utils.prayer.TimeSource
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Günün altı vaxtından biri — görünüşlərin hamısı eyni hazır mətnləri göstərir. */
@Immutable
internal data class HomePrayerCell(
    val prayer: Prayer,
    val label: String,
    /** El arasındakı ad (türkcədə «Zuhr» altında «Öğle»), fərqlənmirsə null. */
    val common: String?,
    val clock: String,
    val atMillis: Long,
    val isNext: Boolean,
    val isPast: Boolean,
)

/** Duha, gecə yarısı və ya son üçdə bir — yalnız səma dairəsi göstərir. */
@Immutable
internal data class HomeDayMark(val label: String, val clock: String, val atMillis: Long)

@Immutable
internal data class HomePrayerState(
    val place: String,
    val point: GeoPoint,
    val now: Long,
    val cells: List<HomePrayerCell>,
    val marks: List<HomeDayMark>,
    /** Növbəti vaxtın adı — «Zuhr (Öğle)». */
    val nextLabel: String,
    val nextClock: String,
    val remaining: String,
    /** Ekrana sığan qısa geri sayım, «1:34». */
    val remainingShort: String,
    /** Əvvəlki vaxtdan növbətiyə keçilmiş hissə, 0f..1f. */
    val progress: Float,
) {
    /** Keçmiş sonuncu vaxt, yəni hazırda içində olduğumuz; fəcrdən əvvəl -1. */
    val currentIndex: Int get() = cells.indexOfLast { it.atMillis <= now }

    /** Hazırkı dildə vaxtların el arasındakı adı da yazılırmı. */
    val hasCommonNames: Boolean get() = cells.any { it.common != null }
}

/** Seçimlər ekranındakı nümunələr üçün yer: istifadəçi hələ şəhər seçməyibsə. */
private val PREVIEW_POINT = GeoPoint(latitude = 40.4093, longitude = 49.8671)

/**
 * Namaz vaxtlarının hazır vəziyyəti; yer təyin edilməyibsə null.
 *
 * [preview] seçimlər ekranı üçündür — orada şəhər seçilməsə də görünüşlər müqayisə olunmalıdır.
 */
@Composable
internal fun rememberHomePrayerState(preview: Boolean = false): HomePrayerState? {
    val settings = PrayerPreferences.observeSettings()
    val point = settings.point ?: if (preview) PREVIEW_POINT else return null

    // Ana ekranda saniyəlik geri sayım lazım deyil: dəqiqə dəqiqliyi göstərilir, yarım dəqiqədə bir
    // yenilənmə isə siyahı sürüşdürülərkən rekompozisiya yığmır.
    val now by produceState(initialValue = currentEpochMillis()) {
        while (true) {
            value = currentEpochMillis()
            delay(30_000L)
        }
    }

    val todayIso = remember(now / 60_000L) { PrayerUiFormat.localDate(now) }
    val days = remember(todayIso, point, settings.params) {
        PrayerDay.forLocalDates(todayIso, count = 2, at = point, params = settings.params)
    }
    val upcoming = remember(now, days, settings.notify) {
        NextPrayer.after(now, days, settings.notify.ifEmpty { Prayer.entries.toSet() })
    } ?: return null
    val today = days.firstOrNull() ?: return null

    val marks = remember(now / 60_000L, today, point, settings.params, settings.duhaMinutes) {
        DayMarks.around(now, point, settings.params, settings.duhaMinutes, today)
    }

    val left = (upcoming.atMillis - now).coerceAtLeast(0L)
    val leftMinutes = (left / 60_000L).toInt()

    return HomePrayerState(
        place = settings.placeName,
        point = point,
        now = now,
        cells = today.times.map { time ->
            HomePrayerCell(
                prayer = time.prayer,
                label = PrayerUiFormat.label(time.prayer, today.dateIso),
                common = PrayerUiFormat.commonName(time.prayer, today.dateIso),
                clock = (if (time.source == TimeSource.ASTRONOMICAL) "" else "≈") +
                    // İşadan sonra növbəti fəcr sabahkıdır və bir dəqiqə fərqlənə bilər — vurğulu
                    // xana yuxarıdakı böyük saatla eyni vaxtı göstərsin.
                    PrayerUiFormat.clock(
                        if (time.prayer == upcoming.prayer) upcoming.atMillis else time.atMillis,
                    ),
                atMillis = time.atMillis,
                isNext = time.prayer == upcoming.prayer,
                isPast = time.atMillis <= now && time.prayer != upcoming.prayer,
            )
        },
        marks = marks.map {
            HomeDayMark(
                label = stringResource(PrayerUiFormat.labelOf(it.mark)),
                clock = (if (it.source == TimeSource.ASTRONOMICAL) "" else "≈") + PrayerUiFormat.clock(it.atMillis),
                atMillis = it.atMillis,
            )
        },
        nextLabel = PrayerUiFormat.fullLabel(
            upcoming.prayer,
            PrayerUiFormat.localDate(upcoming.atMillis),
        ),
        nextClock = PrayerUiFormat.clock(upcoming.atMillis),
        remaining = PrayerUiFormat.remaining(left),
        remainingShort = "${leftMinutes / 60}:${(leftMinutes % 60).toString().padStart(2, '0')}",
        progress = NextPrayer.progressFraction(now, upcoming),
    )
}

/**
 * Ana ekranda namaz vaxtları — seçilmiş görünüşlə ([HomePrayerStyle]).
 *
 * Yer təyin edilməyibsə bölmə **gizlənmir**, dəvət göstərir: gizlənsə istifadəçi funksiyanın
 * mövcudluğunu heç vaxt bilməzdi.
 */
@Composable
fun HomeSectionPrayer(style: HomePrayerStyle) {
    val openTimes = LocalHomeActions.current.onOpenPrayerTimes
    val state = rememberHomePrayerState()

    if (state == null) {
        PrayerPlaceInvite(openTimes)
    } else {
        HomePrayerContent(style, state, openTimes)
    }
}

@Composable
private fun PrayerPlaceInvite(onClick: () -> Unit) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = homeInnerPadding(), vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.dr_icon_prayer_times),
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = stringResource(Res.string.prayerHomeCardEmpty),
                style = homeText(16, 22, FontWeight.Medium),
                color = palette.ink,
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            )
            HomeChevron()
        }
    }
}
