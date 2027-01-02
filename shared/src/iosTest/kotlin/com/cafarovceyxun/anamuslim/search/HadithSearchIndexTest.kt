package com.cafarovceyxun.anamuslim.search

import androidx.room.Room
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.cafarovceyxun.anamuslim.db.HadithDatabase
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithEntity
import com.cafarovceyxun.anamuslim.db.searchindex.SearchIndexDatabase
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * [HadithSearchIndex] real SQLite-da (bundled driver): contentless FTS4 cədvəli, dırnaqlı prefiks
 * sorğusu və barmaq izi ilə yenidən qurulma. Köhnə `LIKE` axtarışının tapmadığı hallar burada
 * sınanır — Azərbaycan hərflərinin registri, mətndəki sətir sonu, hərəkəli ərəbcə, kitab nömrəsi.
 */
class HadithSearchIndexTest {

    private fun setUp(
        hadiths: List<HadithEntity>,
        hadithDriver: SQLiteDriver = BundledSQLiteDriver(),
        indexDriver: SQLiteDriver = BundledSQLiteDriver(),
    ): HadithDatabase = runBlocking {
        val hadithDb = Room.inMemoryDatabaseBuilder<HadithDatabase>()
            .setDriver(hadithDriver)
            .setQueryCoroutineContext(Dispatchers.Default)
            .build()
        val indexDb = Room.inMemoryDatabaseBuilder<SearchIndexDatabase>()
            .setDriver(indexDriver)
            .setQueryCoroutineContext(Dispatchers.Default)
            .build()

        RepositoryProvider.setHadithDatabaseProvider { hadithDb }
        RepositoryProvider.setSearchIndexDatabaseProvider { indexDb }
        hadithDb.hadithDao().replaceAll(emptyList(), emptyList(), emptyList(), emptyList(), hadiths)
        HadithSearchIndex.invalidate()
        hadithDb
    }

    private fun hadith(id: Long, az: String, ar: String = "") =
        HadithEntity(id = id, chapter_slug = "c1", hadith_no = id.toInt(), text_ar = ar, text_az = az)

    private fun search(query: String, limit: Int = 50, offset: Int = 0) = runBlocking {
        HadithSearchIndex.search(query, limit, offset)
    }

    @Test
    fun azerbaijaniCapitalsAndLineBreaksNoLongerHideAHadith() {
        setUp(
            listOf(
                hadith(1, "1. Bizə Sufyan danışdı: \r\n\"Ömər ibn Xattab dedi: {Əməllər yalnız niyyətlərə görədir.}"),
                hadith(2, "2. Bizə İsmayıl danışdı: \"İman nədir?\""),
            ),
        )

        // `LIKE` yalnız ASCII registrini udurdu: «əməllər» «Əməllər»i, «ömər» «Ömər»i tapmırdı.
        assertEquals(listOf(1L), search("əməllər yalnız niyyətlərə görədir"))
        assertEquals(listOf(1L), search("ömər ibn xattab"))
        assertEquals(listOf(2L), search("iman nədir"))
        // Mətndə `\r\n` var, yapışdırılan parçada boşluq — alt-sətir bunu tapmırdı.
        assertEquals(listOf(1L), search("Sufyan danışdı: \"Ömər ibn Xattab dedi"))
    }

    @Test
    fun arabicQueryWithoutHarakatFindsTheVowelledText() {
        setUp(listOf(hadith(1, "1. Niyyət", ar = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ")))

        assertEquals(listOf(1L), search("الاعمال بالنيات"))
        assertEquals(listOf(1L), search("إِنَّمَا"))
    }

    /** Ekranda `\uFDFF` sözlə yazılır (`displayArabic`): görünən söz axtarışda da tapılmalıdır. */
    @Test
    fun ligatureSignsAreFoundByTheirWords() {
        setUp(
            listOf(
                hadith(1, "1. Bab", ar = "قَالَ اللَّهُ \uFDFF: الصَّوْمُ لِي"),
                hadith(2, "2. Bab", ar = "سَمِعْتُ الْبَرَاءَ، \uFD41، يَقُولُ"),
            ),
        )

        assertEquals(listOf(1L), search("الله عز وجل"))
        assertEquals(listOf(2L), search("رضي الله عنه"))
        // Kitabdan işarəsi ilə kopyalanıb yapışdırılan parça.
        assertEquals(listOf(2L), search("الْبَرَاءَ، \uFD41، يَقُولُ"))
    }

    /** `ﷺ` sorğuda NFKC ilə sözlərə açılır. İndeksdə açılmasa, ondan ibarət parça öz hədisini tapmır. */
    @Test
    fun copiedTextWithTheSalawatSignIsFound() {
        setUp(
            listOf(
                hadith(1, "1. Bab", ar = "قَالَ رَسُولُ اللَّهِ ﷺ: بُنِيَ الإِسْلَامُ"),
                hadith(2, "2. Bab", ar = "عَنِ النَّبِيِّ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ"),
            ),
        )

        assertEquals(listOf(1L), search("رَسُولُ اللَّهِ ﷺ: بُنِيَ"))
        assertEquals(listOf(1L, 2L), search("صلى الله عليه وسلم"))
    }

    /** İcra olunan hər sorğunun mətnini [onRun]-a bildirir. Room sorğuları keşləyir: `prepare` təkrar çağırılmır, `step` isə hər dəfə. */
    private class WatchedDriver(private val onRun: (sql: String) -> Unit) : SQLiteDriver {
        private val delegate = BundledSQLiteDriver()

        override fun open(fileName: String): SQLiteConnection {
            val connection = delegate.open(fileName)
            return object : SQLiteConnection by connection {
                override fun prepare(sql: String): SQLiteStatement {
                    val statement = connection.prepare(sql)
                    return object : SQLiteStatement by statement {
                        override fun step(): Boolean {
                            onRun(sql)
                            return statement.step()
                        }
                    }
                }
            }
        }
    }

    /**
     * Android-də Room açıq bağlantını bütün bazalar üçün eyni açarla saxlayır: indeksin tranzaksiyası içində oxunan hədis
     * sorğusu indeks bazasına gedirdi («no such table: hadiths»). İndeks orada heç vaxt qurulmurdu, axtarış səssizcə köhnə
     * `LIKE`-a düşürdü. iOS-da belə iç-içə oxuma işləyir, ona görə burada nəticəyə yox, qaydanın özünə baxılır: indeks
     * yazılarkən hədis bazasına sorğu getməməlidir.
     */
    @Test
    fun hadithsAreNotReadInsideTheIndexTransaction() {
        var isIndexBeingWritten = false
        var isReadInside = false
        setUp(
            listOf(hadith(1, "1. İman nədir?"), hadith(2, "2. Namaz")),
            hadithDriver = WatchedDriver { sql -> if (isIndexBeingWritten && "FROM hadiths" in sql) isReadInside = true },
            indexDriver = WatchedDriver { sql ->
                if ("hadith_search_fts" in sql && !sql.startsWith("SELECT")) isIndexBeingWritten = true
                if (sql.startsWith("END") || sql.startsWith("ROLLBACK")) isIndexBeingWritten = false
            },
        )

        assertEquals(listOf(1L), search("iman nədir"))
        assertFalse(isReadInside, "Hədislər indeksin tranzaksiyası içində oxunur: Android-də indeks qurulmayacaq")
    }

    @Test
    fun numbersAreSearchableAndTheBookNumberComesFirst() = runBlocking {
        val db = setUp(
            listOf(
                hadith(1, "40. Bizə Malik danışdı"),
                hadith(2, "41. Bizə Əli danışdı: qırx — 40 gün"),
                hadith(3, "400. Bizə Ömər danışdı"),
                hadith(4, "7. Yeddi dəfə"),
            ),
        )

        // «40» dəqiq ədəddir: «400»-ə düşmür.
        assertEquals(listOf(1L, 2L), search("40"))
        // Tək rəqəm əvvəl sorğudan tamam atılırdı.
        assertEquals(listOf(4L), search("7"))

        // Mətni «41.» ilə başlayan hədis, ədəd ondan əvvəlki id-də də keçsə, önə çəkilir.
        val numbered = db.hadithDao().idsOfHadithsNumbered("41")
        assertEquals(listOf(2L), numbered)
        assertEquals(listOf(2L), HadithSearchIndex.search("41", 50, 0, numberedFirst = numbered))

        // «400.» «40.%» şablonuna düşmür.
        assertEquals(listOf(1L), db.hadithDao().idsOfHadithsNumbered("40"))
        // Önə çəkilən id adi `id` sırasını qabaqlayır.
        assertEquals(listOf(2L, 1L), HadithSearchIndex.search("40", 50, 0, numberedFirst = listOf(2L)))
    }

    @Test
    fun indexIsRebuiltWhenTheContentChanges() = runBlocking {
        val db = setUp(listOf(hadith(1, "1. Səbr")))
        assertEquals(listOf(1L), search("səbr"))
        assertEquals(emptyList(), search("şükür"))

        db.hadithDao().replaceAll(
            emptyList(), emptyList(), emptyList(), emptyList(),
            listOf(hadith(1, "1. Səbr"), hadith(2, "2. Şükür")),
        )
        HadithSearchIndex.invalidate()

        assertEquals(listOf(2L), search("şükür"))
    }

    @Test
    fun pagingKeepsIdOrder() {
        setUp((1L..5L).map { hadith(it, "$it. Namaz haqqında") })

        assertEquals(listOf(1L, 2L), search("namaz", limit = 2, offset = 0))
        assertEquals(listOf(3L, 4L), search("namaz", limit = 2, offset = 2))
        assertEquals(listOf(5L), search("namaz", limit = 2, offset = 4))
    }
}
