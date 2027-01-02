package com.cafarovceyxun.anamuslim.compose.components.media

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.common.IconButton
import com.cafarovceyxun.anamuslim.compose.components.dialogs.BottomSheet
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.PlatformUtils
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_close
import com.cafarovceyxun.anamuslim.resources.dr_icon_feature
import com.cafarovceyxun.anamuslim.resources.ic_play
import com.cafarovceyxun.anamuslim.resources.storyCoverAuto
import com.cafarovceyxun.anamuslim.resources.storyCoverFromGallery
import com.cafarovceyxun.anamuslim.resources.storyCoverHint
import com.cafarovceyxun.anamuslim.resources.storyCoverNoFrames
import com.cafarovceyxun.anamuslim.resources.storyCoverTitle
import com.cafarovceyxun.anamuslim.resources.suggestionsImageFailed
import com.cafarovceyxun.anamuslim.resources.suggestionsRemoveImage
import com.cafarovceyxun.anamuslim.utils.app.MediaPickResult
import com.cafarovceyxun.anamuslim.utils.app.PickedMedia
import com.cafarovceyxun.anamuslim.utils.app.rememberMediaPicker
import com.cafarovceyxun.anamuslim.utils.app.videoFrames
import com.cafarovceyxun.anamuslim.utils.supabase.STORY_COVER_HEIGHT_PX
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Hekayə idarəetməsindəki slayd. Videonun altındakı «Qapaq» zolağı qapağı dəyişir: başqa kadr, qalereyadan şəkil və ya
 * yenidən avtomatik ([onSetCover]-ə `null`). Düymələr yalnız dəyişmək mümkün olanda görünür.
 */
@Composable
internal fun StoryMediaThumbnail(
    item: SuggestionMedia,
    onRemove: (() -> Unit)?,
    onSetCover: ((PickedMedia?) -> Unit)?,
) {
    val preview = rememberStoryCover(item)
    var choosingCover by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.size(88.dp).clip(RoundedCornerShape(10.dp)).background(colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (preview != null) {
            Image(preview, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        if (item.isVideo || preview == null) {
            Icon(
                painter = painterResource(if (item.isVideo) Res.drawable.ic_play else Res.drawable.dr_icon_feature),
                contentDescription = null,
                tint = if (preview != null) Color.White else colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }

        if (item.isVideo && onSetCover != null) {
            Text(
                text = stringResource(Res.string.storyCoverTitle),
                style = typography.labelMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.alpha(0.6f))
                    .clickable { choosingCover = true }
                    .padding(vertical = 5.dp),
            )
        }

        if (onRemove != null) {
            // Ortaq IconButton `modifier` qəbul etmir, ona görə yerləşdirmə Box-dadır.
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)) {
                IconButton(
                    painter = painterResource(Res.drawable.dr_icon_close),
                    contentDescription = stringResource(Res.string.suggestionsRemoveImage),
                    tint = colorScheme.onError,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError,
                    ),
                    small = true,
                ) { onRemove() }
            }
        }
    }

    if (onSetCover != null) {
        StoryCoverSheet(
            item = item,
            isOpen = choosingCover,
            onPick = {
                choosingCover = false
                onSetCover(it)
            },
            onDismiss = { choosingCover = false },
        )
    }
}

private class CoverFrame(val jpeg: ByteArray, val image: ImageBitmap)

@Composable
private fun StoryCoverSheet(
    item: SuggestionMedia,
    isOpen: Boolean,
    onPick: (PickedMedia?) -> Unit,
    onDismiss: () -> Unit,
) {
    val failedMsg = stringResource(Res.string.suggestionsImageFailed)
    // Seçici vərəqdən kənardadır: vərəq bağlananda onun nəticəsi itməsin.
    val pickImage = rememberMediaPicker(imagesOnly = true) { result ->
        if (result is MediaPickResult.Picked) onPick(result.media) else PlatformUtils.showLongToast(failedMsg)
    }

    BottomSheet(isOpen = isOpen, onDismiss = onDismiss, title = stringResource(Res.string.storyCoverTitle)) {
        val frames by produceState<List<CoverFrame>?>(null, item.url) {
            val jpegs = videoFrames(item.url, FRAME_CHOICES, STORY_COVER_HEIGHT_PX)
            value = withContext(Dispatchers.Default) { jpegs.map { CoverFrame(it, it.decodeToImageBitmap()) } }
        }

        Column(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(Res.string.storyCoverHint),
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
            val shown = frames
            when {
                shown == null -> Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.dp)
                }

                shown.isEmpty() -> Text(stringResource(Res.string.storyCoverNoFrames), style = typography.bodyMedium)

                else -> shown.chunked(FRAMES_PER_ROW).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { frame ->
                            Image(
                                bitmap = frame.image,
                                contentDescription = stringResource(Res.string.storyCoverTitle),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.75f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onPick(PickedMedia(frame.jpeg, "image/jpeg", isVideo = false)) },
                            )
                        }
                        repeat(FRAMES_PER_ROW - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
            if (pickImage != null) {
                OutlinedButton(onClick = pickImage, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.storyCoverFromGallery))
                }
            }
            if (item.poster != null && !item.poster_auto) {
                OutlinedButton(onClick = { onPick(null) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.storyCoverAuto))
                }
            }
        }
    }
}

private const val FRAME_CHOICES = 8
private const val FRAMES_PER_ROW = 4
