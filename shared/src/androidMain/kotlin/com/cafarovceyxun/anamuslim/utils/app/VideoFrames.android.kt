package com.cafarovceyxun.anamuslim.utils.app

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import com.cafarovceyxun.anamuslim.utils.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

internal actual suspend fun videoFrames(url: String, count: Int, maxHeightPx: Int): List<ByteArray> =
    withContext(Dispatchers.IO) {
        readVideoFrames(count, maxHeightPx) { setDataSource(url, emptyMap()) }
    }

/** `use` yox: `MediaMetadataRetriever` yalnız API 29-dan `AutoCloseable`-dır, minSdk isə 24. */
internal fun readVideoFrames(
    count: Int,
    maxHeightPx: Int,
    open: MediaMetadataRetriever.() -> Unit,
): List<ByteArray> = runCatching {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.open()
        val durationMillis = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        (0 until count).mapNotNull { index ->
            val timeUs = durationMillis * 1000 * (2 * index + 1) / (2 * count)
            retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.toJpeg(maxHeightPx)
        }
    } finally {
        retriever.release()
    }
}.onFailure {
    AppLogger.d("VideoFrames", "Frames failed: ${it.message}")
}.getOrDefault(emptyList())

private fun Bitmap.toJpeg(maxHeightPx: Int): ByteArray {
    val scale = (maxHeightPx.toFloat() / height).coerceAtMost(1f)
    val scaled = Bitmap.createScaledBitmap(
        this,
        (width * scale).toInt().coerceAtLeast(1),
        (height * scale).toInt().coerceAtLeast(1),
        true,
    )
    if (scaled !== this) recycle()
    return ByteArrayOutputStream().use { stream ->
        scaled.compress(Bitmap.CompressFormat.JPEG, FRAME_QUALITY, stream)
        scaled.recycle()
        stream.toByteArray()
    }
}

private const val FRAME_QUALITY = 80
