package com.cafarovceyxun.anamuslim.compose.components.homepage

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PrayerResizeStateTest {
    private val written = mutableListOf<Int>()
    private val state = PrayerResizeState(CoroutineScope(Dispatchers.Unconfined), { 1f }) { written += it }

    @Test
    fun `a whole drag is written once when the finger lifts`() {
        state.start()
        repeat(10) { state.drag(-0.05f) }
        assertEquals(emptyList(), written)
        state.end()

        assertEquals(listOf(50), written)
        state.synced()
        assertNull(state.live)
    }

    @Test
    fun `the card never grows past the limit`() {
        state.start()
        state.drag(5f)
        assertEquals(1f, state.live)
        state.drag(-9f)
        assertEquals(0f, state.live)
    }

    @Test
    fun `touching the handle without moving writes nothing`() {
        state.start()
        state.end()
        assertEquals(emptyList(), written)
    }
}
