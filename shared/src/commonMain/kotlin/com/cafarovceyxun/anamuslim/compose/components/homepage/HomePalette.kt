package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import com.cafarovceyxun.anamuslim.compose.components.settings.withContentDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cafarovceyxun.anamuslim.compose.theme.LocalAppTextScale
import com.cafarovceyxun.anamuslim.compose.utils.ThemeUtils
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeColors
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeCorners
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSurface
import kotlin.math.max
import kotlin.math.min

/**
 * Ana ekranın rəngləri — rollar üzrə, çünki eyni bölmə altı rəng dəstinin hamısında oxunmalıdır.
 *
 * [hero] dolu rəngli səthdir (namaz kartı, kafel), [mark] isə «növbəti vaxt» vurğusu; hər ikisinin
 * üstündəki mətn rəngi ayrıca verilir ki, komponent onu təxmin etməsin.
 */
@Immutable
data class HomePalette(
    val isDark: Boolean,
    val page: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val soft: Color,
    val hero: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val mark: Color,
    val onMark: Color,
)

val LocalHomePalette = compositionLocalOf<HomePalette> { error("HomeTheme is missing") }

/** Seçilmiş görünüş — [homeCard] və oxşar ortaq hissələr kart/düz fərqini buradan oxuyur. */
val LocalHomeAppearance = compositionLocalOf { HomeAppearance() }

/** Ana ekranın rəng dəstindən əvvəlki, tətbiqin öz rəngləri — bax [AppColors]. */
private val LocalAppColorScheme = compositionLocalOf<ColorScheme?> { null }

/**
 * [content]-ə ana ekranın rənglərini verir.
 *
 * `MaterialTheme.colorScheme` də dəyişdirilir: hekayə zolağı və xəbərdarlıq lövhələri rəngləri
 * oradan oxuyur və tünd səhifədə işıqlı mövzunun mətni ilə qalardı.
 */
@Composable
fun HomeTheme(appearance: HomeAppearance, content: @Composable () -> Unit) {
    val base = LocalAppColorScheme.current ?: colorScheme
    val dark = ThemeUtils.observeDarkTheme()
    val palette = remember(appearance.colors, base, dark) { homePalette(appearance.colors, base, dark) }
    val scheme = remember(palette, base) { palette.applyTo(base) }

    CompositionLocalProvider(
        LocalAppColorScheme provides base,
        LocalHomePalette provides palette,
        LocalHomeAppearance provides appearance,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

/**
 * Ana ekrandan açılan tam ekran səthlər (hekayə baxışı, dua, bələdçilər) tətbiqin öz rənglərində
 * qalır: onlar ana ekranın hissəsi deyil və başqa yerdən açılanda da eyni görünməlidir.
 */
@Composable
fun AppColors(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LocalAppColorScheme.current ?: colorScheme,
        typography = typography,
        content = content,
    )
}

/** Tətbiqin öz fon rəngi (ana ekranın səhifə rəngi yox). */
@Composable
internal fun appBackgroundColor(): Color = (LocalAppColorScheme.current ?: colorScheme).background

internal fun homePalette(colors: HomeColors, base: ColorScheme, dark: Boolean): HomePalette =
    when (colors) {
        HomeColors.NEUTRAL -> themed(base, dark, page = base.background, card = base.surface)

        HomeColors.WHITE -> themed(base, dark, page = base.surface, card = base.background)

        // Gecə səması və zümrüd mahiyyətcə tünddür — işıqlı mövzuda da belə qalır.
        HomeColors.SKY -> HomePalette(
            isDark = true,
            page = Color(0xFF161A3D),
            card = Color(0xFF20255A),
            ink = Color(0xFFF3F1FF),
            muted = Color(0xFFB4B7DC),
            line = Color(0xFF2C3163),
            accent = Color(0xFFF0C66B),
            soft = Color(0xFF2A3070),
            hero = Color(0xFF2C3480),
            onHero = Color(0xFFF3F1FF),
            onHeroMuted = Color(0xFFC9CCF0),
            mark = Color(0xFFF0C66B),
            onMark = Color(0xFF33200A),
        )

        HomeColors.EMERALD -> HomePalette(
            isDark = true,
            page = Color(0xFF0B3B2E),
            card = Color(0xFF12493A),
            ink = Color(0xFFFFFFFF),
            muted = Color(0xFF9CCBB5),
            line = Color(0xFF1F5A48),
            accent = Color(0xFF6FD0A8),
            soft = Color(0xFF175443),
            hero = Color(0xFF072A20),
            onHero = Color(0xFFFFFFFF),
            onHeroMuted = Color(0xFF9CCBB5),
            mark = Color(0xFFE4F3EA),
            onMark = Color(0xFF0B3B2E),
        )

        HomeColors.PAPER -> if (dark) {
            HomePalette(
                isDark = true,
                page = Color(0xFF0E1F1D),
                card = Color(0xFF162B28),
                ink = Color(0xFFE6F0E9),
                muted = Color(0xFFA3B9B0),
                line = Color(0xFF27403B),
                accent = Color(0xFF7CC4B8),
                soft = Color(0xFF1B3531),
                hero = Color(0xFF0D4B52),
                onHero = Color(0xFFFFFFFF),
                onHeroMuted = Color(0xFFD6E6DE),
                mark = Color(0xFFB3483F),
                onMark = Color(0xFFFFFFFF),
            )
        } else {
            HomePalette(
                isDark = false,
                page = Color(0xFFF3F7F0),
                card = Color(0xFFFFFFFF),
                ink = Color(0xFF12332F),
                muted = Color(0xFF4B625C),
                line = Color(0xFFC5D4C8),
                accent = Color(0xFF0D4B52),
                soft = Color(0xFFE1EBE0),
                hero = Color(0xFF0D4B52),
                onHero = Color(0xFFFFFFFF),
                onHeroMuted = Color(0xFFD6E6DE),
                mark = Color(0xFF8E2F2A),
                onMark = Color(0xFFFFFFFF),
            )
        }

        HomeColors.TILE -> if (dark) {
            HomePalette(
                isDark = true,
                page = Color(0xFF0C1C24),
                card = Color(0xFF152A34),
                ink = Color(0xFFE6F1F2),
                muted = Color(0xFF9DB6BD),
                line = Color(0xFF244049),
                accent = Color(0xFF8FB0FF),
                soft = Color(0xFF1D4650),
                hero = Color(0xFF2A49B8),
                onHero = Color(0xFFFFFFFF),
                onHeroMuted = Color(0xFFC9D6FF),
                mark = Color(0xFFF2B233),
                onMark = Color(0xFF2B1C00),
            )
        } else {
            HomePalette(
                isDark = false,
                page = Color(0xFFEAF3F1),
                card = Color(0xFFFFFFFF),
                ink = Color(0xFF0B2F3A),
                muted = Color(0xFF3D5F68),
                line = Color(0xFFC3D8D6),
                accent = Color(0xFF1D3A9E),
                soft = Color(0xFFBFE0DC),
                hero = Color(0xFF1D3A9E),
                onHero = Color(0xFFFFFFFF),
                onHeroMuted = Color(0xFFC9D6FF),
                mark = Color(0xFFF2B233),
                onMark = Color(0xFF2B1C00),
            )
        }
    }

/**
 * Tətbiqin öz rəng sxemindən qurulan dəst: səhifə, kart, mətn və vurğu ayarlardakı mövzu ilə
 * birlikdə dəyişir. Yalnız oxunaqlılıq üçün lazım olan qədər tündləşdirilir/açılır.
 */
private fun themed(base: ColorScheme, dark: Boolean, page: Color, card: Color): HomePalette {
    val hero = base.primary.tintedUntil(Color.Black, contrastWith = Color.White, ratio = 6f)
    val ink = base.onSurface
    // Bəzi mövzularda fon və səth eynidir — kart səhifədə itməsin.
    val raised = if (contrast(page, card) < 1.04f) lerp(card, ink, 0.07f) else card
    // Mövzu rəngi həm səhifədə, həm kartda oxunmalıdır — ən çətin fon götürülür.
    val hardest = if (dark) lighter(page, raised) else darker(page, raised)
    val towards = if (dark) Color.White else Color.Black

    return HomePalette(
        isDark = dark,
        page = page,
        card = raised,
        ink = ink,
        muted = base.onSurfaceVariant.tintedUntil(towards, contrastWith = hardest, ratio = 4.5f),
        line = lerp(raised, ink, 0.13f),
        accent = base.primary.tintedUntil(towards, contrastWith = hardest, ratio = 5f),
        soft = lerp(raised, base.primary, if (dark) 0.22f else 0.12f),
        hero = hero,
        onHero = Color.White,
        onHeroMuted = lerp(hero, Color.White, 0.84f),
        mark = Color.White,
        onMark = hero,
    )
}

private fun lighter(a: Color, b: Color) = if (a.luminance() > b.luminance()) a else b

private fun darker(a: Color, b: Color) = if (a.luminance() > b.luminance()) b else a

internal fun contrast(a: Color, b: Color): Float {
    val first = a.luminance()
    val second = b.luminance()
    return (max(first, second) + 0.05f) / (min(first, second) + 0.05f)
}

/** Rəngi [toward]-a doğru yalnız [ratio] kontrastı alınana qədər çəkir. */
private fun Color.tintedUntil(toward: Color, contrastWith: Color, ratio: Float): Color {
    var fraction = 0f
    while (fraction < 1f) {
        val candidate = lerp(this, toward, fraction)
        if (contrast(candidate, contrastWith) >= ratio) return candidate
        fraction += 0.05f
    }
    return toward
}

private fun HomePalette.applyTo(base: ColorScheme): ColorScheme = base.copy(
    primary = accent,
    onPrimary = if (contrast(Color.White, accent) >= 3f) Color.White else page,
    primaryContainer = soft,
    onPrimaryContainer = ink,
    background = page,
    onBackground = ink,
    surface = card,
    onSurface = ink,
    surfaceVariant = line,
    onSurfaceVariant = muted,
    surfaceContainer = card,
    surfaceContainerLow = card,
    surfaceContainerHigh = soft,
    outline = muted,
    outlineVariant = line,
)

/** Səhifə kənarından boşluq: kartlı səhifədə kart özü 16dp içəridədir, düzdə isə mətn 20dp. */
internal val HOME_CARD_MARGIN = 16.dp
internal val HOME_FLAT_PADDING = 20.dp

@Composable
internal fun homeCorner(soft: Dp = 16.dp): Dp = when (LocalHomeAppearance.current.corners) {
    HomeCorners.SHARP -> 4.dp
    HomeCorners.SOFT -> soft
    HomeCorners.ROUND -> soft + 10.dp
}

@Composable
internal fun homeShape(soft: Dp = 16.dp): Shape = RoundedCornerShape(homeCorner(soft))

@Composable
internal fun isFlatHome(): Boolean = LocalHomeAppearance.current.surface == HomeSurface.FLAT

/** Bölmənin səthi: kartlı görünüşdə künclü kart, düz görünüşdə isə altdan nazik xətlə tam en. */
@Composable
internal fun HomeSurfaceBox(
    modifier: Modifier = Modifier,
    color: Color = LocalHomePalette.current.card,
    /** Düz görünüşdə də rəngli zolaq kimi dolsun — kartlı görünüşün fonunu itirməyən bölmələr üçün. */
    filledWhenFlat: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    if (isFlatHome()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(if (filledWhenFlat) Modifier.background(color) else Modifier),
        ) {
            content()

            if (!filledWhenFlat) HomeLine(Modifier.align(Alignment.BottomCenter))
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp)
                .clip(homeShape())
                .background(color),
            content = content,
        )
    }
}

@Composable
internal fun HomeLine(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(LocalHomePalette.current.line))
}

/** Kartın/sətrin içindəki üfüqi boşluq. */
@Composable
internal fun homeInnerPadding(): Dp = if (isFlatHome()) HOME_FLAT_PADDING else 16.dp

/**
 * Ana ekranın mətn üslubu. Ölçü açıq yazılır, ona görə interfeys mətn ölçüsü
 * ([LocalAppTextScale]) əl ilə vurulur. [digits] rəqəmləri bərabər enli edir — geri sayım və
 * vaxt sütunları saniyə dəyişəndə titrəməsin.
 */
@Composable
internal fun homeText(
    size: Int,
    line: Int = size + 6,
    weight: FontWeight = FontWeight.Normal,
    digits: Boolean = false,
): TextStyle {
    val scale = LocalAppTextScale.current

    return typography.bodyLarge.copy(
        fontSize = size.sp * scale,
        lineHeight = line.sp * scale,
        fontWeight = weight,
        letterSpacing = 0.sp,
        fontFeatureSettings = if (digits) "tnum" else null,
    )
}

/**
 * Başlıq öz yazısının istiqamətində oxunsun: ərəbcə interfeysdə də azərbaycanca/türkcə bölmə adları
 * gəlir və onsuz dırnaqla üç nöqtə sətrin yanlış ucuna keçir. Kənara düzülmə isə interfeysə görə
 * qalır ki, siyahı bir xətdə dursun.
 */
@Composable
internal fun TextStyle.ownDirection(): TextStyle = withContentDirection().copy(
    textAlign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) TextAlign.Right else TextAlign.Left,
)
