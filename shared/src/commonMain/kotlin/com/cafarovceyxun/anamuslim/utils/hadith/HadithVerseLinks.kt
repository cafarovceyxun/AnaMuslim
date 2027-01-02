package com.cafarovceyxun.anamuslim.utils.hadith

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cafarovceyxun.anamuslim.db.entities.hadith.HadithVerseLinkEntity
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.utils.AppLogger
import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import com.cafarovceyxun.anamuslim.utils.managers.HadithSyncEngine
import com.cafarovceyxun.anamuslim.utils.network.isNetworkConnected
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Hədis niyə bu ayəyə (surəyə) bağlıdır. Sıra siyahıdakı sıradır: əvvəl ayənin özündən danışan hədislər.
 *
 * Hamısı mətnin özündən çıxır (`tools/hadith-links`): heç bir hədis «mövzusu uyğundur» deyə bağlanmır.
 */
enum class HadithVerseLinkKind(val key: String) {
    /** Hədis ayənin nazil olmasını danışır («…bu ayət nazil oldu»). */
    REVELATION("revelation"),

    /** Ayə hədisdə və ya onun haşiyəsində keçir. */
    QUOTE("quote"),

    /** Hədis bütöv surədən danışır: fəziləti, qiraəti, nazil olması. Ayəsi yoxdur. */
    SURAH("surah"),

    /** Kitabın müəllifi hədisi bu ayənin babında verib, hədisin özündə ayə keçmir. */
    CHAPTER("chapter");

    companion object {
        fun of(key: String): HadithVerseLinkKind? = entries.firstOrNull { it.key == key }
    }
}

data class HadithVerseLink(
    val hadithId: Long,
    val chapterNo: Int,
    /** `null` = bağlantı bütöv surəyədir. */
    val verses: IntRange?,
    val kind: HadithVerseLinkKind,
    /** Eyni hədisin başqa babdakı təkrarı — ayənin və surənin siyahısında göstərilmir. */
    val isRepeat: Boolean = false,
)

/** Tanınmayan növ (sonrakı buraxılışda əlavə olunan) `null` verir: sətir atılır, siyahı pozulmur. */
internal fun HadithVerseLinkEntity.toLink(): HadithVerseLink? {
    return HadithVerseLink(
        hadithId = hadith_id,
        chapterNo = chapter_no,
        verses = verse_no?.let { it..(verse_end ?: it).coerceAtLeast(it) },
        kind = HadithVerseLinkKind.of(kind) ?: return null,
        isRepeat = is_repeat,
    )
}

/** Bağlantıların axtarış cədvəli — bütün siyahı ~1400 sətirdir, ona görə yaddaşda saxlanılır. */
class HadithVerseLinkIndex(links: List<HadithVerseLink>) {

    private val byHadith = links.groupBy { it.hadithId }
    private val byChapter = links.filterNot { it.isRepeat }.groupBy { it.chapterNo }

    /** Surə → ayə → hədis sayı. Oxucu bunu hər ayə üçün soruşur, siyahını yenidən gəzməməlidir. */
    private val verseCounts: Map<Int, Map<Int, Int>> = byChapter.mapValues { (_, chapterLinks) ->
        val hadithsOfVerse = mutableMapOf<Int, MutableSet<Long>>()
        chapterLinks.forEach { link ->
            link.verses?.forEach { hadithsOfVerse.getOrPut(it) { mutableSetOf() } += link.hadithId }
        }
        hadithsOfVerse.mapValues { it.value.size }
    }

    fun countForVerse(chapterNo: Int, verseNo: Int): Int = verseCounts[chapterNo]?.get(verseNo) ?: 0

    fun countForChapter(chapterNo: Int): Int =
        byChapter[chapterNo].orEmpty().distinctBy { it.hadithId }.size

    /** Ayənin hədisləri, hər hədis bir dəfə: nazilolma, sitat, sonra müəllifin babı. */
    fun forVerse(chapterNo: Int, verseNo: Int): List<HadithVerseLink> =
        byChapter[chapterNo].orEmpty()
            .filter { it.verses?.contains(verseNo) == true }
            .sortedBy { it.kind }
            .distinctBy { it.hadithId }

    /** Surənin bağlantıları: əvvəl bütöv surədən danışanlar, sonra ayə sırası ilə. */
    fun forChapter(chapterNo: Int): List<HadithVerseLink> =
        byChapter[chapterNo].orEmpty()
            .sortedWith(compareBy({ it.verses?.first ?: 0 }, { it.verses?.last ?: 0 }, { it.kind }))

    /** Hədisin ayələri: əvvəl mətnin özündə keçənlər, sonra babın ayələri. Təkrar hədis də daxildir. */
    fun forHadith(hadithId: Long): List<HadithVerseLink> =
        byHadith[hadithId].orEmpty()
            .sortedWith(compareBy({ it.kind == HadithVerseLinkKind.CHAPTER }, { it.chapterNo }, { it.verses?.first ?: 0 }))

    companion object {
        val EMPTY = HadithVerseLinkIndex(emptyList())
    }
}

/**
 * Hədis ↔ ayə bağlantılarının proses boyu bir nüsxəsi.
 *
 * Sətirlər hədislərlə birlikdə gəlir ([HadithSyncEngine.sync]). Hədisləri bu buraxılışdan əvvəl endirmiş telefonda isə
 * cədvəl boşdur, ona görə ilk ehtiyacda ayrıca (~150 KB) endirilir — bütün hədis bazası yenidən çəkilmir.
 */
object HadithVerseLinks {

    private const val TAG = "HadithVerseLinks"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Mutex()
    private val state = MutableStateFlow(HadithVerseLinkIndex.EMPTY)
    private var loaded = false

    val index: StateFlow<HadithVerseLinkIndex> = state.asStateFlow()

    /** İlk çağırışda bazadan oxuyur, sonrakılar heç nə etmir. */
    fun ensureLoaded() {
        scope.launch {
            lock.withLock {
                if (loaded) return@withLock
                // Bayraq əvvəl qoyulur: şəbəkə xətasında oxucunun hər ayəsi yeni sorğu göndərməsin.
                loaded = true
                runCatchingCancellable { load() }.onFailure { AppLogger.saveError(it, TAG) }
            }
        }
    }

    /** Sinxrondan sonra: bazadakı təzə sətirləri oxuyur. */
    suspend fun reload() = lock.withLock {
        loaded = true
        state.value = read()
    }

    private suspend fun load() = withContext(Dispatchers.IO) {
        val dao = RepositoryProvider.hadithDatabase.hadithDao()
        val hasHadiths = dao.getVolumeCount() > 0
        if (hasHadiths && dao.countVerseLinks() == 0 && isNetworkConnected()) {
            runCatchingCancellable { dao.replaceVerseLinks(HadithSyncEngine.fetchVerseLinks()) }
                .onFailure { AppLogger.d(TAG, "links not downloaded: ${it.message}") }
        }
        state.value = read()
    }

    private suspend fun read(): HadithVerseLinkIndex =
        HadithVerseLinkIndex(RepositoryProvider.hadithDatabase.hadithDao().getVerseLinks().mapNotNull { it.toLink() })
}

/** Ekranların oxuduğu nüsxə: ilk istifadədə yüklənməni başladır, hazır olanda yenidən çəkir. */
@Composable
fun rememberHadithVerseLinks(): HadithVerseLinkIndex {
    LaunchedEffect(Unit) { HadithVerseLinks.ensureLoaded() }
    val index by HadithVerseLinks.index.collectAsStateWithLifecycle()
    return index
}
