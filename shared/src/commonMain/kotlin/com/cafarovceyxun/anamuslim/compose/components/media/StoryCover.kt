package com.cafarovceyxun.anamuslim.compose.components.media

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.cafarovceyxun.anamuslim.compose.components.settings.withContentDirection
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.utils.app.RemoteImageLoader
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionMedia
import com.cafarovceyxun.anamuslim.utils.supabase.coverItem
import com.cafarovceyxun.anamuslim.utils.supabase.showsTextOnCover
import com.cafarovceyxun.anamuslim.utils.supabase.storyCoverText
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Medianın qapağı: seçilmiş şəkil, şəklin özü və ya videonun kadrı. */
@Composable
internal fun rememberStoryCover(item: SuggestionMedia?): ImageBitmap? {
    val cover by produceState<ImageBitmap?>(null, item?.url, item?.poster) {
        value = item?.let {
            val still = it.poster ?: it.url.takeUnless { _ -> it.isVideo }
            if (still != null) RemoteImageLoader.load(still) else RemoteImageLoader.loadVideoFrame(it.url)
        }
    }
    return cover
}

/**
 * Zolaqdakı hekayənin qapağı. Adminin seçdiyi qapaq və şəkil olduğu kimi görünür; qapaq videodan avtomatik
 * götürülübsə və ya media yoxdursa, hekayənin mətni ([note]) qapağın özüdür.
 */
@Composable
internal fun StoryCover(
    media: List<SuggestionMedia>,
    note: String?,
    icon: DrawableResource,
    iconSize: Dp,
    contentDescription: String?,
) {
    val item = media.coverItem()
    val image = rememberStoryCover(item)
    val text = note?.let(::storyCoverText)?.takeIf { it.isNotEmpty() && item.showsTextOnCover() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (image != null) {
            Image(image, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        if (text != null) {
            CoverText(text, overImage = image != null)
        } else if (image == null) {
            Icon(painterResource(icon), contentDescription, Modifier.size(iconSize), tint = colorScheme.primary)
        }
    }
}

@Composable
private fun CoverText(text: String, overImage: Boolean) {
    val shade = if (overImage) {
        Brush.verticalGradient(listOf(Color.Black.alpha(0.45f), Color.Black.alpha(0.6f)))
    } else {
        // Mətn slaydının (`TextStorySlide`) fonu ilə eyni rəng, kiçik ölçüdə oxunsun deyə bütöv.
        Brush.verticalGradient(listOf(colorScheme.primary, colorScheme.primary.alpha(0.75f)))
    }
    Box(
        Modifier.fillMaxSize().background(shade).padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = typography.labelSmall.withContentDirection().copy(
                color = if (overImage) Color.White else colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 1.15.em,
                letterSpacing = 0.sp,
            ),
            overflow = TextOverflow.Ellipsis,
            maxLines = 4,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 13.sp, stepSize = 0.5.sp),
        )
    }
}
