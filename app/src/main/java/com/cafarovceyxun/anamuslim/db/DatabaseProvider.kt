package com.cafarovceyxun.anamuslim.db

import android.content.Context
import androidx.room.Room
import com.cafarovceyxun.anamuslim.db.migrations.ExternalQuranDatabaseMigrations
import com.cafarovceyxun.anamuslim.db.searchindex.SearchIndexDatabase
import com.cafarovceyxun.anamuslim.db.translation.QuranTranslationDatabase
import com.cafarovceyxun.anamuslim.db.translation.QuranTranslationStore
import com.cafarovceyxun.anamuslim.repository.QuranRepository
import com.cafarovceyxun.anamuslim.repository.UserRepository
import com.cafarovceyxun.anamuslim.utils.Log
import com.cafarovceyxun.anamuslim.utils.reader.TranslUtilsAndroid
import com.cafarovceyxun.anamuslim.utils.univ.FileUtils
import java.io.File

object DatabaseProvider {

    @Volatile
    private var userDatabase: UserDatabase? = null

    @Volatile
    private var userRepository: UserRepository? = null

    @Volatile
    private var quranDatabase: QuranDatabase? = null

    @Volatile
    private var quranRepository: QuranRepository? = null

    @Volatile
    private var externalQuranDatabase: ExternalQuranDatabase? = null

    @Volatile
    private var searchIndexDatabase: SearchIndexDatabase? = null

    @Volatile
    private var quranTranslationStore: QuranTranslationStore? = null

    @Volatile
    private var hadithDatabase: HadithDatabase? = null

    fun getUserDatabase(context: Context): UserDatabase {
        return userDatabase ?: synchronized(this) {
            userDatabase ?: Room.databaseBuilder(
                context.applicationContext,
                UserDatabase::class.java,
                "user_db"
            )
                .addMigrations(*UserDatabase.ALL_MIGRATIONS)
                // No destructive fallback: this DB holds the user's own bookmarks and history.
                // `fallbackToDestructiveMigration(false)` does not turn the fallback off — since
                // Room 2.7 the argument is `dropAllTables`, so it *enabled* silent wiping on a
                // missing migration. A missing migration must crash in testing instead
                // (iOS `IosDatabaseProvider` already has none). See docs/DEVELOPMENT.md.
                .build()
                .also { userDatabase = it }
        }
    }

    fun getUserRepository(context: Context): UserRepository {
        return userRepository ?: synchronized(this) {
            userRepository ?: UserRepository(
                getUserDatabase(context)
            ).also { userRepository = it }
        }
    }

    private fun getQuranDatabase(context: Context): QuranDatabase {
        return quranDatabase ?: synchronized(this) {
            quranDatabase ?: Room.databaseBuilder(
                context.applicationContext,
                QuranDatabase::class.java,
                "quranapp"
            )
                .createFromAsset("db/quranapp.db")
                .fallbackToDestructiveMigration(true)
                .build()
                .also { quranDatabase = it }
        }
    }

    fun getExternalQuranDatabase(context: Context): ExternalQuranDatabase {
        return externalQuranDatabase ?: synchronized(this) {
            externalQuranDatabase ?: Room.databaseBuilder(
                context.applicationContext,
                ExternalQuranDatabase::class.java,
                "quranapp_external"
            )
                .addMigrations(*ExternalQuranDatabaseMigrations.ALL)
                // No destructive fallback, same reason as [getUserDatabase].
                .build()
                .also { externalQuranDatabase = it }
        }
    }

    fun getQuranRepository(context: Context): QuranRepository {
        return quranRepository ?: synchronized(this) {
            quranRepository ?: QuranRepository(
                getQuranDatabase(context),
                getExternalQuranDatabase(context)
            ).also { quranRepository = it }
        }
    }

    fun getSearchIndexDatabase(context: Context): SearchIndexDatabase {
        return searchIndexDatabase ?: synchronized(this) {
            searchIndexDatabase ?: Room.databaseBuilder(
                context.applicationContext,
                SearchIndexDatabase::class.java,
                "SearchIndex.db",
            )
                .fallbackToDestructiveMigration(true)
                .build()
                .also { searchIndexDatabase = it }
        }
    }

    fun getQuranTranslationStore(context: Context): QuranTranslationStore {
        return quranTranslationStore ?: synchronized(this) {
            quranTranslationStore ?: run {
                val appContext = context.applicationContext
                val dbFile = appContext.getDatabasePath(QuranTranslationStore.DB_NAME)
                dbFile.parentFile?.mkdirs()
                QuranTranslationDatabase.open(dbFile.absolutePath) { store ->
                    migrateFileBasedTranslations(appContext, store)
                }.also { quranTranslationStore = it }
            }
        }
    }

    /**
     * One-time legacy migration (formerly `QuranTranslDBHelper.onCreate`): imports pre-DB
     * file-based translations into the store, then deletes the on-disk translation directory.
     * Runs only on a freshly created DB; a no-op when there are no legacy files.
     */
    private fun migrateFileBasedTranslations(context: Context, store: QuranTranslationStore) {
        val fileUtils = FileUtils.newInstance(context)
        val translDir = File(fileUtils.appFilesDirectory, TranslUtilsAndroid.DIR_NAME)
        if (!translDir.exists()) return

        // The legacy files are the user's only copy of these translations, so the directory is
        // deleted only when every file made it into the store. A failure leaves them on disk.
        var allMigrated = true
        try {
            TranslUtilsAndroid.getTranslInfosAndFilesForMigration(fileUtils, translDir)?.let {
                for (pair in it) {
                    try {
                        store.storeTranslation(pair.first, pair.second.readText())
                    } catch (e: Exception) {
                        allMigrated = false
                        Log.saveError(e, "DatabaseProvider.migrateFileBasedTranslations")
                    }
                }
            }
        } catch (e: Exception) {
            allMigrated = false
            Log.saveError(e, "DatabaseProvider.migrateFileBasedTranslations")
        }

        if (allMigrated) {
            translDir.deleteRecursively()
            Log.d("Migration finished, deleting root translation directory: " + translDir.name)
        } else {
            Log.d("Migration incomplete, keeping root translation directory: " + translDir.name)
        }
    }

    fun getHadithDatabase(context: Context): HadithDatabase {
        return hadithDatabase ?: synchronized(this) {
            hadithDatabase ?: Room.databaseBuilder(
                context.applicationContext,
                HadithDatabase::class.java,
                "hadith_db"
            )
                .addMigrations(HadithDatabase.MIGRATION_4_5)
                .fallbackToDestructiveMigration(true)
                .build()
                .also { hadithDatabase = it }
        }
    }

    fun closeAll() {
        synchronized(this) {
            userDatabase?.close(); userDatabase = null
            quranDatabase?.close(); quranDatabase = null
            externalQuranDatabase?.close(); externalQuranDatabase = null
            searchIndexDatabase?.close(); searchIndexDatabase = null
            hadithDatabase?.close(); hadithDatabase = null
            userRepository = null
            quranRepository = null
            // quranTranslationStore stays open on purpose. It is one process-wide connection, and
            // `QuranTranslationFactory.remember()` keeps a reference for as long as its screen
            // lives: closing it here would crash that screen on return, and dropping it without
            // closing (as before) leaked the old connection and opened a second one next time.
        }
    }
}
