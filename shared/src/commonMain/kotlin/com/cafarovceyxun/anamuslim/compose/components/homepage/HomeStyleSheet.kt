package com.cafarovceyxun.anamuslim.compose.components.homepage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.dialogs.BottomSheet
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.utils.preferences.optionsFor
import com.cafarovceyxun.anamuslim.compose.utils.preferences.styleOf
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val CARD_WIDTH = 232.dp
private val PAGE_WIDTH = 360.dp
private val CARD_MAX_HEIGHT = 250.dp

/**
 * Ana ekranın özündə bölmənin görünüşünü seçmək. Vərəq səhifəni qaraltmır: seçilən görünüş
 * arxadakı bölmədə dərhal görünür və vərəq açıq qalır ki, bir neçəsini sınamaq olsun.
 */
@Composable
internal fun HomeStyleSheet(
    section: HomeSection,
    appearance: HomeAppearance,
    onSelect: (HomeAppearance) -> Unit,
    onDismiss: () -> Unit,
) {
    val data = rememberHomePreviewData()
    val options = appearance.optionsFor(section)
    val chosen = options.indexOfFirst { it == appearance }.coerceAtLeast(0)

    AppColors {
        BottomSheet(
            isOpen = true,
            onDismiss = onDismiss,
            title = stringResource(section.titleRes()),
            scrimColor = Color.Transparent,
        ) {
            LazyRow(
                state = rememberLazyListState(chosen),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                items(options, key = { it.styleOf(section).key }) { option ->
                    StyleOption(
                        section = section,
                        option = option,
                        data = data,
                        selected = option == appearance,
                        onClick = { onSelect(option) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleOption(
    section: HomeSection,
    option: HomeAppearance,
    data: HomePreviewData,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val name = stringResource(option.styleOf(section).titleRes())
    val shape = RoundedCornerShape(16.dp)

    Box {
        Column(
            modifier = Modifier.width(CARD_WIDTH),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HomeTheme(option) {
                Box(
                    Modifier
                        .heightIn(max = CARD_MAX_HEIGHT)
                        .clip(shape)
                        .background(LocalHomePalette.current.page)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) LocalHomePalette.current.accent else LocalHomePalette.current.line,
                            shape = shape,
                        )
                        .padding(vertical = 6.dp)
                        .inert(),
                ) {
                    Box(Modifier.shrunk(PAGE_WIDTH, CARD_WIDTH)) {
                        HomeSectionPreview(section, option, data)
                    }
                }
            }
            Text(
                text = name,
                style = typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colorScheme.primary else colorScheme.onSurface.alpha(0.9f),
                maxLines = 1,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            )
        }
        // Nümunənin öz düymələri işləməsin: hara toxunulsa bu görünüş seçilir.
        Box(
            Modifier
                .matchParentSize()
                .clip(shape)
                .selectable(selected, role = Role.RadioButton, onClick = onClick)
                .semantics { contentDescription = name },
        )
    }
}

/** Məzmunu [from] enində qurur və [to] eninə sığışdırır — hündürlük də eyni nisbətdə kiçilir. */
private fun Modifier.shrunk(from: Dp, to: Dp): Modifier = clipToBounds().layout { measurable, _ ->
    val placeable = measurable.measure(Constraints.fixedWidth(from.roundToPx()))
    val scale = to / from

    layout(to.roundToPx(), (placeable.height * scale).roundToInt()) {
        placeable.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}
