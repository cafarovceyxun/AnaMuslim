package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * Səma və günəş dairəsinin həndəsəsi — çəkilişsiz. Ana ekran kartı (`HomePrayerSky.kt`) və Android
 * vidceti (`:app` → `SkyWidgetBitmap.kt`) eyni hesabı işlədir. iOS vidceti çərçivəni görmür, eyni
 * düsturları `SkyWidget.swift`-də təkrarlayır: burada dəyişəndə orada da dəyiş.
 */

private const val DAY_MILLIS = 24L * 60 * 60 * 1000

/**
 * Günəşin dairədəki yeri, dövrənin hissəsi kimi: 0 — məşriq (doğuş), 0.25 — zirvə, 0.5 — məğrib
 * (batış), 0.75 — gecənin ortası. Üst yarım həmişə gündüz, alt yarım gecədir, ona görə doğuş və
 * batış ilin hər günü üfüq xəttinin üstünə düşür.
 */
fun sunTurn(at: Long, sunrise: Long, sunset: Long): Float {
    val day = (sunset - sunrise).coerceIn(1L, DAY_MILLIS - 1)
    val since = (at - sunrise).mod(DAY_MILLIS)

    return if (since < day) {
        0.5f * since / day
    } else {
        0.5f + 0.5f * (since - day) / (DAY_MILLIS - day)
    }
}

/**
 * Fonun hansı vaxta aid olduğu. Günəş doğandan zöhrə qədər uzun fasilədir, şəfəq isə qısa: gündüzün
 * ilk hissəsindən sonra fon artıq gündüz səmasıdır.
 */
fun skyPhase(current: Prayer?, turn: Float): Prayer = when {
    current == null -> Prayer.ISHA
    current == Prayer.SUNRISE && turn in 0.08f..0.5f -> Prayer.DHUHR
    else -> current
}

/** Səmanın yuxarıdan aşağıya rəngləri; hamısında ağ mətn oxunur (`HomePrayerSkyTest`). */
fun skyColors(phase: Prayer, theme: Color): List<Color> = when (phase) {
    Prayer.FAJR -> listOf(Color(0xFF141D49), Color(0xFF463C78), Color(0xFF93506A))
    Prayer.SUNRISE -> listOf(Color(0xFF2C4A80), Color(0xFF80567C), Color(0xFFAE573C))
    Prayer.DHUHR -> listOf(Color(0xFF0F5490), Color(0xFF2270A0))
    Prayer.ASR -> listOf(Color(0xFF28577F), Color(0xFF6A6247), Color(0xFF93601F))
    Prayer.MAGHRIB -> listOf(Color(0xFF30275A), Color(0xFF863250), Color(0xFFAE472B))
    Prayer.ISHA -> listOf(Color(0xFF090F2A), Color(0xFF1B2756))
    // Mövzu rəngindən bir az qarışır ki, kart səhifənin qalanından kənar görünməsin.
}.map { lerp(it, theme, 0.15f) }

val SunColor = Color(0xFFFFCF66)

/** Batmış günəşin diski: üfüqün altında yeri görünür, amma işıq saçmır. */
val SetSunColor = lerp(SunColor, Color(0xFF1B2756), 0.35f)

/** [turn]-un vahid vektoru: sol — məşriq, yuxarı — zirvə. */
fun sunDirectionOf(turn: Float): Pair<Float, Float> {
    val angle = 2 * PI * turn
    return -cos(angle).toFloat() to -sin(angle).toFloat()
}

/** Dairənin ətrafındakı bir adın yeri: mərkəz nöqtəsi dairənin mərkəzinə nisbətən, piksel. */
class SunCircleBox(var x: Float, var y: Float, val width: Float, val height: Float)

/**
 * Adları dairənin ətrafına düzür: hərəsi öz nöqtəsinə mümkün qədər yaxın, üst-üstə düşməyən.
 *
 * Qışda şəfəqlə doğuş və duha, yay gecəsində işa ilə gecə yarısı yan-yana düşür. Əvvəl hər tərəf öz
 * oxu boyunca aralanır, sonra qalan kəsişmələr (yan ad ilə alt ad) kiçik tərəfdən itələnir.
 *
 * [halfWidth] — mərkəzdən kənara qədər yer; adlar ondan kənara çıxmır.
 */
fun placeSunLabels(
    turns: List<Float>,
    sizes: List<Pair<Float, Float>>,
    radius: Float,
    gap: Float,
    spacing: Float,
    halfWidth: Float,
): List<SunCircleBox> {
    val boxes = turns.mapIndexed { index, turn ->
        val (dx, dy) = sunDirectionOf(turn)
        val (width, height) = sizes[index]
        SunCircleBox(dx * (radius + gap + width / 2f), dy * (radius + gap + height / 2f), width, height)
    }
    val side = radius * 0.5f

    boxes.filter { it.x > side }.spread(SunCircleBox::y, { box, v -> box.y = v }) { it.height }
    boxes.filter { it.x < -side }.spread(SunCircleBox::y, { box, v -> box.y = v }) { it.height }
    boxes.filter { it.x in -side..side && it.y > 0 }
        .spread(SunCircleBox::x, { box, v -> box.x = v }) { it.width + spacing }

    repeat(24) {
        boxes.forEach {
            it.keepOutside(radius + gap / 2f)
            it.clampTo(halfWidth)
        }
        var moved = false
        for (i in boxes.indices) for (k in i + 1 until boxes.size) {
            moved = pushApart(boxes[i], boxes[k], spacing) || moved
        }
        if (!moved) return boxes
    }
    boxes.forEach { it.clampTo(halfWidth) }
    return boxes
}

/** İtələnən ad halqanın üstünə çıxmasın: yandakı yana, alt və üstdəki şaquli çəkilir. */
private fun SunCircleBox.keepOutside(ring: Float) {
    val nearX = (abs(x) - width / 2f).coerceAtLeast(0f)
    val nearY = (abs(y) - height / 2f).coerceAtLeast(0f)
    if (nearX * nearX + nearY * nearY >= ring * ring) return

    if (abs(x) > abs(y)) {
        x = (sqrt(ring * ring - nearY * nearY) + width / 2f) * if (x < 0f) -1 else 1
    } else {
        y = (sqrt(ring * ring - nearX * nearX) + height / 2f) * if (y < 0f) -1 else 1
    }
}

private fun SunCircleBox.clampTo(halfWidth: Float) {
    val limit = (halfWidth - width / 2f).coerceAtLeast(0f)
    x = x.coerceIn(-limit, limit)
}

private fun pushApart(a: SunCircleBox, b: SunCircleBox, spacing: Float): Boolean {
    val overlapX = (a.width + b.width) / 2f + spacing - abs(a.x - b.x)
    val overlapY = (a.height + b.height) / 2f - abs(a.y - b.y)
    // Yarım pikseldən az üst-üstə düşmə gözlə seçilmir, dövrəni isə uzadır.
    if (overlapX <= spacing || overlapY <= 0.5f) return false

    if (overlapX < overlapY) {
        val shift = overlapX / 2f * if (a.x <= b.x) 1 else -1
        a.x -= shift
        b.x += shift
    } else {
        val shift = overlapY / 2f * if (a.y <= b.y) 1 else -1
        a.y -= shift
        b.y += shift
    }
    return true
}

/** Üst-üstə düşən qonşuları bərabər aralayır — hərəsi öz nöqtəsinə mümkün qədər yaxın qalır. */
private fun List<SunCircleBox>.spread(
    position: (SunCircleBox) -> Float,
    move: (SunCircleBox, Float) -> Unit,
    extent: (SunCircleBox) -> Float,
) {
    val sorted = sortedBy(position)
    repeat(12) {
        sorted.zipWithNext { a, b ->
            val overlap = (extent(a) + extent(b)) / 2f - (position(b) - position(a))
            if (overlap > 0f) {
                move(a, position(a) - overlap / 2f)
                move(b, position(b) + overlap / 2f)
            }
        }
    }
}
