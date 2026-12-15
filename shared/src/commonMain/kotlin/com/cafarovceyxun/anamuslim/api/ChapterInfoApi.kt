package com.cafarovceyxun.anamuslim.api

import com.cafarovceyxun.anamuslim.api.models.chapterInfo.ChapterInfoApiResponse
import com.cafarovceyxun.anamuslim.utils.AppLogger
import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseProvider
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

/**
 * Surah info, read from our own storage first and from `api.alfaazplus.com` only as a fallback.
 *
 * The upstream sits behind Cloudflare and is cut during the TLS handshake from Azerbaijan
 * (2026-12-14: `Connection reset by peer` on the simulator and on a Mac), so users without a cached
 * copy saw a raw network error instead of the text. The mirror (public `chapter-info` bucket,
 * `v1/<lang>/<surah>.json`, same shape as the upstream response) is filled from the server by
 * `tools/chapter-info/mirror.py`.
 *
 * Upstream only has [MIRRORED_LANGUAGES] — anything else returns English there too — so other app
 * languages map to English here rather than asking for a file that does not exist.
 */
object ChapterInfoApi {
    private const val TAG = "ChapterInfoApi"
    private const val BUCKET = "chapter-info"
    private const val VERSION = "v1"

    val MIRRORED_LANGUAGES = setOf("en", "ar")

    fun mirroredLanguage(language: String): String =
        if (language in MIRRORED_LANGUAGES) language else "en"

    suspend fun getChapterInfo(chapterNo: Int, language: String): ChapterInfoApiResponse {
        val lang = mirroredLanguage(language)
        return try {
            fromMirror(chapterNo, lang)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.d(TAG, "mirror unavailable for $lang/$chapterNo, trying upstream: ${e.message}")
            val upstream = AlfaazPlusApi.getChapterInfo(chapterNo, lang, null)
            // Upstream always leaves `language_code` null; the page takes its text direction from it.
            upstream.copy(
                chapterInfo = upstream.chapterInfo.copy(
                    languageCode = upstream.chapterInfo.languageCode ?: lang,
                ),
            )
        }
    }

    private suspend fun fromMirror(chapterNo: Int, lang: String): ChapterInfoApiResponse {
        val url = "${SupabaseProvider.restUrl}/storage/v1/object/public/$BUCKET/$VERSION/$lang/$chapterNo.json"
        val response = NetworkClient.client.get(url)
        if (!response.status.isSuccess()) error("HTTP ${response.status.value}")
        return JsonHelper.json.decodeFromString(response.bodyAsText())
    }
}
