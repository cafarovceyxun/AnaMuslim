package com.cafarovceyxun.anamuslim.compose.screens.tour

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import com.cafarovceyxun.anamuslim.compose.components.common.readableWidthInset
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.preferences.AppPreferences
import com.cafarovceyxun.anamuslim.resources.dr_icon_check
import com.cafarovceyxun.anamuslim.resources.strLabelSkip
import com.cafarovceyxun.anamuslim.resources.strLabelWhatsNew
import com.cafarovceyxun.anamuslim.resources.tourWatchAll
import com.cafarovceyxun.anamuslim.resources.tourWatched
import com.cafarovceyxun.anamuslim.resources.tourWatchedMark
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.components.common.AppBar
import com.cafarovceyxun.anamuslim.compose.components.common.FullScreenSurface
import com.cafarovceyxun.anamuslim.compose.components.common.ReadableMaxWidth
import com.cafarovceyxun.anamuslim.compose.components.dialogs.BottomSheet
import com.cafarovceyxun.anamuslim.compose.components.homepage.AppColors
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_chevron_left
import com.cafarovceyxun.anamuslim.resources.dr_icon_hamburger
import com.cafarovceyxun.anamuslim.resources.ic_pause
import com.cafarovceyxun.anamuslim.resources.ic_play
import com.cafarovceyxun.anamuslim.resources.strLabelBack
import com.cafarovceyxun.anamuslim.resources.strLabelDone
import com.cafarovceyxun.anamuslim.resources.strLabelNext
import com.cafarovceyxun.anamuslim.resources.tourPauseDemo
import com.cafarovceyxun.anamuslim.resources.tourPlayDemo
import com.cafarovceyxun.anamuslim.resources.tourPosition
import com.cafarovceyxun.anamuslim.resources.tourTitle
import com.cafarovceyxun.anamuslim.resources.tourTopics
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Tətbiqlə tanışlıq: hər funksiya öz kiçik səhnəsində, barmağın hərəkəti ilə göstərilir.
 *
 * Əvvəl mövzuların siyahısı gəlir ([TourHub]), seçilən mövzu [TourPlayer]-də açılır və oradan qonşularına keçmək
 * olur. Eyni pleyer güncəlləmədən sonra yalnız yeni mövzularla özü çıxır ([WhatsNewHost]).
 *
 * Ayrıca route yoxdur, [AppTourDialog] ilə hər yerdən açılır (Dua və bələdçilər kimi).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppTourScreen(onBack: () -> Unit) {
    var playingFrom by rememberSaveable { mutableStateOf<Int?>(null) }

    val start = playingFrom
    if (start == null) {
        TourHub(onOpen = { playingFrom = it }, onBack = onBack)
    } else {
        val toHub = { playingFrom = null }
        BackHandler(onBack = toHub)
        TourPlayer(
            scenes = TourScene.offered(LocalAppLocale.current.language),
            startAt = start,
            title = stringResource(Res.string.tourTitle),
            onBack = toHub,
            onSkip = null,
            onFinish = toHub,
        )
    }
}

/** Bölmələrə ayrılmış mövzular: hansına baxılıb və sonuncu güncəlləmədə nə gəlib. */
@Composable
private fun TourHub(onOpen: (Int) -> Unit, onBack: () -> Unit) {
    val scenes = TourScene.offered(LocalAppLocale.current.language)
    val watched = AppPreferences.observeTourWatched()
    val latestKeys = AppPreferences.observeTourLatest()
    val latest = scenes.filter { it.key in latestKeys }
    val watchedCount = scenes.count { it.key in watched }
    // «Ardıcıl bax» baxılmamış ilk mövzudan davam edir.
    val next = scenes.indexOfFirst { it.key !in watched }.coerceAtLeast(0)

    Scaffold(
        containerColor = colorScheme.background,
        topBar = { AppBar(title = stringResource(Res.string.tourTitle), onBack = onBack) },
    ) { padding ->
        val side = 12.dp + readableWidthInset()
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = side, end = side, top = 16.dp, bottom = 24.dp + padding.calculateBottomPadding(),
            ),
        ) {
            item(key = "start") {
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(Res.string.tourWatched, watchedCount, scenes.size),
                        Modifier.weight(1f),
                        style = typography.titleMedium,
                        color = colorScheme.onBackground,
                    )
                    Button(onClick = { onOpen(next) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(painterResource(Res.drawable.ic_play), contentDescription = null, Modifier.size(18.dp))
                        Text(stringResource(Res.string.tourWatchAll), Modifier.padding(start = 8.dp))
                    }
                }
            }
            if (latest.isNotEmpty()) {
                item(key = "latest") { HubHeader(stringResource(Res.string.strLabelWhatsNew)) }
                items(latest, key = { "latest-${it.key}" }) { TopicRow(it, false, it.key in watched) { onOpen(scenes.indexOf(it)) } }
            }
            TourChapter.entries.forEach { chapter ->
                item(key = chapter.name) { HubHeader(stringResource(chapter.title)) }
                items(scenes.filter { it.chapter == chapter }, key = { it.key }) {
                    TopicRow(it, false, it.key in watched) { onOpen(scenes.indexOf(it)) }
                }
            }
        }
    }
}

@Composable
private fun HubHeader(text: String) {
    Text(
        text,
        Modifier.padding(start = 14.dp, top = 20.dp, bottom = 6.dp).semantics { heading() },
        style = typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = colorScheme.primary,
    )
}

/**
 * [scenes] mövzularını vərəqləyən pleyer.
 *
 * Yuxarıda səhnə oynayır, aşağıdakı addımlardan o an göstərilən yanır; addıma toxunanda səhnə oraya keçir.
 * Növbəti mövzuya istifadəçi özü keçir: mətni oxumaq üçün hərəyə başqa vaxt lazımdır.
 *
 * [onSkip] verilsə barda «Ötür» çıxır — özü açılan pəncərədən istənilən an çıxmaq olsun.
 */
@Composable
internal fun TourPlayer(
    scenes: List<TourScene>,
    startAt: Int,
    title: String,
    /** Məcburidir: verilməsə bar sistemin geri düyməsinə keçir və pəncərəni yox, tətbiqi bağlayardı. */
    onBack: () -> Unit,
    onSkip: (() -> Unit)?,
    onFinish: () -> Unit,
) {
    val pager = rememberPagerState(initialPage = startAt) { scenes.size }
    val scope = rememberCoroutineScope()

    var playing by remember { mutableStateOf(true) }
    var showTopics by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(pager.settledPage) {
        // Sistemdə animasiyalar söndürülübsə səhnə özü oynamır; oynat düyməsi yenə işləyir.
        playing = currentCoroutineContext()[MotionDurationScale]?.scaleFactor != 0f
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppBar(
                title = title,
                onBack = onBack,
                actions = {
                    if (onSkip != null) TextButton(onClick = onSkip) { Text(stringResource(Res.string.strLabelSkip)) }
                },
            )
        },
        bottomBar = {
            TourBottomBar(
                page = pager.currentPage,
                pageCount = scenes.size,
                onTopics = { showTopics = true },
                onPrevious = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                onNext = {
                    if (pager.currentPage == scenes.lastIndex) onFinish()
                    else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
            )
        },
    ) { padding ->
        HorizontalPager(pager, Modifier.fillMaxSize().padding(padding)) { page ->
            TourPage(
                scene = scenes[page],
                current = pager.settledPage == page,
                playing = playing,
                onPlayingChange = { playing = it },
            )
        }
    }

    TopicsSheet(
        isOpen = showTopics,
        scenes = scenes,
        current = pager.currentPage,
        onDismiss = { showTopics = false },
        onSelect = { index ->
            showTopics = false
            scope.launch { pager.scrollToPage(index) }
        },
    )
}

/** [AppTourScreen] tam ekran pəncərədə, tətbiqin öz rənglərində (ana ekranın palitrası miras qalmır). */
@Composable
fun AppTourDialog(isOpen: Boolean, onDismiss: () -> Unit) {
    if (!isOpen) return
    AppColors {
        FullScreenSurface(onDismiss = onDismiss) { AppTourScreen(onBack = onDismiss) }
    }
}

@Composable
private fun TourPage(
    scene: TourScene,
    current: Boolean,
    playing: Boolean,
    onPlayingChange: (Boolean) -> Unit,
) {
    val clock = remember(scene) { TourClock(scene.timeline) }

    LaunchedEffect(clock, current) {
        if (!current) return@LaunchedEffect
        clock.restart()
        // Sonuncu addıma çatan mövzu baxılmış sayılır.
        snapshotFlow { clock.step }.first { it == scene.steps.lastIndex }
        AppPreferences.markTourWatched(scene.key)
    }
    RunTourClock(clock, playing = current && playing)

    val stage: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            TourStage(clock, Modifier.fillMaxSize()) { TourSceneContent(scene) }
            // Səhnədəki düymələr əsl komponentlərdir: bu qat toxunuşu onlara çatdırmır, səhnəni dayandırır.
            Box(
                Modifier
                    .matchParentSize()
                    .clearAndSetSemantics { }
                    .clickable(interactionSource = null, indication = null) { onPlayingChange(!playing) },
            )
        }
    }
    val text: @Composable (Modifier) -> Unit = { modifier ->
        TourText(
            scene = scene,
            clock = clock,
            playing = playing,
            onPlayingChange = onPlayingChange,
            modifier = modifier.verticalScroll(rememberScrollState()),
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                stage(Modifier.weight(1f).fillMaxHeight().padding(vertical = 12.dp))
                text(Modifier.weight(1f).padding(start = 8.dp))
            }
        } else {
            Column(Modifier.widthIn(max = ReadableMaxWidth).fillMaxSize()) {
                stage(Modifier.weight(1f).fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp))
                text(Modifier.fillMaxWidth().heightIn(max = this@BoxWithConstraints.maxHeight * 0.55f))
            }
        }
    }
}

@Composable
private fun TourText(
    scene: TourScene,
    clock: TourClock,
    playing: Boolean,
    onPlayingChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 16.dp)) {
        Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(scene.title),
                    Modifier.semantics { heading() },
                    style = typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onBackground,
                )
                val place = placeOf(scene)
                if (place.isNotEmpty()) {
                    Text(
                        place,
                        Modifier.padding(top = 2.dp),
                        style = typography.labelLarge,
                        color = colorScheme.primary,
                    )
                }
            }
            IconButton(onClick = { onPlayingChange(!playing) }) {
                Icon(
                    painterResource(if (playing) Res.drawable.ic_pause else Res.drawable.ic_play),
                    contentDescription = stringResource(if (playing) Res.string.tourPauseDemo else Res.string.tourPlayDemo),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Column(Modifier.padding(top = 8.dp)) {
            scene.steps.forEachIndexed { index, step ->
                StepRow(
                    number = index + 1,
                    text = stringResource(step.text),
                    active = clock.step == index,
                    onClick = { clock.seek(index, playing) },
                )
            }
        }
    }
}

@Composable
private fun StepRow(number: Int, text: String, active: Boolean, onClick: () -> Unit) {
    val ground by animateColorAsState(if (active) colorScheme.primary else colorScheme.primary.alpha(0f))
    val ink by animateColorAsState(if (active) colorScheme.onPrimary else colorScheme.onSurfaceVariant)
    val words by animateColorAsState(if (active) colorScheme.onBackground else colorScheme.onSurfaceVariant)

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { selected = active }
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(ground)
                .border(1.dp, if (active) colorScheme.primary else colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ink)
        }
        // Qalınlıq dəyişmir: dəyişsəydi sətir yenidən bölünər və altdakılar tərpənərdi.
        Text(text, Modifier.weight(1f), style = typography.bodyLarge, color = words)
    }
}

@Composable
private fun placeOf(scene: TourScene): String {
    val names = scene.place.map { stringResource(it) }
    return names.joinToString(" › ")
}

@Composable
private fun TourBottomBar(
    page: Int,
    pageCount: Int,
    onTopics: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Surface(color = colorScheme.surfaceContainer) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                if (page > 0) {
                    IconButton(onClick = onPrevious) {
                        Icon(
                            painterResource(Res.drawable.dr_icon_chevron_left),
                            contentDescription = stringResource(Res.string.strLabelBack),
                            tint = colorScheme.onSurface,
                        )
                    }
                }
            }
            TextButton(onClick = onTopics) {
                Icon(painterResource(Res.drawable.dr_icon_hamburger), contentDescription = null, Modifier.size(18.dp))
                Text(stringResource(Res.string.tourPosition, page + 1, pageCount), Modifier.padding(start = 8.dp))
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                Button(
                    onClick = onNext,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        stringResource(if (page == pageCount - 1) Res.string.strLabelDone else Res.string.strLabelNext),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicsSheet(
    isOpen: Boolean,
    scenes: List<TourScene>,
    current: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val watched = AppPreferences.observeTourWatched()
    BottomSheet(isOpen = isOpen, onDismiss = onDismiss, title = stringResource(Res.string.tourTopics)) {
        LazyColumn(
            state = rememberLazyListState(initialFirstVisibleItemIndex = (current - 2).coerceAtLeast(0)),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
        ) {
            itemsIndexed(scenes) { index, scene ->
                TopicRow(scene, index == current, scene.key in watched) { onSelect(index) }
            }
        }
    }
}

@Composable
private fun TopicRow(scene: TourScene, here: Boolean, watched: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colorScheme.primary.alpha(if (here) 0.1f else 0f))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { selected = here }
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(painterResource(scene.icon), null, Modifier.size(24.dp), tint = colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(stringResource(scene.title), style = typography.bodyLarge, color = colorScheme.onSurface)
            val place = placeOf(scene)
            if (place.isNotEmpty()) {
                Text(place, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
            }
        }
        if (watched) {
            Icon(
                painterResource(Res.drawable.dr_icon_check),
                contentDescription = stringResource(Res.string.tourWatchedMark),
                tint = colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
