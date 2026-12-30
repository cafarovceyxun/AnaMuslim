package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat.ltrDigits
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.homeEast
import com.cafarovceyxun.anamuslim.resources.homePrayerLeft
import com.cafarovceyxun.anamuslim.resources.homeWest
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Standart görünüş: fon günün hazırkı vaxtının səmasıdır, ortada isə günəşin tam dövrəsi — məşriq–
 * məğrib üfüq xətti, günəşin indiki yeri və altı vaxt dayanacaq kimi; duha, gecə yarısı və
 * son üçdə bir halqada qısa cizgidir.
 *
 * Məşriq həmişə soldadır (cənuba baxan adam üçün), ərəbcə interfeysdə də çevrilmir.
 */
@Composable
internal fun PrayerSky(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val sunrise = state.cells.firstOrNull { it.prayer == Prayer.SUNRISE }?.atMillis ?: return
    val sunset = state.cells.firstOrNull { it.prayer == Prayer.MAGHRIB }?.atMillis ?: return
    val turn = sunTurn(state.now, sunrise, sunset)
    val phase = skyPhase(state.cells.getOrNull(state.currentIndex)?.prayer, turn)
    val sky = remember(phase, palette.hero) { Brush.verticalGradient(skyColors(phase, palette.hero)) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp)
            .clip(homeShape(20.dp))
            .background(sky)
            .clickable(onClick = onOpen)
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        SunCircleCorners(state)
        SunCircle(state, sunrise, sunset, animatedProgress(turn))
    }
}

@Composable
private fun SunCircle(state: HomePrayerState, sunrise: Long, sunset: Long, sun: Float) {
    val stops = state.cells.map { sunTurn(it.atMillis, sunrise, sunset) }
    val marks = state.marks.map { sunTurn(it.atMillis, sunrise, sunset) }
    val nextIndex = state.cells.indexOfFirst { it.isNext }
    val size = prayerSized(112.dp, 152.dp)

    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Canvas(Modifier) { drawSunCircle(stops, marks, nextIndex, sun) }
            SunCircleHeadline(state)
            HorizonLabel(stringResource(Res.string.homeEast))
            HorizonLabel(stringResource(Res.string.homeWest))
            state.cells.forEach { StopLabel(it) }
            state.marks.forEach { MarkLabel(it) }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val sideSpace = 70.dp.roundToPx()
        val gap = 9.dp.toPx()
        // Yanlarda adlara yer qalır; çox dar ekranda isə dairə oxunmaz dərəcədə kiçilmir.
        val diameter = (width - 2 * sideSpace)
            .coerceIn(96.dp.roundToPx(), size.roundToPx())
            .coerceAtMost(width)
        val radius = diameter / 2f
        val canvasPad = 10.dp.roundToPx()

        val loose = Constraints()
        val canvas = measurables[0].measure(
            Constraints.fixed(diameter + 2 * canvasPad, diameter + 2 * canvasPad),
        )
        val headline = measurables[1].measure(loose.copy(maxWidth = (diameter * 0.8f).roundToInt()))
        val east = measurables[2].measure(loose.copy(maxWidth = diameter / 2))
        val west = measurables[3].measure(loose.copy(maxWidth = diameter / 2))
        val labels = measurables.drop(4).map {
            it.measure(loose.copy(maxWidth = max(sideSpace, (width - diameter) / 2) - 2.dp.roundToPx()))
        }

        val boxes = placeSunLabels(
            turns = stops + marks,
            sizes = labels.map { it.width.toFloat() to it.height.toFloat() },
            radius = radius,
            gap = gap,
            spacing = 6.dp.toPx(),
            halfWidth = width / 2f,
        )

        val top = min(-radius - canvasPad, boxes.minOfOrNull { it.y - it.height / 2f } ?: 0f)
        val bottom = max(radius + canvasPad, boxes.maxOfOrNull { it.y + it.height / 2f } ?: 0f)
        val centerX = width / 2f
        val centerY = -top

        layout(width, (bottom - top).roundToInt()) {
            canvas.place((centerX - canvas.width / 2f).roundToInt(), (centerY - canvas.height / 2f).roundToInt())
            headline.place(
                (centerX - headline.width / 2f).roundToInt(),
                (centerY - headline.height - 3.dp.toPx()).roundToInt(),
            )
            val inset = 9.dp.toPx()
            val below = centerY + 3.dp.toPx()
            east.place((centerX - radius + inset).roundToInt(), below.roundToInt())
            west.place((centerX + radius - inset - west.width).roundToInt(), below.roundToInt())

            labels.forEachIndexed { index, label ->
                val box = boxes[index]
                val x = (centerX + box.x - label.width / 2f)
                    .coerceIn(0f, (width - label.width).coerceAtLeast(0).toFloat())
                label.place(x.roundToInt(), (centerY + box.y - label.height / 2f).roundToInt())
            }
        }
    }
}

private fun DrawScope.drawSunCircle(
    stops: List<Float>,
    marks: List<Float>,
    nextIndex: Int,
    sun: Float,
) {
    val radius = size.minDimension / 2f - 10.dp.toPx()
    val corner = Offset(center.x - radius, center.y - radius)
    val box = Size(radius * 2, radius * 2)
    val ring = 3.dp.toPx()
    fun at(turn: Float, distance: Float = radius) =
        sunDirectionOf(turn).let { (x, y) -> center + Offset(x * distance, y * distance) }

    drawArc(Color.White.copy(alpha = 0.10f), 180f, 180f, useCenter = false, corner, box)
    drawArc(Color.Black.copy(alpha = 0.22f), 0f, 180f, useCenter = false, corner, box)
    drawCircle(Color.White.copy(alpha = 0.34f), radius, style = Stroke(ring))
    drawArc(
        color = SunColor,
        startAngle = 180f,
        sweepAngle = 360f * sun,
        useCenter = false,
        topLeft = corner,
        size = box,
        style = Stroke(ring, cap = StrokeCap.Round),
    )
    drawLine(
        color = Color.White.copy(alpha = 0.6f),
        start = at(0f),
        end = at(0.5f),
        strokeWidth = 1.5.dp.toPx(),
    )

    // Namaz deyil — dayanacaq nöqtəsi yox, halqanı kəsən qısa cizgi.
    val tick = 4.dp.toPx()
    marks.forEach { turn ->
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = at(turn, radius - tick),
            end = at(turn, radius + tick),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    stops.forEachIndexed { index, turn ->
        drawCircle(Color.White, (if (index == nextIndex) 6.dp else 4.dp).toPx(), at(turn))
    }

    // Üfüqün altında günəş görünmür — yeri yalnız solğun diskdir.
    val below = sun > 0.5f
    val position = at(sun)
    if (!below) drawCircle(SunColor.copy(alpha = 0.30f), 10.dp.toPx(), position)
    drawCircle(if (below) SetSunColor else SunColor, 7.dp.toPx(), position)
}

@Composable
private fun SunCircleHeadline(state: HomePrayerState) {
    val size = prayerSizeFraction()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = state.nextLabel,
            style = homeText((11 + 2 * size).roundToInt(), (14 + 2 * size).roundToInt(), FontWeight.Medium),
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = state.nextClock,
            style = homeText(
                size = (25 + 8 * size).roundToInt(),
                line = (28 + 9 * size).roundToInt(),
                weight = FontWeight.SemiBold,
                digits = true,
            ).ltrDigits(),
            color = Color.White,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Qalan müddət və şəhər dairənin yox, kartın küncündədir — kiçik dairədə yer qalmır. */
@Composable
private fun BoxScope.SunCircleCorners(state: HomePrayerState) {
    Text(
        text = stringResource(Res.string.homePrayerLeft, state.remaining),
        style = homeText(13, 17, FontWeight.SemiBold, digits = true),
        color = Color.White,
        maxLines = 2,
        modifier = Modifier.align(Alignment.TopStart).padding(start = 6.dp, top = 2.dp).width(98.dp),
    )
    if (state.place.isNotBlank()) {
        Text(
            text = state.place,
            style = homeText(12, 17),
            color = Color.White.copy(alpha = 0.92f),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 6.dp, top = 2.dp).width(98.dp),
        )
    }
}

@Composable
private fun HorizonLabel(text: String) {
    Text(
        text = text,
        style = homeText(10, 13, FontWeight.Medium),
        color = Color.White.copy(alpha = 0.9f),
        maxLines = 1,
    )
}

@Composable
private fun StopLabel(cell: HomePrayerCell) {
    val palette = LocalHomePalette.current
    val color = if (cell.isNext) palette.onMark else Color.White
    val weight = if (cell.isNext) FontWeight.SemiBold else FontWeight.Medium

    Column(
        modifier = if (cell.isNext) {
            Modifier
                .clip(RoundedCornerShape(homeCorner(10.dp).coerceAtMost(14.dp)))
                .background(palette.mark)
                .padding(horizontal = 7.dp, vertical = 3.dp)
        } else {
            Modifier.padding(vertical = 1.dp)
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(cell.label, style = homeText(12, 15, weight), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        cell.common?.let {
            Text(it, style = homeText(10, 12), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = cell.clock,
            style = homeText(14, 18, FontWeight.SemiBold, digits = true).ltrDigits(),
            color = color,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Duha və gecə anları: namazdan zəif yazılır ki, növbəti vaxt sanılmasın. */
@Composable
private fun MarkLabel(mark: HomeDayMark) {
    val color = Color.White.copy(alpha = 0.9f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(mark.label, style = homeText(10, 12), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = mark.clock,
            style = homeText(12, 15, FontWeight.Medium, digits = true).ltrDigits(),
            color = color,
            maxLines = 1,
            softWrap = false,
        )
    }
}
