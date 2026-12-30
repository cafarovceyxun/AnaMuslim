package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.runtime.Immutable

/** Nümunədə barmağın etdiyi hərəkət. */
internal enum class TourTouch { TAP, HOLD, DRAG, PINCH }

/**
 * Barmağın bir toxunuşu.
 *
 * [atMs] addımın əvvəlindən barmaq ekrana **dəyən** ana qədərdir; barmaq hədəfə [TourTimeline.TRAVEL_MS]
 * əvvəl yola düşür. [target] və [dragTo] səhnədə `tourTarget(...)` ilə işarələnmiş yerlərin adıdır.
 */
@Immutable
internal data class TourCue(
    val step: Int,
    val atMs: Int,
    val target: String,
    val touch: TourTouch = TourTouch.TAP,
    val lastsMs: Int = 160,
    val dragTo: String? = null,
    val fingers: Int = 1,
    /** Barmaqlar aralanmır, bir-birinə yaxınlaşır. */
    val closing: Boolean = false,
)

/** Barmağın bir andakı vəziyyəti. Yer [from] ilə [to] arasında [travel] qədərdir. */
@Immutable
internal data class TourFinger(
    val from: String,
    val to: String,
    val travel: Float,
    val alpha: Float,
    val press: Float,
    /** Toxunuşdan sonra yayılan halqa; görünməyəndə null. */
    val ripple: Float?,
    /** İki və ya üç barmağın aralanması, 0f..1f. */
    val spread: Float,
    val fingers: Int,
)

/**
 * Bir səhnənin vaxt cədvəli.
 *
 * Səhnə **vaxtın funksiyasıdır**: heç bir animasiya özü başlamır, hamısı [TourClock]-un göstərdiyi anı
 * oxuyur. Ona görə dayandırmaq, addıma tullanmaq və dövrə vurmaq ayrıca iş tələb etmir, cədvəlin düzlüyünü
 * isə ekran açmadan yoxlamaq olur (`TourTimelineTest`).
 */
@Immutable
internal class TourTimeline(val stepMs: List<Int>, val cues: List<TourCue>) {
    val totalMs: Int = stepMs.sum()

    private val starts: List<Int> = stepMs.runningFold(0) { at, length -> at + length }.dropLast(1)

    fun startOf(step: Int): Int = starts[step]

    fun endOf(step: Int): Int = starts[step] + stepMs[step]

    fun stepAt(timeMs: Float): Int = starts.indexOfLast { timeMs >= it }.coerceAtLeast(0)

    fun downOf(cue: TourCue): Int = starts[cue.step] + cue.atMs

    fun upOf(cue: TourCue): Int = downOf(cue) + cue.lastsMs

    /** Sürükləmənin və ya barmaqları aralamağın nə qədər getdiyi. */
    fun dragAt(cue: TourCue, timeMs: Float): Float {
        // Uzun basmada kart əvvəl yerindən qalxır, sonra hərəkət edir.
        val start = downOf(cue) + minOf(DRAG_DELAY_MS, cue.lastsMs / 3)
        return ease(fraction(timeMs, start, upOf(cue) - DRAG_SETTLE_MS))
    }

    fun fingerAt(timeMs: Float): TourFinger? {
        val index = cues.indexOfLast { timeMs >= downOf(it) - TRAVEL_MS }
        if (index < 0) return null

        val cue = cues[index]
        val down = downOf(cue)
        val up = upOf(cue)

        // Əvvəlki toxunuş yaxındırsa barmaq oradan gəlir, yoxsa hədəfin üstündə peyda olur.
        val previous = cues.getOrNull(index - 1)?.takeIf { staysFor(it, cue) }
        val stays = cues.getOrNull(index + 1)?.let { staysFor(cue, it) } == true

        val travel = ease(fraction(timeMs, down - TRAVEL_MS, down - LANDING_MS))
        val leaving = if (stays) 0f else fraction(timeMs, up + LINGER_MS, up + LINGER_MS + FADE_MS)
        val alpha = (if (previous == null) travel else 1f) * (1f - leaving)
        if (alpha <= 0f) return null

        val dragging = cue.touch == TourTouch.DRAG && cue.dragTo != null && timeMs >= down

        return TourFinger(
            from = when {
                dragging -> cue.target
                previous != null -> previous.dragTo ?: previous.target
                else -> cue.target
            },
            to = if (dragging) cue.dragTo else cue.target,
            travel = if (dragging) dragAt(cue, timeMs) else travel,
            alpha = alpha,
            press = fraction(timeMs, down - LANDING_MS, down) * (1f - fraction(timeMs, up, up + RELEASE_MS)),
            ripple = fraction(timeMs, down, down + RIPPLE_MS)
                .takeIf { it > 0f && it < 1f && cue.touch != TourTouch.PINCH },
            spread = when {
                cue.touch != TourTouch.PINCH -> 0f
                cue.closing -> 1f - dragAt(cue, timeMs)
                else -> dragAt(cue, timeMs)
            },
            fingers = cue.fingers,
        )
    }

    private fun staysFor(cue: TourCue, next: TourCue): Boolean =
        cue.fingers == next.fingers && downOf(next) - TRAVEL_MS - upOf(cue) <= KEEP_MS

    companion object {
        const val TRAVEL_MS = 750
        private const val LANDING_MS = 110
        private const val RELEASE_MS = 160
        private const val RIPPLE_MS = 480
        private const val LINGER_MS = 350
        private const val FADE_MS = 280
        private const val KEEP_MS = 1600
        private const val DRAG_DELAY_MS = 500
        private const val DRAG_SETTLE_MS = 150

        fun fraction(timeMs: Float, from: Int, to: Int): Float =
            if (to <= from) (if (timeMs >= to) 1f else 0f) else ((timeMs - from) / (to - from)).coerceIn(0f, 1f)

        fun ease(x: Float): Float = x * x * (3f - 2f * x)
    }
}
