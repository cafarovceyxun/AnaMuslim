package com.cafarovceyxun.anamuslim.utils.fasting

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FastingGuideContentTest {

    @Test
    fun topicKeysFitTheTable() {
        val keys = FastingTopic.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        // `fasting_evidence_topic_shape` CHECK-i ilə eyni.
        keys.forEach { assertTrue(Regex("^[a-z][a-z0-9_]{0,39}$").matches(it), it) }
    }

    @Test
    fun everyTopicIsShownOnce() {
        val shown = FastingGuideContent.allRules.flatMap { it.topics }
        assertEquals(emptySet(), FastingTopic.entries.toSet() - shown.toSet())
        assertEquals(shown.size, shown.toSet().size)
    }

    @Test
    fun gapsClaimNoEvidence() {
        FastingGuideContent.gaps.forEach { assertTrue(it.topics.isEmpty(), it.title) }
    }
}
