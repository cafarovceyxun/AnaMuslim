package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.theme.uthmaniFontFamily
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Səhnələrdəki Quran mətni — Fatihə 1–4, bazadakı Osmanlı yazısı ilə hərf-hərf eyni
 * (`ayah_words`, `script_id = 1`). Sonuncu söz ayə nişanıdır.
 */
internal val fatiha: List<List<String>> = listOf(
    listOf("بِسۡمِ", "ٱللَّهِ", "ٱلرَّحۡمَٰنِ", "ٱلرَّحِيمِ", "١"),
    listOf("ٱلۡحَمۡدُ", "لِلَّهِ", "رَبِّ", "ٱلۡعَٰلَمِينَ", "٢"),
    listOf("ٱلرَّحۡمَٰنِ", "ٱلرَّحِيمِ", "٣"),
    listOf("مَٰلِكِ", "يَوۡمِ", "ٱلدِّينِ", "٤"),
)

/** Ayənin mətni, sonundakı nişansız. */
internal fun verseText(index: Int): String = fatiha[index].dropLast(1).joinToString(" ")

@Composable
internal fun quranStyle(size: Float): TextStyle = TextStyle(
    fontFamily = uthmaniFontFamily(),
    fontSize = size.sp,
    lineHeight = (size * 1.75f).sp,
    textDirection = TextDirection.Rtl,
)

@Composable
internal fun QuranLine(
    text: String,
    modifier: Modifier = Modifier,
    size: Float = 26f,
    align: TextAlign = TextAlign.Right,
) {
    Text(text, modifier.fillMaxWidth(), style = quranStyle(size), color = colorScheme.onBackground, textAlign = align)
}

/**
 * Mətnin yerini tutan zolaq. Demo üçün uydurulmuş tərcümə və ya hədis yazılmır: dini mətn yalnız mənbədən gəlir,
 * burada isə göstərilən düymədir, mətn deyil.
 */
@Composable
internal fun TextBar(width: Float, modifier: Modifier = Modifier, height: Dp = 9.dp, color: Color? = null) {
    Box(
        modifier
            .fillMaxWidth(width)
            .height(height)
            .clip(CircleShape)
            .background(color ?: colorScheme.onSurface.alpha(0.13f)),
    )
}

@Composable
internal fun TextBars(vararg widths: Float, modifier: Modifier = Modifier, arabic: Boolean = false, color: Color? = null) {
    Column(
        modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        // Ərəbcənin yerini tutan zolaqlar interfeysin istiqamətindən asılı olmadan sağdan başlayır.
        horizontalAlignment = if (arabic) AbsoluteAlignment.Right else Alignment.Start,
    ) {
        widths.forEach { TextBar(it, color = color) }
    }
}

/** Kiçik ekranın üst zolağı. */
@Composable
internal fun StageBar(
    modifier: Modifier = Modifier,
    arrangement: Arrangement.Horizontal = Arrangement.Center,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainer)
            .height(56.dp)
            .padding(horizontal = 14.dp),
        horizontalArrangement = arrangement,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Oxucudakı ayə kartı; [active] ikən səsləndirilən ayə kimi çərçivələnir. */
@Composable
internal fun StageCard(
    modifier: Modifier = Modifier,
    active: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glow by animateFloatAsState(if (active) 1f else 0f)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colorScheme.primary.alpha(0.09f * glow).compositeOver(colorScheme.surface))
            .border(1.dp, if (active) colorScheme.primary.alpha(0.6f) else colorScheme.outlineVariant.alpha(0.6f), shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** Düymə nişanı; [on] ikən tətbiqin əsas rəngi ilə. */
@Composable
internal fun StageIcon(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    on: Boolean = false,
    pressed: Boolean = false,
    size: Dp = 22.dp,
    rotation: Float = 0f,
) {
    Box(
        modifier
            .size(size + 16.dp)
            .clip(CircleShape)
            .background(colorScheme.onSurface.alpha(if (pressed) 0.12f else 0f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = if (on) colorScheme.primary else colorScheme.onSurface.alpha(0.7f),
            modifier = Modifier.size(size).rotate(rotation),
        )
    }
}

/** Aşağıdan qalxan vərəq. */
@Composable
internal fun BoxScope.StageSheet(visible: Boolean, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically { it },
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(16.dp, shape)
                .clip(shape)
                .background(colorScheme.surface)
                .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), shape)
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(32.dp, 4.dp).clip(CircleShape).background(colorScheme.onSurface.alpha(0.25f)))
            content()
        }
    }
}

/** Vərəqdəki dairəvi seçim: nişan və altında adı. */
@Composable
internal fun StageOption(icon: DrawableResource, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(24.dp), tint = colorScheme.onSurfaceVariant)
        }
        Text(label, style = typography.labelMedium, color = colorScheme.onSurface, textAlign = TextAlign.Center)
    }
}

/** Kiçik doldurulmuş etiket: ayənin ünvanı, hədisin nömrəsi. */
@Composable
internal fun StageBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colorScheme.primary.alpha(0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        style = typography.labelLarge.copy(fontWeight = FontWeight.Bold, textDirection = TextDirection.Ltr),
        color = colorScheme.primary,
        maxLines = 1,
    )
}

/** Barmaq işləyərkən çıxan qısa bildiriş; [icon] verilsə yazının yerini tutur. */
@Composable
internal fun BoxScope.StagePill(text: String, visible: Boolean, alignment: Alignment, icon: DrawableResource? = null) {
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(alignment).padding(16.dp),
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            Modifier
                .clip(CircleShape)
                .background(colorScheme.onSurface)
                .padding(horizontal = 18.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(painterResource(icon), null, Modifier.size(20.dp), tint = colorScheme.surface)
            } else {
                Text(text, style = typography.titleSmall, color = colorScheme.surface, maxLines = 1)
            }
        }
    }
}
