package com.cafarovceyxun.anamuslim.compose.screens.tour

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WhatsNewTest {

    /** 2026.12.15.4-dən keçən istifadəçi yalnız ondan sonra gələnləri görür. */
    @Test
    fun updaterWithoutAListSeesOnlyWhatCameAfterTheBaseline() {
        val pending = WhatsNew.pending(emptySet(), "az")

        assertTrue(
            pending.containsAll(
                listOf(
                    TourScene.NIGHT, TourScene.LUNAR, TourScene.IMAN,
                    TourScene.FASTING, TourScene.ZAKAT, TourScene.WIDGETS, TourScene.ZOOM,
                ),
            ),
        )
        assertTrue(pending.none { it.key in WhatsNew.BASELINE })
        assertTrue(TourScene.SEARCH !in pending)
    }

    @Test
    fun nothingIsPendingOnceEverythingIsKnown() {
        assertEquals(emptyList(), WhatsNew.pending(WhatsNew.allKeys, "tr"))
    }

    @Test
    fun aTopicMissingFromTheListIsAnnounced() {
        assertEquals(listOf(TourScene.QIBLA), WhatsNew.pending(WhatsNew.allKeys - TourScene.QIBLA.key, "az"))
    }

    /** Dəyişən funksiya: siyahıda köhnə nəşri var, yenisi yoxdur. */
    @Test
    fun aRaisedRevisionIsAnnouncedAgain() {
        val known = WhatsNew.allKeys - TourScene.WIDGETS.key + "widgets@1"
        assertEquals(listOf(TourScene.WIDGETS), WhatsNew.pending(known, "az"))
    }

    /** Türkcə tərcümə yalnız türkcə interfeysdə var; sonra o dilə keçən də xəbər tutur. */
    @Test
    fun turkishTopicWaitsForTheTurkishInterface() {
        assertTrue(TourScene.TURKISH !in WhatsNew.pending(emptySet(), "az"))
        assertTrue(TourScene.TURKISH in WhatsNew.pending(emptySet(), "tr"))

        val closedInAzerbaijani = WhatsNew.knownAfterClosing(emptySet(), "az")
        assertEquals(emptyList(), WhatsNew.pending(closedInAzerbaijani, "az"))
        assertEquals(listOf(TourScene.TURKISH), WhatsNew.pending(closedInAzerbaijani, "tr"))
    }

    /** Başlanğıc siyahısındakı ad səhvi köhnə funksiyanı hamıya «yeni» kimi göstərərdi. */
    @Test
    fun baselineNamesExistingTopics() {
        val names = TourScene.entries.map { it.name.lowercase() }.toSet()
        WhatsNew.BASELINE.forEach { assertTrue(it.substringBefore('@') in names, it) }
    }

    @Test
    fun topicsAreGroupedByChapterInOrder() {
        val chapters = TourScene.entries.map { it.chapter.ordinal }
        assertEquals(chapters.sorted(), chapters)
        assertEquals(TourScene.entries.size, WhatsNew.allKeys.size)
    }
}
