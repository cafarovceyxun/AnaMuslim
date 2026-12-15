package com.cafarovceyxun.anamuslim.utils

import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import kotlinx.coroutines.CancellationException
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CancellationSafeTest {
    @Test
    fun ordinaryErrorsBecomeAFailure() {
        assertTrue(runCatchingCancellable { error("boom") }.isFailure)
    }

    @Test
    fun cancellationIsRethrown() {
        assertFailsWith<CancellationException> {
            runCatchingCancellable { throw CancellationException("cancelled") }
        }
    }
}
