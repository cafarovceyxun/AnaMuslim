package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.utils.prayer.sunDirection
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val Stone = Color(0xFFF2E8DA)
private val WindowGlow = Color(0xFFFFC56B)
private val Finial = Color(0xFFE9C46A)

/**
 * Məscid həyəti: günbəzlər və minarələr günəşin şəhərdəki həqiqi tərəfindən işıqlanır, günəşin özü
 * də səmada həmin yerdədir. Qaranlıq düşəndə pəncərələr yanır və ulduzlar çıxır. Günbəzlər tətbiqin
 * mövzu rəngindədir.
 */
@Composable
internal fun PrayerMosque(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val sky = sceneSky(state)
    val sun = remember(state.now, state.point) { sunDirection(state.now, state.point) }

    val light = SceneLight(sun.altitudeDeg.toFloat(), -sun.east.toFloat())
    val floor = light.on(lerp(Stone, sky.last(), 0.35f), 0.62f)

    SceneCard(state, Brush.verticalGradient(sky), onOpen, footer = floor) {
        Canvas(Modifier.fillMaxWidth().height(sceneHeight())) {
            val ground = size.height * 0.83f

            drawStars(1f - light.day, ground)
            clipRect(bottom = ground) { drawSun(light, sun.up.toFloat(), ground) }
            drawHills(ground, sky.last(), light)

            val unit = minOf(size.width * 0.22f, size.height * 0.445f)
            val centre = Offset(size.width * 0.70f, ground)
            val mosque = Mosque(centre, unit, light, palette.hero)

            // Cilalı mərmər həyət: binanın əksi, üstündə uzaqlaşdıqca solan daş rəngi.
            scale(1f, -0.62f, pivot = centre) { mosque.draw(this) }
            drawRect(
                Brush.verticalGradient(
                    listOf(floor.copy(alpha = 0.66f), floor),
                    startY = ground,
                    endY = size.height,
                ),
                topLeft = Offset(0f, ground),
            )
            drawTiles(ground, light)

            mosque.draw(this)
        }
        SceneText(state, width = 124.dp)
    }
}

private val stars = Random(11).let { random ->
    List(60) { Triple(random.nextFloat(), random.nextFloat(), random.nextFloat()) }
        // Soldakı yazının üstünə ulduz düşməsin — rəqəmin nöqtəsi kimi oxunur.
        .filterNot { (x, y, _) -> x < 0.46f && y > 0.18f }
}

private fun DrawScope.drawStars(amount: Float, ground: Float) {
    if (amount <= 0f) return
    stars.forEach { (x, y, power) ->
        drawCircle(
            Color.White.copy(alpha = amount * (0.25f + 0.65f * power)),
            radius = (0.6f + power * 0.9f).dp.toPx(),
            center = Offset(x * size.width, y * ground * 0.85f),
        )
    }
}

private fun DrawScope.drawSun(light: SceneLight, up: Float, ground: Float) {
    val visible = smoothStep(-0.16f, 0.02f, up)
    if (visible <= 0f) return

    val at = Offset(size.width * (0.70f + 0.27f * light.side), ground - up.coerceAtLeast(-0.1f) * ground * 0.92f)
    val core = lerp(Color(0xFFFFF4D6), Color(0xFFFFC27A), light.warm)
    drawCircle(
        Brush.radialGradient(
            listOf(core.copy(alpha = 0.55f * visible), core.copy(alpha = 0.16f * visible), Color.Transparent),
            center = at,
            radius = size.width * 0.46f,
        ),
        radius = size.width * 0.46f,
        center = at,
    )
    drawCircle(core.copy(alpha = visible), 10.dp.toPx(), at)
}

private fun DrawScope.drawHills(ground: Float, haze: Color, light: SceneLight) {
    fun range(height: Float, shift: Float, color: Color) {
        val path = Path().apply {
            moveTo(0f, ground)
            lineTo(0f, ground - height * 0.5f)
            cubicTo(
                size.width * (0.18f + shift), ground - height * 1.3f,
                size.width * (0.34f + shift), ground - height * 0.1f,
                size.width * 0.55f, ground - height * 0.55f,
            )
            cubicTo(
                size.width * (0.70f - shift), ground - height * 0.95f,
                size.width * (0.86f - shift), ground - height * 1.25f,
                size.width, ground - height * 0.45f,
            )
            lineTo(size.width, ground)
            close()
        }
        drawPath(path, color)
    }
    val far = light.on(Color(0xFF6F7FA0), 0.85f)
    range(size.height * 0.15f, 0.02f, lerp(far, haze, 0.62f))
    range(size.height * 0.085f, 0.12f, lerp(far, haze, 0.32f))
}

/** Həyətin perspektivdə uzaqlaşan daş xətləri. */
private fun DrawScope.drawTiles(ground: Float, light: SceneLight) {
    val line = Color.White.copy(alpha = 0.07f + 0.10f * light.day)
    val centre = size.width * 0.70f
    val depth = size.height - ground
    for (i in -11..7) {
        drawLine(
            line,
            Offset(centre + i * size.width * 0.085f, ground),
            Offset(centre + i * size.width * 0.21f, size.height),
            1.dp.toPx(),
        )
    }
    listOf(0.10f, 0.27f, 0.55f).forEach { t ->
        drawLine(line, Offset(0f, ground + depth * t), Offset(size.width, ground + depth * t), 1.dp.toPx())
    }
}

/** Bina — bütün ölçülər [unit]-lə, [base] isə oturacağın ortasıdır. */
private class Mosque(
    private val base: Offset,
    private val unit: Float,
    private val light: SceneLight,
    private val dome: Color,
) {
    private val lamps = 1f - light.day

    private fun x(value: Float) = base.x + value * unit
    private fun y(value: Float) = base.y - value * unit

    fun draw(scope: DrawScope) = with(scope) {
        minaret(-1.18f, 1.26f, 0.050f, 0.80f)
        minaret(1.18f, 1.26f, 0.050f, 0.80f)

        arcade(-1.20f, -0.76f)
        arcade(0.76f, 1.20f)

        domeOn(-0.60f, 0.60f, 0.20f, 0.86f)
        domeOn(0.60f, 0.60f, 0.20f, 0.86f)
        block(-0.82f, 0.82f, 0f, 0.60f, 0.92f)
        band(-0.82f, 0.82f, 0.60f)
        listOf(-0.64f, -0.44f, 0.44f, 0.64f).forEach { arch(it, 0.10f, 0.13f, 0.28f) }

        drum(0.50f, 0.60f, 0.76f)
        domeOn(0f, 0.76f, 0.47f, 1f)

        block(-0.29f, 0.29f, 0f, 0.70f, 1f)
        band(-0.29f, 0.29f, 0.70f)
        arch(0f, 0f, 0.36f, 0.56f, deep = true)

        minaret(-0.98f, 1.66f, 0.066f, 1f)
        minaret(0.98f, 1.66f, 0.066f, 1f)
    }

    /** Silindrin işığı: parlaq zolaq günəş tərəfə sürüşür, kənarlar kölgədə qalır. */
    private fun round(color: Color, left: Float, right: Float, tone: Float): Brush {
        val peak = 0.5f + 0.30f * light.side.coerceIn(-1f, 1f)
        return Brush.horizontalGradient(
            0f to light.on(color, 0.50f * tone),
            peak to light.on(color, 1f * tone),
            1f to light.on(color, 0.46f * tone),
            startX = left,
            endX = right,
        )
    }

    private fun DrawScope.block(from: Float, to: Float, low: Float, high: Float, tone: Float) {
        val sunny = 0.10f * light.side * light.day
        drawRect(
            Brush.linearGradient(
                listOf(light.on(Stone, (0.80f - sunny) * tone), light.on(Stone, (0.80f + sunny) * tone)),
                start = Offset(x(from), y(high)),
                end = Offset(x(to), y(high)),
            ),
            Offset(x(from), y(high)),
            Size((to - from) * unit, (high - low) * unit),
        )
        // Yerə yaxın hissə bir az tündləşir — bina havada qalmasın.
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f)),
                startY = y(high),
                endY = y(low),
            ),
            Offset(x(from), y(high)),
            Size((to - from) * unit, (high - low) * unit),
        )
    }

    private fun DrawScope.band(from: Float, to: Float, at: Float) {
        val height = 0.030f * unit
        drawRect(
            light.on(Stone, 1f),
            Offset(x(from) - height * 0.5f, y(at) - height),
            Size((to - from) * unit + height, height),
        )
        drawRect(
            Color.Black.copy(alpha = 0.20f),
            Offset(x(from), y(at)),
            Size((to - from) * unit, height * 0.8f),
        )
    }

    private fun archPath(centre: Float, low: Float, width: Float, height: Float): Path {
        val left = x(centre - width / 2)
        val right = x(centre + width / 2)
        val spring = y(low + height * 0.58f)
        val top = y(low + height)
        return Path().apply {
            moveTo(left, y(low))
            lineTo(left, spring)
            cubicTo(left, spring - (spring - top) * 0.62f, x(centre) - width * unit * 0.16f, top + (spring - top) * 0.16f, x(centre), top)
            cubicTo(x(centre) + width * unit * 0.16f, top + (spring - top) * 0.16f, right, spring - (spring - top) * 0.62f, right, spring)
            lineTo(right, y(low))
            close()
        }
    }

    /** Dərin tağ: içi qaranlıqdır, gecə isə içəridən işıq gəlir. */
    private fun DrawScope.arch(centre: Float, low: Float, width: Float, height: Float, deep: Boolean = false) {
        val outer = archPath(centre, low, width, height)
        val shade = light.on(Stone, 0.30f)
        drawPath(
            outer,
            Brush.verticalGradient(
                listOf(lerp(shade, WindowGlow, 0.50f * lamps), lerp(shade, WindowGlow, 0.95f * lamps)),
                startY = y(low + height),
                endY = y(low),
            ),
        )
        if (deep) {
            // Tağın qalınlığı: kənardan içəri daralan üç pillə.
            listOf(0.86f to 0.42f, 0.72f to 0.36f, 0.58f to 0.28f).forEach { (part, tone) ->
                drawPath(
                    archPath(centre, low, width * part, height * (0.10f + part * 0.90f)),
                    lerp(light.on(Stone, tone), WindowGlow, (0.50f + (1f - part)) * lamps),
                )
            }
            drawPath(archPath(centre, low, width * 0.34f, height * 0.56f), lerp(light.on(dome, 0.55f), Color(0xFF3A230E), 0.45f))
        }
        drawPath(outer, light.on(Stone, 1f).copy(alpha = 0.75f), style = Stroke(0.012f * unit))
    }

    private fun DrawScope.arcade(from: Float, to: Float) {
        block(from, to, 0f, 0.34f, 0.84f)
        band(from, to, 0.34f)
        val count = 3
        repeat(count) {
            val centre = from + (to - from) * (it + 0.5f) / count
            arch(centre, 0f, 0.105f, 0.25f)
        }
    }

    private fun DrawScope.drum(half: Float, low: Float, high: Float) {
        drawRect(
            round(Stone, x(-half), x(half), 0.94f),
            Offset(x(-half), y(high)),
            Size(half * 2 * unit, (high - low) * unit),
        )
        // Pəncərələr silindrin üstündədir: kənara doğru sıxlaşır və daralır.
        for (i in -4..4) {
            val angle = i * 0.33f
            val centre = sin(angle) * half * 0.97f
            arch(centre, low + 0.03f, 0.062f * cos(angle), high - low - 0.05f)
        }
        band(-half, half, high)
    }

    /** Günbəz: kürə kimi işıqlanır, təpəsi bir az sivridir. */
    private fun DrawScope.domeOn(centre: Float, low: Float, radius: Float, tone: Float) {
        val r = radius * unit
        val cx = x(centre)
        val foot = y(low)
        val top = foot - r * 1.16f
        val path = Path().apply {
            moveTo(cx - r * 0.95f, foot)
            cubicTo(cx - r * 1.10f, foot - r * 0.46f, cx - r * 0.70f, foot - r * 0.96f, cx, top)
            cubicTo(cx + r * 0.70f, foot - r * 0.96f, cx + r * 1.10f, foot - r * 0.46f, cx + r * 0.95f, foot)
            close()
        }
        val lit = lerp(dome, Color.White, 0.42f)
        drawPath(
            path,
            Brush.radialGradient(
                0f to light.on(lit, tone),
                0.34f to light.on(lerp(dome, Color.White, 0.12f), 0.96f * tone),
                0.78f to light.on(dome, 0.62f * tone),
                1f to light.on(dome, 0.34f * tone),
                center = Offset(cx + r * 0.46f * light.side, foot - r * 0.66f),
                radius = r * 1.55f,
            ),
        )
        // Qabırğalar meridian kimi əyilir və kürənin həcmini göstərir.
        for (i in -3..3) {
            if (i == 0) continue
            val bulge = i / 3.6f
            val rib = Path().apply {
                moveTo(cx + r * 0.95f * bulge, foot)
                cubicTo(
                    cx + r * 1.10f * bulge, foot - r * 0.46f,
                    cx + r * 0.70f * bulge, foot - r * 0.96f,
                    cx, top,
                )
            }
            drawPath(rib, Color.Black.copy(alpha = 0.10f), style = Stroke(0.010f * unit))
        }

        // Aypara qülləsi.
        val mast = r * 0.24f + 0.03f * unit
        val gold = light.on(Finial, 1f)
        drawLine(gold, Offset(cx, top + 1f), Offset(cx, top - mast), 0.016f * unit)
        drawCircle(gold, 0.020f * unit, Offset(cx, top - mast * 0.36f))
        crescent(Offset(cx, top - mast - 0.034f * unit), 0.036f * unit, gold)
    }

    private fun DrawScope.crescent(at: Offset, radius: Float, color: Color) {
        val full = Path().apply { addOval(Rect(at, radius)) }
        val bite = Path().apply { addOval(Rect(at - Offset(0f, radius * 0.46f), radius * 0.80f)) }
        drawPath(
            Path().apply { op(full, bite, PathOperation.Difference) },
            color,
        )
    }

    private fun DrawScope.minaret(centre: Float, height: Float, half: Float, tone: Float) {
        fun shaft(width: Float, low: Float, high: Float, color: Color = Stone, strength: Float = tone) {
            drawRect(
                round(color, x(centre - width), x(centre + width), strength),
                Offset(x(centre - width), y(high)),
                Size(width * 2 * unit, (high - low) * unit),
            )
        }

        shaft(half * 1.35f, 0f, height * 0.20f)
        shaft(half, height * 0.20f, height * 0.56f)
        shaft(half * 0.80f, height * 0.56f, height * 0.80f)
        listOf(height * 0.56f to half * 1.55f, height * 0.80f to half * 1.30f).forEach { (at, width) ->
            shaft(width * 0.82f, at - 0.034f, at - 0.016f, strength = tone * 0.72f)
            shaft(width, at - 0.016f, at + 0.018f)
            if (lamps > 0f) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(WindowGlow.copy(alpha = 0.38f * lamps), Color.Transparent),
                        center = Offset(x(centre), y(at + 0.03f)),
                        radius = width * unit * 1.7f,
                    ),
                    width * unit * 1.7f,
                    Offset(x(centre), y(at + 0.03f)),
                )
            }
        }
        shaft(half * 0.62f, height * 0.80f, height * 0.86f)

        val cap = Path().apply {
            moveTo(x(centre - half * 0.86f), y(height * 0.86f))
            lineTo(x(centre), y(height))
            lineTo(x(centre + half * 0.86f), y(height * 0.86f))
            close()
        }
        drawPath(cap, round(dome, x(centre - half), x(centre + half), tone))
        val gold = light.on(Finial, tone)
        drawLine(gold, Offset(x(centre), y(height)), Offset(x(centre), y(height + 0.06f)), 0.012f * unit)
        crescent(Offset(x(centre), y(height + 0.082f)), 0.024f * unit, gold)
    }
}
