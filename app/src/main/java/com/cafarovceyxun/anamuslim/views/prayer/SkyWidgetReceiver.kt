package com.cafarovceyxun.anamuslim.views.prayer

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.cafarovceyxun.anamuslim.R
import com.cafarovceyxun.anamuslim.activities.ActivityPrayerTimes
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import com.cafarovceyxun.anamuslim.compose.components.prayer.SKY_UPCOMING_COUNT
import com.cafarovceyxun.anamuslim.compose.components.prayer.SKY_WIDGET_CORNER
import com.cafarovceyxun.anamuslim.compose.components.prayer.SKY_WIDGET_PADDING
import com.cafarovceyxun.anamuslim.compose.components.prayer.SkyWidgetLabel
import com.cafarovceyxun.anamuslim.compose.components.prayer.SkyWidgetState
import com.cafarovceyxun.anamuslim.compose.components.prayer.drawSkyWidget
import com.cafarovceyxun.anamuslim.compose.components.prayer.skyCountdownSp
import com.cafarovceyxun.anamuslim.compose.components.prayer.skyCountdownStart
import com.cafarovceyxun.anamuslim.compose.components.prayer.skyTextScale
import com.cafarovceyxun.anamuslim.compose.utils.HomeWidgetKind
import com.cafarovceyxun.anamuslim.compose.utils.localizedAppContext
import com.cafarovceyxun.anamuslim.compose.utils.preferences.PrayerPreferences
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import com.cafarovceyxun.anamuslim.utils.prayer.DayMark
import com.cafarovceyxun.anamuslim.utils.prayer.DayMarks
import com.cafarovceyxun.anamuslim.utils.prayer.NextPrayer
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import com.cafarovceyxun.anamuslim.utils.prayer.PrayerDay
import com.cafarovceyxun.anamuslim.utils.prayer.TimeSource
import com.cafarovceyxun.anamuslim.views.widget.ProvideWidgetTextScale
import com.cafarovceyxun.anamuslim.views.widget.currentWidgetBackgroundAlpha
import com.cafarovceyxun.anamuslim.views.widget.currentWidgetTextScale
import com.cafarovceyxun.anamuslim.views.widget.refreshAllInstances
import com.cafarovceyxun.anamuslim.views.widget.updateInstanceOnResize
import com.cafarovceyxun.anamuslim.views.widget.wsp
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * RemoteViews-un bütün şəkilləri ekranın 1.5 nüsxəsinə sığmalıdır, `SizeMode.Exact` isə şaquli və
 * üfüqi ölçü üçün **ayrı** şəkil verir. Həddi aşanda launcher vidceti səssizcə yeniləmir.
 */
private const val MAX_BITMAP_PIXELS = 1_200_000f

private val KEY_LAST_UPDATE = longPreferencesKey("sky_widget_last_update")

/** Səma və günəş dairəsi. Günəşin yeri yarım saatda bir və hər namaz bildirişində yenilənir. */
class SkyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SkyGlanceWidget()

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        glanceAppWidget.updateInstanceOnResize(context, appWidgetId)
    }
}

private class SkyFace(val state: SkyWidgetState, val bitmap: Bitmap)

private class SkyGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val localizedContext = localizedAppContext(context)

        provideContent {
            val size = LocalSize.current
            // Ayarlar `glanceState`-ə bağlı oxunur — səbəb `PrayerGlanceWidget`-dədir.
            val glanceState = currentState<Preferences>()
            val alpha = remember(glanceState) { currentWidgetBackgroundAlpha(HomeWidgetKind.PrayerSky) }
            val textScale = remember(glanceState, size) {
                skyTextScale(size, currentWidgetTextScale(HomeWidgetKind.PrayerSky))
            }
            // Launcher `Start`-ı öz (sistem) dilinə görə açır; şəkildəki yer adı əks küncdə olmalıdır.
            val countdownOnRight =
                Resources.getSystem().configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL

            val face by produceState<SkyFace?>(null, glanceState, size) {
                value = buildSkyState(localizedContext)?.let {
                    SkyFace(it, renderSky(localizedContext, it, size, textScale, alpha, countdownOnRight))
                }
            }

            ProvideWidgetTextScale(textScale) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(SKY_WIDGET_CORNER.dp)
                        .clickable(
                            actionStartActivity(Intent(localizedContext, ActivityPrayerTimes::class.java)),
                        ),
                    contentAlignment = Alignment.TopStart,
                ) {
                    val shown = face
                    if (shown == null) {
                        Box(
                            modifier = GlanceModifier.fillMaxSize()
                                .background(ColorProvider(Color(0xFF1B2756).copy(alpha = alpha))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = localizedContext.getString(R.string.prayer_widget_no_location),
                                style = TextStyle(color = ColorProvider(Color.White), fontSize = 16.wsp),
                            )
                        }
                    } else {
                        Image(
                            provider = ImageProvider(shown.bitmap),
                            contentDescription = "${shown.state.nextName}, ${shown.state.nextClock}",
                            contentScale = ContentScale.FillBounds,
                            modifier = GlanceModifier.fillMaxSize(),
                        )
                        Box(
                            modifier = GlanceModifier.padding(
                                start = skyCountdownStart(size),
                                top = SKY_WIDGET_PADDING.dp,
                            ),
                        ) {
                            Countdown(
                                context = localizedContext,
                                atMillis = shown.state.nextAtMillis,
                                sizeSp = skyCountdownSp(size),
                                clockColor = Color.White,
                                labelColor = Color.White,
                                layoutRes = R.layout.sky_widget_countdown,
                                labelWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Ölçü `dp`-dədir; şrift miqyası 1-dir ki, yazını yalnız vidcet ayarı idarə etsin (`wsp` kimi). */
internal fun renderSky(
    context: Context,
    state: SkyWidgetState,
    size: DpSize,
    textScale: Float,
    alpha: Float,
    countdownOnRight: Boolean,
): Bitmap {
    val screen = context.resources.displayMetrics.density
    val area = (size.width.value * size.height.value).coerceAtLeast(1f)
    val density = Density(minOf(screen, sqrt(MAX_BITMAP_PIXELS / area)), fontScale = 1f)
    val width = (size.width.value * density.density).roundToInt().coerceAtLeast(1)
    val height = (size.height.value * density.density).roundToInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    CanvasDrawScope().draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = Canvas(bitmap.asImageBitmap()),
        size = Size(width.toFloat(), height.toFloat()),
    ) {
        drawSkyWidget(
            state = state,
            measurer = TextMeasurer(createFontFamilyResolver(context), density, LayoutDirection.Ltr),
            textScale = textScale,
            backgroundAlpha = alpha,
            countdownOnRight = countdownOnRight,
        )
    }
    return bitmap
}

private fun buildSkyState(context: Context): SkyWidgetState? {
    val settings = PrayerPreferences.getSettings()
    val point = settings.point ?: return null
    val now = currentEpochMillis()
    val days = PrayerDay.forLocalDates(PrayerUiFormat.localDate(now), count = 2, at = point, params = settings.params)
    val today = days.firstOrNull() ?: return null
    val include = settings.notify.ifEmpty { Prayer.entries.filter { it.isPrayer }.toSet() }
    val next = NextPrayer.after(now, days, include) ?: return null

    fun clock(atMillis: Long, source: TimeSource) =
        (if (source == TimeSource.ASTRONOMICAL) "" else "≈") + PrayerUiFormat.clock(atMillis)

    return SkyWidgetState(
        now = now,
        times = today.times.map { time ->
            val isNext = time.prayer == next.prayer
            SkyWidgetLabel(
                name = context.getString(labelResOf(time.prayer, today.dateIso)),
                // İşadan sonra növbəti fəcr sabahkıdır — mərkəzdəki saatla eyni olsun.
                clock = clock(if (isNext) next.atMillis else time.atMillis, time.source),
                atMillis = time.atMillis,
                prayer = time.prayer,
                isNext = isNext,
            )
        },
        marks = DayMarks.around(now, point, settings.params, settings.duhaMinutes, today).map {
            SkyWidgetLabel(context.getString(labelResOf(it.mark)), clock(it.atMillis, it.source), it.atMillis, prayer = null)
        },
        upcoming = days
            .flatMap { day -> day.times.map { day.dateIso to it } }
            .filter { (_, time) -> time.atMillis > now }
            .sortedBy { (_, time) -> time.atMillis }
            .take(SKY_UPCOMING_COUNT)
            .map { (dateIso, time) ->
                SkyWidgetLabel(
                    name = context.getString(labelResOf(time.prayer, dateIso)),
                    clock = clock(time.atMillis, time.source),
                    atMillis = time.atMillis,
                    prayer = time.prayer,
                )
            },
        nextName = context.getString(labelResOf(next.prayer, PrayerUiFormat.localDate(next.atMillis))),
        nextClock = PrayerUiFormat.clock(next.atMillis),
        nextAtMillis = next.atMillis,
        place = settings.placeName,
        east = context.getString(R.string.prayer_widget_east),
        west = context.getString(R.string.prayer_widget_west),
    )
}

private fun labelResOf(mark: DayMark): Int = when (mark) {
    DayMark.DUHA -> R.string.prayer_widget_duha
    DayMark.MIDNIGHT -> R.string.prayer_widget_midnight
    DayMark.LAST_THIRD -> R.string.prayer_widget_last_third
}

internal fun updateAllSkyWidgets(context: Context) {
    SkyGlanceWidget().refreshAllInstances(context, SkyWidgetReceiver::class.java, KEY_LAST_UPDATE)
}
