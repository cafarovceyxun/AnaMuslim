package com.cafarovceyxun.anamuslim.db

import androidx.room.migration.Migration
import com.cafarovceyxun.anamuslim.db.migrations.ExternalQuranDatabaseMigrations
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The databases holding the user's own data open with no destructive fallback, so a version bump
 * without its migration in the list is a crash on every upgrading device. This catches it before
 * a build ships: the list must step 1 → 2 → … → the declared version with no gap.
 */
class DatabaseMigrationChainTest {

    private fun assertContiguousChain(name: String, migrations: Array<Migration>, version: Int) {
        assertEquals(
            (1 until version).map { it to it + 1 },
            migrations.map { it.startVersion to it.endVersion },
            "$name: migrations must cover 1 → $version one step at a time, in order",
        )
    }

    @Test
    fun userDatabaseChainReachesItsVersion() =
        assertContiguousChain("UserDatabase", UserDatabase.ALL_MIGRATIONS, UserDatabase.VERSION)

    @Test
    fun externalQuranDatabaseChainReachesItsVersion() = assertContiguousChain(
        "ExternalQuranDatabase",
        ExternalQuranDatabaseMigrations.ALL,
        ExternalQuranDatabase.VERSION,
    )

    /** Hədis bazası serverdən yenidən qurulur, amma boşluq olsa istifadəçinin hədis bölməsi yeniləmədən sonra boşalar. */
    @Test
    fun hadithDatabaseChainReachesItsVersion() = assertEquals(
        (4 until HadithDatabase.VERSION).map { it to it + 1 },
        HadithDatabase.MIGRATIONS.map { it.startVersion to it.endVersion },
    )
}
