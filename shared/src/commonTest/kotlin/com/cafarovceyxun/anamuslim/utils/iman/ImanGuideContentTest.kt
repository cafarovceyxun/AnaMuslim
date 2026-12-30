package com.cafarovceyxun.anamuslim.utils.iman

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImanGuideContentTest {

    @Test
    fun topicKeysFitTheTable() {
        val keys = ImanTopic.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        // `iman_evidence_topic_shape` CHECK-i ilə eyni.
        keys.forEach { assertTrue(Regex("^[a-z][a-z0-9_]{0,39}$").matches(it), it) }
    }

    @Test
    fun everyTopicIsShownOnce() {
        val shown = ImanGuideContent.allRules.flatMap { it.topics }
        assertEquals(emptySet(), ImanTopic.entries.toSet() - shown.toSet())
        assertEquals(shown.size, shown.toSet().size)
    }

    @Test
    fun gapsClaimNoEvidence() {
        ImanGuideContent.gaps.forEach { assertTrue(it.topics.isEmpty(), it.title) }
    }
}
