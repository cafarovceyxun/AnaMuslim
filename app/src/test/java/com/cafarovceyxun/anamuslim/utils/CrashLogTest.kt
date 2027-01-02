package com.cafarovceyxun.anamuslim.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

class CrashLogTest {
    private val at = GregorianCalendar(2027, Calendar.JANUARY, 1, 20, 31, 32).timeInMillis
    private val longTrace = "x".repeat(300) + "ActivitySettings.kt:26"

    @Test
    fun previewShowsTimeAndShortensTrace() = withUsLocale {
        assertEquals(
            "01.01.2027 20:31:32\n\n" + "x".repeat(300) + "... 22 more chars",
            CrashLog(longTrace, at).preview,
        )
    }

    @Test
    fun copiedTextKeepsTimeAndWholeTrace() = withUsLocale {
        val text = CrashLog(longTrace, at).fullText
        assertTrue(text.startsWith("01.01.2027 20:31:32"))
        assertTrue(text.endsWith(longTrace))
    }

    @Test
    fun shortTraceIsNotCut() = withUsLocale {
        assertEquals("01.01.2027 20:31:32\n\nboom", CrashLog("boom", at).preview)
    }

    private fun withUsLocale(block: () -> Unit) {
        val previous = Locale.getDefault()
        Locale.setDefault(Locale.US)
        try { block() } finally { Locale.setDefault(previous) }
    }
}
