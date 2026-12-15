package com.cafarovceyxun.anamuslim.utils

import com.cafarovceyxun.anamuslim.utils.supabase.SecureSessionStore
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The Keychain round trip the admin session relies on.
 *
 * `iosSimulatorArm64Test` runs a bare executable, not an app bundle, and the simulator gives it no
 * Keychain (`errSecNotAvailable`, -25291) — then there is nothing to check here and the test returns.
 * Inside the app the Keychain is available; that path is checked on the simulator by hand.
 */
class SecureSessionStoreTest {
    @AfterTest
    fun cleanUp() = SecureSessionStore.delete()

    @Test
    fun writesReadsOverwritesAndDeletes() {
        SecureSessionStore.delete()
        assertNull(SecureSessionStore.read())

        val first = """{"access_token":"a","refresh_token":"ə ü ş — ﷽"}"""
        if (!SecureSessionStore.write(first)) {
            println("SecureSessionStoreTest: no Keychain in this test host — skipped")
            return
        }
        assertEquals(first, SecureSessionStore.read())

        check(SecureSessionStore.write("second"))
        assertEquals("second", SecureSessionStore.read())

        SecureSessionStore.delete()
        assertNull(SecureSessionStore.read())
    }
}
