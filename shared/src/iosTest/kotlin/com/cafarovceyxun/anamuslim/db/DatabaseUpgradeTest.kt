package com.cafarovceyxun.anamuslim.db

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.cafarovceyxun.anamuslim.db.migrations.ExternalQuranDatabaseMigrations
import com.cafarovceyxun.anamuslim.repository.UserRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

/**
 * A device on the oldest schema is upgraded the way the app does it: a real database file at
 * version 1, opened through Room with the production migration list.
 *
 * `UserDatabaseTest` / `ExternalQuranDatabaseTest` only run each migration's SQL on an empty
 * connection. That misses what Room checks when it opens an upgraded file — that the migrated
 * tables match the entities exactly (a missing index or a wrong `NOT NULL` is an
 * `IllegalStateException` at the first query, on every upgrading device) — and whether the user's
 * rows survive. Both databases open with no destructive fallback, so this is the guard.
 */
class DatabaseUpgradeTest {

    private val files = mutableListOf<String>()

    @OptIn(ExperimentalForeignApi::class)
    @AfterTest
    fun cleanUp() {
        val fm = NSFileManager.defaultManager
        files.forEach { path ->
            listOf("", "-wal", "-shm", "-journal").forEach { fm.removeItemAtPath(path + it, null) }
        }
    }

    /** A database file at [version] built from raw [schemaSql] — what an old install left behind. */
    private fun oldDatabase(name: String, version: Int, vararg schemaSql: String): String {
        val path = NSTemporaryDirectory() + "$name-v$version-" + Random.nextLong().toString(16) + ".db"
        files += path
        val connection = BundledSQLiteDriver().open(path)
        try {
            schemaSql.forEach { connection.execSQL(it) }
            connection.execSQL("PRAGMA user_version = $version")
        } finally {
            connection.close()
        }
        return path
    }

    private inline fun <reified T : RoomDatabase> open(path: String, migrations: Array<Migration>): T =
        Room.databaseBuilder<T>(name = path)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.Default)
            .addMigrations(*migrations)
            .build()

    // ==================== user database ========================================================

    /** v1 had only the bookmarks table (see `MIGRATION_1_2`, which adds the next one). */
    private fun userDatabaseV1WithOneBookmark(): String = oldDatabase(
        "user_db",
        1,
        "CREATE TABLE IF NOT EXISTS `user_bookmarks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`chapter_no` INTEGER NOT NULL, `from_verse_no` INTEGER NOT NULL, " +
            "`to_verse_no` INTEGER NOT NULL, `note` TEXT, `date` INTEGER NOT NULL)",
        "INSERT INTO `user_bookmarks` (`chapter_no`, `from_verse_no`, `to_verse_no`, `note`, `date`) " +
            "VALUES (2, 255, 255, 'Ayətəl-Kürsi', 1700000000000)",
    )

    @Test
    fun userDatabaseUpgradesFromV1AndKeepsTheBookmarks() = runBlocking {
        val db = open<UserDatabase>(userDatabaseV1WithOneBookmark(), UserDatabase.ALL_MIGRATIONS)
        try {
            val repository = UserRepository(db)

            // The first query runs every migration and then Room's schema check.
            val bookmarks = repository.getBookmarks()
            assertEquals(1, bookmarks.size)
            assertEquals(2, bookmarks.single().chapterNo)
            assertEquals("Ayətəl-Kürsi", bookmarks.single().note)

            // Tables added along the way are usable, not just present.
            repository.addToBookmark(1, 1..7, null)
            assertEquals(2, repository.getBookmarks().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun aGapInTheUserChainFailsInsteadOfWipingTheBookmarks() {
        val path = userDatabaseV1WithOneBookmark()
        val withGap = UserDatabase.ALL_MIGRATIONS.filterNot { it.startVersion == 5 }.toTypedArray()

        val db = open<UserDatabase>(path, withGap)
        assertFails { runBlocking { UserRepository(db).getBookmarks() } }
        db.close()

        // The failed open must not have dropped anything: the full chain still finds the bookmark.
        val repaired = open<UserDatabase>(path, UserDatabase.ALL_MIGRATIONS)
        try {
            assertEquals(1, runBlocking { UserRepository(repaired).getBookmarks() }.size)
        } finally {
            repaired.close()
        }
    }

    // ==================== external Quran database ==============================================

    @Test
    fun externalQuranDatabaseUpgradesFromV1AndKeepsTheWords() = runBlocking {
        // v1 had only the word-by-word table (MIGRATION_1_2 adds the atlas tables).
        val path = oldDatabase(
            "quranapp_external",
            1,
            "CREATE TABLE IF NOT EXISTS `wbw_words` (`ayah_id` INTEGER NOT NULL, " +
                "`word_index` INTEGER NOT NULL, `wbw_id` TEXT NOT NULL, `translation` TEXT, " +
                "`transliteration` TEXT, PRIMARY KEY(`wbw_id`, `ayah_id`, `word_index`))",
            "CREATE INDEX IF NOT EXISTS `idx_wbw_words_ayah_wbw` ON `wbw_words` (`ayah_id`, `wbw_id`)",
            "INSERT INTO `wbw_words` VALUES (1, 0, 'az', 'Adı ilə', 'bismi')",
        )

        val db = open<ExternalQuranDatabase>(path, ExternalQuranDatabaseMigrations.ALL)
        try {
            val words = db.wbwDao().getWordsForAyah(ayahId = 1, wbwId = "az")
            assertEquals(listOf("Adı ilə"), words.map { it.translation })
        } finally {
            db.close()
        }
    }
}
