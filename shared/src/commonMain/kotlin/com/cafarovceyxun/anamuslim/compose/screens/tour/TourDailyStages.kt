package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePrayerCell
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePrayerContent
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeTheme
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberHomePrayerState
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat
import com.cafarovceyxun.anamuslim.compose.components.qibla.QiblaCompassFace
import com.cafarovceyxun.anamuslim.compose.components.qibla.QiblaFaceState
import com.cafarovceyxun.anamuslim.compose.components.qibla.drawKaabaMark
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.ThemeUtils
import com.cafarovceyxun.anamuslim.compose.utils.appLanguages
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePrayerStyle
import com.cafarovceyxun.anamuslim.resources.*
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.utils.prayer.GeoPoint
import com.cafarovceyxun.anamuslim.utils.qibla.QiblaMath
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private val fade = fadeIn() togetherWith fadeOut()

/** Ana ekrandakı namaz kartı, günün vaxtları və bildiriş açarları. */
@Composable
internal fun TourStageState.PrayerStage() {
    val prayer = rememberHomePrayerState(preview = true) ?: return
    val day = touched(0)
    val notify = after(2)

    AnimatedContent(day, transitionSpec = { fade }) { opened ->
        if (!opened) {
            HomeTheme(HomeAppearance()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    HomePrayerContent(HomePrayerStyle.CARD, prayer) {}
                    Box(Modifier.size(1.dp).tourTarget("card"))
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.Center) {
                prayer.cells.forEachIndexed { index, cell ->
                    val on = (index == 0 && touched(1)) || (index == 4 && touched(2)) || index == 2
                    PrayerRow(cell) {
                        if (notify) {
                            Box(Modifier.tourTarget("bell$index")) {
                                Switch(checked = on, onCheckedChange = {}, modifier = Modifier.height(30.dp))
                            }
                        } else {
                            Text(
                                cell.clock,
                                style = typography.titleMedium,
                                fontWeight = if (cell.isNext) FontWeight.Bold else FontWeight.Medium,
                                color = if (cell.isNext) colorScheme.primary else colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerRow(cell: HomePrayerCell, trailing: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colorScheme.primary.alpha(if (cell.isNext) 0.1f else 0f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(PrayerUiFormat.iconOf(cell.prayer)), null, Modifier.size(24.dp), tint = colorScheme.primary)
        Text(cell.label, Modifier.weight(1f), style = typography.titleMedium, color = colorScheme.onSurface)
        trailing()
    }
}

/** Qiblə: dönən kompas, sonra xəritədəki xətt. */
@Composable
internal fun TourStageState.QiblaStage() {
    val onMap = touched(0)

    Column(Modifier.fillMaxSize()) {
        StageBar {
            listOf(Res.string.qiblaModeCompass to !onMap, Res.string.qiblaModeMap to onMap).forEachIndexed { index, (label, on) ->
                Text(
                    stringResource(label),
                    Modifier
                        .then(if (index == 1) Modifier.tourTarget("map") else Modifier)
                        .clip(CircleShape)
                        .background(if (on) colorScheme.primary else colorScheme.surfaceContainer)
                        .padding(horizontal = 22.dp, vertical = 9.dp),
                    style = typography.labelLarge,
                    color = if (on) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                )
            }
        }
        Crossfade(onMap) { map -> if (map) QiblaMap() else QiblaCompass() }
    }
}

/** Nümunənin yeri — Bakı; istifadəçinin öz yeri burada işlədilmir. */
private val DEMO_POINT = GeoPoint(latitude = 40.4093, longitude = 49.8671)

@Composable
private fun TourStageState.QiblaCompass() {
    val bearing = remember { QiblaMath.bearingToKaaba(DEMO_POINT) }
    val turn = TourTimeline.ease(
        TourTimeline.fraction(clock.timeMs, COMPASS_TURN_FROM_MS, clock.timeline.startOf(1) + COMPASS_TURN_TAIL_MS),
    )
    val delta = COMPASS_START_DEG * (1.0 - turn)

    // Kompasın üzü bütöv ekran üçündür. Səhnəyə dairənin özü sığır, altındakı rəqəmlər və düymə kənarda qalır.
    Box(Modifier.fillMaxSize().clipToBounds()) {
        Box(
            Modifier
                .wrapContentSize(Alignment.TopCenter, unbounded = true)
                .align(Alignment.TopCenter)
                .offset(y = COMPASS_LIFT)
                .size(COMPASS_SCREEN_WIDTH, COMPASS_SCREEN_HEIGHT),
        ) {
            QiblaCompassFace(
                state = QiblaFaceState(
                    placeName = "",
                    trueHeadingDeg = QiblaMath.normalizeDegrees(bearing - delta),
                    qiblaBearingDeg = bearing,
                    deltaDeg = delta,
                    isAligned = abs(delta) < 3.0,
                    accuracyDeg = null,
                    declinationDeg = null,
                    sunAzimuthDeg = null,
                    distanceMeters = QiblaMath.distanceToKaabaMeters(DEMO_POINT),
                    elevationMeters = null,
                ),
                notice = null,
                isHeld = false,
                onHeldChange = {},
            )
        }
    }
}

private val COMPASS_SCREEN_WIDTH = 345.dp
private val COMPASS_SCREEN_HEIGHT = 485.dp
private val COMPASS_LIFT = (-30).dp
private const val COMPASS_START_DEG = 115.0
private const val COMPASS_TURN_FROM_MS = 700
private const val COMPASS_TURN_TAIL_MS = 700

@Composable
private fun TourStageState.QiblaMap() {
    val ground = colorScheme.surfaceContainerLow
    val road = colorScheme.outlineVariant.alpha(0.55f)
    val house = colorScheme.onSurface.alpha(0.12f)
    val home = colorScheme.primary.alpha(0.35f)
    val line = colorScheme.primary
    val ink = colorScheme.onSurface
    val bearing = remember { QiblaMath.bearingToKaaba(DEMO_POINT).toFloat() }

    Canvas(Modifier.fillMaxSize().clipToBounds().background(ground)) {
        val here = Offset(size.width * 0.62f, size.height * 0.26f)

        rotate(-12f) {
            listOf(0.02f, 0.46f, 0.9f).forEach { at ->
                drawLine(road, Offset(-size.width, size.height * at), Offset(size.width * 2, size.height * at), 16.dp.toPx())
            }
            listOf(0.18f, 0.8f).forEach { at ->
                drawLine(road, Offset(size.width * at, -size.height), Offset(size.width * at, size.height * 2), 12.dp.toPx())
            }
            for (row in 0..1) for (column in 0..2) {
                val corner = Offset(size.width * (0.24f + column * 0.19f), size.height * (0.12f + row * 0.44f))
                drawRoundRect(house, corner, Size(size.width * 0.14f, size.height * 0.2f), CornerRadius(5.dp.toPx()))
            }
        }
        drawCircle(home, 30.dp.toPx(), here)

        // Xəritədə şimal yuxarıdır, xətt də həqiqi azimutla çəkilir.
        val grown = TourTimeline.ease(during(2, 1400, 3400))
        rotate(bearing, here) {
            val end = here - Offset(0f, 215.dp.toPx())
            drawLine(
                line,
                here,
                lerp(here, end, grown),
                4.dp.toPx(),
                StrokeCap.Round,
                PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 9.dp.toPx())),
            )
            if (grown > 0.96f) rotate(-bearing, end) { drawKaabaMark(end, 12.dp.toPx(), ink) }
        }
        drawCircle(ground, 10.dp.toPx(), here)
        drawCircle(line, 7.dp.toPx(), here)
    }
}

private class HomeCard(val icon: DrawableResource, val title: String)

@Composable
private fun homeCards(): List<HomeCard> = listOf(
    HomeCard(Res.drawable.dr_icon_prayer_times, stringResource(Res.string.prayerTimesTitle)),
    HomeCard(Res.drawable.dr_icon_read_quran, stringResource(Res.string.strTitleReadHistory)),
    HomeCard(Res.drawable.dr_logo_dua, stringResource(Res.string.duaSectionTitle)),
    HomeCard(Res.drawable.ic_bookmark_added, stringResource(Res.string.strTitleBookmarks)),
)

/** Ana ekranın düzəni: sürüklə, görünüşünü seç, gizlət. */
@Composable
internal fun TourStageState.HomeStage() {
    val cards = homeCards()

    AnimatedContent(after(2), transitionSpec = { fade }) { settings ->
        if (settings) HomeSettingsPage(cards) else HomeSectionsPage(cards)
    }
}

@Composable
private fun TourStageState.HomeSectionsPage(cards: List<HomeCard>) {
    val lifted = held(0)
    val dropped = after(0, 3850)
    // Sürüklənən kart qonşunun yarısını keçəndə qonşu onun yerinə düşür.
    val passed by remember(this) {
        derivedStateOf { drag(0).let { if (it > 0.75f) 2 else if (it > 0.25f) 1 else 0 } }
    }
    val choosing = touched(1) && !touched(2)
    val changed = touched(2)

    Box(Modifier.fillMaxSize()) {
        cards.forEachIndexed { index, card ->
            val dragged = index == DRAGGED_CARD
            val slot = when {
                dragged -> 0
                index < DRAGGED_CARD && passed >= DRAGGED_CARD - index -> index + 1
                else -> index
            }
            val settled by animateDpAsState(SLOT_STEP * slot)
            val scale by animateFloatAsState(if (dragged && lifted) 1.03f else 1f)

            Box(
                Modifier
                    .offset {
                        val y = if (dragged) (SLOT_STEP * DRAGGED_CARD * (1f - drag(0))).roundToPx() else settled.roundToPx()
                        IntOffset(0, SLOT_TOP.roundToPx() + y)
                    }
                    .zIndex(if (dragged && !dropped) 1f else 0f)
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(SLOT_HEIGHT)
                    .shadow(if (dragged && lifted) 14.dp * (scale - 1f) / 0.03f else 0.dp, SlotShape)
                    .clip(SlotShape),
            ) {
                SectionCard(card, bold = index == 0 && changed)

                if (index == 0) {
                    ChangeOverlay(choosing)
                }
            }
        }

        StageSheet(changed) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) { index ->
                    val chosen = index == 1
                    Box(
                        Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (chosen) colorScheme.primary else colorScheme.onSurface.alpha(0.06f))
                            .padding(12.dp),
                        contentAlignment = if (index == 2) Alignment.Center else Alignment.CenterStart,
                    ) {
                        TextBars(
                            0.9f - index * 0.15f, 0.5f,
                            color = if (chosen) colorScheme.onPrimary.alpha(0.6f) else null,
                        )
                    }
                }
            }
        }

        // Barmağın ünvanları: kartların özü hərəkət edir, yuvalar isə yerindədir.
        repeat(cards.size) { slot ->
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = SLOT_TOP + SLOT_STEP * slot + SLOT_HEIGHT / 2)
                    .size(1.dp)
                    .tourTarget("slot$slot"),
            )
        }
    }
}

@Composable
private fun SectionCard(card: HomeCard, bold: Boolean) {
    val ground = if (bold) colorScheme.primary else colorScheme.surface
    val ink = if (bold) colorScheme.onPrimary else colorScheme.onSurface
    Row(
        Modifier
            .fillMaxSize()
            .background(ground)
            .border(1.dp, colorScheme.outlineVariant.alpha(if (bold) 0f else 0.7f), SlotShape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(painterResource(card.icon), null, Modifier.size(26.dp), tint = if (bold) ink else colorScheme.primary)
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(card.title, style = typography.titleSmall, color = ink, maxLines = 1)
            TextBar(if (bold) 0.8f else 0.5f, color = ink.alpha(if (bold) 0.45f else 0.13f))
        }
    }
}

/** Ana ekranda uzun basandan sonra çıxan örtük və «Dəyişdir» düyməsi. */
@Composable
private fun ChangeOverlay(visible: Boolean) {
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(colorScheme.scrim.alpha(0.45f))
                .border(2.dp, colorScheme.primary, SlotShape),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(painterResource(Res.drawable.dr_icon_edit), null, Modifier.size(18.dp), tint = ChangeInk)
                Text(
                    stringResource(Res.string.homeSectionChange),
                    style = typography.titleSmall,
                    color = ChangeInk,
                )
            }
        }
    }
}

@Composable
private fun TourStageState.HomeSettingsPage(cards: List<HomeCard>) {
    val hidden = touched(3)
    Column(Modifier.fillMaxSize()) {
        StageBar {
            Text(stringResource(Res.string.strTitleHomeLayout), style = typography.titleMedium, color = colorScheme.onSurface)
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            cards.forEachIndexed { index, card ->
                val last = index == cards.lastIndex
                val shown by animateFloatAsState(if (last && hidden) 0.4f else 1f)
                Row(
                    Modifier.fillMaxWidth().height(72.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(painterResource(card.icon), null, Modifier.size(24.dp), tint = colorScheme.primary.alpha(shown))
                    Text(
                        card.title,
                        Modifier.weight(1f),
                        style = typography.titleSmall,
                        color = colorScheme.onSurface.alpha(shown),
                    )
                    Box(if (last) Modifier.tourTarget("hide") else Modifier) {
                        Switch(checked = !(last && hidden), onCheckedChange = {})
                    }
                }
            }
        }
    }
}

/** Ana ekrandakı düymə də hər mövzuda ağdır (`SectionChangeOverlay`). */
private val ChangeInk = Color(0xFF14201B)

private const val DRAGGED_CARD = 2
private val SLOT_TOP = 22.dp
private val SLOT_HEIGHT = 76.dp
private val SLOT_STEP = 87.dp
private val SlotShape = RoundedCornerShape(18.dp)

/** Telefonun öz ekranı: vidcetlər bir-bir yerinə oturur. */
@Composable
internal fun TourStageState.WidgetsStage() {
    val prayer = rememberHomePrayerState(preview = true)
    val sky = Brush.verticalGradient(listOf(colorScheme.primary.alpha(0.55f), colorScheme.tertiary.alpha(0.3f)))

    Column(
        Modifier.fillMaxSize().background(sky).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Dropped(after(0, 700)) {
            WidgetCard {
                Column(Modifier.weight(1f)) {
                    Text(prayer?.nextLabel.orEmpty(), style = typography.titleSmall, color = colorScheme.primary)
                    Text(
                        prayer?.nextClock.orEmpty(),
                        style = typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                }
                Icon(
                    painterResource(Res.drawable.dr_icon_prayer_times),
                    null,
                    Modifier.size(40.dp),
                    tint = colorScheme.primary.alpha(0.6f),
                )
            }
        }

        Dropped(after(0, 2300)) {
            WidgetCard {
                Text(
                    stringResource(Res.string.recitationPlayer),
                    Modifier.weight(1f),
                    style = typography.titleSmall,
                    color = colorScheme.onSurface,
                )
                StageIcon(Res.drawable.ic_skip_back)
                StageIcon(Res.drawable.ic_play, on = true, size = 26.dp)
                StageIcon(Res.drawable.ic_skip_forward)
            }
        }

        // İkinci addımda boş yerə yeni vidcet düşür.
        Box(Modifier.fillMaxWidth().height(80.dp)) {
            val edge = colorScheme.onSurface.alpha(if (after(1, 1300)) 0f else 0.35f)
            Canvas(Modifier.fillMaxSize()) {
                drawRoundRect(
                    edge,
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))),
                )
            }
            Dropped(after(1, 1300)) {
                WidgetCard {
                    Text(
                        stringResource(Res.string.homePrayerSky),
                        Modifier.weight(1f),
                        style = typography.titleSmall,
                        color = colorScheme.onSurface,
                    )
                    Icon(
                        painterResource(Res.drawable.dr_icon_lunar),
                        null,
                        Modifier.size(34.dp),
                        tint = colorScheme.primary,
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            repeat(4) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(colorScheme.surface.alpha(0.45f)))
            }
        }
    }
}

@Composable
private fun Dropped(visible: Boolean, content: @Composable () -> Unit) {
    // Yer əvvəlcədən tutulur: vidcet düşəndə altdakılar tullanmasın.
    Box(Modifier.fillMaxWidth().height(80.dp)) {
        AnimatedVisibility(
            visible,
            enter = fadeIn() + scaleIn(initialScale = 1.18f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
        ) { content() }
    }
}

@Composable
private fun WidgetCard(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(colorScheme.surface)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Mövzular, mətn ölçüsü və dillər. */
@Composable
internal fun TourStageState.LookStage() {
    val step = clock.step

    AnimatedContent(step, transitionSpec = { fade }) { shown ->
        when (shown) {
            0 -> ThemesPage()
            1 -> TextSizePage()
            else -> LanguagesPage()
        }
    }
}

@Composable
private fun TourStageState.ThemesPage() {
    val index by remember(this) { derivedStateOf { (during(0, 0, 5200) * looks.size).toInt().coerceAtMost(looks.lastIndex) } }

    Crossfade(index) { at ->
        val (palette, dark) = looks[at]
        val scheme = remember(at) { ThemeUtils.paletteColorScheme(palette, dark) }
        MaterialTheme(colorScheme = scheme, typography = typography) {
            Column(
                Modifier.fillMaxSize().background(colorScheme.background).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
            ) {
                StageCard(active = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StageIcon(Res.drawable.ic_play, on = true)
                        StageIcon(Res.drawable.ic_bookmark_added, on = true)
                        Box(Modifier.weight(1f))
                        StageBadge("1:1")
                    }
                    QuranLine(verseText(0))
                    TextBars(0.9f, 0.5f)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f).height(48.dp).clip(CircleShape).background(colorScheme.primary))
                    Box(Modifier.weight(1f).height(48.dp).clip(CircleShape).background(colorScheme.primaryContainer))
                }
            }
        }
    }
}

private val looks: List<Pair<String, Boolean>> = listOf(
    ThemeUtils.THEME_COLOR_DEFAULT to false,
    ThemeUtils.THEME_COLOR_DEFAULT to true,
    ThemeUtils.THEME_COLOR_BLUE to false,
    ThemeUtils.THEME_COLOR_VIOLET to true,
    ThemeUtils.THEME_COLOR_YELLOW to false,
)

@Composable
private fun TourStageState.TextSizePage() {
    val size by remember(this) { derivedStateOf { 15f + 8f * drag(0) } }
    val percent by remember(this) { derivedStateOf { 100 + (drag(0) * 8).toInt() * 5 } }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
    ) {
        Column(Modifier.fillMaxWidth().height(170.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            homeCards().take(3).forEach { card ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(painterResource(card.icon), null, Modifier.size(24.dp), tint = colorScheme.primary)
                    Text(
                        card.title,
                        style = typography.bodyLarge.copy(fontSize = size.sp, lineHeight = (size * 1.35f).sp),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
        Text(
            "${stringResource(Res.string.strTitleAppTextSize)} · $percent%",
            style = typography.labelLarge,
            color = colorScheme.onSurfaceVariant,
        )
        Box(Modifier.fillMaxWidth().height(36.dp), contentAlignment = Alignment.CenterStart) {
            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(colorScheme.primary.alpha(0.2f)))
            Box(
                Modifier
                    .offset(x = SLIDER_FROM + (SLIDER_TO - SLIDER_FROM) * drag(0) - 13.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary),
            )
            Box(Modifier.offset(x = SLIDER_FROM).size(1.dp).tourTarget("small"))
            Box(Modifier.offset(x = SLIDER_TO).size(1.dp).tourTarget("large"))
        }
    }
}

private val SLIDER_FROM = 156.dp
private val SLIDER_TO = 270.dp

@Composable
private fun TourStageState.LanguagesPage() {
    val names = remember { appLanguages.mapNotNull { it.endonym } }
    val chosen by remember(this) {
        derivedStateOf { (during(2, 300, 4400) * names.size).toInt().coerceAtMost(names.lastIndex) }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        names.forEachIndexed { index, name ->
            val on = index == chosen
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (on) colorScheme.primary else colorScheme.surfaceContainerLow)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    name,
                    Modifier.weight(1f),
                    style = typography.titleMedium,
                    color = if (on) colorScheme.onPrimary else colorScheme.onSurface,
                )
                if (on) Icon(painterResource(Res.drawable.dr_icon_check), null, Modifier.size(20.dp), tint = colorScheme.onPrimary)
            }
        }
    }
}

/** Yükləmələr, sonra faylın köhnə telefondan yenisinə keçməsi. */
@Composable
internal fun TourStageState.OfflineStage() {
    AnimatedContent(after(2), transitionSpec = { fade }) { backup ->
        if (backup) BackupPage() else DownloadsPage()
    }
}

@Composable
private fun TourStageState.DownloadsPage() {
    val rows = listOf(
        Res.drawable.dr_icon_translations to Res.string.labelTranslation,
        Res.drawable.ic_book_copy to Res.string.strTitleHadith,
        Res.drawable.ic_volume_up to Res.string.downloadRecitations,
    )
    val cleaning = after(1)
    val cleaned = touched(0)

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
        rows.forEachIndexed { index, (icon, label) ->
            val removable = cleaning && index == rows.lastIndex
            val from = 500 + index * 900
            val ready = after(0, from + 1500)
            StageCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(painterResource(icon), null, Modifier.size(26.dp), tint = colorScheme.primary)
                    Text(stringResource(label), Modifier.weight(1f), style = typography.titleSmall, color = colorScheme.onSurface)
                    Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                        if (removable) {
                            StageIcon(
                                if (cleaned) Res.drawable.dr_icon_download else Res.drawable.dr_icon_delete,
                                Modifier.tourTarget("clean"),
                                on = !cleaned,
                            )
                        } else if (ready) {
                            Icon(painterResource(Res.drawable.dr_icon_check_circle), null, Modifier.size(30.dp), tint = colorScheme.primary)
                        } else {
                            CircularProgressIndicator(
                                progress = { during(0, from, from + 1500) },
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 4.dp,
                                trackColor = colorScheme.primary.alpha(0.15f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TourStageState.BackupPage() {
    val exported = touched(1)
    val arrived = after(3, 2600)

    Box(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 34.dp)) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween) {
            DemoPhone(filled = true) {
                StageIcon(
                    Res.drawable.icon_import_export,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).tourTarget("export"),
                    on = true,
                    pressed = held(1),
                )
            }
            DemoPhone(filled = arrived) {}
        }

        // Fayl əvvəl köhnə telefonun üstünə qalxır, sonra yenisinə keçir.
        val lifted by animateFloatAsState(if (exported) 1f else 0f)
        Box(
            Modifier
                .offset {
                    val travel = TourTimeline.ease(during(3, 700, 2400))
                    val x = (FILE_FROM + (FILE_TO - FILE_FROM) * travel).roundToPx()
                    IntOffset(x, (118.dp + 70.dp * (1f - lifted)).roundToPx())
                }
                .size(68.dp, 84.dp)
                .then(if (exported && !arrived) Modifier.shadow(10.dp, FileShape) else Modifier)
                .clip(FileShape)
                .background(colorScheme.primary.alpha(if (arrived) 0f else lifted)),
            contentAlignment = Alignment.Center,
        ) {
            if (exported && !arrived) {
                Icon(painterResource(Res.drawable.ic_bookmarks), null, Modifier.size(32.dp), tint = colorScheme.onPrimary)
            }
        }
    }
}

/** İki telefonun və aralarındakı faylın yeri, səhnənin 308dp-lik iç enində. */
private val FILE_FROM = 32.dp
private val FILE_TO = 208.dp
private val FileShape = RoundedCornerShape(14.dp)

@Composable
private fun DemoPhone(filled: Boolean, content: @Composable BoxScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    val shown by animateFloatAsState(if (filled) 1f else 0.25f)
    Box(
        Modifier
            .width(132.dp)
            .fillMaxHeight()
            .clip(shape)
            .background(colorScheme.surface)
            .border(3.dp, colorScheme.onSurface.alpha(0.55f), shape)
            .padding(14.dp),
    ) {
        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(Res.drawable.ic_bookmark_added, Res.drawable.dr_icon_edit, Res.drawable.dr_icon_settings).forEach { icon ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(icon), null, Modifier.size(18.dp), tint = colorScheme.primary.alpha(shown))
                    TextBar(0.85f, color = colorScheme.onSurface.alpha(0.2f * shown))
                }
            }
        }
        content()
    }
}
