package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.utils.prayer.SunDirection
import com.cafarovceyxun.anamuslim.utils.prayer.sunDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

private val Marble = Color(0xFFF0E7D8)
private val Gold = Color(0xFFE9B949)

private const val PILLAR = 0.66f
private const val SLAB = 0.17f

/**
 * Günəş saatı: mərmər lövhə və sütun, kölgə isə günəşin şəhərdəki **həqiqi** istiqaməti və
 * hündürlüyündən hesablanır. Baxış cənubadır: məşriq solda, məğrib sağdadır — standart görünüş kimi.
 *
 * Lövhənin kənarındakı altı nişan vaxtların yeridir, qızılı muncuq indiki anı göstərir: gecə kölgə
 * yoxdur, muncuq isə dövrəsini davam etdirir.
 */
@Composable
internal fun PrayerSundial(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val sun = remember(state.now, state.point) { sunDirection(state.now, state.point) }
    val marks = remember(state.cells, state.point) {
        state.cells.map { shadowSide(sunDirection(it.atMillis, state.point)) to it.isNext }
    }
    val grown = animatedProgress(1f)

    SceneCard(state, Brush.verticalGradient(sceneSky(state)), onOpen) {
        Canvas(Modifier.fillMaxWidth().height(sceneHeight())) {
            drawSundial(sun, marks, inlay = palette.hero, grown = grown)
        }
        SceneText(state, width = 116.dp)
    }
}

/** Kölgənin düşdüyü tərəf, lövhə üstündə vahid vektor (x — qərb, z — cənub). */
private fun shadowSide(sun: SunDirection): Vec3 = Vec3(sun.east.toFloat(), 0f, sun.north.toFloat()).unit()

private fun onDisc(angle: Float, radius: Float, y: Float = 0f) =
    Vec3(cos(angle) * radius, y, sin(angle) * radius)

private fun DrawScope.drawSundial(
    sun: SunDirection,
    marks: List<Pair<Vec3, Boolean>>,
    inlay: Color,
    grown: Float,
) {
    // x — qərb, z — cənub (tamaşaçıdan uzağa).
    val toSun = Vec3(-sun.east.toFloat(), sun.up.toFloat(), -sun.north.toFloat())
    val light = SceneLight(sun.altitudeDeg.toFloat(), toSun.x)
    val camera = Camera(
        eye = Vec3(0f, 2.05f, -3.3f),
        target = Vec3(0f, 0.1f, 0f),
        center = Offset(size.width * 0.69f, size.height * 0.33f),
        zoom = minOf(size.width * 0.98f, size.height * 2.1f),
    )
    val full = (2 * PI).toFloat()
    fun ring(radius: Float, y: Float = 0f) =
        List(96) { onDisc(full * it / 96, radius, y) }

    // Günəş tərəfdən səmada işıltı.
    val glow = Offset(size.width * (0.69f + 0.28f * toSun.x), size.height * 0.10f)
    drawRect(
        Brush.radialGradient(
            listOf(Color(0xFFFFE2A6).copy(alpha = 0.50f * light.day), Color.Transparent),
            center = glow,
            radius = size.width * 0.62f,
        ),
    )

    // Lövhənin altındakı yumşaq kölgə.
    repeat(6) { step ->
        drawPath(
            camera.polygon(ring(1.02f + step * 0.045f, -SLAB - 0.02f)),
            Color.Black.copy(alpha = 0.085f),
        )
    }

    // Qalınlıq: alt üz, sonra işığa görə rəngləri dəyişən yan üz.
    val left = camera.project(Vec3(-1f, 0f, 0f)).x
    val right = camera.project(Vec3(1f, 0f, 0f)).x
    val side = convexHull(
        ring(1f).map(camera::project) + ring(1f, -SLAB).map(camera::project),
    ).toPath()
    drawPath(
        side,
        Brush.horizontalGradient(
            0f to light.on(Marble, 0.42f + 0.26f * max(0f, -toSun.x)),
            0.5f to light.on(Marble, 0.60f),
            1f to light.on(Marble, 0.42f + 0.26f * max(0f, toSun.x)),
            startX = left,
            endX = right,
        ),
    )

    val top = camera.polygon(ring(1f))
    drawPath(
        top,
        Brush.linearGradient(
            listOf(light.on(Marble, 1f), light.on(Marble, 0.84f)),
            start = Offset(if (toSun.x < 0) left else right, camera.project(Vec3(0f, 0f, 1f)).y),
            end = Offset(if (toSun.x < 0) right else left, camera.project(Vec3(0f, 0f, -1f)).y),
        ),
    )
    drawPath(top, Color.White.copy(alpha = 0.22f + 0.3f * light.day), style = Stroke(1.2.dp.toPx()))

    // Oyma həlqələr: tünd xəttin altında açıq xətt daşın kəsiyi kimi oxunur.
    val groove = light.on(Color(0xFF8C7A5E), 0.85f)
    val lip = Color.White.copy(alpha = 0.15f + 0.4f * light.day)
    fun engrave(path: Path, width: Float) {
        drawContext.canvas.save()
        drawContext.canvas.translate(0f, width)
        drawPath(path, lip, style = Stroke(width))
        drawContext.canvas.restore()
        drawPath(path, groove, style = Stroke(width))
    }
    val fit = (size.height / 244.dp.toPx()).coerceIn(0.5f, 1f)
    val thin = 1.dp.toPx() * (0.4f + 0.6f * fit)
    engrave(camera.polygon(ring(0.80f)), thin)
    engrave(camera.polygon(ring(0.76f)), thin * 0.7f)

    repeat(48) { index ->
        val angle = full * index / 48
        val long = index % 4 == 0
        drawLine(
            color = groove,
            start = camera.project(onDisc(angle, if (long) 0.66f else 0.71f)),
            end = camera.project(onDisc(angle, 0.76f)),
            strokeWidth = if (long) thin * 1.6f else thin * 0.8f,
        )
    }

    // Ortada səkkizguşəli ulduz — tətbiqin mövzu rəngində.
    repeat(2) { turn ->
        val star = List(4) { onDisc(full * (it + 0.5f * turn) / 4, 0.46f) }
        drawPath(camera.polygon(star), light.on(inlay).copy(alpha = 0.40f))
    }
    engrave(camera.polygon(ring(0.50f)), thin)

    // Kölgə: sütunun oturacağı ilə təpəsinin izi arasındakı qabarıq forma.
    val bottom = pillar(0.085f, 0f)
    val shoulder = pillar(0.052f, PILLAR * 0.86f)
    val tip = Vec3(0f, PILLAR, 0f)
    val strength = smoothStep(0.0f, 0.10f, toSun.y)
    if (strength > 0f) {
        fun dropped(p: Vec3): Vec3 {
            val k = p.y / toSun.y * grown
            return Vec3(p.x - toSun.x * k, 0f, p.z - toSun.z * k)
        }
        clipPath(top) {
            // Kənarı yumşaq: hər qat bir az daha geniş və daha solğundur.
            listOf(1.45f, 1.2f, 1f).forEach { wide ->
                val cast = bottom.map { Vec3(it.x * wide, 0f, it.z * wide) } +
                    shoulder.map { dropped(Vec3(it.x * wide, it.y, it.z * wide)) } + dropped(tip)
                // Alçaq günəşdə kölgə çox uzanır; kameranın arxasına keçməsin.
                val near = cast.map { it.limited(2.2f) }
                drawPath(
                    convexHull(near.map(camera::project)).toPath(),
                    Color(0xFF1A1630).copy(alpha = 0.19f * strength),
                )
            }
        }
    }
    drawPath(camera.polygon(ring(0.15f)), Color.Black.copy(alpha = 0.16f))

    // Vaxtların nişanları və indiki an.
    marks.forEach { (direction, isNext) ->
        val at = camera.project(direction * 0.89f)
        val radius = (if (isNext) 5.5.dp else 3.5.dp).toPx() * fit
        drawOval(
            color = groove,
            topLeft = Offset(at.x - radius * 1.25f, at.y - radius * 0.72f),
            size = Size(radius * 2.5f, radius * 1.6f),
        )
        drawOval(
            color = if (isNext) inlay else light.on(Color.White, 0.95f),
            topLeft = Offset(at.x - radius, at.y - radius * 0.62f),
            size = Size(radius * 2f, radius * 1.24f),
        )
    }

    val now = shadowSide(sun) * 0.89f
    fun bead() {
        val at = camera.project(now) - Offset(0f, 4.5.dp.toPx() * fit)
        val radius = 6.5.dp.toPx() * (0.25f + 0.75f * fit)
        drawOval(
            Color.Black.copy(alpha = 0.30f),
            Offset(at.x - radius, at.y + radius * 0.25f),
            Size(radius * 2f, radius * 1.1f),
        )
        drawCircle(Gold.copy(alpha = 0.28f), radius * 1.9f, at)
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0xFFFFF3CF), Gold, Color(0xFF8A5F12)),
                center = at + Offset(-radius * 0.35f, -radius * 0.4f),
                radius = radius * 1.5f,
            ),
            radius,
            at,
        )
    }

    val beadBehind = now.z > 0f
    if (beadBehind) bead()

    drawPillar(camera, bottom, shoulder, tip, toSun, light)
    if (!beadBehind) bead()
}

private fun Vec3.limited(radius: Float): Vec3 {
    val length = sqrt(x * x + z * z)
    return if (length <= radius) this else Vec3(x * radius / length, y, z * radius / length)
}

/** Sütunun [y] hündürlüyündəki dörd küncü; bir küncü tamaşaçıya baxır ki, iki üzü görünsün. */
private fun pillar(half: Float, y: Float): List<Vec3> =
    List(4) { onDisc((-PI / 2 + it * PI / 2).toFloat(), half * 1.41f, y) }

private fun DrawScope.drawPillar(
    camera: Camera,
    bottom: List<Vec3>,
    shoulder: List<Vec3>,
    tip: Vec3,
    toSun: Vec3,
    light: SceneLight,
) {
    fun face(points: List<Vec3>) {
        val middle = points.reduce(Vec3::plus) * (1f / points.size)
        var normal = ((points[1] - points[0]) cross (points[2] - points[0])).unit()
        if (normal.x * middle.x + normal.z * middle.z < 0f) normal *= -1f
        if ((normal dot (camera.eye - middle)) <= 0f) return

        val lit = max(0f, normal dot toSun)
        val shade = 0.50f + 0.13f * (normal.x * 0.5f + 0.5f) + 0.46f * lit
        val screen = points.map(camera::project)
        drawPath(
            screen.toPath(),
            Brush.verticalGradient(
                listOf(light.on(Marble, shade + 0.06f), light.on(Marble, shade - 0.10f)),
                startY = screen.minOf { it.y },
                endY = screen.maxOf { it.y },
            ),
        )
    }

    repeat(4) { i ->
        val j = (i + 1) % 4
        face(listOf(bottom[i], bottom[j], shoulder[j], shoulder[i]))
    }
    repeat(4) { i -> face(listOf(shoulder[i], shoulder[(i + 1) % 4], tip)) }

    // Tamaşaçıya baxan tində işıq zolağı.
    drawLine(
        Color.White.copy(alpha = 0.20f + 0.35f * light.day),
        camera.project(bottom[0]),
        camera.project(shoulder[0]),
        1.dp.toPx(),
    )
}
