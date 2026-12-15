package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.common.FullScreenSurface
import com.cafarovceyxun.anamuslim.compose.screens.dua.AsmaScreen
import com.cafarovceyxun.anamuslim.compose.screens.dua.DuaScreen
import com.cafarovceyxun.anamuslim.compose.screens.hajj.HajjGuideScreen
import com.cafarovceyxun.anamuslim.compose.screens.hajj.rememberHajjGuideState
import com.cafarovceyxun.anamuslim.compose.screens.salah.SalahGuideScreen
import com.cafarovceyxun.anamuslim.compose.screens.salah.rememberSalahGuideState
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeGuidesStyle
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.asmaSectionTitle
import com.cafarovceyxun.anamuslim.resources.dr_icon_qibla
import com.cafarovceyxun.anamuslim.resources.dr_logo_asma
import com.cafarovceyxun.anamuslim.resources.dr_logo_dua
import com.cafarovceyxun.anamuslim.resources.dr_logo_hajj
import com.cafarovceyxun.anamuslim.resources.dr_logo_salah
import com.cafarovceyxun.anamuslim.resources.duaSectionTitle
import com.cafarovceyxun.anamuslim.resources.hajjEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.hajjSectionTitle
import com.cafarovceyxun.anamuslim.resources.qiblaTitle
import com.cafarovceyxun.anamuslim.resources.salahEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.salahSectionTitle
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
internal data class HomeGuide(
    val icon: DrawableResource,
    val title: String,
    val subtitle: String?,
    val onClick: () -> Unit,
)

/** Dörd məzmun bölməsi və qiblə — görünüşlərin çoxunda qiblə ayrıca yer tutur. */
@Immutable
internal data class HomeGuides(val main: List<HomeGuide>, val qibla: HomeGuide) {
    val all: List<HomeGuide> get() = main + qibla
}

@Composable
internal fun homeGuides(
    onDua: () -> Unit = {},
    onAsma: () -> Unit = {},
    onHajj: () -> Unit = {},
    onSalah: () -> Unit = {},
    onQibla: () -> Unit = {},
): HomeGuides = HomeGuides(
    main = listOf(
        HomeGuide(Res.drawable.dr_logo_dua, stringResource(Res.string.duaSectionTitle), null, onDua),
        HomeGuide(Res.drawable.dr_logo_asma, stringResource(Res.string.asmaSectionTitle), null, onAsma),
        HomeGuide(
            Res.drawable.dr_logo_hajj,
            stringResource(Res.string.hajjSectionTitle),
            stringResource(Res.string.hajjEntrySubtitle),
            onHajj,
        ),
        HomeGuide(
            Res.drawable.dr_logo_salah,
            stringResource(Res.string.salahSectionTitle),
            stringResource(Res.string.salahEntrySubtitle),
            onSalah,
        ),
    ),
    qibla = HomeGuide(Res.drawable.dr_icon_qibla, stringResource(Res.string.qiblaTitle), null, onQibla),
)

/**
 * Dua və zikr, Əsmaül Hüsnə, Həcc və Ümrə, Namaz bələdçisi və Qiblə — yeddi görünüşdən biri ilə.
 *
 * Öz bölməsidir, namaz bölməsinin içində deyil: istifadəçi namaz vaxtlarını gizlədəndə dua və
 * bələdçilər səssizcə yoxa çıxmamalıdır.
 *
 * Ekranlar buradan **tam ekran `Dialog`** kimi açılır — yeni route və yeni `Activity` lazım
 * olmasın deyə (`PrayerShareEditorScreen` ilə eyni qurğu).
 */
@Composable
fun HomeSectionGuides(style: HomeGuidesStyle) {
    val openQibla = LocalHomeActions.current.onOpenQibla

    var showDuas by remember { mutableStateOf(false) }
    var showAsma by remember { mutableStateOf(false) }
    var showHajj by remember { mutableStateOf(false) }
    var showSalah by remember { mutableStateOf(false) }
    // Bələdçinin vəziyyəti dialoqdan kənarda saxlanır: hədisi oxucuda açanda bələdçi bağlanır,
    // qayıdanda seçilmiş növ və işarələnmiş addımlar yerində olmalıdır (bax `HajjGuideState`).
    val hajjState = rememberHajjGuideState()
    val salahState = rememberSalahGuideState()

    HomeGuidesContent(
        style = style,
        guides = homeGuides(
            onDua = { showDuas = true },
            onAsma = { showAsma = true },
            onHajj = { showHajj = true },
            onSalah = { showSalah = true },
            onQibla = openQibla,
        ),
    )

    AppColors {
        if (showDuas) {
            FullScreenSurface(onDismiss = { showDuas = false }) {
                DuaScreen(onBack = { showDuas = false })
            }
        }

        if (showAsma) {
            FullScreenSurface(onDismiss = { showAsma = false }) {
                AsmaScreen(onBack = { showAsma = false })
            }
        }

        if (showHajj) {
            FullScreenSurface(onDismiss = { showHajj = false }) {
                HajjGuideScreen(state = hajjState, onBack = { showHajj = false })
            }
        }

        if (showSalah) {
            FullScreenSurface(onDismiss = { showSalah = false }) {
                SalahGuideScreen(state = salahState, onBack = { showSalah = false })
            }
        }
    }
}

@Composable
internal fun HomeGuidesContent(style: HomeGuidesStyle, guides: HomeGuides) {
    when (style) {
        HomeGuidesStyle.STRIP -> GuideStrip(guides)
        HomeGuidesStyle.MEDALLIONS -> GuideMedallions(guides)
        HomeGuidesStyle.LIST -> GuideList(guides)
        HomeGuidesStyle.TILES -> GuideTiles(guides)
        HomeGuidesStyle.SHORTCUTS -> GuideShortcuts(guides)
        HomeGuidesStyle.GRID -> GuideGrid(guides)
        HomeGuidesStyle.CARDS -> GuideCards(guides)
    }
}

@Composable
private fun GuideIcon(guide: HomeGuide, size: Dp, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(guide.icon),
        contentDescription = null,
        // Loqolar alfa-maskalı rastrdır, ona görə rəngi bütövlükdə `tint` verir.
        tint = tint,
        modifier = modifier.size(size),
    )
}

@Composable
private fun GuideLabel(
    guide: HomeGuide,
    color: Color,
    modifier: Modifier = Modifier,
    size: Int = 12,
    align: TextAlign = TextAlign.Center,
) {
    Text(
        text = guide.title,
        style = homeText(size, size + 4, FontWeight.Medium),
        color = color,
        textAlign = align,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Beş nişan bir sırada, hərəsi öz kvadratında. */
@Composable
private fun GuideShortcuts(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp)) {
        guides.all.forEach { guide ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(homeShape())
                    .clickable(onClick = guide.onClick)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier.size(56.dp).clip(homeShape()).background(palette.card),
                    contentAlignment = Alignment.Center,
                ) {
                    GuideIcon(guide, 32.dp, palette.ink)
                }
                GuideLabel(guide, palette.ink, Modifier.padding(horizontal = 2.dp))
            }
        }
    }
}

/** Beş nişan bir rəngli zolaqda. */
@Composable
private fun GuideStrip(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox(color = palette.hero, filledWhenFlat = true) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp)) {
            guides.all.forEach { guide ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(homeShape())
                        .clickable(onClick = guide.onClick)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GuideIcon(guide, 38.dp, palette.onHero)
                    GuideLabel(guide, palette.onHero, Modifier.padding(horizontal = 2.dp))
                }
            }
        }
    }
}

/** Kartsız 2×2 — hüceyrələri nazik xətlər ayırır, qiblə altda ayrıca sətirdir. */
@Composable
private fun GuideGrid(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox {
        Column {
            guides.main.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    pair.forEachIndexed { index, guide ->
                        if (index > 0) {
                            Box(Modifier.fillMaxHeight().width(1.dp).background(palette.line))
                        }
                        GuideCell(guide, Modifier.weight(1f).fillMaxHeight())
                    }
                }
                HomeLine()
            }
            GuideCell(guides.qibla, Modifier.fillMaxWidth(), minHeight = 56.dp, showsArrow = true)
        }
    }
}

@Composable
private fun GuideCell(
    guide: HomeGuide,
    modifier: Modifier,
    minHeight: Dp = 76.dp,
    showsArrow: Boolean = false,
) {
    val palette = LocalHomePalette.current

    Row(
        modifier = modifier
            .clickable(onClick = guide.onClick)
            .heightIn(min = minHeight)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.width(36.dp), contentAlignment = Alignment.Center) {
            GuideIcon(guide, if (guide.icon == Res.drawable.dr_icon_qibla) 26.dp else 34.dp, palette.ink)
        }
        GuideLabel(guide, palette.ink, Modifier.weight(1f), size = 16, align = TextAlign.Start)
        if (showsArrow) HomeChevron()
    }
}

/** Dörd ayrı kart və altında qiblə kartı. */
@Composable
private fun GuideCards(guides: HomeGuides) {
    val palette = LocalHomePalette.current
    val card = Modifier.clip(homeShape()).background(palette.card)

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        guides.main.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { guide ->
                    GuideCell(guide, Modifier.weight(1f).fillMaxHeight().then(card))
                }
            }
        }
        GuideCell(guides.qibla, Modifier.fillMaxWidth().then(card), minHeight = 56.dp, showsArrow = true)
    }
}

/** Hamısı alt-alta, izahları ilə. */
@Composable
private fun GuideList(guides: HomeGuides) {
    HomeSurfaceBox {
        Column {
            guides.all.forEachIndexed { index, guide ->
                if (index > 0) HomeLine(Modifier.padding(start = homeInnerPadding()))
                HomeRow(guide.icon, guide.title, guide.subtitle, guide.onClick, boxedIcon = true)
            }
        }
    }
}

/** Səkkizguşəli medalyonlar — müshəf haşiyəsindəki hizb nişanı kimi. */
@Composable
private fun GuideMedallions(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox {
        Column(Modifier.padding(top = 14.dp)) {
            guides.main.chunked(2).forEach { pair ->
                Row(Modifier.padding(horizontal = 10.dp).height(IntrinsicSize.Min)) {
                    pair.forEach { guide ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(homeShape())
                                .clickable(onClick = guide.onClick)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(68.dp).drawBehind {
                                    drawPath(starPath(size.minDimension / 2, 0f), palette.hero)
                                    drawCircle(
                                        palette.mark,
                                        size.minDimension * 0.36f,
                                        style = Stroke(1.2.dp.toPx()),
                                    )
                                },
                                contentAlignment = Alignment.Center,
                            ) {
                                GuideIcon(guide, 32.dp, palette.onHero)
                            }
                            GuideLabel(
                                guide,
                                palette.ink,
                                Modifier.weight(1f),
                                size = 16,
                                align = TextAlign.Start,
                            )
                        }
                    }
                }
            }
            HomeLine(Modifier.padding(top = 12.dp))
            HomeRow(guides.qibla.icon, guides.qibla.title, null, guides.qibla.onClick)
        }
    }
}

/** 2×2 kafel divar: hər kafeldə dönən səkkizguşəli ulduz, ortada qiblə dairəsi. */
@Composable
private fun GuideTiles(guides: HomeGuides) {
    val palette = LocalHomePalette.current
    val turn = remember { Animatable(-0.5f) }

    LaunchedEffect(Unit) { turn.animateTo(0f, tween(1400, easing = FastOutSlowInEasing)) }

    val margin = if (isFlatHome()) Modifier else {
        Modifier.padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp).clip(homeShape())
    }
    val colors = listOf(
        TileColors(palette.hero, palette.soft, palette.ink),
        TileColors(palette.soft, palette.card, palette.ink),
        TileColors(palette.soft, palette.hero, palette.onHero),
        TileColors(palette.hero, palette.mark, palette.onMark),
    )

    Box(margin.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column {
            guides.main.zip(colors).chunked(2).forEach { pair ->
                Row {
                    pair.forEach { (guide, tile) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clipToBounds()
                                .background(tile.ground)
                                .drawBehind {
                                    drawPath(starPath(size.minDimension * 0.5f, turn.value), tile.star)
                                }
                                .clickable(onClick = guide.onClick)
                                .padding(horizontal = 44.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                        ) {
                            GuideIcon(guide, 44.dp, tile.ink)
                            GuideLabel(guide, tile.ink, size = 15)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(palette.page)
                .clickable(onClick = guides.qibla.onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            GuideIcon(guides.qibla, 26.dp, palette.accent)
            GuideLabel(guides.qibla, palette.ink, size = 11)
        }
    }
}

@Immutable
private data class TileColors(val ground: Color, val star: Color, val ink: Color)

/** Üst-üstə iki kvadratdan alınan səkkizguşəli ulduz (xatəm). [turn] radianla dönmədir. */
private fun DrawScope.starPath(radius: Float, turn: Float): Path {
    val points = 16
    // İki kvadratın kəsişmə nöqtəsinin mərkəzdən məsafəsi — həqiqi xatəm nisbəti.
    val inner = radius * 0.765f
    val middle = Offset(size.width / 2, size.height / 2)

    return Path().apply {
        repeat(points) { index ->
            val distance = if (index % 2 == 0) radius else inner
            val angle = index * 2 * PI.toFloat() / points - PI.toFloat() / 2 + turn
            val x = middle.x + distance * cos(angle)
            val y = middle.y + distance * sin(angle)
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
