package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat.ltrDigits
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePrayerStyle
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_down
import com.cafarovceyxun.anamuslim.resources.dr_icon_prayer_times
import com.cafarovceyxun.anamuslim.resources.homePrayerAgo
import com.cafarovceyxun.anamuslim.resources.homePrayerLater
import com.cafarovceyxun.anamuslim.resources.homePrayerLeft
import com.cafarovceyxun.anamuslim.resources.homePrayerLeftShort
import com.cafarovceyxun.anamuslim.resources.homePrayerSentence
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** [style] görünüşü — ana ekran və seçimlər ekranındakı nümunələr eyni kodu çəkir. */
@Composable
internal fun HomePrayerContent(
    style: HomePrayerStyle,
    state: HomePrayerState,
    onOpen: () -> Unit,
) {
    when (style) {
        HomePrayerStyle.SUNDIAL -> PrayerSundial(state, onOpen)
        HomePrayerStyle.MOSQUE -> PrayerMosque(state, onOpen)
        HomePrayerStyle.GLOBE -> PrayerGlobe(state, onOpen)
        HomePrayerStyle.COLUMNS -> PrayerBlocks(state, onOpen)
        HomePrayerStyle.BANDS -> PrayerBands(state, onOpen)
        HomePrayerStyle.TIMELINE -> PrayerTimeline(state, onOpen)
        HomePrayerStyle.SENTENCE -> PrayerSentence(state, onOpen)
        HomePrayerStyle.TILES -> PrayerTiles(state, onOpen)
        HomePrayerStyle.CARD -> PrayerSky(state, onOpen)
        HomePrayerStyle.RING -> PrayerRing(state, onOpen)
        HomePrayerStyle.BAR -> PrayerBar(state, onOpen)
    }
}

/** Açılışda bir dəfə sıfırdan [target]-ə dolan dəyər; sonra dəyişiklikləri yumşaq izləyir. */
@Composable
internal fun animatedProgress(target: Float): Float {
    val value = remember { Animatable(0f) }
    LaunchedEffect(target) {
        value.animateTo(target.coerceIn(0f, 1f), tween(1100, easing = FastOutSlowInEasing))
    }
    return value.value
}

// ---------------------------------------------------------------- ortaq hissələr

/** Altı bərabər sütun — ad, el arasındakı ad və vaxt. */
@Composable
internal fun PrayerColumns(
    state: HomePrayerState,
    modifier: Modifier = Modifier,
    gap: androidx.compose.ui.unit.Dp = 2.dp,
    cell: @Composable RowScope.(HomePrayerCell) -> Unit,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
        state.cells.forEach { cell(it) }
    }
}

@Composable
internal fun PrayerCellText(
    cell: HomePrayerCell,
    reserveCommon: Boolean,
    name: Color,
    clock: Color,
    modifier: Modifier = Modifier,
    bold: Boolean = cell.isNext,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = cell.label,
            style = homeText(12, 16, if (bold) FontWeight.SemiBold else FontWeight.Normal),
            color = name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        // İkinci adı olmayan vaxt (günəş) da həmin sətri tutur ki, saatlar bir xətdə dursun.
        if (cell.common != null || reserveCommon) {
            Text(
                text = cell.common.orEmpty(),
                style = homeText(10, 13),
                color = name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = cell.clock,
            style = homeText(14, 20, if (bold) FontWeight.SemiBold else FontWeight.Medium, digits = true)
                .ltrDigits(),
            color = clock,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Düz sütunlar: keçmiş vaxt solğun, növbəti vurğulu. */
@Composable
internal fun PlainPrayerColumns(state: HomePrayerState, modifier: Modifier = Modifier) {
    val palette = LocalHomePalette.current

    PrayerColumns(state, modifier) { cell ->
        val color = when {
            cell.isNext -> palette.accent
            cell.isPast -> palette.muted
            else -> palette.ink
        }
        PrayerCellText(cell, state.hasCommonNames, name = color, clock = color, modifier = Modifier.weight(1f))
    }
}

@Composable
internal fun PrayerHeading(state: HomePrayerState, modifier: Modifier = Modifier) {
    val palette = LocalHomePalette.current

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "${state.nextLabel} ${state.nextClock}",
            style = homeText(26, 34, FontWeight.SemiBold, digits = true),
            color = palette.ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(Res.string.homePrayerLeft, state.remaining),
            style = homeText(15, 20, FontWeight.Medium, digits = true),
            color = palette.muted,
        )
    }
}

// ---------------------------------------------------------------- 1. Səma

private data class SkyBand(val color: Color, val ink: Color)

/** Göyün günün həmin vaxtındakı rəngi — rəng dəstindən asılı deyil. */
private fun skyOf(prayer: Prayer): SkyBand = when (prayer) {
    Prayer.FAJR -> SkyBand(Color(0xFF222B5C), Color(0xFFF3F1FF))
    Prayer.SUNRISE -> SkyBand(Color(0xFFD98B86), Color(0xFF24122B))
    Prayer.DHUHR -> SkyBand(Color(0xFFA5D4E8), Color(0xFF10283A))
    Prayer.ASR -> SkyBand(Color(0xFFF0C66B), Color(0xFF33200A))
    Prayer.MAGHRIB -> SkyBand(Color(0xFFB4432F), Color(0xFFFFFFFF))
    Prayer.ISHA -> SkyBand(Color(0xFF101435), Color(0xFFF3F1FF))
}

/** Altı səma zolağı. Toxunulan zolaq açılır, açıq zolağa ikinci toxunuş vaxtlar ekranını açır. */
@Composable
private fun PrayerBands(state: HomePrayerState, onOpen: () -> Unit) {
    val current = state.currentIndex.coerceAtLeast(0)
    var selected by rememberSaveable(current) { mutableStateOf(current) }

    val outer = if (isFlatHome()) {
        Modifier
    } else {
        Modifier.padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp).clip(homeShape())
    }

    Column(outer.fillMaxWidth()) {
        state.cells.forEachIndexed { index, cell ->
            val sky = skyOf(cell.prayer)
            val open = index == selected
            val minHeight by animateDpAsState(if (open) 112.dp else 48.dp, tween(380))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .background(sky.color)
                    .clickable { if (open) onOpen() else selected = index },
            ) {
                if (open) SkyDisc(cell.prayer, sky, Modifier.matchParentSize())

                Column(Modifier.padding(horizontal = HOME_FLAT_PADDING, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cell.common?.let { "${cell.label} ($it)" } ?: cell.label,
                            style = homeText(
                                size = if (open) 22 else 16,
                                line = if (open) 28 else 24,
                                weight = if (open) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = sky.ink,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = cell.clock,
                            style = homeText(
                                size = if (open) 22 else 16,
                                line = if (open) 28 else 24,
                                weight = if (open) FontWeight.SemiBold else FontWeight.Medium,
                                digits = true,
                            ).ltrDigits(),
                            color = sky.ink,
                        )
                    }

                    if (open) {
                        Text(
                            text = bandNote(state, index),
                            style = homeText(15, 21),
                            color = sky.ink,
                            modifier = Modifier.padding(top = 6.dp, end = 112.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun bandNote(state: HomePrayerState, index: Int): String {
    val cell = state.cells[index]
    val distance = cell.atMillis - state.now

    return when {
        index == state.currentIndex ->
            stringResource(Res.string.homePrayerSentence, state.nextLabel, state.remaining)

        distance > 0 ->
            stringResource(Res.string.homePrayerLater, PrayerUiFormat.remaining(distance))

        else -> stringResource(Res.string.homePrayerAgo, PrayerUiFormat.remaining(-distance))
    }
}

/** Zolağın altından qalxan günəş; gecə vaxtlarında aypara. */
@Composable
private fun SkyDisc(prayer: Prayer, sky: SkyBand, modifier: Modifier) {
    val rise = animatedProgress(1f)
    val night = prayer == Prayer.FAJR || prayer == Prayer.ISHA
    val disc = when (prayer) {
        Prayer.FAJR, Prayer.ISHA -> Color(0xFFF4E9C8)
        Prayer.SUNRISE -> Color(0xFFFFE3B3)
        Prayer.DHUHR -> Color(0xFFFFF6DC)
        Prayer.ASR -> Color(0xFFFFF1CF)
        Prayer.MAGHRIB -> Color(0xFFFFC36B)
    }

    Canvas(modifier.clipToBounds()) {
        val radius = 34.dp.toPx()
        val x = size.width - 68.dp.toPx()
        val center = Offset(
            x = if (layoutDirection == LayoutDirection.Rtl) size.width - x else x,
            y = size.height + radius - rise * radius * 1.15f,
        )

        drawCircle(disc, radius, center)
        if (night) {
            drawCircle(sky.color, radius * 0.86f, center + Offset(radius * 0.42f, -radius * 0.2f))
        }
    }
}

// ---------------------------------------------------------------- 2. Xətt

/** Günün xətti: altı nöqtə və aralarında indiki an. */
@Composable
private fun PrayerTimeline(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val reached = animatedProgress(lineProgress(state))

    HomeSurfaceBox(
        color = if (isFlatHome()) palette.soft else palette.card,
        filledWhenFlat = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(vertical = 22.dp),
        ) {
            PrayerHeading(state, Modifier.padding(horizontal = homeInnerPadding()))

            Canvas(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .padding(horizontal = 6.dp)
                    .fillMaxWidth()
                    .height(18.dp),
            ) {
                val rtl = layoutDirection == LayoutDirection.Rtl
                fun at(fraction: Float) = Offset(
                    x = if (rtl) size.width * (1f - fraction) else size.width * fraction,
                    y = size.height / 2,
                )

                val count = state.cells.size.coerceAtLeast(1)
                val first = 0.5f / count
                val last = 1f - first
                val here = first + reached * (last - first)
                val stroke = 4.dp.toPx()

                drawLine(palette.line, at(first), at(last), stroke, StrokeCap.Round)
                drawLine(palette.hero, at(first), at(here), stroke, StrokeCap.Round)

                repeat(count) { index ->
                    val fraction = (index + 0.5f) / count
                    val passed = fraction <= here
                    drawCircle(if (passed) palette.hero else palette.line, 5.dp.toPx(), at(fraction))
                }

                drawCircle(palette.mark, 8.dp.toPx(), at(here))
            }

            PlainPrayerColumns(state, Modifier.padding(horizontal = 6.dp).padding(top = 8.dp))
        }
    }
}

/** Birinci vaxtdan sonuncuya qədər keçilmiş hissə; sütunlar bərabər aralıqlı olduğu üçün xəttidir. */
private fun lineProgress(state: HomePrayerState): Float {
    val cells = state.cells
    val index = state.currentIndex
    if (index < 0 || cells.size < 2) return 0f
    if (index >= cells.lastIndex) return 1f

    val span = (cells[index + 1].atMillis - cells[index].atMillis).coerceAtLeast(1L)
    val inside = (state.now - cells[index].atMillis).toFloat() / span

    return (index + inside.coerceIn(0f, 1f)) / cells.lastIndex
}

// ---------------------------------------------------------------- 3. Cümlə

@Composable
private fun PrayerSentence(state: HomePrayerState, onOpen: () -> Unit) {
    var open by rememberSaveable { mutableStateOf(true) }

    HomeSentenceBox {
        HomeSentence(
            sentence = Res.string.homePrayerSentence,
            values = listOf(state.nextLabel, state.remaining),
            onClick = { open = !open },
        )
        AnimatedVisibility(open) {
            PlainPrayerColumns(
                state,
                Modifier.clickable(onClick = onOpen).padding(vertical = 10.dp),
            )
        }
    }
}

/** Cümlə görünüşünün ortaq qabı — namaz, oxu və ayə cümlələri bir mətn kimi ardıcıl oxunur. */
@Composable
internal fun HomeSentenceBox(content: @Composable () -> Unit) {
    if (isFlatHome()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = HOME_FLAT_PADDING, vertical = 8.dp)) {
            content()
        }
    } else {
        HomeSurfaceBox {
            Column(Modifier.fillMaxWidth().padding(16.dp)) { content() }
        }
    }
}

/** Cümlədə vurğulanan dəyərin kənarları: mətndə rast gəlinməyən (private use) simvollar. */
private const val EMPHASIS_START = '\uE000'
private const val EMPHASIS_END = '\uE001'

/**
 * İri cümlə; içinə qoyulan [values] altdan xətlə seçilir — onlar toxunulan yerdir.
 *
 * Dəyərlər hazır mətndə axtarılmır, şablona nişanla birlikdə qoyulur: eyni söz cümlənin özündə də
 * ola bilər («**Hədis**də … Hədis») və axtarış yanlış yeri seçərdi.
 */
@Composable
internal fun HomeSentence(sentence: StringResource, values: List<String>, onClick: () -> Unit) {
    val palette = LocalHomePalette.current
    val marked = stringResource(
        sentence,
        *values.map { "$EMPHASIS_START${it.forSentence()}$EMPHASIS_END" }.toTypedArray(),
    )
    val text = remember(marked, palette) {
        val style = SpanStyle(
            color = palette.ink,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline,
        )
        buildAnnotatedString {
            marked.forEach { char ->
                when (char) {
                    EMPHASIS_START -> pushStyle(style)
                    EMPHASIS_END -> pop()
                    else -> append(char)
                }
            }
        }
    }

    Text(
        text = text,
        style = homeText(24, 34, FontWeight.Medium),
        color = palette.muted,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
    )
}

/** Bölmə adı bütöv bir cümlə ola bilər — iri yazıda ekranı tutmasın. */
private fun String.forSentence(): String =
    if (length <= 60) this else take(60).trimEnd(' ', ',', '.') + "…"

// ---------------------------------------------------------------- 4. Kafel

@Composable
private fun PrayerTiles(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val shape = RoundedCornerShape(homeCorner(12.dp).coerceAtMost(16.dp))
    val margin = if (isFlatHome()) HOME_FLAT_PADDING else HOME_CARD_MARGIN

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = margin, vertical = 14.dp),
    ) {
        PrayerHeading(state)

        PrayerColumns(state, Modifier.padding(top = 12.dp), gap = 4.dp) { cell ->
            val isCurrent = state.cells.indexOf(cell) == state.currentIndex
            val background = when {
                cell.isNext -> palette.mark
                isCurrent -> palette.hero
                cell.isPast -> palette.soft
                else -> palette.card
            }
            val ink = when {
                cell.isNext -> palette.onMark
                isCurrent -> palette.onHero
                else -> palette.ink
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(background)
                    .heightIn(min = 70.dp)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                PrayerCellText(cell, state.hasCommonNames, name = ink, clock = ink, bold = true)
            }
        }
    }
}

// ---------------------------------------------------------------- 6. Dairə

@Composable
private fun PrayerRing(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    val progress = animatedProgress(state.progress)

    HomeSurfaceBox {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(vertical = prayerSized(10.dp, 20.dp)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = homeInnerPadding()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(prayerSized(94.dp, 128.dp)), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 7.dp.toPx()
                        val inset = Offset(stroke / 2, stroke / 2)
                        val arc = Size(size.width - stroke, size.height - stroke)

                        drawArc(palette.line, 0f, 360f, false, inset, arc, style = Stroke(stroke))
                        drawArc(
                            color = palette.accent,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = inset,
                            size = arc,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.remainingShort,
                            style = homeText((23 + 7 * prayerSizeFraction()).roundToInt(), 34, FontWeight.SemiBold, digits = true).ltrDigits(),
                            color = palette.ink,
                        )
                        Text(
                            text = stringResource(Res.string.homePrayerLeftShort),
                            style = homeText(13, 17),
                            color = palette.muted,
                        )
                    }
                }

                Spacer(Modifier.width(22.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = state.nextLabel,
                        style = homeText(28, 36, FontWeight.SemiBold),
                        color = palette.ink,
                    )
                    Text(
                        text = state.nextClock,
                        style = homeText(28, 36, digits = true).ltrDigits(),
                        color = palette.ink,
                    )
                    if (state.place.isNotBlank()) {
                        Text(
                            text = state.place,
                            style = homeText(15, 21),
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            PlainPrayerColumns(state, Modifier.padding(horizontal = 10.dp).padding(top = prayerSized(8.dp, 18.dp)))
        }
    }
}

// ---------------------------------------------------------------- 7. Zolaq

/** Bir sətir; toxunanda altı vaxt açılır. */
@Composable
private fun PrayerBar(state: HomePrayerState, onOpen: () -> Unit) {
    val palette = LocalHomePalette.current
    var open by rememberSaveable { mutableStateOf(false) }

    HomeSurfaceBox {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { open = !open }
                    .heightIn(min = 60.dp)
                    .padding(horizontal = homeInnerPadding(), vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.dr_icon_prayer_times),
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "${state.nextLabel} ${state.nextClock}",
                    style = homeText(17, 23, FontWeight.SemiBold, digits = true),
                    color = palette.ink,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = state.remaining,
                    style = homeText(15, 20, digits = true),
                    color = palette.muted,
                )
                HomeFoldArrow(open)
            }

            AnimatedVisibility(open) {
                PlainPrayerColumns(
                    state,
                    Modifier
                        .clickable(onClick = onOpen)
                        .padding(horizontal = 8.dp)
                        .padding(top = 2.dp, bottom = 16.dp),
                )
            }
        }
    }
}

/** Açılıb-yığılan sətrin oxu. */
@Composable
internal fun HomeFoldArrow(open: Boolean) {
    val angle by animateFloatAsState(if (open) 180f else 0f, tween(260))

    Icon(
        painter = painterResource(Res.drawable.dr_icon_chevron_down),
        contentDescription = null,
        tint = LocalHomePalette.current.muted,
        modifier = Modifier.size(20.dp).rotate(angle),
    )
}
