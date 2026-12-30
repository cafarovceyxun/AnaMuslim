package com.cafarovceyxun.anamuslim.compose.screens.fasting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import com.cafarovceyxun.anamuslim.compose.screens.hajj.contentStyle
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.DataStoreManager
import com.cafarovceyxun.anamuslim.compose.utils.preferences.PrayerPreferences
import com.cafarovceyxun.anamuslim.repository.supabase.LunarAnnouncementRepository
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dailyContentTomorrow
import com.cafarovceyxun.anamuslim.resources.fastingChoosePlace
import com.cafarovceyxun.anamuslim.resources.fastingNoPlace
import com.cafarovceyxun.anamuslim.resources.fastingUntilFajr
import com.cafarovceyxun.anamuslim.resources.fastingUntilIftar
import com.cafarovceyxun.anamuslim.resources.hijriDateFormat
import com.cafarovceyxun.anamuslim.resources.prayerToday
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.fasting.FastingDay
import com.cafarovceyxun.anamuslim.utils.fasting.FastingGuideContent
import com.cafarovceyxun.anamuslim.utils.fasting.FastingRuling
import com.cafarovceyxun.anamuslim.utils.fasting.FastingWindow
import com.cafarovceyxun.anamuslim.utils.fasting.LunarDate
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerTime
import com.cafarovceyxun.anamuslim.utils.prayer.TimeSource
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.sin

/** Kartın göstərdiyi oruc günü: axşama qədər bu gün, axşamdan sonra sabah. */
@Immutable
internal data class FastingToday(
    val now: Long,
    val isTomorrow: Boolean,
    val lunar: LunarDate?,
    val rulings: List<FastingRuling>,
    /** Yer seçilməyibsə (və ya həmin enlikdə vaxt tapılmırsa) null. */
    val window: FastingWindow?,
    val hasPlace: Boolean,
    val daysUntilRamadan: Int?,
)

@Composable
internal fun rememberFastingToday(): FastingToday {
    val settings = PrayerPreferences.observeSettings()
    val now by produceState(initialValue = currentEpochMillis()) {
        while (true) {
            value = currentEpochMillis()
            delay(REFRESH_MILLIS)
        }
    }

    val minute = now / 60_000L
    val point = settings.point
    val window = remember(minute, point, settings.params) {
        point?.let { FastingDay.windowAt(now, it, settings.params) }
    }
    val todayIso = remember(minute) { PrayerUiFormat.localDate(now) }
    val dateIso = window?.dateIso ?: todayIso

    // Adminin hilal elanları keşdən; siyahı yenilənəndə xam mətn dəyişir və hesab təzələnir.
    val rawAnnouncements = DataStoreManager.observe(PrayerPreferences.KEY_LUNAR_ANNOUNCEMENTS)
    val announcements = remember(rawAnnouncements) { LunarAnnouncementRepository().cached() }
    val offset = settings.effectiveLunarOffsetDays

    return remember(minute, window, dateIso, todayIso, announcements, offset) {
        val dateOf = { iso: String -> FastingDay.lunarDate(iso, offset, announcements) }
        FastingToday(
            now = now,
            isTomorrow = dateIso != todayIso,
            lunar = dateOf(dateIso),
            rulings = FastingDay.rulings(dateIso, dateOf),
            window = window,
            hasPlace = point != null,
            daysUntilRamadan = null,
        )
    }.let { today ->
        // İlin günlərini gəzir, ona görə dəqiqədə bir yox, gündə bir hesablanır.
        val left = remember(dateIso, announcements, offset) {
            FastingDay.daysUntilRamadan(dateIso) { FastingDay.lunarDate(it, offset, announcements) }
        }
        today.copy(daysUntilRamadan = left)
    }
}

private const val REFRESH_MILLIS = 20_000L

/**
 * Bu günün orucu: nə qədər qalıb və Fəcrlə Məğrib.
 *
 * Şəkil Bəqərə 187-dəndir: gecə ağ sap qara sapa sarılıb, Fəcrdə ondan ayrılır və Məğribə qədər tək uzanır.
 */
@Composable
internal fun FastingHero(today: FastingToday, onChoosePlace: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.primary,
        contentColor = colorScheme.onPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(if (today.isTomorrow) Res.string.dailyContentTomorrow else Res.string.prayerToday),
                    style = typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                today.lunar?.let { date ->
                    Text(
                        stringResource(
                            Res.string.hijriDateFormat,
                            date.day,
                            stringResource(PrayerUiFormat.hijriMonthName(date.month)),
                            date.year,
                        ),
                        style = typography.bodyMedium,
                        color = colorScheme.onPrimary.alpha(0.9f),
                    )
                }
            }

            val window = today.window
            // Bayram və təşriq günlərində iftara geri sayım yoxdur — oruc tutulmur.
            val closed = today.rulings.first().takeIf { it.isClosed && it != FastingRuling.BEFORE_RAMADAN }
            if (closed != null) {
                Text(
                    FastingGuideContent.rulingTitle(closed),
                    style = contentStyle(typography.headlineSmall.copy(fontWeight = FontWeight.Bold)),
                )
            } else if (window != null) {
                val remaining = PrayerUiFormat.remaining(window.remainingAt(today.now))
                Text(
                    stringResource(
                        if (window.isFastingAt(today.now)) Res.string.fastingUntilIftar else Res.string.fastingUntilFajr,
                        remaining,
                    ),
                    style = typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
                Threads(window, today.now)
            } else if (!today.hasPlace) {
                Text(stringResource(Res.string.fastingNoPlace), style = typography.bodyLarge)
                TextButton(
                    onClick = onChoosePlace,
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = colorScheme.onPrimary,
                        contentColor = colorScheme.primary,
                    ),
                ) { Text(stringResource(Res.string.fastingChoosePlace)) }
            }
        }
    }
}

@Composable
private fun Threads(window: FastingWindow, now: Long) {
    val light = colorScheme.onPrimary
    val dark = colorScheme.onPrimary.alpha(0.38f)
    val ground = colorScheme.primary
    val mirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    val dawn = window.fractionAt(window.fajr.atMillis)
    val here = window.fractionAt(now)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(28.dp).clearAndSetSemantics { }) {
            scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f) { drawThreads(dawn, here, light, dark, ground) }
        }
        Row(Modifier.fillMaxWidth()) {
            // Fəcrin yazısı düyünün altında başlayır; qısa gecədə də Məğribə yapışmır.
            Row(Modifier.weight(dawn.coerceIn(0.05f, 0.62f))) {}
            Row(
                Modifier.weight(1f - dawn.coerceIn(0.05f, 0.62f)),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ThreadTime(window.fajr, Alignment.Start)
                ThreadTime(window.maghrib, Alignment.End)
            }
        }
    }
}

@Composable
private fun ThreadTime(time: PrayerTime, align: Alignment.Horizontal) {
    val approx = if (time.source == TimeSource.ASTRONOMICAL) "" else "≈"
    Column(horizontalAlignment = align, modifier = Modifier.semantics(mergeDescendants = true) { }) {
        Text(PrayerUiFormat.label(time.prayer), style = typography.bodySmall, color = colorScheme.onPrimary.alpha(0.9f))
        Text(
            approx + PrayerUiFormat.clock(time.atMillis),
            // «≈» rəqəmin əvvəlində qalsın: ərəbcə sətirdə sona keçirdi.
            style = contentStyle(typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)),
        )
    }
}

private fun DrawScope.drawThreads(dawn: Float, here: Float, light: Color, dark: Color, ground: Color) {
    val width = 3.dp.toPx()
    val inset = 7.dp.toPx()
    val span = size.width - inset * 2
    val middle = size.height / 2
    val dawnX = inset + span * dawn
    val turns = (span * dawn / 26.dp.toPx()).toInt().coerceAtLeast(2)
    val stroke = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Hörük: iki sap əks fazada, Fəcrdə hər ikisi orta xəttə yığılır.
    fun strand(phase: Float) = Path().apply {
        val steps = turns * 12
        for (step in 0..steps) {
            val part = step.toFloat() / steps
            val x = inset + (dawnX - inset) * part
            val y = middle + sin(part * turns * PI.toFloat() + phase) * (size.height * 0.24f)
            if (step == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    drawPath(strand(PI.toFloat()), dark, style = stroke)
    drawPath(strand(0f), light, style = stroke)

    drawLine(light, Offset(dawnX, middle), Offset(inset + span, middle), width, StrokeCap.Round)
    drawCircle(light, 4.dp.toPx(), Offset(dawnX, middle))
    drawCircle(light, 4.dp.toPx(), Offset(inset + span, middle))

    val now = Offset(inset + span * here, middle)
    drawCircle(ground, 9.dp.toPx(), now)
    drawCircle(light, 7.dp.toPx(), now)
    drawCircle(ground, 3.dp.toPx(), now)
}
