package com.cafarovceyxun.anamuslim.utils.supabase

import com.cafarovceyxun.anamuslim.utils.app.AppVersionName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * İstifadəçi təklifləri iki cədvəldədir və modellər də ona görə ikiyə bölünür:
 *
 * - [SuggestionSubmissionRow] → `suggestion_submissions`, moderasiya növbəsi. Yalnız admin oxuyur;
 *   istifadəçi ora nə yazır, nə də baxır — göndəriş `submit_suggestion()` RPC-sindən keçir.
 * - [Suggestion] → `suggestions`, təsdiqdən sonra hamıya görünən siyahı.
 *
 * **Bazada istifadəçi kimliyi saxlanılmır** — nə cihaz id-si, nə hesab id-si, nə də səs cədvəli var.
 * Göndərişin yeganə izi [SuggestionTicket.ticket]-dir: təsadüfi qəbz, yalnız həmin bir təklifin
 * statusunu açır və **yalnız cihazda** saxlanılır (bax [SuggestionLocalStore]). «Bu cihaz səs
 * veribmi» sualının cavabı da lokaldır; baza yalnız ümumi sayğacı bilir.
 *
 * Sxem: `docs/supabase/SCHEMA.md`.
 */

/** `suggestions` sətri — təsdiqlənmiş, ictimai təklif. */
@Serializable
data class Suggestion(
    val id: Long,
    val body: String,
    val category: String = SuggestionCategory.OTHER,
    val status: String = SuggestionStatus.OPEN,
    val vote_count: Int = 0,
    /**
     * Əlavə olunmuş funksiyanın media siyahısı (Supabase Storage-dakı public linklər) — «bu funksiya
     * buradadır» izahı. Sıra hekayədəki sıradır. Yalnız admin qoşur; istifadəçi təklifinə media
     * əlavə edə bilmir (moderasiya edilməmiş fayl yükləmə yolu qəsdən yoxdur).
     */
    val media: List<SuggestionMedia> = emptyList(),
    /**
     * Admin qeydi. Statusdan asılı olaraq iki mənası var və hər ikisi ictimaidir:
     *
     * - Təsdiqlənmiş sətirdə — «funksiya haradadır» izahı. Hekayədə mətnin üstündə görünür və
     *   onu admin ayrıca yazır (idarəetmə panelindəki qeyd vərəqi).
     * - `rejected` sətirdə — **rədd səbəbi**. Onu `publish_approved_suggestion()` trigger-i
     *   `suggestion_submissions.admin_note`-dan köçürür, yəni admin cavabı bir yerdə yazır və o,
     *   həm göndərənin qəbzində ([SuggestionTicket.admin_note]), həm də ictimai siyahıda çıxır.
     *   Səbəbsiz «Rədd edilənlər» bölməsi işini görmür: eyni təklif yenə də təkrar gəlir.
     */
    val note: String? = null,
    /**
     * Təxmini baxış sayı. Klient hekayəni **ilk dəfə** açanda `mark_suggestion_viewed()` çağırır;
     * baxılma vəziyyəti cihazda saxlanıldığı üçün bu, «unikal insan» sayı deyil.
     */
    val view_count: Int = 0,
    /** Hekayə bəyənmələri (`like_story()` RPC) — «bu cihaz bəyənib» vəziyyəti cihazdadır. */
    val like_count: Int = 0,
    /**
     * Hekayənin hansı platformada görünəcəyi: `all` (ümumi funksiya), `ios` və ya `android`.
     * Funksiya bir platformada gec çıxırsa ayrıca sətir yazılır — o birində istifadəçi olmayan
     * funksiyanın hekayəsini görməsin.
     */
    val platform: String = SuggestionPlatform.ALL,
    /**
     * Funksiyanın gəldiyi **buraxılış adı** (`2026.08.31`). Bundan aşağı sürümdə hekayə görünmür:
     * 31 güncəlləməsini alan görür, 30-da qalan görmür. `null` → hədd yoxdur, hamı görür.
     * Nömrə deyil, ad müqayisə olunur ([com.cafarovceyxun.anamuslim.utils.app.AppVersionName]).
     */
    val min_app_version: String? = null,
    val source_submission_id: Long? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
) {
    /**
     * Hekayə zolağına düşürmü — göstəriləcək **bir şey** olmalıdır: ya media, ya da admin qeydi.
     * Qeydi olan mediasız təklif mətn slaydı kimi oynayır; ikisi də yoxdursa dairə boş qalardı.
     */
    val hasStory: Boolean get() = media.isNotEmpty() || !note.isNullOrBlank()

    /**
     * Bu cihaz hekayəni görürmü — platforma və quraşdırılmış buraxılış adına görə.
     *
     * Süzgəc **klientdədir**: `suggestions` cədvəlini hamı oxuyur, sətir isə platformasına və
     * sürümünə görə gizlədilir. Serverdə süzmək üçün sorğuya kimlik lazım olardı, bu cədvəldə isə
     * kimlik qəsdən saxlanılmır.
     */
    fun isVisibleOn(platformId: String, versionName: String?): Boolean {
        val platformOk = platform == SuggestionPlatform.ALL || platform == platformId
        return platformOk && AppVersionName.isAtLeast(versionName, min_app_version)
    }
}

/** `suggestions.platform` — hekayənin hədəf platforması. */
object SuggestionPlatform {
    /** Ümumi funksiya: hər iki platformada görünür. */
    const val ALL = "all"
    const val IOS = "ios"
    const val ANDROID = "android"

    /** Vərəqdəki sıra — bazadakı CHECK ilə eyni dəst. */
    val ALL_VALUES = listOf(ALL, ANDROID, IOS)
}

/** `suggestion_submissions` sətrinin tam forması — yalnız idarəetmə paneli oxuyur. */
@Serializable
data class SuggestionSubmissionRow(
    val id: Long,
    val ticket: String? = null,
    val body: String,
    val category: String = SuggestionCategory.OTHER,
    val app_version: String? = null,
    val platform: String? = null,
    val status: String = SuggestionSubmissionStatus.PENDING,
    val admin_note: String? = null,
    val suggestion_id: Long? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
)

/**
 * `get_suggestion_tickets(uuid[])` RPC-sinin sətri — bu cihazdan göndərilmiş təklifin cari
 * vəziyyəti. Sorğu yalnız cihazdakı qəbzlərlə gedir, ona görə başqasının təklifi qayıtmır.
 */
@Serializable
data class SuggestionTicket(
    val ticket: String,
    val body: String,
    val category: String = SuggestionCategory.OTHER,
    val status: String = SuggestionSubmissionStatus.PENDING,
    /**
     * Adminin cavabı. Rədd edilmiş təklifdə eyni mətn ictimai sətrə də köçür
     * ([Suggestion.note]) — qəbzdəki cavabla siyahıdakı səbəb həmişə eynidir.
     */
    val admin_note: String? = null,
    val created_at: String? = null,
    val suggestion_id: Long? = null,
)

/**
 * `suggestion_report_summary` view-unun sətri — bir ictimai təklifə gələn **gözləyən** bildirişlərin
 * sayı. View `security_invoker`-dir və cədvəlin RLS-i yalnız adminə açıqdır, ona görə başqası üçün
 * boş qayıdır. Sətirlər klientdə sayılmır: PostgREST bir cavabda 1000 sətir verir (docs/DEVELOPMENT.md).
 */
@Serializable
data class SuggestionReportSummary(
    val suggestion_id: Long,
    val report_count: Int = 0,
    val offensive_count: Int = 0,
    val spam_count: Int = 0,
    val other_count: Int = 0,
    val last_reported_at: String? = null,
)

/**
 * `suggestion_reports.reason` — bildirişin səbəbi. Bazadakı CHECK ilə eyni dəst; tanınmayan dəyəri
 * `report_suggestion()` özü `other`-ə çevirir.
 *
 * Bildirişdə kimlik yoxdur: yalnız təklifin id-si və bu kod. «Bu cihaz bildiribmi» sualının cavabı
 * cihazdadır ([SuggestionLocalStore.reportedIds]).
 */
object SuggestionReportReason {
    const val OFFENSIVE = "offensive"
    const val SPAM = "spam"
    const val OTHER = "other"

    val ALL = listOf(OFFENSIVE, SPAM, OTHER)
}

/** `suggestions.media` massivinin bir elementi. */
@Serializable
data class SuggestionMedia(
    val url: String,
    val type: String = SuggestionMediaType.IMAGE,
    /** Videonun qapağı (Storage linki). Köhnə videolarda yoxdur, onda kadr cihazda çıxarılır. */
    val poster: String? = null,
    /** Qapağı admin seçməyib, videodan götürülüb. */
    val poster_auto: Boolean = false,
) {
    val isVideo: Boolean get() = type == SuggestionMediaType.VIDEO
}

/** Zolaqdakı qapaq hansı slaydındır: əvvəl adminin seçdiyi, sonra ilk şəkil, sonra ilk video. */
fun List<SuggestionMedia>.coverItem(): SuggestionMedia? =
    firstOrNull { it.poster != null && !it.poster_auto } ?: firstOrNull { !it.isVideo } ?: firstOrNull()

/** Hekayənin mətni qapağın üstündə yazılsınmı: seçilmiş qapağın və şəklin üstünə yazılmır. */
fun SuggestionMedia?.showsTextOnCover(): Boolean = this == null || (isVideo && (poster == null || poster_auto))

/**
 * Qapaqda görünən mətn: qeyd salamla başlayırsa o atılır. Dairəyə dörd qısa sətir sığır və təkliflərə
 * cavablar salamla başladığı üçün bütün qapaqlar eyni görünürdü. Qeyd yalnız salamdırsa olduğu kimi qalır.
 */
fun storyCoverText(note: String): String = note.trim().let { text ->
    text.replace(LEADING_GREETING, "").ifEmpty { text }
}

private val LEADING_GREETING = Regex(
    """^((v[əe]\s+)?[əea]leyk[uü]m[uü]?\s*[əe]?s?[\s-]*s[əae]l[əae]m|([əe]s[\s-]*)?s[əae]l[əae]mu?n?\s+[əea]leyk[uü]m)""" +
        """(\s+v[əe]\s+r[əa]hm[əa]tull?ah\S*?(?=[\s!.,:]|$))?(\s+v[əe]\s+b[əae]r[əae]k\S*?(?=[\s!.,:]|$))?[\s!.,:]*""",
    RegexOption.IGNORE_CASE,
)

/** `media` sütununun yazılan forması — üç cədvəldə də eynidir. */
fun List<SuggestionMedia>.toMediaJson(): JsonArray = JsonArray(
    map { item ->
        buildJsonObject {
            put("url", item.url)
            put("type", item.type)
            item.poster?.let {
                put("poster", it)
                put("poster_auto", item.poster_auto)
            }
        }
    },
)

object SuggestionMediaType {
    const val IMAGE = "image"
    const val VIDEO = "video"
}

object SuggestionCategory {
    const val FEATURE = "feature"
    const val BUG = "bug"
    const val CONTENT = "content"
    const val OTHER = "other"

    /** Vərəqdəki və süzgəcdəki sıra — bazadakı CHECK ilə eyni dəst. */
    val ALL = listOf(FEATURE, BUG, CONTENT, OTHER)
}

/** `suggestions.status` — təsdiqdən sonrakı iş vəziyyəti. */
object SuggestionStatus {
    const val OPEN = "open"
    const val PLANNED = "planned"
    const val DONE = "done"

    /**
     * Rədd edilmiş təklif — **yenə də ictimaidir**, ayrıca bölmədə.
     *
     * Əvvəllər rədd sətri ümumiyyətlə silinirdi və göndərən cavabı yalnız öz qəbzində görürdü;
     * indi trigger onu `rejected` statusu ilə **və rədd səbəbi ilə birlikdə** yayımlayır
     * ([Suggestion.note]) ki, eyni təklifi başqaları təkrar-təkrar göndərməsin. Səs verilmir,
     * hekayəyə də düşmür ([Suggestion.hasStory] yalnız `done` ilə birlikdə yoxlanılır) — yəni
     * səbəb qeyd olunsa da rədd edilən təklif ana ekrandakı «Yeniliklər» zolağına düşmür.
     */
    const val REJECTED = "rejected"

    val ALL = listOf(OPEN, PLANNED, DONE, REJECTED)
}

/** `suggestion_submissions.status` — moderasiya vəziyyəti. */
object SuggestionSubmissionStatus {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val REJECTED = "rejected"

    val ALL = listOf(PENDING, APPROVED, REJECTED)
}
