package com.cafarovceyxun.anamuslim.compose.components.common

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import com.cafarovceyxun.anamuslim.resources.Res
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter

/**
 * `composeResources/files/lottie/<name>.json` animasiyası, bütövlükdə [tint] rəngində.
 *
 * Fayllar bir rənglidir və `tools/lottie/make_lottie.py` ilə yaranır — rəngi mövzu verir, ona görə
 * qaranlıq/işıqlı üçün ayrı fayl lazım deyil. Bəzəkdir: ekran oxuyucusuna heç nə demir.
 *
 * [placeholder] fayl oxunana qədər (və oxunmasa həmişəlik) görünür. [loop] sönülüdürsə
 * animasiya bir dəfə oynayıb son kadrda dayanır.
 */
@Composable
fun LottieIcon(
    name: String,
    tint: Color,
    loop: Boolean,
    modifier: Modifier = Modifier,
    placeholder: @Composable () -> Unit = {},
) {
    val composition by rememberLottieComposition(name) {
        LottieCompositionSpec.JsonString(Res.readBytes("files/lottie/$name.json").decodeToString())
    }

    if (composition == null) {
        placeholder()
        return
    }

    Image(
        painter = rememberLottiePainter(
            composition = composition,
            iterations = if (loop) Compottie.IterateForever else 1,
        ),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier,
    )
}
