package com.cafarovceyxun.anamuslim.utils.managers

import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.query.Columns
import com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage
import com.cafarovceyxun.anamuslim.utils.hadith.HadithVerseLinks
import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithVerseLinkEntity
import com.cafarovceyxun.anamuslim.db.entities.hadith.toEntity
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.search.HadithSearchIndex
import com.cafarovceyxun.anamuslim.utils.AppLogger
import com.cafarovceyxun.anamuslim.utils.supabase.Hadith
import com.cafarovceyxun.anamuslim.utils.supabase.HadithBook
import com.cafarovceyxun.anamuslim.utils.supabase.HadithChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithSubChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithVolume
import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/**
 * The full hadith sync: pull every table from Supabase, then replace the local database once.
 *
 * This is the *work*, shared by both platforms; scheduling it is the platform's business —
 * Android runs it inside `HadithDownloadWorker` (WorkManager, for background survival and the
 * progress notification), iOS from [SharedHadithSync]. Same split as
 * [SharedTranslationDownloader] and
 * [TranslationSearchIndexer][com.cafarovceyxun.anamuslim.search.TranslationSearchIndexer].
 */
object HadithSyncEngine {

    private const val PAGE_SIZE = 1000

    private val HADITH_COLUMNS = Columns.list(
        "id", "chapter_slug", "sub_chapter_slug", "hadith_no", "text_ar", "text_az", "source", "note", "updated_at",
    )

    /**
     * Fetches everything into memory first and touches the database only at the end, in a single
     * atomic replace — a sync killed midway therefore never leaves a partial hadith database.
     *
     * [onProgress] receives a user-facing label and a 0..100 percentage.
     */
    suspend fun sync(onProgress: suspend (label: String, progress: Int) -> Unit) =
        withContext(Dispatchers.IO) {
            onProgress("Baza yenilənir...", 5)
            val volumes = SupabaseProvider.client.from("hadith_volume").select()
                .decodeList<HadithVolume>()

            onProgress("Kitablar endirilir...", 10)
            val books = fetchPaged<HadithBook>("hadith_book", "slug")

            onProgress("Bablara keçilir...", 20)
            val chapters = fetchPaged<HadithChapter>("hadith_chapter", "slug")

            onProgress("Alt bablar endirilir...", 30)
            val subChapters = fetchPaged<HadithSubChapter>("hadith_sub_chapter", "slug")

            onProgress("Hədislər endirilir...", 40)
            // Sütunlar açıq sadalanır: `*` türkcə sütunları da gətirərdi və azərbaycanca oxuyanın
            // endirməsi təxminən ikiqat olardı (türkcə ayrıca, yalnız türkcə rejimdə — fetchTurkish).
            val allHadiths = fetchPaged<Hadith>("hadith", "id", columns = HADITH_COLUMNS) { count ->
                onProgress("Hədislər endirilir: $count", 40 + (count / 250).coerceAtMost(55))
            }

            // Türkcə sütunlar yalnız türkcə rejimdə endirilir — azərbaycanca oxuyan heç nə artıq yükləmir.
            val turkish = if (HadithContentLanguage.isTurkishNow()) fetchTurkish() else null

            // Bağlantılar əlavədir: gəlməsə hədislər yenə yazılır, telefondakı köhnə siyahı qalır.
            val verseLinks = runCatchingCancellable { fetchVerseLinks() }
                .onFailure { AppLogger.d("HadithSync: verse links not downloaded: ${it.message}") }
                .getOrNull()

            onProgress("Yadda saxlanılır...", 96)
            val hadithEntities = allHadiths.mapNotNull { hadith ->
                val entity = hadith.toEntity() ?: return@mapNotNull null
                val tr = turkish?.hadiths?.get(entity.id) ?: return@mapNotNull entity
                entity.copy(text_tr = tr.text_tr, source_tr = tr.source_tr, note_tr = tr.note_tr)
            }
            val dropped = allHadiths.size - hadithEntities.size
            if (dropped > 0) {
                AppLogger.d("HadithSync: Skipped $dropped hadith(s) with a null id during sync")
            }

            RepositoryProvider.hadithDatabase.hadithDao().replaceAll(
                volumes = volumes.map { it.toEntity().copy(name_tr = turkish?.volumes?.get(it.slug)) },
                books = books.map { it.toEntity().copy(name_tr = turkish?.books?.get(it.slug)) },
                chapters = chapters.map { it.toEntity().copy(name_tr = turkish?.chapters?.get(it.slug)) },
                subChapters = subChapters.map { it.toEntity().copy(name_tr = turkish?.subChapters?.get(it.slug)) },
                hadiths = hadithEntities,
            )
            verseLinks?.let { RepositoryProvider.hadithDatabase.hadithDao().replaceVerseLinks(it) }
            // Revizya sayğacı yalnız açıq HadithViewModel olanda artır — axtarış indeksinə birbaşa deyilir.
            HadithSearchIndex.invalidate()
            HadithVerseLinks.reload()

            onProgress("Tamamlandı", 100)
        }

    @Serializable
    private data class VerseLinkRow(
        val id: Long,
        val hadith_id: Long,
        val chapter_no: Int,
        val verse_no: Int? = null,
        val verse_end: Int? = null,
        val kind: String,
        val is_repeat: Boolean = false,
    )

    /** Hədis ↔ ayə bağlantıları — bütün cədvəl (bax [HadithVerseLinks]). */
    suspend fun fetchVerseLinks(): List<HadithVerseLinkEntity> =
        fetchPaged<VerseLinkRow>(
            "hadith_verse_link", "id",
            columns = Columns.list("id", "hadith_id", "chapter_no", "verse_no", "verse_end", "kind", "is_repeat"),
        ).map { row ->
            HadithVerseLinkEntity(
                id = row.id,
                hadith_id = row.hadith_id,
                chapter_no = row.chapter_no,
                verse_no = row.verse_no,
                verse_end = row.verse_end,
                kind = row.kind,
                is_repeat = row.is_repeat,
            )
        }

    @Serializable
    private data class HadithTrRow(
        val id: Long,
        val text_tr: String? = null,
        val source_tr: String? = null,
        val note_tr: String? = null,
    )

    @Serializable
    private data class NameTrRow(val slug: String, val name_tr: String? = null)

    private class TurkishContent(
        val hadiths: Map<Long, HadithTrRow>,
        val volumes: Map<String, String>,
        val books: Map<String, String>,
        val chapters: Map<String, String>,
        val subChapters: Map<String, String>,
    )

    /**
     * Türkcə sütunlar ayrıca sorğu ilə gəlir, `Hadith`/`HadithVolume` modellərinə əlavə olunmur:
     * həmin modellər redaktorda serverə də yazılır, orada türkcə sahə olsaydı səhvən boşaldıla bilərdi.
     */
    private suspend fun fetchTurkish(): TurkishContent {
        val names = listOf("hadith_volume", "hadith_book", "hadith_chapter", "hadith_sub_chapter").map { table ->
            fetchPaged<NameTrRow>(table, "slug", columns = Columns.list("slug", "name_tr"))
                .mapNotNull { row -> row.name_tr?.takeIf { it.isNotBlank() }?.let { row.slug to it } }
                .toMap()
        }
        val hadiths = fetchPaged<HadithTrRow>(
            "hadith", "id", columns = Columns.list("id", "text_tr", "source_tr", "note_tr"),
        ).filter { !it.text_tr.isNullOrBlank() }.associateBy { it.id }
        return TurkishContent(hadiths, names[0], names[1], names[2], names[3])
    }

    /** Postgrest caps a response at 1000 rows, so every table is walked in ordered ranges. */
    private suspend inline fun <reified T : Any> fetchPaged(
        table: String,
        orderColumn: String,
        columns: Columns = Columns.ALL,
        onPage: (count: Int) -> Unit = {},
    ): List<T> {
        val all = mutableListOf<T>()
        var offset = 0

        while (true) {
            val page = SupabaseProvider.client.from(table).select(columns) {
                order(orderColumn, Order.ASCENDING)
                range(offset.toLong(), (offset + PAGE_SIZE - 1).toLong())
            }.decodeList<T>()

            if (page.isEmpty()) break
            all.addAll(page)
            onPage(all.size)

            if (page.size < PAGE_SIZE) break
            offset += PAGE_SIZE
        }

        return all
    }
}
