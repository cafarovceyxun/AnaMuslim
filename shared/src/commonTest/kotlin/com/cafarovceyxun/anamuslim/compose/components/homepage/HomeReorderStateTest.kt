package com.cafarovceyxun.anamuslim.compose.components.homepage

import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HomeReorderStateTest {
    private val layout = HomePreferences.parse("")
    private val commits = mutableListOf<List<HomeSectionState>>()
    private val state = HomeReorderState(CoroutineScope(Dispatchers.Unconfined)) { commits += it }.apply {
        layout.forEachIndexed { index, item -> positioned(item.section, 100, index * 100f) }
    }
    private val section = layout[1].section

    @Test
    fun `holding without moving leaves the change button on the section`() {
        state.startDrag(section, layout, 50f)
        state.drag(3f, 53f, slop = 18f)
        assertTrue(state.isHolding(section))
        state.cancelDrag()

        assertEquals(section, state.selected)
        assertNull(state.dragging)
        assertTrue(commits.isEmpty())
    }

    @Test
    fun `dragging hides the button and moves the section`() {
        state.startDrag(section, layout, 50f)
        state.drag(80f, 130f, slop = 18f)
        assertNull(state.selected)
        assertTrue(!state.isHolding(section))
        state.endDrag()

        assertEquals(section, commits.single()[2].section)
    }

    @Test
    fun `only a touch outside the section closes the button`() {
        state.startDrag(section, layout, 50f)
        state.cancelDrag()
        state.deselectOutside(150f)
        assertEquals(section, state.selected)
        state.deselectOutside(350f)
        assertNull(state.selected)
    }

    @Test
    fun `an empty section cannot be held`() {
        state.positioned(HomeSection.VERSE, height = 0, topInRoot = 0f)
        state.startDrag(HomeSection.VERSE, layout, 0f)
        assertNull(state.selected)
    }
}
