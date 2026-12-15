package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.utils.prayer.sunDirection
import kotlin.math.abs

/**
 * Altı sütun: hər birinin hündürlüyü həmin vaxtda günəşin üfüqdən həqiqi hündürlüyüdür — fəcr və
 * işa alçaq, zöhr ən uca. Kürə günəşdir və sütunların üstü ilə indiki ana doğru gedir.
 */
@Composable
internal fun PrayerBlocks(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val heights = remember(state.cells, state.point) {
        state.cells.map { columnHeight(sunDirection(it.atMillis, state.point).altitudeDeg.toFloat()) }
    }
    val ball = remember(state.now, state.point) {
        columnHeight(sunDirection(state.now, state.point).altitudeDeg.toFloat())
    }
    val grown = animatedProgress(1f)

    HomeSurfaceBox {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(top = prayerSized(10.dp, 16.dp), bottom = prayerSized(8.dp, 12.dp)),
        ) {
            PrayerHeading(state, Modifier.padding(horizontal = homeInnerPadding()))
            Canvas(
                Modifier
                    .padding(horizontal = 6.dp)
                    .fillMaxWidth()
                    .height(prayerSized(62.dp, 116.dp)),
            ) {
                drawBlocks(state, heights, ball, grown, palette)
            }
            PlainPrayerColumns(state, Modifier.padding(horizontal = 6.dp).padding(top = 6.dp))
        }
    }
}

/** Günəşin hündürlüyü → sütunun payı. Üfüqün 18° altı sıfıra yaxındır, 75° isə tam sütundur. */
internal fun columnHeight(altitudeDeg: Float): Float = ((altitudeDeg + 24f) / 99f).coerceIn(0.10f, 1f)

private fun DrawScope.drawBlocks(
    state: HomePrayerState,
    heights: List<Float>,
    ball: Float,
    grown: Float,
    palette: HomePalette,
) {
    val count = heights.size
    if (count == 0) return

    val rtl = layoutDirection == LayoutDirection.Rtl
    val floor = size.height - 8.dp.toPx()
    val tallest = heights.max()
    // Qışda günəş alçaqdır — fərq yenə də görünsün deyə günün ən uca sütunu yerin hamısını tutur.
    val room = size.height - 40.dp.toPx()
    val step = size.width / count
    val half = step * 0.29f
    val eye = Offset(size.width / 2, -size.height * 0.34f)
    val depth = 0.13f

    fun centre(index: Float): Float {
        val x = (index + 0.5f) * step
        return if (rtl) size.width - x else x
    }
    fun rise(height: Float) = room * (height / tallest) * grown
    fun back(point: Offset) = point + (eye - point) * depth

    val nextIndex = state.cells.indexOfFirst { it.isNext }
    // Sütunların durduğu lövhə.
    val slab = listOf(
        Offset(step * 0.06f, floor), Offset(size.width - step * 0.06f, floor),
    ).let { (a, b) -> listOf(a, b, back(b), back(a)) }
    drawPath(
        slab.toPath(),
        Brush.verticalGradient(
            listOf(palette.line.copy(alpha = 0.35f), palette.line),
            startY = slab.minOf { it.y },
            endY = floor,
        ),
    )
    drawRect(palette.line, Offset(step * 0.06f, floor), Size(size.width - step * 0.12f, 4.dp.toPx()))

    // Kənardakılar əvvəl çəkilir: mərkəzə yaxın sütun onların yan üzünü örtə bilər.
    heights.indices.sortedByDescending { abs(centre(it.toFloat()) - size.width / 2) }.forEach { index ->
        val x = centre(index.toFloat())
        val top = floor - rise(heights[index])
        val next = index == nextIndex
        val past = state.cells[index].isPast
        val base = when {
            next -> palette.hero
            past -> lerp(palette.card, palette.accent, 0.26f)
            else -> lerp(palette.card, palette.accent, 0.54f)
        }
        prism(x, half, top, floor, base, ::back)

        if (next) {
            drawOval(
                Brush.radialGradient(
                    listOf(palette.accent.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(x, floor + 2.dp.toPx()),
                    radius = half * 2f,
                ),
                Offset(x - half * 2f, floor - 5.dp.toPx()),
                Size(half * 4f, 14.dp.toPx()),
            )
        }
    }

    drawSunBall(state, heights, ball, ::centre, ::rise, floor, ::back, palette)
}

private fun DrawScope.prism(
    x: Float,
    half: Float,
    top: Float,
    floor: Float,
    base: Color,
    back: (Offset) -> Offset,
) {
    val a = Offset(x - half, top)
    val b = Offset(x + half, top)
    val c = Offset(x + half, floor)
    val d = Offset(x - half, floor)
    val middle = size.width / 2

    // Yan üz yalnız mərkəzə baxan tərəfdə görünür.
    val side = when {
        x > middle + half -> listOf(a, d, back(d), back(a))
        x < middle - half -> listOf(b, c, back(c), back(b))
        else -> null
    }
    side?.let {
        drawPath(
            it.toPath(),
            Brush.verticalGradient(
                listOf(lerp(base, Color.Black, 0.30f), lerp(base, Color.Black, 0.52f)),
                startY = top,
                endY = floor,
            ),
        )
    }
    drawPath(
        listOf(a, b, back(b), back(a)).toPath(),
        Brush.verticalGradient(
            listOf(lerp(base, Color.White, 0.30f), lerp(base, Color.White, 0.52f)),
            startY = back(a).y,
            endY = a.y,
        ),
    )
    drawRect(
        Brush.verticalGradient(
            listOf(lerp(base, Color.White, 0.14f), lerp(base, Color.Black, 0.24f)),
            startY = top,
            endY = floor,
        ),
        a,
        Size(half * 2, floor - top),
    )
    // Ön üzdə nazik işıq zolağı: cilalı səth.
    drawRect(
        Brush.horizontalGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
            startX = a.x,
            endX = a.x + half,
        ),
        a,
        Size(half, floor - top),
    )
    drawLine(Color.White.copy(alpha = 0.55f), a, b, 1.dp.toPx())
}

private fun DrawScope.drawSunBall(
    state: HomePrayerState,
    heights: List<Float>,
    ball: Float,
    centre: (Float) -> Float,
    rise: (Float) -> Float,
    floor: Float,
    back: (Offset) -> Offset,
    palette: HomePalette,
) {
    val current = state.currentIndex
    val place = when {
        current < 0 -> 0f
        current >= heights.lastIndex -> heights.lastIndex.toFloat()
        else -> {
            val from = state.cells[current].atMillis
            val to = state.cells[current + 1].atMillis
            current + ((state.now - from).toFloat() / (to - from).coerceAtLeast(1L)).coerceIn(0f, 1f)
        }
    }
    val resting = current < 0 || current >= heights.lastIndex
    val low = heights[place.toInt()]
    val high = heights[(place.toInt() + 1).coerceAtMost(heights.lastIndex)]
    // Kürə heç vaxt sütunun içinə girmir: qonşu sütunların ucasından yuxarıda qalır.
    val height = if (resting) low else maxOf(ball, low + (high - low) * (place - place.toInt()))
    val radius = 7.dp.toPx()
    val ground = Offset(centre(place), floor - rise(height))
    val lifted = ground + (back(ground) - ground) * 0.5f
    val hover = if (resting) 0f else 5.dp.toPx()
    val at = lifted - Offset(0f, radius + hover)

    if (resting) {
        drawOval(Color.Black.copy(alpha = 0.28f), Offset(at.x - radius, lifted.y - radius * 0.3f), Size(radius * 2, radius * 0.7f))
    }
    val bright = if (resting) Color(0xFFE9EDF8) else Color(0xFFFFF0BF)
    val body = if (resting) Color(0xFFAEB9D6) else Color(0xFFFFB930)
    val dark = if (resting) Color(0xFF59658A) else Color(0xFFB96A08)
    drawCircle(
        Brush.radialGradient(
            listOf(body.copy(alpha = if (palette.isDark) 0.42f else 0.30f), Color.Transparent),
            center = at,
            radius = radius * 2.6f,
        ),
        radius * 2.6f,
        at,
    )
    drawCircle(
        Brush.radialGradient(
            listOf(bright, body, dark),
            center = at - Offset(radius * 0.35f, radius * 0.42f),
            radius = radius * 1.6f,
        ),
        radius,
        at,
    )
}
