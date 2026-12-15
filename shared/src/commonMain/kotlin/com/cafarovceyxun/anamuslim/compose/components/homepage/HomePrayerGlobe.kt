package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.utils.prayer.GeoPoint
import com.cafarovceyxun.anamuslim.utils.prayer.location.CityCatalog
import com.cafarovceyxun.anamuslim.utils.prayer.subsolarPoint
import com.cafarovceyxun.anamuslim.utils.qibla.QiblaMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Yer səthinin vahid vektoru: y — şimal qütbü, z — 0° meridian, x — 90° şərq. */
internal fun GeoPoint.onSphere(): Vec3 {
    val lat = latitude * PI / 180
    val lon = longitude * PI / 180
    return Vec3((cos(lat) * sin(lon)).toFloat(), sin(lat).toFloat(), (cos(lat) * cos(lon)).toFloat())
}

/** Kürəni elə çevirir ki, [centre] düz tamaşaçıya baxsın: nəticədə z tamaşaçıya doğrudur. */
internal class GlobeView(centre: GeoPoint) {
    private val front = centre.onSphere()
    private val east = (Vec3(0f, 1f, 0f) cross front).unit()
    private val north = front cross east

    fun turn(point: Vec3) = Vec3(point dot east, point dot north, point dot front)
}

/** Şəhərlərin səthdəki yerləri; siyahı tətbiqin öz kataloqudur və proses boyu bir dəfə oxunur. */
private object CityLights {
    private var points: List<Vec3>? = null

    suspend fun load(): List<Vec3> = points ?: withContext(Dispatchers.Default) {
        CityCatalog.parse(Res.readBytes(CityCatalog.RESOURCE_PATH).decodeToString())
            .points().map { it.onSphere() }
    }.also { points = it }
}

private const val SHADING = 144

/**
 * Yer kürəsi kosmosdan: gündüz–gecə sərhədi indiki anın həqiqi sərhədidir, qaranlıq tərəfdə
 * şəhərlərin işıqları yanır. İstifadəçinin yeri nişanlanır, oradan Məkkəyə qövs çəkilir.
 */
@Composable
internal fun PrayerGlobe(state: HomePrayerState, onOpen: () -> Unit) {
    val theme = LocalHomePalette.current.hero
    val view = remember(state.point) {
        GlobeView(GeoPoint(state.point.latitude * 0.62, state.point.longitude - 6.0))
    }
    val sun = remember(state.now, view) { view.turn(subsolarPoint(state.now).onSphere()) }
    val cities by produceState(emptyList<Vec3>()) { value = CityLights.load() }
    val surface by produceState<ImageBitmap?>(null, sun, theme) {
        value = withContext(Dispatchers.Default) { shadeGlobe(sun, theme) }
    }
    val dots = remember(cities, sun, view) { splitByLight(cities.map(view::turn), sun) }
    val arc = animatedProgress(1f)
    val space = listOf(lerp(Color(0xFF05070F), theme, 0.10f), lerp(Color(0xFF0C1430), theme, 0.22f))

    SceneCard(state, Brush.verticalGradient(space), onOpen) {
        Canvas(Modifier.fillMaxWidth().height(sceneHeight())) {
            val radius = minOf(size.height * 0.47f, size.width * 0.30f)
            val centre = Offset(size.width - radius * 1.22f, size.height * 0.50f)

            drawGlobe(centre, radius, surface, dots, sun)
            drawRoute(
                centre,
                radius,
                from = view.turn(state.point.onSphere()),
                to = view.turn(QiblaMath.KAABA.onSphere()),
                progress = arc,
            )
        }
        SceneText(state, width = 136.dp)
    }
}

private class CityDots(val lit: List<Vec3>, val dark: List<Vec3>)

private fun splitByLight(points: List<Vec3>, sun: Vec3): CityDots {
    val (lit, dark) = points.filter { it.z > 0.04f }.partition { (it dot sun) > -0.04f }
    return CityDots(lit, dark)
}

/**
 * Kürənin səthi nöqtə-nöqtə hesablanır: işıq günəş bucağından, kənardakı mavi haşiyə isə atmosferin
 * qalınlığından gəlir. Kiçik şəkil bir dəfə (dəqiqədə) qurulur və böyüdülərək çəkilir.
 */
private fun shadeGlobe(sun: Vec3, theme: Color): ImageBitmap {
    val image = ImageBitmap(SHADING, SHADING)
    val canvas = Canvas(image)
    val paint = Paint().apply { isAntiAlias = false }
    val day = lerp(Color(0xFF2C7FB8), theme, 0.34f)
    val deep = lerp(Color(0xFF0B3C66), theme, 0.30f)
    val night = Color(0xFF070B1C)
    val dusk = Color(0xFFD9794A)
    val air = Color(0xFF9FD4FF)
    val half = SHADING / 2f
    val glint = (sun + Vec3(0f, 0f, 1f)).unit()

    for (row in 0 until SHADING) for (column in 0 until SHADING) {
        var x = (column + 0.5f - half) / half
        var y = (half - row - 0.5f) / half
        val distance = sqrt(x * x + y * y)
        // Dairədən kənar nöqtələr kənarın rəngini alır ki, böyüdüləndə haşiyə qaralmasın.
        if (distance > 1f) {
            x /= distance
            y /= distance
        }
        val normal = Vec3(x, y, sqrt((1f - x * x - y * y).coerceAtLeast(0f)))
        val sunlit = normal dot sun
        val amount = smoothStep(-0.16f, 0.22f, sunlit)
        val rim = (1f - normal.z).pow(3)

        var color = lerp(night, lerp(deep, day, smoothStep(0f, 0.9f, sunlit)), amount)
        val twilight = smoothStep(-0.16f, 0f, sunlit) * (1f - smoothStep(0f, 0.20f, sunlit))
        color = lerp(color, dusk, twilight * 0.34f)
        color = lerp(color, Color.White, (normal dot glint).coerceAtLeast(0f).pow(42) * 0.38f * amount)
        color = lerp(color, air, rim * (0.12f + 0.60f * amount))

        paint.color = color
        canvas.drawRect(Rect(column.toFloat(), row.toFloat(), column + 1f, row + 1f), paint)
    }
    return image
}

private fun DrawScope.drawGlobe(
    centre: Offset,
    radius: Float,
    surface: ImageBitmap?,
    dots: CityDots,
    sun: Vec3,
) {
    fun place(point: Vec3) = Offset(centre.x + point.x * radius, centre.y - point.y * radius)

    // Atmosfer: işıqlı tərəfdə daha parlaqdır.
    val bright = 0.35f + 0.65f * smoothStep(-0.8f, 0.5f, sun.z)
    val haloAt = centre + Offset(sun.x, -sun.y) * (radius * 0.07f)
    drawCircle(
        Brush.radialGradient(
            0.80f to Color(0xFF7FC4FF).copy(alpha = 0.50f * bright),
            0.90f to Color(0xFF4C93DC).copy(alpha = 0.16f * bright),
            1f to Color.Transparent,
            center = haloAt,
            radius = radius * 1.24f,
        ),
        radius * 1.24f,
        haloAt,
    )

    val disc = Path().apply { addOval(Rect(centre, radius)) }
    if (surface == null) {
        drawPath(disc, Color(0xFF070B1C))
        return
    }
    clipPath(disc) {
        drawImage(
            image = surface,
            dstOffset = IntOffset((centre.x - radius).roundToInt(), (centre.y - radius).roundToInt()),
            dstSize = IntSize((radius * 2).roundToInt() + 1, (radius * 2).roundToInt() + 1),
            filterQuality = FilterQuality.High,
        )
    }

    val dot = 1.5.dp.toPx() * (0.35f + 0.65f * radius / 108.dp.toPx())
    // Kənara yaxınlaşan şəhərlər perspektivdə sıxlaşır — ayrıca kiçiltməyə ehtiyac yoxdur.
    drawPoints(
        dots.lit.map(::place), PointMode.Points,
        Color(0xFFF2F7E4).copy(alpha = 0.62f), dot, StrokeCap.Round,
    )
    val lamps = dots.dark.map(::place)
    drawPoints(lamps, PointMode.Points, Color(0xFFFFB24D).copy(alpha = 0.20f), dot * 2.8f, StrokeCap.Round)
    drawPoints(lamps, PointMode.Points, Color(0xFFFFD991), dot, StrokeCap.Round)
}

/** [from]-dan [to]-ya böyük dairə, ortada səthdən qalxmış — arxa tərəfə düşən hissə çəkilmir. */
private fun DrawScope.drawRoute(centre: Offset, radius: Float, from: Vec3, to: Vec3, progress: Float) {
    fun place(point: Vec3) = Offset(centre.x + point.x * radius, centre.y - point.y * radius)
    val angle = acos((from dot to).coerceIn(-1f, 1f))

    if (angle > 0.02f) {
        val path = Path()
        var drawing = false
        val steps = 60
        for (i in 0..(steps * progress).roundToInt()) {
            val t = i / steps.toFloat()
            val onGround = (from * sin((1 - t) * angle) + to * sin(t * angle)) * (1f / sin(angle).coerceAtLeast(1e-3f))
            val point = onGround.unit() * (1f + 0.30f * sin(PI.toFloat() * t) * minOf(1f, angle * 1.6f))
            val hidden = point.z < 0f && point.x * point.x + point.y * point.y < 1f
            val at = place(point)
            when {
                hidden -> drawing = false
                drawing -> path.lineTo(at.x, at.y)
                else -> {
                    path.moveTo(at.x, at.y)
                    drawing = true
                }
            }
        }
        drawPath(path, Color.White.copy(alpha = 0.22f), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path, Color(0xFFFFE08A), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }

    if (to.z > 0f) {
        val at = place(to)
        val side = 4.dp.toPx()
        val frame = side + 1.5.dp.toPx()
        drawRect(Color(0xFFFFE08A), at - Offset(frame, frame), Size(frame * 2, frame * 2))
        drawRect(Color(0xFF111111), at - Offset(side, side), Size(side * 2, side * 2))
        drawRect(Color(0xFFE9B949), at - Offset(side, side * 0.45f), Size(side * 2, side * 0.36f))
    }

    val here = place(from)
    drawCircle(Color.White.copy(alpha = 0.28f), 7.5.dp.toPx(), here)
    drawCircle(Color.White, 4.dp.toPx(), here)
    drawCircle(Color(0xFFE5484D), 2.6.dp.toPx(), here)
}
