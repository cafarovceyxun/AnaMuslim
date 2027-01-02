package com.cafarovceyxun.anamuslim.utils.supabase

import com.cafarovceyxun.anamuslim.api.NetworkClient
import com.cafarovceyxun.anamuslim.utils.AppLogger
import com.cafarovceyxun.anamuslim.utils.app.PickedMedia
import com.cafarovceyxun.anamuslim.utils.app.videoFrames
import com.cafarovceyxun.anamuslim.utils.currentEpochMillis
import io.github.jan.supabase.auth.auth
import io.ktor.client.request.delete
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Supabase Storage bucket-i ilə iş (şəkil və video) — Storage-ın REST API-si üzərindən, paylaşılan
 * Ktor klienti ilə. `storage-kt` plugin-i qəsdən quraşdırılmayıb: bax [SupabaseProvider.restUrl].
 *
 * Bucket-lər public-dir (link tətbiqdə birbaşa açılır), yazma isə RLS ilə admin-ə bağlıdır —
 * ona görə hər çağırışa **giriş etmiş istifadəçinin tokeni** qoşulur. Token yoxdursa Storage 401
 * qaytarır və biz onu aydın xəta kimi göstəririk.
 *
 * Bucket adı parametrdir, çünki iki ayrı dəst var və onlar **qarışmamalıdır**: qəməri elanların
 * faylları 12 aydan sonra serverdə silinir (`prune_lunar_announcements()`), funksiya hekayələrinin
 * şəkilləri isə qalır. Bir bucket-i bölüşsəydilər təmizləmə funksiya şəkillərini də aparardı.
 */
class MediaStorage(private val bucket: String, private val namePrefix: String) {

    suspend fun upload(bytes: ByteArray, mimeType: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatchingCancellable {
                val token = SupabaseProvider.client.auth.currentSessionOrNull()?.accessToken
                    ?: error("not signed in")

                val name = fileName(mimeType)
                val response = NetworkClient.client.post(objectUrl(name)) {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    header("apikey", SupabaseProvider.anonKey)
                    // Eyni ad təsadüfən təkrarlansa üzərinə yazılsın, yükləmə xəta ilə dayanmasın.
                    header("x-upsert", "true")
                    contentType(ContentType.parse(mimeType))
                    setBody(bytes)
                }

                if (!response.status.isSuccess()) {
                    error("upload failed: ${response.status.value} ${response.bodyAsText()}")
                }

                publicUrl(name)
            }.onFailure { AppLogger.d(TAG, "Upload failed: ${it.message}") }
        }

    /** Slaydı yükləyir; videoya qapaq da götürülür ki, baxanların telefonu videonu qapağa görə oxumasın. */
    suspend fun uploadMedia(picked: PickedMedia): Result<SuggestionMedia> =
        upload(picked.bytes, picked.mimeType).map { url ->
            if (!picked.isVideo) return@map SuggestionMedia(url = url)
            val video = SuggestionMedia(url = url, type = SuggestionMediaType.VIDEO)
            // Qapaq alınmasa video yenə paylaşılır: kadrı onda hər cihaz özü çıxarır.
            withCover(video, null).getOrDefault(video)
        }

    /** [item]-in yeni qapaqlı surəti; [cover] `null`-dursa qapaq videonun öz kadrıdır. Köhnə qapaq faylı qalır. */
    suspend fun withCover(item: SuggestionMedia, cover: PickedMedia?): Result<SuggestionMedia> {
        val picked = cover
            ?: videoFrames(item.url, count = 1, maxHeightPx = STORY_COVER_HEIGHT_PX).firstOrNull()
                ?.let { PickedMedia(it, "image/jpeg", isVideo = false) }
            ?: return Result.failure(IllegalStateException("no frame"))
        return upload(picked.bytes, picked.mimeType).map { item.copy(poster = it, poster_auto = cover == null) }
    }

    /**
     * Qapağı dəyişir: yenisini yükləyir, [save] ilə sətrə yazır, sonra lazımsız faylı silir — yazılmayıbsa yenisini,
     * yazılıbsa köhnəsini. Sıra vacibdir: köhnə fayl əvvəl silinsəydi, yazılmayan sətir ölü linkə baxardı.
     */
    suspend fun replaceCover(
        item: SuggestionMedia,
        cover: PickedMedia?,
        save: suspend (SuggestionMedia) -> Boolean,
    ): Boolean {
        val updated = withCover(item, cover).getOrNull() ?: return false
        val saved = save(updated)
        (if (saved) item.poster else updated.poster)?.let { delete(it) }
        return saved
    }

    /** Slaydın bütün faylları: özü və qapağı. */
    suspend fun deleteMedia(item: SuggestionMedia) {
        listOfNotNull(item.url, item.poster).forEach { delete(it) }
    }

    /** Şəkil dəyişdiriləndə/silinəndə köhnə faylı bucket-də qoymuruq. */
    suspend fun delete(publicUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            val name = publicUrl.substringAfterLast("/$bucket/", "").takeIf { it.isNotBlank() }
                ?: return@runCatchingCancellable Unit

            val token = SupabaseProvider.client.auth.currentSessionOrNull()?.accessToken
                ?: error("not signed in")

            NetworkClient.client.delete(objectUrl(name)) {
                header(HttpHeaders.Authorization, "Bearer $token")
                header("apikey", SupabaseProvider.anonKey)
            }
            Unit
        }.onFailure { AppLogger.d(TAG, "Delete failed: ${it.message}") }
    }

    private fun objectUrl(name: String) =
        "${SupabaseProvider.restUrl}/storage/v1/object/$bucket/$name"

    private fun publicUrl(name: String) =
        "${SupabaseProvider.restUrl}/storage/v1/object/public/$bucket/$name"

    private fun fileName(mimeType: String): String {
        val extension = when (mimeType.substringBefore(';').trim()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "video/mp4" -> "mp4"
            "video/quicktime" -> "mov"
            else -> "jpg"
        }
        return "$namePrefix-${currentEpochMillis()}-${Random.nextInt(100_000, 999_999)}.$extension"
    }

    private companion object {
        const val TAG = "MediaStorage"
    }
}

/** Dairə 66dp, paneldəki kadrlar isə ~80dp-dir — bundan böyüyü ekranda görünmür, fayl ~20 KB-dır. */
internal const val STORY_COVER_HEIGHT_PX = 480

/** «Yeniliklər» hekayəsinin şəkil/videoları — `suggestions.media` linkləri buradandır. */
val SuggestionMediaStorage = MediaStorage(bucket = "suggestion-images", namePrefix = "feature")

/** Qəməri ay elanlarının şəkil/videoları — 12 aydan sonra serverdə özü silinir. */
val LunarMediaStorage = MediaStorage(bucket = "lunar-media", namePrefix = "lunar")

/**
 * Müstəqil hekayələrin («Elanlar») şəkil/videoları. Ayrı bucket qurulmayıb — `suggestion-images`-in
 * limitləri və admin siyasətləri eynidir; fayllar `story-` prefiksi ilə ayrılır və hekayə silinəndə
 * klient onları özü silir.
 */
val StoryMediaStorage = MediaStorage(bucket = "suggestion-images", namePrefix = "story")
