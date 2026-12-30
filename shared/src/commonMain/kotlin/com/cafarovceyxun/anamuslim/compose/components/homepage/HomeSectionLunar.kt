package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarCalendarSheet
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarDayIcon
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarMonthGrid
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarToday
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarWeekRow
import com.cafarovceyxun.anamuslim.compose.components.prayer.LunarWeekdayNames
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import com.cafarovceyxun.anamuslim.compose.components.prayer.rememberLunarToday
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeLunarStyle
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.hijriDateFormat
import com.cafarovceyxun.anamuslim.resources.lunarSacredMonth
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.formatLocalDateMedium
import com.cafarovceyxun.anamuslim.utils.prayer.LunarMonth
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** Bölmənin vəziyyəti; tarix ekran açıq qalanda da gecə yarısı və ya axşam dəyişir. */
@Composable
internal fun rememberHomeLunar(): LunarToday? {
    val now by produceState(initialValue = currentEpochMillis()) {
        while (true) {
            value = currentEpochMillis()
            delay(30_000L)
        }
    }
    return rememberLunarToday(now)
}

/** Ana səhifədə kiçik qəməri təqvim: bu günün tarixi və həftəsi (və ya bütün ayı). */
@Composable
fun HomeSectionLunar(style: HomeLunarStyle) {
    val today = rememberHomeLunar() ?: return
    var showCalendar by remember { mutableStateOf(false) }

    HomeLunarContent(style, today) { showCalendar = true }

    // Vərəq ana ekranın palitrasını yox, tətbiqin öz rənglərini götürür.
    AppColors {
        LunarCalendarSheet(
            isOpen = showCalendar,
            onClose = { showCalendar = false },
            todayAnchor = today.anchor,
            announcements = today.announcements,
            onPickDay = null,
        )
    }
}

@Composable
internal fun HomeLunarContent(style: HomeLunarStyle, today: LunarToday, onClick: () -> Unit) {
    val palette = LocalHomePalette.current
    val todayIso = PrayerDay.localDateOfDevice(today.anchor)

    HomeSurfaceBox {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = homeInnerPadding(), vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LunarDayIcon(today.day, palette.accent)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            Res.string.hijriDateFormat,
                            today.day,
                            stringResource(PrayerUiFormat.hijriMonthName(today.span.month)),
                            today.span.year,
                        ),
                        style = homeText(16, 21, FontWeight.Medium),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = listOfNotNull(
                            formatLocalDateMedium(currentEpochMillis()),
                            stringResource(Res.string.lunarSacredMonth)
                                .takeIf { LunarMonth.isSacred(today.span.month) },
                        ).joinToString(" · "),
                        style = homeText(14, 19),
                        color = palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HomeChevron()
            }

            when (style) {
                HomeLunarStyle.WEEK -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LunarWeekdayNames()
                    LunarWeekRow(today.week, todayIso, onPickDay = null)
                }

                HomeLunarStyle.MONTH -> LunarMonthGrid(today.span, todayIso, onPickDay = null)
            }
        }
    }
}
