@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.cafarovceyxun.anamuslim.compose.screens.hadith

import com.cafarovceyxun.anamuslim.utils.hadith.rememberHadithEditingAllowed
import com.cafarovceyxun.anamuslim.compose.components.common.CollapsingAppBar
import com.cafarovceyxun.anamuslim.compose.components.common.IconButton
import com.cafarovceyxun.anamuslim.compose.components.common.rememberCollapsingAppBarState
import com.cafarovceyxun.anamuslim.compose.components.dialogs.SimpleTooltip
import com.cafarovceyxun.anamuslim.resources.dr_icon_settings
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_download
import com.cafarovceyxun.anamuslim.resources.strLabelHadithIntroduction
import com.cafarovceyxun.anamuslim.resources.dr_icon_read_quran
import com.cafarovceyxun.anamuslim.resources.strHintSearch
import com.cafarovceyxun.anamuslim.resources.strLabelCountBooks
import com.cafarovceyxun.anamuslim.resources.strMsgDownloadHadithsFirst
import com.cafarovceyxun.anamuslim.resources.strTitleAddVolume
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeTitle
import com.cafarovceyxun.anamuslim.resources.dr_icon_info
import com.cafarovceyxun.anamuslim.resources.strTitleHadith
import com.cafarovceyxun.anamuslim.resources.strTitleSettings
import com.cafarovceyxun.anamuslim.compose.utils.appScopedViewModelStoreOwner

import androidx.compose.foundation.gestures.animateScrollBy
import com.cafarovceyxun.anamuslim.compose.utils.preferences.AppPreferences
import com.cafarovceyxun.anamuslim.utils.reader.ReaderScrollStep
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import com.cafarovceyxun.anamuslim.compose.utils.listColumnCount
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.rememberUpdatedState
import com.cafarovceyxun.anamuslim.compose.navigation.MainTab
import com.cafarovceyxun.anamuslim.compose.navigation.TabReselectState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.components.mainBottomNavContentPadding
import com.cafarovceyxun.anamuslim.compose.components.mainBottomNavFabPadding
import com.cafarovceyxun.anamuslim.compose.components.common.Loader
import com.cafarovceyxun.anamuslim.compose.components.common.ProgressOverlay
import com.cafarovceyxun.anamuslim.compose.components.reader.navigator.FilterField
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HadithPreferences
import com.cafarovceyxun.anamuslim.compose.utils.serializableStateSaver
import com.cafarovceyxun.anamuslim.db.entities.user.HadithReadHistoryEntity
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.resources.strLabelResumeReading
import com.cafarovceyxun.anamuslim.utils.supabase.HadithBook
import com.cafarovceyxun.anamuslim.utils.supabase.HadithChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithSubChapter
import com.cafarovceyxun.anamuslim.utils.supabase.HadithVolume
import kotlinx.serialization.builtins.nullable
import com.cafarovceyxun.anamuslim.viewModels.AuthViewModel
import com.cafarovceyxun.anamuslim.viewModels.HadithViewModel
import com.cafarovceyxun.anamuslim.utils.univ.EditEvent
import com.cafarovceyxun.anamuslim.compose.components.reference.ReferencePeekItem
import com.cafarovceyxun.anamuslim.compose.components.reference.ReferencePeek
import com.cafarovceyxun.anamuslim.compose.components.reference.toPeekItem
import com.cafarovceyxun.anamuslim.utils.reader.ReaderUiHooks
import com.cafarovceyxun.anamuslim.search.HadithTitleLevel
import com.cafarovceyxun.anamuslim.search.hadithLevelKey
import com.cafarovceyxun.anamuslim.utils.univ.EventBus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadithIndexScreen(
    initialVolumeSlug: String? = null,
    initialBookSlug: String? = null,
    initialChapterSlug: String? = null,
    initialSubChapterSlug: String? = null,
    initialTitle: String? = null,
    initialHadithId: Long? = null,
    /**
     * Axtarışdan gələn sorğu — [initialHadithId] ilə birlikdə: oxucu həmin hədisə enir və sorğunun
     * sözlərini sarı ilə işarələyir. Axtarışdan kənar girişlərdə (günün hədisi, əlfəcin) null.
     */
    initialHighlightQuery: String? = null,
    onNavigateToItems: ((volume: String?, book: String?, chapter: String?, sub: String?, title: String) -> Unit)? = null,
    /**
     * Axtarış qutusunun mətn nəticəsindən hədisə keçid — [onNavigateToItems] kimi, üstəlik hədisin
     * id-si və sorğu (oxucu həmin hədisə enir, sözü işarələyir). Null = keçid yerində olur, eyni
     * [onNavigateToItems]-in null halı kimi. Default yoxdur: host onu unudarsa mətn nəticəsi
     * səssizcə səviyyələrin içində açılardı, kompilyator isə susardı.
     */
    onOpenHadithMatch: ((volume: String?, book: String?, chapter: String?, sub: String?, title: String, hadithId: Long?, query: String) -> Unit)?,
    /**
     * Leaving the screen entirely, from the volumes root where [stepBack] has nothing left to undo.
     * Null when this is a tab root and there is nowhere to go — the app bar then draws no back arrow
     * at all, which is the point: the root used to pass a no-op here, so the arrow was drawn and did
     * nothing. Non-null when the screen was pushed (the shared `HadithDetail` route, Android's
     * `ActivityHadith`).
     */
    onExit: (() -> Unit)? = null,
) {
    val viewModel = viewModel(appScopedViewModelStoreOwner()) { HadithViewModel() }
    val scope = rememberCoroutineScope()
    
    // Logic to auto-open if initials are provided
    LaunchedEffect(initialVolumeSlug, initialChapterSlug, onNavigateToItems) {
        if (initialVolumeSlug != null && (initialChapterSlug != null || initialSubChapterSlug != null) && onNavigateToItems != null) {
            onNavigateToItems(initialVolumeSlug, initialBookSlug, initialChapterSlug, initialSubChapterSlug, initialTitle ?: "")
        }
    }

    var selectedVolume by rememberSaveable(
        stateSaver = serializableStateSaver(HadithVolume.serializer().nullable)
    ) {
        mutableStateOf(initialVolumeSlug?.let { HadithVolume(it, initialTitle ?: "") })
    }
    var selectedBook by rememberSaveable(
        stateSaver = serializableStateSaver(HadithBook.serializer().nullable)
    ) {
        mutableStateOf(initialBookSlug?.let { HadithBook(it, initialVolumeSlug ?: "", 0, "") })
    }
    var selectedChapter by rememberSaveable(
        stateSaver = serializableStateSaver(HadithChapter.serializer().nullable)
    ) {
        mutableStateOf(initialChapterSlug?.let { HadithChapter(it, initialBookSlug ?: "", 0, "") })
    }
    var selectedSubChapter by rememberSaveable(
        stateSaver = serializableStateSaver(HadithSubChapter.serializer().nullable)
    ) {
        mutableStateOf(initialSubChapterSlug?.let {
            if (it != "DIRECT_VIEW") HadithSubChapter(it, initialChapterSlug ?: "", 0, initialTitle ?: "") else null
        })
    }

    var showDirectHadiths by rememberSaveable { mutableStateOf(initialSubChapterSlug == "DIRECT_VIEW") }

    // Axtarış qutusunun mətn nəticəsi yerində açılanda (host naviqasiyası yoxdur) oxucunun enəcəyi
    // hədis və işarələnəcək sorğu. [initialHadithId]-dən üstündür; səviyyədən çıxanda silinir.
    var matchHadithId by rememberSaveable { mutableStateOf<Long?>(null) }
    var matchQuery by rememberSaveable { mutableStateOf<String?>(null) }

    // Pilləlidən başqa görünüşlərdə kitab və bab ayrı ekran deyil — cildin bütün mündəricatı bir
    // siyahıdadır ([HadithVolumeContentsScreen]). Onun açıq/yığılı vəziyyəti və sürüşmə yeri burada
    // saxlanılır ki, hədis siyahısından geri qayıdanda itməsin.
    val indexStyle = observeHadithIndexStyle()
    val contentsMode = indexStyle != HadithIndexStyle.PAGED
    val contentsModeState = rememberUpdatedState(contentsMode)
    val contentsState = rememberHadithContentsState(selectedVolume?.slug)
    val contentsListState = rememberSaveable(selectedVolume?.slug, saver = LazyListState.Saver) {
        LazyListState()
    }

    // Mündəricat ağacı iki yerdən açılır — cild sətrindəki kiçik logodan və cildin içindəki hero
    // logosundan — ona görə vərəq burada, bir dəfə saxlanılır.
    var outlineVolume by rememberSaveable(
        stateSaver = serializableStateSaver(HadithVolume.serializer().nullable)
    ) {
        mutableStateOf<HadithVolume?>(null)
    }

    /**
     * Mündəricatdan seçilən bir düyünə keçid.
     *
     * İki yerdən çağırılır — ağac vərəqindən və cild ekranının axtarış nəticələrindən — ona görə
     * bir dəfə yazılır: ağacdan seçim adi toxunma ilə eyni yolu getməlidir (alt babsız bab
     * «DIRECT_VIEW»-a düşür, seçim isə `onNavigateToItems` seam-indən keçir, host reader-i belə
     * açır). Bunu təkrarlamasaq alt babsız bab boş siyahı göstərir, alt bab isə iOS-da açılmır.
     */
    val navigateToOutlineNode: (HadithVolume, HadithBook, HadithChapter?, HadithSubChapter?) -> Unit =
        { vol, book, chapter, sub ->
            scope.launch {
                HadithPreferences.applyDefaultViewMode() // Adi seçimdəki kimi
                selectedVolume = vol
                when {
                    sub != null -> {
                        if (onNavigateToItems != null) {
                            onNavigateToItems(
                                vol.slug, book.slug, chapter?.slug, sub.slug,
                                hadithTitleTextNow(sub.name, sub.name_ar),
                            )
                        } else {
                            selectedBook = book
                            selectedChapter = chapter
                            selectedSubChapter = sub
                            showDirectHadiths = false
                        }
                    }

                    chapter != null -> {
                        if (viewModel.hasSubChapters(chapter.slug)) {
                            selectedBook = book
                            selectedChapter = chapter
                            selectedSubChapter = null
                            showDirectHadiths = false
                        } else if (onNavigateToItems != null) {
                            onNavigateToItems(
                                vol.slug, book.slug, chapter.slug, "DIRECT_VIEW",
                                hadithTitleTextNow(chapter.name, chapter.name_ar),
                            )
                        } else {
                            selectedBook = book
                            selectedChapter = chapter
                            selectedSubChapter = null
                            showDirectHadiths = true
                        }
                    }

                    else -> {
                        selectedBook = book
                        selectedChapter = null
                        selectedSubChapter = null
                        showDirectHadiths = false
                    }
                }
            }
            Unit
        }

    // Axtarış qutusunun mətn nəticələri — tam mətn əvvəl vərəqdə açılır (Axtarış ekranındakı kimi),
    // vərəqi sağa-sola sürüşdürmək bölmənin digər mətn nəticələrinə keçir.
    var peekItems by remember { mutableStateOf<List<ReferencePeekItem>>(emptyList()) }
    var peekIndex by remember { mutableStateOf<Int?>(null) }

    /** Axtarış qutusunun qlobal nəticələri — beş səviyyə ekranı eyni keçidləri paylaşır. */
    val globalSearchActions = HadithGlobalSearchActions(
        onOpenTitle = title@{ result ->
            val vol = result.volume ?: return@title
            val book = result.book
            if (book == null) {
                // Cild başlığı — həmin cildin kitab siyahısı (və ya mündəricatı).
                selectedVolume = vol
                selectedBook = null
                selectedChapter = null
                selectedSubChapter = null
                showDirectHadiths = false
            } else {
                navigateToOutlineNode(vol, book, result.chapter, result.subChapter)
            }
        },
        onOpenText = { results, index, query ->
            // Mövqe sayı ilə yox, elementlə tapılır: vərəq açmayan nəticə (olsa) siyahıdan düşür.
            val items = results.mapNotNull { it.toPeekItem(query) }
            peekItems = items
            peekIndex = results.getOrNull(index)?.toPeekItem(query)
                ?.let(items::indexOf)
                ?.takeIf { it >= 0 }
        },
    )

    outlineVolume?.let { vol ->
        HadithVolumeOutlineSheet(
            isOpen = true,
            volumeSlug = vol.slug,
            volumeName = hadithTitleText(vol.name, vol.name_ar),
            onDismiss = { outlineVolume = null },
            onNavigate = { book, chapter, sub ->
                outlineVolume = null
                navigateToOutlineNode(vol, book, chapter, sub)
            },
        )
    }

    var showVolumeEditor by rememberSaveable { mutableStateOf(false) }
    var volumeUnderEdit by rememberSaveable(
        stateSaver = serializableStateSaver(HadithVolume.serializer().nullable)
    ) {
        mutableStateOf<HadithVolume?>(null)
    }
    LaunchedEffect(initialHadithId) {
        if (initialHadithId != null) {
            scope.launch {
                // Bura da bayır girişdir (günün hədisi, axtarış), ona görə oxucu istifadəçinin
                // ayarda seçdiyi rejimdə oyanır.
                HadithPreferences.applyDefaultViewMode()
                val hadith = viewModel.getHadithById(initialHadithId)
                if (hadith != null) {
                    val chapterSlug = hadith.chapter_slug
                    if (chapterSlug != null) {
                        val chapter = viewModel.getChapterBySlug(chapterSlug)
                        val book = chapter?.let { viewModel.getBookBySlug(it.book_slug) }
                        
                        selectedVolume = book?.let { HadithVolume(it.volume_slug, "") }
                        selectedBook = book
                        selectedChapter = chapter
                        selectedSubChapter = hadith.sub_chapter_slug?.let { 
                            if (it != "DIRECT_VIEW") HadithSubChapter(it, chapterSlug, 0, "") else null
                        }
                    }
                    showDirectHadiths = (hadith.sub_chapter_slug == null || hadith.sub_chapter_slug == "DIRECT_VIEW")
                }
            }
        }
    }

    val volumesListState = rememberLazyGridState()
    val booksListState = rememberLazyGridState()
    val chaptersListState = rememberLazyGridState()
    val subChaptersListState = rememberLazyGridState()

    // The index grids move by the same viewport-relative step as the readers; unlike them it picks
    // whichever grid is on screen. `direction` is 1 down / -1 up (see [HadithViewModel.scrollEvent]).
    val scrollStepPercent = AppPreferences.observeReaderScrollStepPercent()
    LaunchedEffect(scrollStepPercent) {
        viewModel.scrollEvent.collect { direction ->
            if (selectedSubChapter != null || showDirectHadiths) return@collect // Collected in HadithItemsScreen

            if (contentsModeState.value && selectedVolume != null) {
                val step = ReaderScrollStep.stepPx(
                    contentsListState.layoutInfo.viewportSize.height, scrollStepPercent,
                )
                if (step > 0f) contentsListState.animateScrollBy(direction * step, ReaderScrollStep.animationSpec)
                return@collect
            }

            val grid = when {
                selectedChapter != null -> subChaptersListState
                selectedBook != null -> chaptersListState
                selectedVolume != null -> booksListState
                else -> volumesListState
            }

            val step = ReaderScrollStep.stepPx(grid.layoutInfo.viewportSize.height, scrollStepPercent)
            if (step <= 0f) return@collect
            grid.animateScrollBy(direction * step, ReaderScrollStep.animationSpec)
        }
    }

    val isUpdating = false // viewModel.isUpdating.collectAsState()
    val isUpdated = false // viewModel.isUpdated.collectAsState()

    val authViewModel = viewModel { AuthViewModel() }
    val session by authViewModel.session.collectAsStateWithLifecycle()
    // Türkcə rejimdə model türkcə mətni daşıyır — redaktə bağlıdır (bax HadithContentLanguage).
    val isAuthenticated = rememberHadithEditingAllowed(session != null)

    LaunchedEffect(Unit) {
        EventBus.events.collectLatest { event ->
            if (event is EditEvent) {
                if (isAuthenticated) {
                    showVolumeEditor = true
                }
            }
        }
    }

    // Unlike every other tab, this screen keeps its levels in `rememberSaveable` state instead of on
    // the back stack, so the route stays `hadith` and the bottom bar stays visible however deep the
    // user is — which is what makes re-tapping the tab a usable way back out. False only at the
    // volumes root, where there is nothing above to return to.
    val canStepBack = showVolumeEditor || volumeUnderEdit != null || showDirectHadiths ||
        selectedSubChapter != null || selectedChapter != null || selectedBook != null ||
        selectedVolume != null

    // The single definition of "one level up", shared by the tab re-tap, the system back gesture and
    // every app-bar back button below. Kept in one place because these used to be four separate
    // literals that had to agree with each other.
    fun stepBack() {
        matchHadithId = null
        matchQuery = null
        when {
            showVolumeEditor || volumeUnderEdit != null -> {
                showVolumeEditor = false
                volumeUnderEdit = null
            }
            // Mündəricat görünüşündə hədis siyahısının üstü bütöv cild siyahısıdır — aralıq kitab/bab
            // ekranı yoxdur, ona görə bütün seçim bir addımda silinir.
            contentsMode && (showDirectHadiths || selectedSubChapter != null) -> {
                showDirectHadiths = false
                selectedSubChapter = null
                selectedChapter = null
                selectedBook = null
            }
            // Direct view is reached from a chapter that has no sub-chapters, so its way back is the
            // chapter list two levels up — not the sub-chapter list that was never shown.
            showDirectHadiths -> {
                showDirectHadiths = false
                selectedChapter = null
            }
            selectedSubChapter != null -> selectedSubChapter = null
            selectedChapter != null -> selectedChapter = null
            selectedBook != null -> selectedBook = null
            selectedVolume != null -> selectedVolume = null
        }
    }

    /**
     * Cild sətrindəki tarixçə düyməsinin hədəfi — həmin cilddə ən son açılan bab/alt-bab.
     *
     * Hədəfi qurmaqdan başqa hər şey adi seçimlə eynidir (açılış rejimi də daxil): oxuma tarixçəsi
     * yalnız bab səviyyəsində saxlanır, ona görə «qaldığın yer» də babın özüdür.
     */
    fun openLastRead(volume: HadithVolume, history: HadithReadHistoryEntity) {
        // Bab yoxdursa açılacaq oxucu da yoxdur — belə sətir yalnız köhnə/qırıq qeyddə olur,
        // onda cildin kitab siyahısını açırıq ki, düymə heç olmasa bir yerə aparsın.
        if (history.chapterSlug == null) {
            selectedVolume = volume
            return
        }

        // Hədəf ViewModel-də həll olunur: qaldığın bab bitibsə düymə **növbəti baba** aparır.
        viewModel.resolveResumeTarget(history) { target ->
            scope.launch {
                HadithPreferences.applyDefaultViewMode()

                if (onNavigateToItems != null) {
                    onNavigateToItems(
                        volume.slug, target.bookSlug, target.chapterSlug,
                        target.subChapterSlug ?: "DIRECT_VIEW",
                        history.title,
                    )
                } else {
                    selectedVolume = volume
                    selectedBook = target.bookSlug?.let { HadithBook(it, volume.slug, 0, "") }
                    selectedChapter = HadithChapter(target.chapterSlug, target.bookSlug ?: "", 0, "")
                    selectedSubChapter = target.subChapterSlug
                        ?.let { HadithSubChapter(it, target.chapterSlug, 0, history.title) }
                    showDirectHadiths = selectedSubChapter == null
                }
            }
        }
    }

    TabReselectState.OnTabReselect(MainTab.HADITH) {
        if (canStepBack) stepBack() else scope.launch { volumesListState.animateScrollToItem(0) }
    }

    if (showVolumeEditor || volumeUnderEdit != null) {
        HadithEditorScreen(
            type = EditorType.VOLUME,
            initialVolume = volumeUnderEdit,
            reserveBottomSpace = true,
            onBack = { stepBack() }
        )
        return
    }

    when {
        selectedSubChapter != null || showDirectHadiths -> {
            // The bar over the hadith list names the level the user opened; in Arabic that is the
            // level's own Arabic name, matching the row that was tapped to get here.
            val title = selectedSubChapter?.let { hadithTitleText(it.name, it.name_ar) }
                ?: selectedChapter?.let { hadithTitleText(it.name, it.name_ar) }
                ?: ""
            val subSlug = if (showDirectHadiths) "DIRECT_VIEW" else selectedSubChapter?.slug

            // Geri naviqasiya məntiqi
            val handleBack = { stepBack() }

            BackHandler(onBack = handleBack)

            HadithItemsScreen(
                title = title,
                volumeSlug = selectedVolume?.slug,
                bookSlug = selectedBook?.slug,
                chapterSlug = selectedChapter?.slug,
                subChapterSlug = subSlug,
                // Bu ekran babı özü seçib açdı (axtarış nəticəsi, günün hədisi); hədisin özünə
                // enmək və sorğunu işarələmək artıq siyahının işidir.
                focusHadithId = matchHadithId ?: initialHadithId,
                highlightQuery = matchQuery ?: initialHighlightQuery,
                onBack = handleBack,
                onNavigate = { v, b, c, s, newTitle ->
                    if (onNavigateToItems != null) {
                        onNavigateToItems(v, b, c, s, newTitle)
                    } else {
                        selectedVolume = v?.let { HadithVolume(it, "") }
                        selectedBook = b?.let { HadithBook(it, v ?: "", 0, "") }
                        selectedChapter = c?.let { HadithChapter(it, b ?: "", 0, "") }
                        selectedSubChapter = s?.let { if (it != "DIRECT_VIEW") HadithSubChapter(it, c ?: "", 0, newTitle) else null }
                        showDirectHadiths = (s == "DIRECT_VIEW")
                    }
                }
            )
        }
        contentsMode && selectedVolume != null -> {
            val volume = selectedVolume!!

            // Kitab/bab seçimi (ağac vərəqi, ayrıca ünvan) bu görünüşdə ayrı ekran açmır: həmin
            // düyün mündəricatda açılıb göstərilir və seçim silinir ki, «geri» cilddən çıxsın.
            LaunchedEffect(selectedBook?.slug, selectedChapter?.slug) {
                val book = selectedBook ?: return@LaunchedEffect
                contentsState.reveal(indexStyle, book.slug, selectedChapter?.slug)
                selectedBook = null
                selectedChapter = null
            }

            BackHandler { stepBack() }
            HadithVolumeContentsScreen(
                volumeSlug = volume.slug,
                volumeName = hadithTitleText(volume.name, volume.name_ar),
                style = indexStyle,
                state = contentsState,
                listState = contentsListState,
                onBack = { stepBack() },
                onShowOutline = { outlineVolume = volume },
                onOpen = { book, chapter, sub -> navigateToOutlineNode(volume, book, chapter, sub) },
                globalSearch = globalSearchActions,
            )
        }
        selectedChapter != null -> {
            BackHandler { stepBack() }
            HadithSubChaptersScreen(
                chapterSlug = selectedChapter!!.slug,
                chapterName = hadithTitleText(selectedChapter!!.name, selectedChapter!!.name_ar),
                onBack = { stepBack() },
                gridState = subChaptersListState,
                globalSearch = globalSearchActions,
                onSubChapterClick = {
                    scope.launch {
                        HadithPreferences.applyDefaultViewMode()
                        if (onNavigateToItems != null) {
                            onNavigateToItems(selectedVolume?.slug, selectedBook?.slug, selectedChapter?.slug, it.slug, hadithTitleTextNow(it.name, it.name_ar))
                        } else {
                            selectedSubChapter = it
                        }
                    }
                }
            )
        }
        selectedBook != null -> {
            BackHandler { stepBack() }
            HadithChaptersScreen(
                bookSlug = selectedBook!!.slug,
                bookName = hadithTitleText(selectedBook!!.name, selectedBook!!.name_ar),
                onBack = { stepBack() },
                gridState = chaptersListState,
                globalSearch = globalSearchActions,
                onChapterClick = { chapter ->
                    scope.launch {
                        val hasSub = viewModel.hasSubChapters(chapter.slug)
                        HadithPreferences.applyDefaultViewMode()
                        if (hasSub) {
                            selectedChapter = chapter
                        } else {
                            if (onNavigateToItems != null) {
                                onNavigateToItems(selectedVolume?.slug, selectedBook?.slug, chapter.slug, "DIRECT_VIEW", hadithTitleTextNow(chapter.name, chapter.name_ar))
                            } else {
                                selectedChapter = chapter
                                showDirectHadiths = true
                            }
                        }
                    }
                }
            )
        }
        selectedVolume != null -> {
            BackHandler { stepBack() }
            HadithBooksScreen(
                volumeSlug = selectedVolume!!.slug,
                volumeName = hadithTitleText(selectedVolume!!.name, selectedVolume!!.name_ar),
                onBack = { stepBack() },
                gridState = booksListState,
                onBookClick = { selectedBook = it },
                onShowOutline = { outlineVolume = selectedVolume },
                onOutlineNavigate = { book, chapter, sub ->
                    navigateToOutlineNode(selectedVolume!!, book, chapter, sub)
                },
                globalSearch = globalSearchActions,
            )
        }
        else -> {
            // No wrapper Scaffold here: `HadithVolumesList` brings its own Scaffold and app bar, and
            // that bar already clears the status bar and camera cutout itself. Wrapping it and
            // re-applying `paddingValues.calculateTopPadding()` pushed the whole screen — bar
            // included — below the inset, leaving an unpainted strip around the camera cutout that
            // no other hadith level had.
            HadithVolumesList(
                gridState = volumesListState,
                onVolumeClick = { selectedVolume = it },
                onVolumeOutlineClick = { outlineVolume = it },
                onVolumeContinueClick = { volume, history -> openLastRead(volume, history) },
                onBack = onExit,
                isAuthenticated = isAuthenticated,
                onAddClick = { showVolumeEditor = true },
                onEditVolume = { volumeUnderEdit = it },
                globalSearch = globalSearchActions,
            )
        }
    }

    ReferencePeek(
        items = peekItems,
        index = peekIndex,
        onIndexChange = { peekIndex = it },
        hasMore = false,
        // Hədis ekranının axtarışında ayə nəticəsi yoxdur; olsaydı oxucu açılardı.
        onOpenVerse = { chapterNo, range ->
            peekIndex = null
            ReaderUiHooks.openVerseRange?.invoke(chapterNo, range.first, range.last)
        },
        onClose = { peekIndex = null },
        onOpenHadith = { vol, book, chapter, sub, title, hadithId, query ->
            scope.launch {
                HadithPreferences.applyDefaultViewMode() // Adi seçimdəki kimi
                // Alt babsız hədis babın öz siyahısındadır — indeksdəki sentinel.
                val subSlug = sub ?: "DIRECT_VIEW"
                if (onOpenHadithMatch != null) {
                    onOpenHadithMatch(vol, book, chapter, subSlug, title, hadithId, query)
                } else {
                    selectedVolume = vol?.let { HadithVolume(it, "") }
                    selectedBook = book?.let { HadithBook(it, vol ?: "", 0, "") }
                    selectedChapter = chapter?.let { HadithChapter(it, book ?: "", 0, title) }
                    selectedSubChapter = sub?.let { HadithSubChapter(it, chapter ?: "", 0, title) }
                    showDirectHadiths = sub == null
                    matchHadithId = hadithId
                    matchQuery = query
                }
            }
        },
    )

    ProgressOverlay(
        isUpdating = isUpdating,
        isUpdated = isUpdated
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HadithVolumesList(
    gridState: LazyGridState,
    onVolumeClick: (HadithVolume) -> Unit,
    /** Cild sətrindəki kiçik logoya toxunma — həmin cildin mündəricat ağacını açır. */
    onVolumeOutlineClick: (HadithVolume) -> Unit,
    /** Cild sətrinin sonundakı tarixçə düyməsi — həmin cilddə ən son qalınan yeri açır. */
    onVolumeContinueClick: (HadithVolume, HadithReadHistoryEntity) -> Unit,
    /** Null draws no back arrow — see [HadithIndexScreen]'s `onExit`. */
    onBack: (() -> Unit)?,
    isAuthenticated: Boolean,
    onAddClick: () -> Unit,
    onEditVolume: (HadithVolume) -> Unit,
    globalSearch: HadithGlobalSearchActions,
) {
    val viewModel = viewModel { HadithViewModel() }
    val volumes by viewModel.volumes.collectAsState()
    val bookCounts by viewModel.volumeBookCounts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Cild → həmin cilddə ən son oxunan yer. Xəritədə olmayan cildin sətrində tarixçə düyməsi
    // çəkilmir: heç oxunmamış cildə «davam et» təklif etmək düyməni mənasız edərdi.
    // Axın `remember` içindədir: hər rekompozisiyada yeni Flow qursaydıq `collectAsState` abunəni
    // hər dəfə yenidən başladardı.
    val lastReadFlow = remember { RepositoryProvider.userRepository.getLatestHadithHistoryPerVolumeFlow() }
    val lastReadByVolume by lastReadFlow.collectAsState(emptyMap())

    // ✓ nişanı: cildin bütün kitabları bitibsə. Axın DB-dədir, ona görə başqa ekranda bitirilən bab
    // bura qayıdanda özü görünür.
    LaunchedEffect(Unit) { viewModel.observeCompletion() }
    val completion by viewModel.completion.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredVolumes = remember(volumes, searchQuery) {
        if (searchQuery.isEmpty()) volumes
        else volumes.filter { hadithNameMatches(searchQuery, it.name, it.name_ar) }
    }
    val shownKeys = remember(filteredVolumes) {
        filteredVolumes.mapTo(HashSet()) { hadithLevelKey(HadithTitleLevel.VOLUME, it.slug) }
    }
    val globalResults = rememberHadithGlobalSearch(searchQuery, shownKeys)

    val topAppBarState = rememberCollapsingAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

    // Türkcə interfeysdə: ilk girişdə xəbərdarlıq (seçim məcburidir), sonra «ⓘ» ilə yenidən açılır.
    // `answered` seçim yazılana qədər dialoqun bir kadr təkrar açılmasının qarşısını alır.
    val turkishOffered = rememberHadithTurkishOffered()
    val choicePending = rememberHadithTurkishChoicePending()
    var noticeAnswered by remember { mutableStateOf(false) }
    var showNotice by rememberSaveable { mutableStateOf(false) }
    val firstTimeNotice = choicePending && !noticeAnswered
    if (firstTimeNotice || showNotice) {
        HadithTurkishNoticeDialog(
            firstTime = firstTimeNotice,
            onDismiss = {
                noticeAnswered = true
                showNotice = false
            },
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            val hadithActions = LocalHadithActions.current
            CollapsingAppBar(
                title = stringResource(Res.string.strTitleHadith),
                scrollBehavior = scrollBehavior,
                logo = painterResource(Res.drawable.dr_icon_read_quran),
                onBack = onBack,
                centerContent = if (turkishOffered) ({ HadithContentLanguageTabs() }) else null,
                actions = {
                    if (turkishOffered) {
                        val noticeLabel = stringResource(Res.string.hadithTrNoticeTitle)
                        SimpleTooltip(text = noticeLabel) {
                            IconButton(
                                onClick = { showNotice = true },
                                painter = painterResource(Res.drawable.dr_icon_info),
                                contentDescription = noticeLabel,
                            )
                        }
                    }
                    val settingsLabel = stringResource(Res.string.strTitleSettings)
                    SimpleTooltip(text = settingsLabel) {
                        IconButton(
                            onClick = { hadithActions.onOpenSettings() },
                            painter = painterResource(Res.drawable.dr_icon_settings),
                            contentDescription = settingsLabel,
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAuthenticated) {
                val bottomNavHeight = mainBottomNavFabPadding()
                HadithEditFab(
                    onClick = onAddClick,
                    contentDescription = stringResource(Res.string.strTitleAddVolume),
                    modifier = Modifier.padding(bottom = bottomNavHeight),
                )
            }
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(listColumnCount()),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                // The edit FAB sits in this strip too, so the last row has to clear it as well —
                // but only when it is actually there, or every reader gets a hole at the end.
                bottom = mainBottomNavContentPadding(if (isAuthenticated) 88.dp else 16.dp)
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLoading && volumes.isEmpty()) {
                item { Loader(true) }
            } else if (volumes.isEmpty()) {
                item {
                    val hadithActions = LocalHadithActions.current
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.dr_icon_download),
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = colorScheme.primary.alpha(0.5f)
                            )
                            Text(
                                text = stringResource(Res.string.strMsgDownloadHadithsFirst),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    hadithActions.onOpenSettings()
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(stringResource(Res.string.strTitleSettings))
                            }
                        }
                    }
                }
            } else {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FilterField(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        hint = stringResource(Res.string.strHintSearch),
                        keyboardType = KeyboardType.Text,
                    )
                }

                if (filteredVolumes.isEmpty() && globalResults.isSettledEmpty) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        HadithIndexEmptyState()
                    }
                }

                if (searchQuery.isNotBlank() && filteredVolumes.isNotEmpty()) {
                    hadithLocalResultsTitle(globalResults)
                }

                items(filteredVolumes) { volume ->
                    val bookCount = bookCounts[volume.slug] ?: 0
                    val displayName = rememberHadithDisplayName(volume.name, volume.name_ar)
                    HadithEntryCard(
                        // Only in the two-column layout: side by side, mismatched card heights are visible.
                        uniformHeight = listColumnCount() > 1,
                        title = displayName.text,
                        titleIsArabic = displayName.isArabic,
                        arabicTitle = displayName.secondaryArabic,
                        titleStyle = MaterialTheme.typography.titleMedium,
                        leadingIcon = Res.drawable.dr_icon_read_quran,
                        onLeadingClick = { onVolumeOutlineClick(volume) },
                        leadingLabel = stringResource(Res.string.strLabelHadithIntroduction),
                        onContinueClick = lastReadByVolume[volume.slug]?.let { history ->
                            { onVolumeContinueClick(volume, history) }
                        },
                        continueLabel = stringResource(Res.string.strLabelResumeReading),
                        completed = completion.isVolumeCompleted(volume.slug),
                        subtitle = volume.author,
                        supportingText = volume.description,
                        countText = if (bookCount > 0) {
                            stringResource(Res.string.strLabelCountBooks, bookCount)
                        } else null,
                        onEdit = if (isAuthenticated) ({ onEditVolume(volume) }) else null,
                        onClick = { onVolumeClick(volume) },
                    )
                }

                // Qutu cild adlarından başqa bütün bazaya baxır: başqa səviyyənin başlıqları və
                // hədislərin mətni — bax [rememberHadithGlobalSearch].
                hadithGlobalSearchItems(globalResults, searchQuery, globalSearch)
            }
        }
    }
}

