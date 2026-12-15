package com.cafarovceyxun.anamuslim.utils

import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseFailover
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SupabaseFailoverSwitchTest {
    @Test
    fun readsTheModeFromJsonNotFromText() {
        assertTrue(SupabaseFailover.isBackupMode("""[{"mode":"backup"}]"""))
        assertTrue(SupabaseFailover.isBackupMode("""[ { "mode" : "backup" } ]"""))
        assertFalse(SupabaseFailover.isBackupMode("""[{"mode":"primary"}]"""))
        assertFalse(SupabaseFailover.isBackupMode("""[{"note":"\"mode\":\"backup\""}]"""))
        assertFalse(SupabaseFailover.isBackupMode("[]"))
        assertFalse(SupabaseFailover.isBackupMode("<html>"))
    }
}
