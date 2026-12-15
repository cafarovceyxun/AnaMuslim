package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.prayer.PrayerUiFormat.ltrDigits
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.homePrayerLeft
import com.cafarovceyxun.anamuslim.utils.prayer.Prayer
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Həcmli səhnələrin ortaq çərçivəsi. Səhnə kartın bütün enini tutur, altında altı vaxtın sətri durur:
 * çəkiliş nə qədər bəzəkli olsa da, vaxtlar həmişə eyni yerdə və mətn kimi oxunur.
 */
@Composable
internal fun SceneCard(
    state: HomePrayerState,
    background: Brush,
    onOpen: () -> Unit,
    /** Vaxtlar sətrinin altı; səhnənin yeri varsa onun davamı olsun. */
    footer: Color = Color.Transparent,
    scene: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalHomePalette.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HOME_CARD_MARGIN, vertical = 6.dp)
            .clip(homeShape(20.dp))
            .background(background)
            .clickable(onClick = onOpen),
    ) {
        Column {
            Box(Modifier.fillMaxWidth(), content = scene)
            PrayerColumns(
                state = state,
                modifier = Modifier
                    .background(footer)
                    .background(Color.Black.copy(alpha = 0.34f))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) { cell ->
                PrayerCellText(
                    cell = cell,
                    reserveCommon = state.hasCommonNames,
                    name = if (cell.isNext) palette.onMark else Color.White,
                    clock = if (cell.isNext) palette.onMark else Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(homeCorner(10.dp).coerceAtMost(14.dp)))
                        .then(if (cell.isNext) Modifier.background(palette.mark) else Modifier)
                        .padding(vertical = 6.dp),
                )
            }
        }
    }
}

/** Səhnənin hündürlüyü: altdakı vaxt sətri ilə birlikdə kart geri sayım dairəsindən uca olmur. */
@Composable
internal fun sceneHeight(): Dp = prayerSized(smallest = 92.dp, largest = 158.dp)

/** Səhnənin solundakı yazı: növbəti vaxt, saat, qalan müddət və yer çatanda şəhər. */
@Composable
internal fun BoxScope.SceneText(state: HomePrayerState, width: Dp) {
    val size = prayerSizeFraction()

    Column(
        Modifier
            .align(AbsoluteAlignment.CenterLeft)
            .padding(start = 16.dp)
            .width(width),
    ) {
        Text(
            text = state.nextLabel,
            style = homeText(14, 18, FontWeight.Medium),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = state.nextClock,
            style = homeText(
                size = (27 + 9 * size).roundToInt(),
                line = (31 + 10 * size).roundToInt(),
                weight = FontWeight.SemiBold,
                digits = true,
            ).ltrDigits(),
            color = Color.White,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = stringResource(Res.string.homePrayerLeft, state.remaining),
            style = homeText(13, 17, FontWeight.SemiBold, digits = true),
            color = Color.White,
            maxLines = 2,
            modifier = Modifier.padding(top = (4 * size).dp),
        )
        if (state.place.isNotBlank() && size > 0.35f) {
            Text(
                text = state.place,
                style = homeText(12, 16),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Səhnənin hazırkı səması — standart görünüşlə eyni rənglər. */
@Composable
internal fun sceneSky(state: HomePrayerState): List<Color> {
    val sunrise = state.cells.firstOrNull { it.prayer == Prayer.SUNRISE }?.atMillis ?: state.now
    val sunset = state.cells.firstOrNull { it.prayer == Prayer.MAGHRIB }?.atMillis ?: (state.now + 1)
    val phase = skyPhase(
        state.cells.getOrNull(state.currentIndex)?.prayer,
        sunTurn(state.now, sunrise, sunset),
    )
    return skyColors(phase, LocalHomePalette.current.hero)
}

/**
 * Səhnənin işığı, günəşin həqiqi hündürlüyündən: [day] gündüz payı, [warm] üfüqə yaxın qızartı,
 * [side] işığın gəldiyi tərəf (−1 məşriq solda, +1 məğrib sağda).
 */
internal class SceneLight(altitudeDeg: Float, val side: Float) {
    val day: Float = smoothStep(-9f, 7f, altitudeDeg)
    val warm: Float = day * (1f - smoothStep(6f, 22f, altitudeDeg))

    /** [color]-un bu işıqda görünüşü: gecə göyümtül və sönük, üfüqdə isti. */
    fun on(color: Color, brightness: Float = 1f): Color {
        val night = lerp(color, Color(0xFF1C2650), 0.74f)
        val sunny = lerp(color, Color(0xFFF0A268), warm * 0.42f)
        return lerp(Color.Black, lerp(night, sunny, day), brightness.coerceIn(0f, 1f))
    }
}
