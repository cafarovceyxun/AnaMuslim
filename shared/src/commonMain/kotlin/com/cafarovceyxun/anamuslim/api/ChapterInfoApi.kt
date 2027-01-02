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
 * Upstream has only [UPSTREAM_LANGUAGES] and answers any other language in English. The remaining app
 * languages are our own translations of that text (`tools/chapter-info/translate.py`) and live in the mirror
 * alone, so for them a failed download is an error, never a silent English copy cached under the wrong language.
 */
object ChapterInfoApi {
    private const val TAG = "ChapterInfoApi"
    private const val BUCKET = "chapter-info"
    private const val VERSION = "v1"

    private val UPSTREAM_LANGUAGES = setOf("en", "ar")
    val MIRRORED_LANGUAGES = UPSTREAM_LANGUAGES + setOf("az", "ru", "tr")

    fun mirroredLanguage(language: String): String =
        if (language in MIRRORED_LANGUAGES) language else "en"

    suspend fun getChapterInfo(chapterNo: Int, language: String): ChapterInfoApiResponse {
        val lang = mirroredLanguage(language)
        return try {
            fromMirror(chapterNo, lang)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (lang !in UPSTREAM_LANGUAGES) throw e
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
