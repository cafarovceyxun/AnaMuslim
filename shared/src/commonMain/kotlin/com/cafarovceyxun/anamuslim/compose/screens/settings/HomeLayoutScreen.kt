package com.cafarovceyxun.anamuslim.compose.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.common.AppBar
import com.cafarovceyxun.anamuslim.compose.components.common.FullScreenSurface
import com.cafarovceyxun.anamuslim.compose.components.common.IconButton
import com.cafarovceyxun.anamuslim.compose.components.common.readableWidthInset
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePresetPreview
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomePreviewData
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeSectionPreview
import com.cafarovceyxun.anamuslim.compose.components.homepage.HomeTheme
import com.cafarovceyxun.anamuslim.compose.components.homepage.LocalHomePalette
import com.cafarovceyxun.anamuslim.compose.components.homepage.inert
import com.cafarovceyxun.anamuslim.compose.components.homepage.rememberHomePreviewData
import com.cafarovceyxun.anamuslim.compose.components.homepage.titleRes
import com.cafarovceyxun.anamuslim.compose.components.mainBottomNavigationOuterHeight
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeAppearance
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeColors
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeCorners
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreferences
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomePreset
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSection
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSectionState
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeStyle
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HomeSurface
import com.cafarovceyxun.anamuslim.compose.utils.preferences.optionsFor
import com.cafarovceyxun.anamuslim.compose.utils.preferences.styleOf
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_down
import com.cafarovceyxun.anamuslim.resources.homeColorsTitle
import com.cafarovceyxun.anamuslim.resources.homeCornersTitle
import com.cafarovceyxun.anamuslim.resources.homeLayoutHint
import com.cafarovceyxun.anamuslim.resources.homeLayoutMoveDown
import com.cafarovceyxun.anamuslim.resources.homeLayoutMoveUp
import com.cafarovceyxun.anamuslim.resources.homeLayoutReset
import com.cafarovceyxun.anamuslim.resources.homePrayerSize
import com.cafarovceyxun.anamuslim.resources.homePresetStandard
import com.cafarovceyxun.anamuslim.resources.homePresetsTitle
import com.cafarovceyxun.anamuslim.resources.homeSectionsTitle
import com.cafarovceyxun.anamuslim.resources.homeSurfaceTitle
import com.cafarovceyxun.anamuslim.resources.strTitleHomeLayout
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Ana ekranın görünüşü və düzəni: hazır görünüşlər, rənglər, hər bölmənin öz görünüşü, sırası və
 * gizlədilməsi. Bütün nümunələr ana ekrandakı kodun özüdür ([HomeSectionPreview]).
 *
 * Burada **yuxarı/aşağı düymələri** var, sürüklə-burax yox: sürükləmə sürüşən siyahı ilə jest
 * münaqişəsinə düşür və əlçatanlıq üçün onsuz da düymə lazımdır. Sürükləmək istəyən istifadəçi
 * onu **ana ekranın özündə** edir (`HomeReorderState`) — orada bölmələr tam ölçüsündədir və tutmaq
 * asandır; bu ekran isə gizlədilmiş bölmələri geri qaytarmağın yeganə yeridir, ona görə qalır.
 *
 * Vəziyyət birbaşa [HomePreferences]-dən oxunur və hər dəyişiklikdə oraya yazılır — yerli nüsxə
 * saxlasaydıq ekran bağlananda «yadda saxla» addımı lazım olardı, ana ekran isə eyni axını
 * müşahidə etdiyi üçün dəyişiklik onsuz da dərhal görünür.
 */
@Composable
fun HomeLayoutScreen() {
    val scope = rememberCoroutineScope()
    val layout = HomePreferences.observeLayout()
    val appearance = HomePreferences.observeAppearance()
    val preview = rememberHomePreviewData()
    var editing by rememberSaveable { mutableStateOf<String?>(null) }

    fun update(changed: HomeAppearance) {
        scope.launch { HomePreferences.setAppearance(changed) }
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppBar(
                title = stringResource(Res.string.strTitleHomeLayout),
                actions = {
                    TextButton(onClick = { scope.launch { HomePreferences.reset() } }) {
                        Text(stringResource(Res.string.homeLayoutReset))
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                // Geniş ekranda siyahı bütün enə yayılmasın — ayarların qalan ekranları ilə eyni.
                start = readableWidthInset(),
                end = readableWidthInset(),
                top = paddingValues.calculateTopPadding(),
                bottom = paddingValues.calculateBottomPadding() + mainBottomNavigationOuterHeight() + 16.dp,
            ),
        ) {
            item {
                GroupTitle(Res.string.homePresetsTitle)
                PresetRow(
                    selected = HomePreset.matching(appearance),
                    data = preview,
                    onSelect = { scope.launch { HomePreferences.applyPreset(it) } },
                )
            }

            item {
                GroupTitle(Res.string.homeColorsTitle)
                ColorRow(appearance) { update(appearance.copy(colors = it)) }
            }

            item {
                GroupTitle(Res.string.homeSurfaceTitle)
                ChoiceChips(HomeSurface.entries, appearance.surface) {
                    update(appearance.copy(surface = it))
                }
            }

            item {
                GroupTitle(Res.string.homeCornersTitle)
                ChoiceChips(HomeCorners.entries, appearance.corners) {
                    update(appearance.copy(corners = it))
                }
            }

            item {
                GroupTitle(Res.string.homeSectionsTitle)
                Text(
                    text = stringResource(Res.string.homeLayoutHint),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
                )
            }

            items(layout, key = { it.section.key }) { state ->
                val index = layout.indexOfFirst { it.section == state.section }

                SectionRow(
                    title = stringResource(state.section.titleRes()),
                    style = stringResource(appearance.styleOf(state.section).titleRes()),
                    visible = state.visible,
                    canMoveUp = index > 0,
                    canMoveDown = index < layout.lastIndex,
                    onClick = { editing = state.section.key },
                    onMoveUp = { scope.launch { HomePreferences.setLayout(layout.moved(index, -1)) } },
                    onMoveDown = { scope.launch { HomePreferences.setLayout(layout.moved(index, 1)) } },
                    onVisibleChange = { visible ->
                        scope.launch {
                            HomePreferences.setLayout(
                                layout.mapIndexed { i, item ->
                                    if (i == index) item.copy(visible = visible) else item
                                }
                            )
                        }
                    },
                )
            }
        }
    }

    editing?.let(HomeSection::fromKey)?.let { section ->
        FullScreenSurface(onDismiss = { editing = null }) {
            SectionStyleScreen(
                section = section,
                appearance = appearance,
                data = preview,
                onSelect = ::update,
                onBack = { editing = null },
            )
        }
    }
}

/** Bir bölmənin bütün görünüşləri alt-alta, həqiqi ölçüdə və seçilmiş rənglərdə. */
@Composable
private fun SectionStyleScreen(
    section: HomeSection,
    appearance: HomeAppearance,
    data: HomePreviewData,
    onSelect: (HomeAppearance) -> Unit,
    onBack: () -> Unit,
) {
    val options = appearance.optionsFor(section)
    val listState = rememberLazyListState(options.indexOf(appearance).coerceAtLeast(0))

    Scaffold(
        containerColor = colorScheme.background,
        topBar = { AppBar(title = stringResource(section.titleRes()), onBack = onBack) },
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = readableWidthInset() + 12.dp,
                end = readableWidthInset() + 12.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                bottom = paddingValues.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (section == HomeSection.PRAYER && appearance.prayer.resizable) {
                item(key = "size") {
                    PrayerSizeSlider(appearance.prayerSize) { onSelect(appearance.copy(prayerSize = it)) }
                }
            }

            items(options, key = { it.styleOf(section).key }) { option ->
                val selected = option == appearance
                val name = stringResource(option.styleOf(section).titleRes())
                val shape = RoundedCornerShape(18.dp)

                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colorScheme.surface)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.5f),
                            shape = shape,
                        ),
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = name,
                                style = typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            RadioButton(selected = selected, onClick = null)
                        }

                        HomeTheme(option) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .background(LocalHomePalette.current.page)
                                    .padding(vertical = 8.dp)
                                    .inert(),
                            ) {
                                HomeSectionPreview(section, option, data)
                            }
                        }
                    }

                    // Nümunənin öz düymələri işləməsin: hara toxunulsa bu görünüş seçilir.
                    Box(
                        Modifier
                            .matchParentSize()
                            .selectable(selected, role = Role.RadioButton) { onSelect(option) }
                            .semantics { contentDescription = name },
                    )
                }
            }
        }
    }
}

/** Kartın hündürlüyü; ana ekranda eyni dəyər bölmənin alt kənarındakı tutacaqla dəyişir. */
@Composable
private fun PrayerSizeSlider(size: Int, onChange: (Int) -> Unit) {
    var value by remember(size) { mutableFloatStateOf(size.toFloat()) }
    val label = stringResource(Res.string.homePrayerSize)

    Column(Modifier.padding(horizontal = 8.dp)) {
        Text(label, style = typography.titleSmall, color = colorScheme.onSurface)
        Slider(
            value = value,
            onValueChange = { value = it },
            // Yalnız buraxılanda yazılır: hər kadrda DataStore yazısı növbəni doldurur.
            onValueChangeFinished = { onChange(value.roundToInt()) },
            valueRange = 0f..HomeAppearance.PRAYER_SIZE_MAX.toFloat(),
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

@Composable
private fun GroupTitle(title: StringResource) {
    Text(
        text = stringResource(title),
        style = typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = colorScheme.onSurface,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
    )
}

/** Yeddi hazır görünüş — hər biri bütöv ana ekranın kiçik nüsxəsi ilə. */
@Composable
private fun PresetRow(
    selected: HomePreset?,
    data: HomePreviewData,
    onSelect: (HomePreset) -> Unit,
) {
    val listState = rememberLazyListState(((selected?.ordinal ?: 0) - 1).coerceAtLeast(0))

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(HomePreset.entries, key = { _, preset -> preset.name }) { index, preset ->
            val isSelected = preset == selected
            val shape = RoundedCornerShape(16.dp)

            Column(
                // Nümunənin düymələri işləmir: örtük hər toxunuşu tutub bu görünüşü seçir.
                modifier = Modifier
                    .clip(shape)
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(preset) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    HomePresetPreview(
                        preset = preset,
                        data = data,
                        width = 136.dp,
                        height = 252.dp,
                        modifier = Modifier
                            .clip(shape)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant.alpha(0.6f),
                                shape = shape,
                            ),
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .pointerInput(preset) { detectTapGestures { onSelect(preset) } },
                    )
                }
                Text(
                    text = "${index + 1}. ${stringResource(preset.titleRes())}",
                    style = typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = if (preset == HomePreset.DEFAULT) stringResource(Res.string.homePresetStandard) else "",
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
    }
}

/** Rəng dəstləri: hər nümunədə səhifə, dolu səth və vurğu rəngi görünür. */
@Composable
private fun ColorRow(appearance: HomeAppearance, onSelect: (HomeColors) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(HomeColors.entries, key = { it.key }) { colors ->
            val selected = colors == appearance.colors

            Column(
                modifier = Modifier
                    .width(84.dp)
                    .clip(shapes.medium)
                    .selectable(selected, role = Role.RadioButton) { onSelect(colors) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HomeTheme(appearance.copy(colors = colors)) {
                    val palette = LocalHomePalette.current

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) palette.accent else palette.line,
                                shape = CircleShape,
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(palette.page),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(Modifier.size(15.dp).clip(CircleShape).background(palette.hero))
                            Box(Modifier.size(15.dp).clip(CircleShape).background(palette.accent))
                        }
                    }
                }
                Text(
                    text = stringResource(colors.titleRes()),
                    style = typography.labelSmall,
                    color = if (selected) colorScheme.primary else colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun <T : HomeStyle> ChoiceChips(options: List<T>, selected: T, onSelect: (T) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(stringResource(option.titleRes())) },
            )
        }
    }
}

/** Elementi [delta] qədər sürüşdürür; siyahının kənarından çıxan hərəkət heç nə etmir. */
private fun List<HomeSectionState>.moved(index: Int, delta: Int): List<HomeSectionState> {
    val target = index + delta
    if (index !in indices || target !in indices) return this

    return toMutableList().apply { add(target, removeAt(index)) }
}

@Composable
private fun SectionRow(
    title: String,
    style: String,
    visible: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onVisibleChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(shapes.medium)
            .padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            // Yuxarı ox ayrıca ikon deyil: eyni şevron 180° çevrilir — layihədə açılıb-yığılan
            // başlıqlar da bu üsulla işləyir, ona görə yeni resurs əlavə etmirik.
            Box(modifier = Modifier.rotate(180f)) {
                IconButton(
                    painter = painterResource(Res.drawable.dr_icon_chevron_down),
                    contentDescription = stringResource(Res.string.homeLayoutMoveUp),
                    enabled = canMoveUp,
                    small = true,
                    onClick = onMoveUp,
                )
            }

            IconButton(
                painter = painterResource(Res.drawable.dr_icon_chevron_down),
                contentDescription = stringResource(Res.string.homeLayoutMoveDown),
                enabled = canMoveDown,
                small = true,
                onClick = onMoveDown,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(shapes.small)
                .clickable(onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = typography.bodyLarge,
                color = if (visible) colorScheme.onSurface else colorScheme.onSurface.alpha(0.45f),
            )
            Text(
                text = style,
                style = typography.bodySmall,
                color = if (visible) colorScheme.primary else colorScheme.onSurfaceVariant.alpha(0.6f),
            )
        }

        Switch(checked = visible, onCheckedChange = onVisibleChange)
    }
}
