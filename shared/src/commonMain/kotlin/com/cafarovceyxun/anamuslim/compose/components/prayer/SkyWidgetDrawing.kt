package com.cafarovceyxun.anamuslim.compose.components.prayer

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cafarovceyxun.anamuslim.compose.components.homepage.SetSunColor
import com.cafarovceyxun.anamuslim.compose.components.homepage.SunCircleBox
import com.cafarovceyxun.anamuslim.compose.components.homepage.SunColor
import com.cafarovceyxun.anamuslim.compose.components.homepage.placeSunLabels
import com.cafarovceyxun.anamuslim.compose.components.homepage.skyColors
import com.cafarovceyxun.anamuslim.compose.components.homepage.skyPhase
import com.cafarovceyxun.anamuslim.compose.components.homepage.sunDirectionOf
import com.cafarovceyxun.anamuslim.compose.components.homepage.sunTurn
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import kotlin.math.max
import kotlin.math.min

/** Vidcetdəki bir ad və saat. [prayer] null = duha / gecə anı. */
data class SkyWidgetLabel(
    val name: String,
    val clock: String,
    val atMillis: Long,
    val prayer: Prayer?,
    val isNext: Boolean = false,
)

data class SkyWidgetState(
    val now: Long,
    val times: List<SkyWidgetLabel>,
    val marks: List<SkyWidgetLabel>,
    /** Alçaq-enli kartın sütunu: cədvəlin (altı vaxt) ən yaxın üçü, lazım olsa sabahdan. */
    val upcoming: List<SkyWidgetLabel>,
    val nextName: String,
    val nextClock: String,
    val nextAtMillis: Long,
    val place: String,
    val east: String,
    val west: String,
)

/**
 * «Səma və günəş dairəsi» vidceti.
 *
 * Glance (RemoteViews) qövs çəkə bilmir, ona görə vidcet bir şəkildir: Android tərəf onu bitmap-ə,
 * ayarlardakı önizləmə isə birbaşa ekrana **eyni bu funksiya** ilə çəkir — ikisi ayrıla bilmir.
 * Geri sayım burada çəkilmir (şəkil donuqdur), vidcet onu [skyCountdownSp] ölçüsündə üstünə qoyur.
 *
 * İki görünüş var, iOS vidceti (`SkyWidget.swift`) ilə eyni: hündür kartda dairə bütün adları ilə,
 * alçaq-enli kartda ([isSideLayout]) dairə bir tərəfdə, geri sayım və növbəti üç vaxt o biri
 * tərəfdə. Hündür kartda yer azaldıqca əvvəl duha/gecə adları, sonra növbətidən başqa adlar düşür.
 */
fun DrawScope.drawSkyWidget(
    state: SkyWidgetState,
    measurer: TextMeasurer,
    textScale: Float,
    backgroundAlpha: Float,
    /** Geri sayım sağ küncdədirsə (sistem dili ərəbcə) yer adı sola keçir. */
    countdownOnRight: Boolean,
) {
    val sunrise = state.times.firstOrNull { it.prayer == Prayer.SUNRISE }?.atMillis ?: return
    val sunset = state.times.firstOrNull { it.prayer == Prayer.MAGHRIB }?.atMillis ?: return
    val sun = sunTurn(state.now, sunrise, sunset)
    val phase = skyPhase(state.times.lastOrNull { it.atMillis <= state.now }?.prayer, sun)

    drawRoundRect(
        brush = Brush.verticalGradient(skyColors(phase, SKY_TINT).map { it.copy(alpha = backgroundAlpha) }),
        cornerRadius = CornerRadius(SKY_WIDGET_CORNER.dp.toPx()),
    )
    val card = DpSize(size.width.toDp(), size.height.toDp())
    val countdownSp = skyCountdownSp(card)

    fun measure(text: String, sp: Int, weight: FontWeight, color: Color, maxWidth: Float = size.width) =
        measurer.measure(
            text = text,
            style = TextStyle(
                color = color,
                fontSize = (sp * textScale).sp,
                fontWeight = weight,
                fontFamily = FontFamily.Default,
                // Saat ərəb interfeysində də soldan-sağa oxunur; ərəbcə ad öz istiqamətini saxlayır.
                textDirection = TextDirection.Content,
            ),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            constraints = Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)),
        )

    fun label(item: SkyWidgetLabel): MeasuredLabel {
        val mark = item.prayer == null
        val color = if (item.isNext) NEXT_INK else Color.White.copy(alpha = if (mark) 0.9f else 1f)
        return MeasuredLabel(
            name = measure(item.name, if (mark) 10 else 12, FontWeight.Medium, color, size.width / 3),
            clock = measure(item.clock, if (mark) 12 else 14, FontWeight.SemiBold, color),
            isNext = item.isNext,
            padX = if (item.isNext) 7.dp.toPx() else 0f,
            padY = if (item.isNext) 3.dp.toPx() else 1.dp.toPx(),
        )
    }

    val margin = SKY_WIDGET_PADDING.dp.toPx()
    val times = state.times.map(::label)
    val timeTurns = state.times.map { sunTurn(it.atMillis, sunrise, sunset) }
    val markTurns = state.marks.map { sunTurn(it.atMillis, sunrise, sunset) }
    val next = state.times.indexOfFirst { it.isNext }

    if (isSideLayout(card)) {
        val radius = size.height / 2f - margin - SIDE_KNOB.dp.toPx()
        val inset = margin + SIDE_KNOB.dp.toPx() + radius
        // Geri sayımın tərəfi launcher-in dilindən asılıdır, dairə həmişə onun əksindədir.
        val x = if (countdownOnRight) size.width - inset else inset
        val fit = CircleFit(Offset(x, size.height / 2f), radius, emptyList(), emptyList())

        drawCircleFace(fit, timeTurns, markTurns, next, sun)
        drawHeadline(state, fit, ::measure)
        drawSideColumn(state, card, textScale, countdownOnRight, ::measure)
        return
    }

    val place = measure(state.place, 12, FontWeight.Medium, Color.White.copy(alpha = 0.92f), size.width * 0.3f)
    val cornerHeight = max(place.size.height.toFloat(), (countdownSp * textScale).sp.toPx() * 1.35f)
    // Geri sayımın eni burada ölçülmür — «12:34:56 qaldı» üçün ayrılan pay kifayətdir.
    val countdownWidth = (countdownSp * textScale).sp.toPx() * 7.5f
    val (leftCorner, rightCorner) =
        if (countdownOnRight) place.size.width.toFloat() to countdownWidth else countdownWidth to place.size.width.toFloat()
    val corners = listOf(
        Rect(0f, 0f, margin + leftCorner, margin + cornerHeight),
        Rect(size.width - margin - rightCorner, 0f, size.width, margin + cornerHeight),
    )

    val marks = state.marks.map(::label)

    // Ən dolu düzülüşdən başlayıb sığanını götürürük; heç biri sığmasa yalnız dairə qalır.
    val fit = fitCircle(times + marks, timeTurns + markTurns, corners, margin)
        ?: fitCircle(times, timeTurns, corners, margin)
        ?: fitCircle(times.filterIndexed { i, _ -> i == next }, timeTurns.filterIndexed { i, _ -> i == next }, corners, margin)
        ?: bareCircle(margin, cornerHeight)

    drawCircleFace(fit, timeTurns, markTurns, next, sun)
    drawHeadline(state, fit, ::measure)

    fit.labels.forEachIndexed { index, item ->
        val box = fit.boxes[index]
        val x = fit.center.x + box.x
        val top = fit.center.y + box.y - box.height / 2f
        if (item.isNext) {
            drawRoundRect(SunColor, Offset(x - box.width / 2f, top), Size(box.width, box.height), CornerRadius(10.dp.toPx()))
        }
        drawText(item.name, topLeft = Offset(x - item.name.size.width / 2f, top + item.padY))
        drawText(
            item.clock,
            topLeft = Offset(x - item.clock.size.width / 2f, top + item.padY + item.name.size.height),
        )
    }

    if (state.place.isNotBlank()) {
        val x = if (countdownOnRight) margin else size.width - margin - place.size.width
        drawText(place, topLeft = Offset(x, margin))
    }
}

/** Heç bir ad sığmayan kiçik kart: dairə tək, künclərdəki yazıların altında. */
private fun DrawScope.bareCircle(margin: Float, cornerHeight: Float): CircleFit {
    val knob = SIDE_KNOB.dp.toPx()
    val top = margin + cornerHeight
    val radius = (min(size.height - top - margin, size.width - 2 * margin) / 2f - knob).coerceAtLeast(1f)

    return CircleFit(Offset(size.width / 2f, top + knob + radius), radius, emptyList(), emptyList())
}

/**
 * Yan sütun: yuxarıda geri sayım (vidcet özü qoyur), ortada növbəti üç vaxt, aşağıda yer adı.
 * Hündürlük çatmayanda əvvəl yer adı düşür.
 */
private fun DrawScope.drawSideColumn(
    state: SkyWidgetState,
    card: DpSize,
    textScale: Float,
    mirrored: Boolean,
    measure: (String, Int, FontWeight, Color, Float) -> TextLayoutResult,
) {
    val margin = SKY_WIDGET_PADDING.dp.toPx()
    val near = skyCountdownStart(card).toPx()
    val left = if (mirrored) margin else near
    val right = size.width - if (mirrored) near else margin
    val width = right - left
    if (width <= 0f) return

    val scale = sideScale(card)
    val ink = Color.White.copy(alpha = 0.92f)
    val gap = 6.dp.toPx()
    var sp = (14 * scale).toInt()
    var rows: List<Pair<TextLayoutResult, TextLayoutResult>>
    while (true) {
        rows = state.upcoming.map {
            measure(it.name, sp, FontWeight.Normal, ink, width) to measure(it.clock, sp, FontWeight.SemiBold, ink, width)
        }
        if (sp <= 8 || rows.all { (name, clock) -> name.size.width + gap + clock.size.width <= width }) break
        sp--
    }

    val top = margin + (skyCountdownSp(card) * textScale).sp.toPx() * 1.35f
    val bottom = size.height - margin
    val place = measure(state.place, (12 * scale).toInt(), FontWeight.Normal, Color.White.copy(alpha = 0.75f), width)
    val rowsHeight = rows.sumOf { it.first.size.height }.toFloat()
    val showPlace = state.place.isNotBlank() && top + rowsHeight + place.size.height + gap <= bottom
    val rowsBottom = if (showPlace) bottom - place.size.height else bottom

    if (showPlace) {
        val x = if (mirrored) right - place.size.width else left
        drawText(place, topLeft = Offset(x, bottom - place.size.height))
    }
    if (top + rowsHeight > bottom) return

    // Sətirlər arasındakı boşluq kartla böyüyür, amma cədvəl dağılmasın deyə hüdudu var.
    val space = ((rowsBottom - top - rowsHeight) / (rows.size + 1)).coerceIn(0f, 7.dp.toPx() * scale)
    var y = (top + rowsBottom - rowsHeight - space * (rows.size - 1)) / 2f
    rows.forEach { (name, clock) ->
        drawText(name, topLeft = Offset(if (mirrored) right - name.size.width else left, y))
        drawText(clock, topLeft = Offset(if (mirrored) left else right - clock.size.width, y))
        y += name.size.height + space
    }
}

/**
 * Yazı əmsalının vidcetin ölçüsünə sığan hissəsi. Doqquz ad dairənin ətrafında durur: kiçik xanada
 * 150% yazı dairəni əzir, ona görə böyütmə yalnız vidcetin özü böyüdükcə açılır. Çəkiliş də, üstdəki
 * geri sayım da bu dəyəri almalıdır.
 */
fun skyTextScale(size: DpSize, textScale: Float): Float =
    if (isSideLayout(size)) {
        // Yan sütunun yazısı onsuz da kartla böyüyür.
        min(textScale, 1.15f)
    } else {
        min(textScale, max(1f, min(size.width.value / 260f, size.height.value / 210f)))
    }

/** Yan sütundakı vaxtların sayı. */
const val SKY_UPCOMING_COUNT = 3

const val SKY_WIDGET_CORNER = 24
const val SKY_WIDGET_PADDING = 14

/** Dairənin halqasından çıxan nöqtələr üçün yer, `dp`. */
private const val SIDE_KNOB = 7
private const val SIDE_GAP = 16

/** iOS-un «orta» vidcetinin hündürlüyü — yan sütunun yazısı buna nisbətlə böyüyür. */
private const val SIDE_BASE_HEIGHT = 158f

/** Alçaq-enli kart: adlar dairənin ətrafına sığmır, ona görə yanda sütun kimi yazılır. */
fun isSideLayout(size: DpSize): Boolean = size.width.value >= size.height.value * 1.5f

private fun sideScale(size: DpSize): Float = (size.height.value / SIDE_BASE_HEIGHT).coerceIn(0.75f, 1.45f)

/** Üstdəki geri sayımın yazı ölçüsü — vidcet onu `Chronometer` ilə qoyur. */
fun skyCountdownSp(size: DpSize): Int = if (isSideLayout(size)) (14 * sideScale(size)).toInt() else 13

/** Geri sayımın kartın öz kənarından (başlanğıc tərəfdən) məsafəsi: yan düzülüşdə dairədən sonra. */
fun skyCountdownStart(size: DpSize): Dp =
    if (isSideLayout(size)) size.height + (SIDE_GAP - SKY_WIDGET_PADDING).dp else SKY_WIDGET_PADDING.dp

/** Tətbiqin yaşılı: [skyColors] səmaya ondan bir az qatır. */
private val SKY_TINT = Color(0xFF006E45)
private val NEXT_INK = Color(0xFF141D49)

private class MeasuredLabel(
    val name: TextLayoutResult,
    val clock: TextLayoutResult,
    val isNext: Boolean,
    padX: Float,
    val padY: Float,
) {
    val width = max(name.size.width, clock.size.width) + 2 * padX
    val height = name.size.height + clock.size.height + 2 * padY
}

private class CircleFit(
    val center: Offset,
    val radius: Float,
    val labels: List<MeasuredLabel>,
    val boxes: List<SunCircleBox>,
)

/**
 * Adları ilə birlikdə karta sığan **ən böyük** dairə, və ya oxunaqlı ölçüdə sığmırsa null.
 *
 * Adların yeri radiusdan asılı olduğu üçün düsturla tapılmır — radius kiçildilərək yoxlanır.
 */
private fun DrawScope.fitCircle(
    labels: List<MeasuredLabel>,
    turns: List<Float>,
    corners: List<Rect>,
    margin: Float,
): CircleFit? {
    val sizes = labels.map { it.width to it.height }
    val knob = 8.dp.toPx()
    val smallest = 42.dp.toPx()
    var radius = min(size.width, size.height) / 2f - margin

    while (radius >= smallest) {
        val boxes = placeSunLabels(
            turns = turns,
            sizes = sizes,
            radius = radius,
            gap = 9.dp.toPx(),
            spacing = 5.dp.toPx(),
            halfWidth = size.width / 2f - margin,
        )
        val top = min(-radius - knob, boxes.minOfOrNull { it.y - it.height / 2f } ?: 0f)
        val bottom = max(radius + knob, boxes.maxOfOrNull { it.y + it.height / 2f } ?: 0f)
        val room = size.height - 2 * margin - (bottom - top)

        if (room >= 0f) {
            // Boşluğun hamısı üstdə: künclərdəki yazılar orada durur.
            for (shift in listOf(0.5f, 0.75f, 1f)) {
                val at = Offset(size.width / 2f, margin + room * shift - top)
                val clear = boxes.none { box ->
                    val rect = Rect(
                        at.x + box.x - box.width / 2f, at.y + box.y - box.height / 2f,
                        at.x + box.x + box.width / 2f, at.y + box.y + box.height / 2f,
                    )
                    // Ad halqanın içinə də girməsin — sıx yerdə itələnmə onu ora sala bilər.
                    corners.any(rect::overlaps) || insideRing(box, radius)
                }
                if (clear) return CircleFit(at, radius, labels, boxes)
            }
        }
        radius -= 2.dp.toPx()
    }
    return null
}

/** Qutunun dairənin mərkəzinə ən yaxın nöqtəsi halqadan içəridədirmi. */
private fun insideRing(box: SunCircleBox, radius: Float): Boolean {
    val x = (kotlin.math.abs(box.x) - box.width / 2f).coerceAtLeast(0f)
    val y = (kotlin.math.abs(box.y) - box.height / 2f).coerceAtLeast(0f)
    return x * x + y * y < radius * radius
}

private fun DrawScope.drawCircleFace(
    fit: CircleFit,
    times: List<Float>,
    marks: List<Float>,
    next: Int,
    sun: Float,
) {
    val radius = fit.radius
    val corner = Offset(fit.center.x - radius, fit.center.y - radius)
    val box = Size(radius * 2, radius * 2)
    val ring = 3.dp.toPx()
    fun at(turn: Float, distance: Float = radius) =
        sunDirectionOf(turn).let { (x, y) -> fit.center + Offset(x * distance, y * distance) }

    drawArc(Color.White.copy(alpha = 0.10f), 180f, 180f, useCenter = false, corner, box)
    drawArc(Color.Black.copy(alpha = 0.22f), 0f, 180f, useCenter = false, corner, box)
    drawCircle(Color.White.copy(alpha = 0.34f), radius, fit.center, style = Stroke(ring))
    drawArc(SunColor, 180f, 360f * sun, useCenter = false, corner, box, style = Stroke(ring, cap = StrokeCap.Round))
    drawLine(Color.White.copy(alpha = 0.6f), at(0f), at(0.5f), 1.5.dp.toPx())

    val tick = 4.dp.toPx()
    marks.forEach {
        drawLine(
            Color.White.copy(alpha = 0.85f), at(it, radius - tick), at(it, radius + tick),
            2.dp.toPx(), StrokeCap.Round,
        )
    }
    times.forEachIndexed { index, turn ->
        drawCircle(Color.White, (if (index == next) 6.dp else 4.dp).toPx(), at(turn))
    }

    val below = sun > 0.5f
    if (!below) drawCircle(SunColor.copy(alpha = 0.30f), 10.dp.toPx(), at(sun))
    drawCircle(if (below) SetSunColor else SunColor, 7.dp.toPx(), at(sun))
}

private fun DrawScope.drawHeadline(
    state: SkyWidgetState,
    fit: CircleFit,
    measure: (String, Int, FontWeight, Color, Float) -> TextLayoutResult,
) {
    // Yazı dairə ilə birlikdə böyüyür; 60dp radius ana ekrandakı orta ölçüdür.
    val scale = (fit.radius / 60.dp.toPx()).coerceIn(0.5f, 1.8f)
    val inset = 10.dp.toPx()

    // İstifadəçinin yazı əmsalı dairənin içində yerdən çox ola bilər: «15:…» saat deyil, ona görə
    // kəsilmir, sığana qədər kiçildilir.
    fun fitted(text: String, sp: Float, weight: FontWeight, color: Color, room: Float): TextLayoutResult {
        var step = (sp * scale).toInt().coerceAtLeast(6)
        while (true) {
            val measured = measure(text, step, weight, color, size.width)
            if (measured.size.width <= room || step <= 6) return measured
            step = min(step - 1, (step * room / measured.size.width).toInt()).coerceAtLeast(6)
        }
    }

    val name = fitted(state.nextName, 12f, FontWeight.Medium, Color.White, fit.radius * 1.3f)
    val clock = fitted(state.nextClock, 27f, FontWeight.SemiBold, Color.White, fit.radius * 1.25f)
    val bottom = fit.center.y - 3.dp.toPx()

    drawText(clock, topLeft = Offset(fit.center.x - clock.size.width / 2f, bottom - clock.size.height))
    val nameTop = bottom - clock.size.height - name.size.height
    if (nameTop > fit.center.y - fit.radius + 2.dp.toPx()) {
        drawText(name, topLeft = Offset(fit.center.x - name.size.width / 2f, nameTop))
    }

    val faint = Color.White.copy(alpha = 0.9f)
    val half = fit.radius - inset - 3.dp.toPx()
    val east = fitted(state.east, 10f, FontWeight.Medium, faint, half)
    val west = fitted(state.west, 10f, FontWeight.Medium, faint, half)
    // Ən kiçik dairədə iki ad yan-yana sığmır.
    if (east.size.width + west.size.width + 4.dp.toPx() > 2 * (fit.radius - inset)) return
    val below = fit.center.y + 3.dp.toPx()
    drawText(east, topLeft = Offset(fit.center.x - fit.radius + inset, below))
    drawText(west, topLeft = Offset(fit.center.x + fit.radius - inset - west.size.width, below))
}
