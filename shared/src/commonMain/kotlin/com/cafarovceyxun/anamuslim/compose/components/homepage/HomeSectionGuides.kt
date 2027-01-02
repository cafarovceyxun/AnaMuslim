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
import androidx.compose.runtime.remember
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.components.common.FullScreenSurface
import com.cafarovceyxun.anamuslim.compose.screens.dua.AsmaScreen
import com.cafarovceyxun.anamuslim.compose.screens.dua.DuaScreen
import com.cafarovceyxun.anamuslim.compose.screens.fasting.FastingGuideScreen
import com.cafarovceyxun.anamuslim.compose.screens.hajj.HajjGuideScreen
import com.cafarovceyxun.anamuslim.compose.screens.iman.ImanGuideScreen
import com.cafarovceyxun.anamuslim.compose.screens.salah.SalahGuideScreen
import com.cafarovceyxun.anamuslim.compose.screens.zakat.ZakatGuideScreen
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeGuidesStyle
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.asmaSectionTitle
import com.cafarovceyxun.anamuslim.resources.dr_icon_qibla
import com.cafarovceyxun.anamuslim.resources.dr_logo_asma
import com.cafarovceyxun.anamuslim.resources.dr_logo_dua
import com.cafarovceyxun.anamuslim.resources.dr_logo_fasting
import com.cafarovceyxun.anamuslim.resources.dr_logo_hajj
import com.cafarovceyxun.anamuslim.resources.dr_logo_iman
import com.cafarovceyxun.anamuslim.resources.dr_logo_salah
import com.cafarovceyxun.anamuslim.resources.dr_logo_zakat
import com.cafarovceyxun.anamuslim.resources.duaSectionTitle
import com.cafarovceyxun.anamuslim.resources.fastingEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.fastingSectionTitle
import com.cafarovceyxun.anamuslim.resources.hajjEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.hajjSectionTitle
import com.cafarovceyxun.anamuslim.resources.imanEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.imanSectionTitle
import com.cafarovceyxun.anamuslim.resources.qiblaTitle
import com.cafarovceyxun.anamuslim.resources.salahEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.salahSectionTitle
import com.cafarovceyxun.anamuslim.resources.zakatEntrySubtitle
import com.cafarovceyxun.anamuslim.resources.zakatSectionTitle
import com.cafarovceyxun.anamuslim.viewModels.HomeGuideScreen
import com.cafarovceyxun.anamuslim.viewModels.HomeGuidesViewModel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Səkkiz nişan: iki sırada dörd-dörd. */
private const val GUIDES_PER_ROW = 4

@Immutable
internal data class HomeGuide(
    val icon: DrawableResource,
    val title: String,
    val subtitle: String?,
    val onClick: () -> Unit,
)

/** Yeddi məzmun bölməsi və qiblə — birlikdə səkkiz. «Kafel»də qiblə ortadadır, ona görə yeddinci bölmə bütöv sıranı tutur. */
@Immutable
internal data class HomeGuides(val main: List<HomeGuide>, val qibla: HomeGuide) {
    val all: List<HomeGuide> get() = main + qibla
}

@Composable
internal fun homeGuides(
    onIman: () -> Unit = {},
    onDua: () -> Unit = {},
    onAsma: () -> Unit = {},
    onHajj: () -> Unit = {},
    onSalah: () -> Unit = {},
    onZakat: () -> Unit = {},
    onFasting: () -> Unit = {},
    onQibla: () -> Unit = {},
): HomeGuides = HomeGuides(
    main = listOf(
        HomeGuide(
            Res.drawable.dr_logo_iman,
            stringResource(Res.string.imanSectionTitle),
            stringResource(Res.string.imanEntrySubtitle),
            onIman,
        ),
        HomeGuide(
            Res.drawable.dr_logo_salah,
            stringResource(Res.string.salahSectionTitle),
            stringResource(Res.string.salahEntrySubtitle),
            onSalah,
        ),
        HomeGuide(
            Res.drawable.dr_logo_fasting,
            stringResource(Res.string.fastingSectionTitle),
            stringResource(Res.string.fastingEntrySubtitle),
            onFasting,
        ),
        HomeGuide(
            Res.drawable.dr_logo_hajj,
            stringResource(Res.string.hajjSectionTitle),
            stringResource(Res.string.hajjEntrySubtitle),
            onHajj,
        ),
        HomeGuide(
            Res.drawable.dr_logo_zakat,
            stringResource(Res.string.zakatSectionTitle),
            stringResource(Res.string.zakatEntrySubtitle),
            onZakat,
        ),
        HomeGuide(Res.drawable.dr_logo_asma, stringResource(Res.string.asmaSectionTitle), null, onAsma),
        HomeGuide(Res.drawable.dr_logo_dua, stringResource(Res.string.duaSectionTitle), null, onDua),
    ),
    qibla = HomeGuide(Res.drawable.dr_icon_qibla, stringResource(Res.string.qiblaTitle), null, onQibla),
)

/**
 * İman, Namaz bələdçisi, Oruc, Həcc və Ümrə, Zəkat, Əsmaül Hüsnə, Dua və zikr, Qiblə — yeddi görünüşdən biri ilə.
 * Sıranı istifadəçi seçib: əvvəl islamın əsasları.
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
    val openPrayerTimes = LocalHomeActions.current.onOpenPrayerTimes

    val guides = viewModel { HomeGuidesViewModel() }

    // Oxucudan, namaz vaxtlarından və ya qiblədən qayıdan istifadəçi bələdçini qoyduğu yerdə tapır.
    LifecycleResumeEffect(guides) {
        guides.returnToLeft()
        onPauseOrDispose {}
    }

    HomeGuidesContent(
        style = style,
        guides = homeGuides(
            onIman = { guides.open(HomeGuideScreen.IMAN) },
            onDua = { guides.open(HomeGuideScreen.DUA) },
            onAsma = { guides.open(HomeGuideScreen.ASMA) },
            onHajj = { guides.open(HomeGuideScreen.HAJJ) },
            onSalah = { guides.open(HomeGuideScreen.SALAH) },
            onZakat = { guides.open(HomeGuideScreen.ZAKAT) },
            onFasting = { guides.open(HomeGuideScreen.FASTING) },
            onQibla = openQibla,
        ),
    )

    val opened = guides.opened ?: return
    AppColors {
        FullScreenSurface(onDismiss = guides::close) {
            when (opened) {
                HomeGuideScreen.IMAN -> ImanGuideScreen(guides.iman, onBack = guides::close, onLeave = guides::leave)
                HomeGuideScreen.DUA -> DuaScreen(onBack = guides::close, state = guides.dua)
                HomeGuideScreen.ASMA -> AsmaScreen(onBack = guides::close, state = guides.asma)
                HomeGuideScreen.HAJJ -> HajjGuideScreen(guides.hajj, onBack = guides::close, onLeave = guides::leave)
                HomeGuideScreen.SALAH -> SalahGuideScreen(guides.salah, onBack = guides::close, onLeave = guides::leave)
                HomeGuideScreen.ZAKAT -> ZakatGuideScreen(guides.zakat, onBack = guides::close, onLeave = guides::leave)
                HomeGuideScreen.FASTING -> FastingGuideScreen(
                    state = guides.fasting,
                    onBack = guides::close,
                    onLeave = guides::leave,
                    onChoosePlace = {
                        guides.leave()
                        openPrayerTimes()
                    },
                    onOpenFitr = guides::openFitrFromFasting,
                )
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

/** Nişanlar iki sırada, hərəsi öz kvadratında. */
@Composable
private fun GuideShortcuts(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        guides.all.chunked(GUIDES_PER_ROW).forEach { row ->
            Row {
                row.forEach { guide ->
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
    }
}

/** Nişanlar bir rəngli zolaqda, iki sıra. */
@Composable
private fun GuideStrip(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox(color = palette.hero, filledWhenFlat = true) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            guides.all.chunked(GUIDES_PER_ROW).forEach { row ->
                Row {
                    row.forEach { guide ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(homeShape())
                                .clickable(onClick = guide.onClick)
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GuideIcon(guide, 38.dp, palette.onHero)
                            GuideLabel(guide, palette.onHero, Modifier.padding(horizontal = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

/** Kartsız iki sütun — hüceyrələri nazik xətlər ayırır. */
@Composable
private fun GuideGrid(guides: HomeGuides) {
    val palette = LocalHomePalette.current

    HomeSurfaceBox {
        Column {
            guides.all.chunked(2).forEachIndexed { rowIndex, pair ->
                if (rowIndex > 0) HomeLine()
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    pair.forEachIndexed { index, guide ->
                        if (index > 0) {
                            Box(Modifier.fillMaxHeight().width(1.dp).background(palette.line))
                        }
                        GuideCell(guide, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideCell(guide: HomeGuide, modifier: Modifier) {
    val palette = LocalHomePalette.current

    Row(
        modifier = modifier
            .clickable(onClick = guide.onClick)
            .heightIn(min = 76.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.width(36.dp), contentAlignment = Alignment.Center) {
            GuideIcon(guide, if (guide.icon == Res.drawable.dr_icon_qibla) 26.dp else 34.dp, palette.ink)
        }
        GuideLabel(guide, palette.ink, Modifier.weight(1f), size = 16, align = TextAlign.Start)
    }
}

/** Ayrı kartlar, iki sütun. */
@Composable
private fun GuideCards(guides: HomeGuides) {
    val palette = LocalHomePalette.current
    val card = Modifier.clip(homeShape()).background(palette.card)

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        guides.all.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { guide ->
                    GuideCell(guide, Modifier.weight(1f).fillMaxHeight().then(card))
                }
            }
        }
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
        Column(Modifier.padding(vertical = 14.dp)) {
            guides.all.chunked(2).forEach { pair ->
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
        }
    }
}

/** Kafel divar: 2×2 kvadrat, ortada qiblə dairəsi, altda qalan bölmələr iki-iki. Ulduzlar açılanda dönür. */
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

    Column(margin.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center) {
            Column {
                guides.main.take(colors.size).zip(colors).chunked(2).forEach { pair ->
                    Row {
                        pair.forEach { (guide, tile) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .guideTile(tile, turn.value)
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

        // `zip` artığı səssizcə atır — dörddən sonrakı bölmələr öz sırasını alır.
        guides.main.drop(colors.size).chunked(2).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min)) {
                row.forEachIndexed { index, guide ->
                    val tile = if (index == 0) {
                        TileColors(palette.soft, palette.card, palette.ink)
                    } else {
                        TileColors(palette.card, palette.soft, palette.ink)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .heightIn(min = 88.dp)
                            .guideTile(tile, turn.value)
                            .clickable(onClick = guide.onClick)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    ) {
                        GuideIcon(guide, 40.dp, tile.ink)
                        GuideLabel(guide, tile.ink, size = 15)
                    }
                }
            }
        }
    }
}

/** Kafelin döşəməsi və ulduzu; ulduzun ölçüsü enli kafeldə də kvadratdakı kimidir. */
private fun Modifier.guideTile(tile: TileColors, turn: Float): Modifier = this
    .clipToBounds()
    .background(tile.ground)
    .drawBehind {
        val side = if (size.width > size.height * 1.5f) size.width / 2 else size.width
        drawPath(starPath(side * 0.5f, turn), tile.star)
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
