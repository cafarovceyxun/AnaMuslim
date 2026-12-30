package com.cafarovceyxun.anamuslim.compose.screens.tour

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TourTimelineTest {

    @Test
    fun everyTouchFitsItsOwnStep() {
        TourScene.entries.forEach { scene ->
            val timeline = scene.timeline
            timeline.cues.forEach { cue ->
                assertTrue(cue.step in scene.steps.indices, "${scene.name}: ${cue.target} addımı yoxdur")
                assertTrue(
                    timeline.upOf(cue) < timeline.endOf(cue.step),
                    "${scene.name}: ${cue.target} öz addımından kənara çıxır",
                )
            }
        }
    }

    /** Barmaq əvvəlki toxunuşu bitirməmiş növbətiyə yola düşsəydi ekranda tullanardı. */
    @Test
    fun touchesNeverOverlap() {
        TourScene.entries.forEach { scene ->
            val timeline = scene.timeline
            timeline.cues.zipWithNext().forEach { (cue, next) ->
                assertTrue(
                    timeline.downOf(next) - TourTimeline.TRAVEL_MS >= timeline.upOf(cue),
                    "${scene.name}: ${cue.target} → ${next.target}",
                )
            }
        }
    }

    @Test
    fun fingerIsOnTheTargetWhenItTouches() {
        TourScene.entries.forEach { scene ->
            scene.timeline.cues.forEach { cue ->
                val finger = assertNotNull(scene.timeline.fingerAt(scene.timeline.downOf(cue).toFloat()))
                assertEquals(1f, finger.press, "${scene.name}: ${cue.target}")
                assertEquals(1f, finger.alpha, "${scene.name}: ${cue.target}")
                val at = if (finger.travel == 1f) finger.to else finger.from
                assertEquals(cue.target, at, scene.name)
            }
        }
    }

    @Test
    fun dragEndsAtItsDestinationBeforeTheFingerLifts() {
        val cue = TourCue(0, 1000, "a", TourTouch.DRAG, lastsMs = 1000, dragTo = "b")
        val timeline = TourTimeline(listOf(3000), listOf(cue))

        assertEquals(0f, timeline.dragAt(cue, 1000f))
        assertEquals(1f, timeline.dragAt(cue, 1900f))
        val finger = assertNotNull(timeline.fingerAt(1950f))
        assertEquals("b", finger.to)
        assertEquals(1f, finger.travel)
        assertEquals(1f, finger.press)
    }

    @Test
    fun fingerIsHiddenBeforeAndLongAfterItsTouch() {
        val timeline = TourTimeline(listOf(5000), listOf(TourCue(0, 1500, "a")))

        assertNull(timeline.fingerAt(0f))
        assertNull(timeline.fingerAt(4000f))
    }

    @Test
    fun clockLoopsAndSeeks() {
        val clock = TourClock(TourTimeline(listOf(1000, 2000), emptyList()))

        clock.advance(1500f)
        assertEquals(1, clock.step)
        clock.advance(2000f)
        assertEquals(0f, clock.timeMs)

        clock.seek(1, playing = true)
        assertEquals(1000f, clock.timeMs)
        // Dayandırılmış nümunədə addımın nəticəsi görünür, amma növbəti addıma keçmir.
        clock.seek(0, playing = false)
        assertEquals(999f, clock.timeMs)
        assertEquals(0, clock.step)
    }
}
