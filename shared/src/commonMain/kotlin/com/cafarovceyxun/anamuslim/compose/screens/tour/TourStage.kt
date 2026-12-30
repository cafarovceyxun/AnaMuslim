package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.theme.LocalAppTextScale
import com.cafarovceyxun.anamuslim.compose.theme.getAppTypography
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Səhnənin saatı — [timeMs] hamının oxuduğu tək dəyərdir. */
@Stable
internal class TourClock(val timeline: TourTimeline) {
    var timeMs by mutableFloatStateOf(0f)
        private set

    val step: Int by derivedStateOf { timeline.stepAt(timeMs) }

    fun advance(byMs: Float) {
        val next = timeMs + byMs
        timeMs = if (next >= timeline.totalMs) 0f else next
    }

    fun restart() {
        timeMs = 0f
    }

    /**
     * [step] addımına keçir. Nümunə dayanıbsa addımın **sonu** göstərilir: əvvəlində hələ heç nə baş verməyib və
     * toxunan adam nəticəni görməzdi.
     */
    fun seek(step: Int, playing: Boolean) {
        timeMs = if (playing) timeline.startOf(step).toFloat() else timeline.endOf(step) - 1f
    }
}

/** [playing] ikən saatı kadr-kadr irəlilədir; uzun fasilədən (arxa fon) sonra tullanmır. */
@Composable
internal fun RunTourClock(clock: TourClock, playing: Boolean) {
    LaunchedEffect(clock, playing) {
        if (!playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                clock.advance(((now - last) / 1_000_000f).coerceIn(0f, MAX_FRAME_MS))
                last = now
            }
        }
    }
}

/** Səhnələrin alıcısı: saat, toxunuş hədəfləri və «artıq toxunulub?» sualları. */
@Stable
internal class TourStageState(val clock: TourClock) {
    private val timeline get() = clock.timeline
    private val targets = mutableStateMapOf<String, Offset>()
    private var root: LayoutCoordinates? = null

    internal fun rootPlaced(coordinates: LayoutCoordinates) {
        root = coordinates
    }

    internal fun position(target: String): Offset? = targets[target]

    /**
     * Barmağın toxunduğu yer. Koordinat **ölçülür**, əl ilə yazılmır: düymənin yeri dildən, yazının
     * istiqamətindən və ekranın enindən asılıdır.
     */
    fun Modifier.tourTarget(name: String): Modifier = onGloballyPositioned { coordinates ->
        val stage = root?.takeIf { it.isAttached } ?: return@onGloballyPositioned
        val centre = Offset(coordinates.size.width / 2f, coordinates.size.height / 2f)
        val at = stage.localPositionOf(coordinates, centre)
        if (targets[name] != at) targets[name] = at
    }

    /** [step] addımının [ms]-i keçibmi. */
    @Composable
    fun after(step: Int, ms: Int = 0): Boolean =
        remember(this, step, ms) { derivedStateOf { clock.timeMs >= timeline.startOf(step) + ms } }.value

    /** [cue] nömrəli toxunuş baş veribmi. */
    @Composable
    fun touched(cue: Int): Boolean = remember(this, cue) {
        derivedStateOf { clock.timeMs >= timeline.downOf(timeline.cues[cue]) + TOUCH_RESPONSE_MS }
    }.value

    /** Barmaq [cue] nömrəli toxunuşda hələ ekrandadırmı. */
    @Composable
    fun held(cue: Int): Boolean = remember(this, cue) {
        derivedStateOf {
            val touch = timeline.cues[cue]
            clock.timeMs >= timeline.downOf(touch) + TOUCH_RESPONSE_MS && clock.timeMs < timeline.upOf(touch)
        }
    }.value

    /** Sürükləmənin gedişi — çəkiliş və ya `graphicsLayer` blokunda oxu, kompozisiyada yox. */
    fun drag(cue: Int): Float = timeline.dragAt(timeline.cues[cue], clock.timeMs)

    /** [step] addımının [fromMs]..[toMs] aralığı, 0f..1f. */
    fun during(step: Int, fromMs: Int, toMs: Int): Float {
        val start = timeline.startOf(step)
        return TourTimeline.fraction(clock.timeMs, start + fromMs, start + toMs)
    }
}

/**
 * Səhnənin çərçivəsi: [content] həmişə eyni [STAGE_WIDTH]×[STAGE_HEIGHT] ölçüdə qurulur və yerə uyğun
 * böyüyüb-kiçilir.
 *
 * Miqyas `graphicsLayer` yox, **sıxlıq** ilədir: mətn bulanmır, toxunuş hədəflərinin yeri isə əlavə çevirməsiz
 * düz çıxır. Şrift miqyası burada sıfırlanır, çünki səhnə şəkildir; oxunacaq mətn altdakı addımlardadır və o
 * böyüyür. Ekran oxuyucusu da yalnız addımları oxuyur.
 */
@Composable
internal fun TourStage(
    clock: TourClock,
    modifier: Modifier = Modifier,
    content: @Composable TourStageState.() -> Unit,
) {
    val state = remember(clock) { TourStageState(clock) }

    BoxWithConstraints(
        modifier = modifier.clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        val scale = minOf(maxWidth / STAGE_WIDTH, maxHeight / STAGE_HEIGHT, MAX_STAGE_SCALE)
        val density = LocalDensity.current

        CompositionLocalProvider(
            LocalDensity provides Density(density.density * scale, fontScale = 1f),
            LocalAppTextScale provides 1f,
        ) {
            MaterialTheme(colorScheme = colorScheme, typography = getAppTypography()) {
                Box(
                    Modifier
                        .size(STAGE_WIDTH, STAGE_HEIGHT)
                        .clip(StageShape)
                        .background(colorScheme.background)
                        .border(1.dp, colorScheme.outlineVariant, StageShape)
                        .onPlaced(state::rootPlaced),
                ) {
                    state.content()
                    TourFingerLayer(state)
                }
            }
        }
    }
}

@Composable
private fun TourFingerLayer(state: TourStageState) {
    // Mətnin rəngi həm düymənin yaşılında, həm də boş fonda, işıqlı və qaranlıq mövzuda seçilir.
    val ink = colorScheme.onSurface
    val rim = colorScheme.surface

    Canvas(Modifier.fillMaxSize()) {
        val clock = state.clock
        val finger = clock.timeline.fingerAt(clock.timeMs) ?: return@Canvas
        val from = state.position(finger.from) ?: return@Canvas
        val to = state.position(finger.to) ?: return@Canvas
        val centre = lerp(from, to, finger.travel)

        finger.ripple?.let { ripple ->
            drawCircle(
                color = ink.copy(alpha = 0.45f * (1f - ripple)),
                radius = (18f + 26f * ripple).dp.toPx(),
                center = centre,
                style = Stroke(2.5.dp.toPx()),
            )
        }

        if (finger.fingers == 1) {
            drawFinger(centre, finger, ink, rim)
        } else {
            repeat(finger.fingers) { index ->
                // İki barmaq çəpinə, üç barmaq üçbucaq kimi aralanır.
                val angle = -PI / 4 + index * 2 * PI / finger.fingers
                val reach = (26f + 46f * finger.spread).dp.toPx()
                drawFinger(
                    centre + Offset((cos(angle) * reach).toFloat(), (sin(angle) * reach).toFloat()),
                    finger,
                    ink,
                    rim,
                )
            }
        }
    }
}

private fun DrawScope.drawFinger(centre: Offset, finger: TourFinger, ink: Color, rim: Color) {
    val radius = (18f - 3.5f * finger.press).dp.toPx()
    drawCircle(ink.copy(alpha = (0.2f + 0.2f * finger.press) * finger.alpha), radius, centre)
    drawCircle(rim.copy(alpha = 0.7f * finger.alpha), radius, centre, style = Stroke(3.dp.toPx()))
    drawCircle(ink.copy(alpha = 0.8f * finger.alpha), radius, centre, style = Stroke(1.5.dp.toPx()))
}

internal val STAGE_WIDTH = 360.dp
internal val STAGE_HEIGHT = 380.dp

private val StageShape = RoundedCornerShape(24.dp)
private const val MAX_STAGE_SCALE = 1.6f
private const val MAX_FRAME_MS = 64f

/** Element toxunuşdan bir an sonra cavab verir. */
private const val TOUCH_RESPONSE_MS = 90
