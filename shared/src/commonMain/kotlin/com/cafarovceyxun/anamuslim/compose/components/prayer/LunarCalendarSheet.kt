package com.cafarovceyxun.anamuslim.compose.components.prayer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cafarovceyxun.anamuslim.compose.components.dialogs.BottomSheetBare
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat.ltrDigits
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.PrayerPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_share
import com.cafarovceyxun.anamuslim.resources.lunarCalendarTitle
import com.cafarovceyxun.anamuslim.resources.lunarOffsetTitle
import com.cafarovceyxun.anamuslim.resources.lunarOffsetValue
import com.cafarovceyxun.anamuslim.resources.lunarSacredMonth
import com.cafarovceyxun.anamuslim.resources.lunarWeekdays
import com.cafarovceyxun.anamuslim.resources.prayerShareTitle
import com.cafarovceyxun.anamuslim.utils.IsoDate
import com.cafarovceyxun.anamuslim.utils.formatLocalDateMedium
import com.cafarovceyxun.anamuslim.utils.prayer.LunarCalendar
import com.cafarovceyxun.anamuslim.utils.prayer.LunarMonth
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import com.cafarovceyxun.anamuslim.utils.supabase.LunarAnnouncement
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Kiçik təqvim vərəqi — üstündə ayın günü. */
@Composable
internal fun LunarDayIcon(lunarDay: Int, color: Color) {
    val shape = RoundedCornerShape(5.dp)

    Column(
        modifier = Modifier.size(24.dp).clip(shape).border(1.5.dp, color, shape),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(color))
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                text = lunarDay.toString(),
                style = typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 12.sp).ltrDigits(),
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}

/** Namaz ekranının barındakı düymə. */
@Composable
fun LunarCalendarButton(lunarDay: Int, onClick: () -> Unit) {
    val description = "${stringResource(Res.string.lunarCalendarTitle)}, $lunarDay"

    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = description }) {
        LunarDayIcon(lunarDay, LocalContentColor.current)
    }
}

/**
 * Qəməri ayın cədvəli: böyük rəqəm qəməri, altındakı kiçik rəqəm miladi gündür.
 *
 * [todayAnchor] hicri **bu günün** anıdır: gün günəş batanda dəyişirsə axşamdan sonra sabahkı xananı
 * göstərir ([com.cafarovceyxun.anamuslim.utils.prayer.PrayerSettings.hijriShiftDays]).
 */
@Composable
fun LunarCalendarSheet(
    isOpen: Boolean,
    onClose: () -> Unit,
    todayAnchor: Long,
    announcements: List<LunarAnnouncement>,
    /** Xanaya toxunuş; null — xanalar yalnız göstərilir. */
    onPickDay: ((dateIso: String) -> Unit)?,
) {
    // Hər açılış bu günün ayından başlayır.
    var anchor by remember(isOpen) { mutableLongStateOf(todayAnchor) }
    var showShareEditor by remember(isOpen) { mutableStateOf(false) }
    val settings = PrayerPreferences.observeSettings()

    BottomSheetBare(
        isOpen = isOpen,
        onDismiss = onClose,
        header = {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(Res.string.lunarCalendarTitle), style = typography.titleMedium)

                // Paylaşılan cədvəldə namaz vaxtları da var — yer seçilməyibsə qurulmur.
                if (settings.point != null) {
                    IconButton(
                        onClick = { showShareEditor = true },
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.dr_icon_share),
                            contentDescription = stringResource(Res.string.prayerShareTitle),
                        )
                    }
                }
            }
        },
    ) {
        LunarCalendarContent(anchor, { anchor = it }, todayAnchor, announcements, onPickDay)
    }

    if (isOpen && showShareEditor) {
        PrayerShareEditorScreen(
            settings = settings,
            initialAnchor = anchor,
            onBack = { showShareEditor = false },
        )
    }
}

/** Vərəqin məzmunu: ay keçidi, cədvəl və gün düzəlişi. */
@Composable
private fun LunarCalendarContent(
    anchor: Long,
    onAnchorChange: (Long) -> Unit,
    todayAnchor: Long,
    announcements: List<LunarAnnouncement>,
    onPickDay: ((dateIso: String) -> Unit)?,
) {
    val settings = PrayerPreferences.observeSettings()
    val scope = rememberCoroutineScope()
    val span = remember(anchor, announcements, settings.announcedLunarOffsetDays, settings.lunarOffsetDays) {
        LunarCalendar.monthAt(anchor, settings, announcements)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 12.dp, bottom = 20.dp),
    ) {
        if (span != null) {
            val monthName = stringResource(PrayerUiFormat.hijriMonthName(span.month))

            MonthStepper(
                label = "$monthName ${span.year}",
                onPrevious = { onAnchorChange(span.previousAnchor) },
                onNext = { onAnchorChange(span.nextAnchor) },
            )
            Text(
                text = listOfNotNull(
                    "${formatLocalDateMedium(span.days.first())} – ${formatLocalDateMedium(span.days.last())}",
                    stringResource(Res.string.lunarSacredMonth).takeIf { LunarMonth.isSacred(span.month) },
                ).joinToString(" · "),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
            LunarMonthGrid(
                span = span,
                todayIso = PrayerDay.localDateOfDevice(todayAnchor),
                onPickDay = onPickDay,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            color = colorScheme.outlineVariant.alpha(0.4f),
        )
        StepperRow(
            label = stringResource(Res.string.lunarOffsetTitle),
            valueText = stringResource(Res.string.lunarOffsetValue, formatSigned(settings.lunarOffsetDays)),
            isDefault = settings.lunarOffsetDays == 0,
        ) { delta ->
            scope.launch { PrayerPreferences.setLunarOffset(settings.lunarOffsetDays + delta) }
        }
    }
}

@Composable
internal fun LunarMonthGrid(span: LunarMonth.Span, todayIso: String, onPickDay: ((String) -> Unit)?) {
    val weeks = remember(span) {
        val days = span.days.mapIndexed { index, at -> LunarDay(index + 1, PrayerDay.localDateOfDevice(at)) }
        // Həftə bazar ertəsindən başlayır; ayın 1-indən əvvəlki xanalar boş qalır.
        val blanks = (IsoDate.dayOfWeek(days.first().dateIso) ?: 1) - 1

        (List(blanks) { null } + days).chunked(7)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LunarWeekdayNames()
        weeks.forEach { LunarWeekRow(it, todayIso, onPickDay) }
    }
}

@Composable
internal fun LunarWeekdayNames() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        stringResource(Res.string.lunarWeekdays).split(',').forEach { name ->
            Text(
                text = name,
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Bir həftə: yeddi xana, boş (və ya çatışmayan) günün yeri qalır. */
@Composable
internal fun LunarWeekRow(days: List<LunarDay?>, todayIso: String, onPickDay: ((String) -> Unit)?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (column in 0 until 7) {
            val day = days.getOrNull(column)

            if (day == null) {
                Spacer(Modifier.weight(1f))
            } else {
                DayCell(
                    day = day,
                    isToday = day.dateIso == todayIso,
                    onClick = onPickDay?.let { pick -> { pick(day.dateIso) } },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LunarDay,
    isToday: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier,
) {
    val content = if (isToday) colorScheme.onPrimary else colorScheme.onSurface

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isToday) colorScheme.primary else colorScheme.surfaceVariant.alpha(0.35f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = day.lunarDay.toString(),
            style = typography.titleSmall.ltrDigits(),
            color = content,
        )
        Text(
            text = day.dateIso.takeLast(2).trimStart('0'),
            style = typography.labelSmall.ltrDigits(),
            color = content.alpha(0.65f),
        )
    }
}
