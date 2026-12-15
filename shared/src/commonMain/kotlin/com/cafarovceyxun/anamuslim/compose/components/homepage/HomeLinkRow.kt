package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_right
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** «Davamı var» oxu. Vektor `autoMirrored`-dir — RTL-də özü çevrilir, əl ilə döndərmə. */
@Composable
internal fun HomeChevron() {
    Icon(
        painter = painterResource(Res.drawable.dr_icon_chevron_right),
        contentDescription = null,
        tint = LocalHomePalette.current.muted,
        modifier = Modifier.size(20.dp),
    )
}

/** Siyahı sətri: nişan, başlıq, altında kiçik izah və ox. */
@Composable
internal fun HomeRow(
    icon: DrawableResource,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    /** Nişan rəngli kvadratda dursun — oxu sətirləri; bölmə keçidlərində nişan çılpaqdır. */
    boxedIcon: Boolean = false,
) {
    val palette = LocalHomePalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = if (subtitle != null) 68.dp else 56.dp)
            .padding(horizontal = homeInnerPadding(), vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (boxedIcon) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(homeCorner(10.dp).coerceAtMost(14.dp)))
                    .background(palette.soft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), null, Modifier.size(22.dp), tint = palette.accent)
            }
        } else {
            Icon(painterResource(icon), null, Modifier.size(22.dp), tint = palette.accent)
        }

        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = homeText(16, 21, FontWeight.Medium).ownDirection(),
                color = palette.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = homeText(14, 19),
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        HomeChevron()
    }
}

/**
 * Ana ekrandan başqa ekrana tək sətirlik keçid («Yadda saxlananlar», «Təkliflər», «Qiblə»).
 *
 * Ardıcıl gələn keçidlər bir kart kimi görünür: [joinsAbove]/[joinsBelow] həmin tərəfin künclərini
 * düz, boşluğunu isə sıfır edir. Bölmələr ayrı qalır — hərəsi öz yerinə sürüklənir və gizlədilir.
 */
@Composable
internal fun HomeLinkCard(
    icon: DrawableResource,
    title: String,
    onClick: () -> Unit,
    joinsAbove: Boolean = false,
    joinsBelow: Boolean = false,
) {
    if (isFlatHome()) {
        Column {
            HomeRow(icon, title, subtitle = null, onClick = onClick)
            HomeLine()
        }
        return
    }

    val corner = homeCorner()
    val top = if (joinsAbove) 0.dp else corner
    val bottom = if (joinsBelow) 0.dp else corner

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HOME_CARD_MARGIN)
            .padding(top = if (joinsAbove) 0.dp else 6.dp, bottom = if (joinsBelow) 0.dp else 6.dp)
            .clip(RoundedCornerShape(top, top, bottom, bottom))
            .background(LocalHomePalette.current.card),
    ) {
        HomeRow(icon, title, subtitle = null, onClick = onClick)
        if (joinsBelow) HomeLine()
    }
}
