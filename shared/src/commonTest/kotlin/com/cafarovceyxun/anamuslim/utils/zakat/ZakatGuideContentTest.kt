package com.cafarovceyxun.anamuslim.utils.zakat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ZakatGuideContentTest {

    @Test
    fun topicKeysFitTheTable() {
        val keys = ZakatTopic.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        // `zakat_evidence_topic_shape` CHECK-i ilə eyni.
        keys.forEach { assertTrue(Regex("^[a-z][a-z0-9_]{0,39}$").matches(it), it) }
    }

    @Test
    fun everyTopicIsShownSomewhere() {
        val shown = ZakatGuideContent.allRules.flatMap { it.topics } +
            ZakatGuideContent.recipients.mapNotNull { it.topic } +
            ZakatTopic.RECIPIENTS // «Kimə verilir» səhifəsinin başındakı ayə
        assertEquals(emptySet(), ZakatTopic.entries.toSet() - shown.toSet())
    }

    @Test
    fun tablesHaveNoGapsAndAgreeWithTheCalculator() {
        listOf(ZakatGuideContent.sheepTable, ZakatGuideContent.camelTable).forEach { table ->
            assertEquals(1, table.first().from)
            table.zipWithNext { a, b -> assertEquals(a.to!! + 1, b.from) }
            assertEquals(null, table.last().to)
        }

        for (count in 1..300) {
            val shown = ZakatGuideContent.sheepTable.single { count in it }.due
            val sheep = ZakatCalculator.sheep(count)
            assertEquals(if (sheep == 0) "zəkat yoxdur" else "$sheep qoyun", shown, "$count qoyun")
        }
        for (count in 1..120) {
            val shown = ZakatGuideContent.camelTable.single { count in it }.due
            val due = ZakatCalculator.camels(count)
            assertEquals(if (due.isDue) ZakatGuideContent.camelDue(due) else "zəkat yoxdur", shown, "$count dəvə")
        }
    }

    @Test
    fun bothWaysAreNamedWhenTwoAreRight() {
        assertEquals("4 hiqqə və ya 5 bint ləbun", ZakatGuideContent.camelDue(ZakatCalculator.camels(200)))
        assertEquals("2 bint ləbun və 1 hiqqə", ZakatGuideContent.camelDue(ZakatCalculator.camels(130)))
    }

    @Test
    fun thereAreEightRecipients() {
        assertEquals(8, ZakatGuideContent.recipients.size)
    }
}
