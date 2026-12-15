package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Ən alçaq və ən uca kartın fərqi — barmağın yolu ölçüyə bununla çevrilir. */
internal val PRAYER_RESIZE_RANGE = 66.dp

/**
 * Namaz kartının ölçüsü barmaq altında. Hər kadrda yalnız buradakı dəyər dəyişir, ayarlara isə
 * barmaq qaldırılanda **bir dəfə** yazılır (bax docs/DEVELOPMENT.md — jest kadrında DataStore).
 */
@Stable
internal class PrayerResizeState(
    private val scope: CoroutineScope,
    private val saved: () -> Float,
    private val onCommit: suspend (Int) -> Unit,
) {
    /** Saxlanılandan fərqli, hələ yazılmamış dəyər (0f..1f); yoxdursa null. */
    var live by mutableStateOf<Float?>(null)
        private set

    var dragging by mutableStateOf(false)
        private set

    fun start() {
        dragging = true
    }

    /** [fraction] — keçilən yolun [PRAYER_RESIZE_RANGE]-dəki payı; aşağı çəkmək böyüdür. */
    fun drag(fraction: Float) {
        live = ((live ?: saved()) + fraction).coerceIn(0f, 1f)
    }

    fun end() {
        dragging = false
        val value = live ?: return
        scope.launch { onCommit((value * HomeAppearance.PRAYER_SIZE_MAX).roundToInt()) }
    }

    /** Ayarlardakı dəyər dəyişdi — o, əsasdır. */
    fun synced() {
        if (!dragging) live = null
    }
}

@Composable
internal fun rememberPrayerResizeState(
    savedSize: Int,
    onCommit: suspend (Int) -> Unit,
): PrayerResizeState {
    val scope = rememberCoroutineScope()
    val saved by rememberUpdatedState(savedSize)
    val commit by rememberUpdatedState(onCommit)
    val state = remember(scope) {
        PrayerResizeState(scope, { saved / HomeAppearance.PRAYER_SIZE_MAX.toFloat() }) { commit(it) }
    }
    LaunchedEffect(state, savedSize) { state.synced() }
    return state
}

/** Barmaq altında olan ölçü; ayarlardakı nümunələrdə yoxdur və saxlanılan dəyər işləyir. */
internal val LocalPrayerResize = staticCompositionLocalOf<PrayerResizeState?> { null }

/** Kartın hazırkı ölçüsü, 0f..1f. */
@Composable
internal fun prayerSizeFraction(): Float =
    LocalPrayerResize.current?.live
        ?: (LocalHomeAppearance.current.prayerSize / HomeAppearance.PRAYER_SIZE_MAX.toFloat())

/** [smallest] ilə [largest] arasında, kartın ölçüsünə uyğun uzunluq. */
@Composable
internal fun prayerSized(smallest: Dp, largest: Dp): Dp = lerp(smallest, largest, prayerSizeFraction())
