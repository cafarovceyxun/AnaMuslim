package com.cafarovceyxun.anamuslim.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithBookEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithChapterEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithSubChapterEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithVerseLinkEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithVolumeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID

/**
 * Runtime proof that the real HadithDatabase works on iOS/native: the full
 * volume→book→chapter→subchapter→hadith hierarchy, the transactional replaceAll,
 * LIKE search, MAX aggregates, Flow queries and the cascading deleteFullVolume all
 * run against the bundled SQLite driver. Second real database migrated to commonMain.
 */
class HadithDatabaseTest {

    private fun db() = Room.inMemoryDatabaseBuilder<HadithDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Default)
        .build()

    @Test
    fun hierarchyRoundTripAndCascadingDelete() = runBlocking {
        val db = db()
        val dao = db.hadithDao()

        dao.replaceAll(
            volumes = listOf(
                HadithVolumeEntity(slug = "bukhari", name = "Sahih Bukhari"),
                HadithVolumeEntity(slug = "muslim", name = "Sahih Muslim"),
            ),
            books = listOf(
                HadithBookEntity(slug = "b-iman", volume_slug = "bukhari", book_no = 1, name = "Iman"),
                HadithBookEntity(slug = "m-iman", volume_slug = "muslim", book_no = 1, name = "Iman"),
            ),
            chapters = listOf(
                HadithChapterEntity(slug = "c1", book_slug = "b-iman", chapter_no = 1, name = "Baslangic"),
            ),
            subChapters = listOf(
                HadithSubChapterEntity(slug = "s1", chapter_slug = "c1", sub_chapter_no = 1, name = "Alt"),
            ),
            hadiths = listOf(
                HadithEntity(id = 1L, chapter_slug = "c1", sub_chapter_slug = "s1", hadith_no = 1, text_ar = "نية", text_az = "Emeller niyyetlere goredir"),
                HadithEntity(id = 2L, chapter_slug = "c1", sub_chapter_slug = null, hadith_no = 2, text_ar = "علم", text_az = "Ilm axtarmaq vacibdir"),
            ),
        )

        // Counts / hierarchy reads.
        assertEquals(2, dao.getVolumeCount())
        assertEquals(1, dao.getBooksByVolume("bukhari").size)
        assertEquals(2, dao.getHadithsByChapter("c1").size)
        assertEquals(1, dao.getHadithsBySubChapter("c1", "s1").size)
        assertEquals("Emeller niyyetlere goredir", dao.getHadithById(1L)?.text_az)

        // Flow query returns current snapshot.
        assertEquals(2, dao.getAllVolumesFlow().first().size)

        // LIKE search on text_az. Empty arabicQuery switches the Arabic branch off — see
        // [arabicSearchIgnoresDiacriticsAndAlifVariants] for that half.
        assertEquals(1, dao.searchHadiths("niyyet", arabicQuery = "", limit = 10, offset = 0).size)

        // MAX aggregate.
        assertEquals(2, dao.getMaxHadithNoByChapter("c1"))

        // Cascading delete removes only the bukhari subtree.
        dao.deleteFullVolume("bukhari")
        assertEquals(1, dao.getVolumeCount())
        assertNull(dao.getVolumeBySlug("bukhari"))
        assertEquals(0, dao.getHadithsByChapter("c1").size)
        assertEquals(1, dao.getBooksByVolume("muslim").size)

        db.close()
    }

    /**
     * The Arabic half of [com.cafarovceyxun.anamuslim.db.dao.HadithDao.searchHadiths]: an
     * eighteen-deep `replace()` chain that strips harakat and folds the alif variants, so a reader
     * typing plain Arabic still matches vocalised text. Worth its own native test because the chain
     * leans on `char()` codepoint arguments — the kind of SQL that compiles anywhere and can still
     * behave differently on the bundled SQLite driver.
     */
    /** Səbilur-Rəşad siyahıda birincidir, qalan cildlər öz sırası ilə gəlir; hər iki sorğu eyni sıranı verir. */
    @Test
    fun sabilurRashadLeadsTheVolumes() = runBlocking {
        val db = db()
        val dao = db.hadithDao()
        dao.insertVolumes(listOf("c3", "my1", "c1", "sr1", "c2").map { HadithVolumeEntity(slug = it, name = it) })

        val expected = listOf("sr1", "c1", "c2", "c3", "my1")
        assertEquals(expected, dao.getAllVolumes().map { it.slug })
        assertEquals(expected, dao.getAllVolumesFlow().first().map { it.slug })

        db.close()
    }

    @Test
    fun arabicSearchIgnoresDiacriticsAndAlifVariants() = runBlocking {
        val db = db()
        val dao = db.hadithDao()

        dao.replaceAll(
            volumes = listOf(HadithVolumeEntity(slug = "bukhari", name = "Sahih Bukhari")),
            books = listOf(
                HadithBookEntity(slug = "b-iman", volume_slug = "bukhari", book_no = 1, name = "Iman"),
            ),
            chapters = listOf(
                HadithChapterEntity(slug = "c1", book_slug = "b-iman", chapter_no = 1, name = "Baslangic"),
            ),
            subChapters = emptyList(),
            hadiths = listOf(
                // Plain, already-normalised form.
                HadithEntity(id = 1L, chapter_slug = "c1", hadith_no = 1, text_ar = "نية", text_az = "Bir"),
                // Same word carrying harakat and a shadda.
                HadithEntity(id = 2L, chapter_slug = "c1", hadith_no = 2, text_ar = "نِيَّةٌ", text_az = "Iki"),
                // Alif with hamza below (U+0625), which folds to a plain alif (U+0627).
                HadithEntity(id = 3L, chapter_slug = "c1", hadith_no = 3, text_ar = "إيمان", text_az = "Uc"),
            ),
        )

        // `query` is deliberately unmatchable, so only the Arabic branch can produce hits.
        val noAzMatch = "zzz"

        // Both the plain and the vocalised spelling answer to the plain query.
        assertEquals(2, dao.searchHadiths(noAzMatch, arabicQuery = "نية", limit = 10, offset = 0).size)

        // The alif fold: typed with a plain alif, stored with hamza below.
        val alifHits = dao.searchHadiths(noAzMatch, arabicQuery = "ايمان", limit = 10, offset = 0)
        assertEquals(1, alifHits.size)
        assertEquals(3L, alifHits.single().id)

        // An empty arabicQuery must not turn into a match-everything LIKE '%%'.
        assertEquals(0, dao.searchHadiths(noAzMatch, arabicQuery = "", limit = 10, offset = 0).size)

        db.close()
    }

    /** Bağlantı yalnız hədisi telefonda olanda görünür: ekrandakı say boş siyahı açmamalıdır. */
    @Test
    fun verseLinksAreReadOnlyForStoredHadiths() = runBlocking {
        val db = db()
        val dao = db.hadithDao()
        dao.insertHadiths(listOf(HadithEntity(id = 1L, chapter_slug = "c1", hadith_no = 1, text_ar = "نية", text_az = "Bir")))
        dao.replaceVerseLinks(
            listOf(
                HadithVerseLinkEntity(id = 1, hadith_id = 1, chapter_no = 2, verse_no = 255, kind = "quote"),
                HadithVerseLinkEntity(id = 2, hadith_id = 99, chapter_no = 2, verse_no = 255, kind = "quote"),
            ),
        )
        assertEquals(2, dao.countVerseLinks())
        assertEquals(listOf(1L), dao.getVerseLinks().map { it.id })

        dao.replaceVerseLinks(listOf(HadithVerseLinkEntity(id = 3, hadith_id = 1, chapter_no = 18, kind = "surah")))
        assertEquals(listOf(null), dao.getVerseLinks().map { it.verse_no })
        db.close()
    }

    /**
     * v5 faylını Room-un öz yolu ilə açır: miqrasiyanın yaratdığı cədvəl entity ilə sütun-sütun uyğun gəlməsə Room ilk
     * sorğuda atır, bütün hədislər isə yerində qalmalıdır (docs/DEVELOPMENT.md → «Miqrasiya SQL-i keçir…»).
     */
    @Test
    fun version5FileUpgradesAndKeepsItsHadiths() = runBlocking {
        val path = NSTemporaryDirectory() + "hadith_upgrade_${NSUUID().UUIDString}.db"
        fun open() = Room.databaseBuilder<HadithDatabase>(name = path)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.Default)
            .addMigrations(*HadithDatabase.MIGRATIONS)
            .build()

        open().apply {
            hadithDao().insertHadiths(listOf(HadithEntity(id = 7L, hadith_no = 1, text_ar = "نية", text_az = "Bir")))
            close()
        }
        // Faylı v5 halına qaytar: yeni cədvəl yoxdur, versiya 5-dir.
        BundledSQLiteDriver().open(path).apply {
            execSQL("DROP TABLE hadith_verse_links")
            execSQL("PRAGMA user_version = 5")
            close()
        }

        val upgraded = open()
        assertEquals("Bir", upgraded.hadithDao().getHadithById(7L)?.text_az)
        assertEquals(0, upgraded.hadithDao().countVerseLinks())
        upgraded.close()
    }
}
