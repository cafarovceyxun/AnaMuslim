package com.cafarovceyxun.anamuslim.api

import com.cafarovceyxun.anamuslim.utils.AppLogger
import com.cafarovceyxun.anamuslim.utils.app.DownloadSourceUtils
import kotlinx.coroutines.CancellationException

/**
 * Resolves inventory URLs based on current download source preference.
 *
 * - `ghraw://owner/repo/ref/path` - our own copy when [InventoryMirror] has one, otherwise built
 *   for the active mirror by [DownloadSourceUtils.buildInventoryUrl]; each mirror needs a
 *   different URL shape.
 * - Any other string - returned as-is.
 */
fun resolveInventoryUrl(url: String): String {
    return if (url.startsWith("ghraw://")) {
        val path = url.removePrefix("ghraw://").trimStart('/')
        InventoryMirror.mirrorForInventoryPath(path) ?: DownloadSourceUtils.buildInventoryUrl(path)
    } else {
        url
    }
}

/**
 * Streams an inventory URL, resolving the `ghraw://` scheme against the active mirror root.
 * The response body is only readable inside [block] (see [downloadStream]).
 *
 * When the URL resolves to our own copy and that fails (non-2xx or a broken transfer), the
 * original is streamed instead — [block] then runs a second time from the start.
 */
suspend fun <T> streamInventory(url: String, block: suspend (HttpDownloadScope) -> T): T {
    val primary = resolveInventoryUrl(url)
    val original = InventoryMirror.originalFor(primary) ?: return downloadStream(primary, block)

    return try {
        downloadStream(primary) { scope ->
            if (!scope.isSuccessful) throw okio.IOException("Mirror HTTP ${scope.statusCode}")
            block(scope)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppLogger.saveError(e, "streamInventory: mirror failed, using original")
        downloadStream(original, block)
    }
}
