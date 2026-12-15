package com.cafarovceyxun.anamuslim.api

import com.cafarovceyxun.anamuslim.utils.univ.StringUtils
import com.cafarovceyxun.anamuslim.utils.app.DownloadSourceUtils
import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseProvider

/**
 * Third-party downloads that we keep a copy of in our own storage (public `inventory` bucket).
 *
 * The mushaf atlas and the word-by-word timings came from the `AlfaazPlus/QuranAppInventory`
 * GitHub repo, and the word-by-word chapter audio from the release of a `dabatase/wbw_a1`
 * account we do not control. If either changed or went away, the feature stopped silently.
 * The copy is made on the server by `tools/inventory/mirror.py`; its paths must match this file.
 *
 * Our copy is tried first. [originalFor] gives the upstream address back, so a download can
 * retry there when our server is unreachable (the failover proxy does not serve `/storage`).
 * Single-word clips (`audio.qurancdn.com/wbw/…`, 77k+ files) are not copied.
 */
object InventoryMirror {
    private const val BUCKET = "inventory"

    /** `ghraw://` path prefix of the AlfaazPlus inventory repo. */
    private const val ALFAAZ_REPO = "AlfaazPlus/QuranAppInventory/master/"
    private const val ALFAAZ_DIR = "alfaazplus/"

    /** Only these folders of the repo are copied; anything else still resolves upstream. */
    private val ALFAAZ_MIRRORED_FOLDERS = listOf("atlas/", "wbw_timings/")

    private const val WBW_AUDIO_DIR = "wbw_a1/v1/"
    private const val WBW_AUDIO_ORIGINAL = "https://github.com/dabatase/wbw_a1/releases/download/v1/"

    private val root: String
        get() = "${SupabaseProvider.restUrl}/storage/v1/object/public/$BUCKET/"

    /**
     * Our URL for a `ghraw://` [path] (`owner/repo/ref/rest`, scheme already removed), or null when
     * that file is not copied.
     */
    fun mirrorForInventoryPath(path: String): String? {
        if (!path.startsWith(ALFAAZ_REPO)) return null
        val rest = path.removePrefix(ALFAAZ_REPO)
        if (".." in rest || ALFAAZ_MIRRORED_FOLDERS.none { rest.startsWith(it) }) return null
        return root + ALFAAZ_DIR + rest
    }

    fun wbwChapterAudioUrl(chapterNo: Int): String =
        root + WBW_AUDIO_DIR + StringUtils.formatInvariant("%03d.webm", chapterNo)

    /** The upstream address that [url] is a copy of, or null when [url] is not one of ours. */
    fun originalFor(url: String): String? {
        val rest = url.takeIf { it.startsWith(root) }?.removePrefix(root) ?: return null
        return when {
            // Upstream through the user's chosen GitHub mirror, as before the copy existed.
            rest.startsWith(ALFAAZ_DIR) ->
                DownloadSourceUtils.buildInventoryUrl(ALFAAZ_REPO + rest.removePrefix(ALFAAZ_DIR))

            rest.startsWith(WBW_AUDIO_DIR) -> WBW_AUDIO_ORIGINAL + rest.removePrefix(WBW_AUDIO_DIR)
            else -> null
        }
    }
}
