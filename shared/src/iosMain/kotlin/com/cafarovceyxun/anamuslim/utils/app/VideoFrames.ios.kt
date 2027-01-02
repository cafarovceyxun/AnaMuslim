package com.cafarovceyxun.anamuslim.utils.app

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.AVFoundation.AVAssetImageGenerator
import platform.AVFoundation.AVURLAsset
import platform.AVFoundation.duration
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGSizeMake
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation

@OptIn(ExperimentalForeignApi::class)
internal actual suspend fun videoFrames(url: String, count: Int, maxHeightPx: Int): List<ByteArray> =
    withContext(Dispatchers.IO) {
        val asset = NSURL.URLWithString(url)?.let { AVURLAsset(uRL = it, options = null) }
            ?: return@withContext emptyList()
        val duration = CMTimeGetSeconds(asset.duration)
        if (!duration.isFinite() || duration <= 0.0) return@withContext emptyList()

        val generator = AVAssetImageGenerator(asset = asset).apply {
            appliesPreferredTrackTransform = true
            maximumSize = CGSizeMake(maxHeightPx * 2.0, maxHeightPx.toDouble())
        }
        (0 until count).mapNotNull { index ->
            val image = generator.copyCGImageAtTime(
                requestedTime = CMTimeMakeWithSeconds(duration * (2 * index + 1) / (2 * count), preferredTimescale = 600),
                actualTime = null,
                error = null,
            ) ?: return@mapNotNull null
            // `copy…` +1 qaytarır.
            val jpeg = UIImageJPEGRepresentation(UIImage.imageWithCGImage(image), FRAME_QUALITY)
            CGImageRelease(image)
            jpeg?.toByteArray()
        }
    }

private const val FRAME_QUALITY = 0.8
