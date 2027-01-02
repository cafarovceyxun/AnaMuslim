package com.cafarovceyxun.anamuslim.compose.screens.settings

import androidx.compose.foundation.background
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionMedia
import com.cafarovceyxun.anamuslim.resources.ic_play
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.components.common.AppBar
import com.cafarovceyxun.anamuslim.compose.components.common.Chip
import com.cafarovceyxun.anamuslim.compose.components.common.IconButton
import com.cafarovceyxun.anamuslim.compose.components.common.Loader
import com.cafarovceyxun.anamuslim.compose.components.common.MessageCard
import com.cafarovceyxun.anamuslim.compose.components.common.MessageCardAction
import com.cafarovceyxun.anamuslim.compose.components.common.MessageCardStyle
import com.cafarovceyxun.anamuslim.compose.components.common.RadioItem
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialog
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogAction
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogActionStyle
import com.cafarovceyxun.anamuslim.compose.components.mainBottomNavigationOuterHeight
import com.cafarovceyxun.anamuslim.compose.components.homepage.FeatureStoryViewer
import com.cafarovceyxun.anamuslim.compose.components.settings.SuggestionSubmitSheet
import com.cafarovceyxun.anamuslim.compose.components.settings.suggestionCategoryLabel
import com.cafarovceyxun.anamuslim.compose.components.settings.suggestionReportReasonLabel
import com.cafarovceyxun.anamuslim.compose.components.settings.suggestionStatusLabel
import com.cafarovceyxun.anamuslim.compose.components.settings.suggestionSubmissionStatusLabel
import com.cafarovceyxun.anamuslim.compose.components.settings.withContentDirection
import com.cafarovceyxun.anamuslim.compose.components.media.rememberStoryCover
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.PlatformUtils
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_check
import com.cafarovceyxun.anamuslim.resources.dr_icon_feature
import com.cafarovceyxun.anamuslim.resources.dr_icon_info
import com.cafarovceyxun.anamuslim.resources.dr_icon_refresh
import com.cafarovceyxun.anamuslim.resources.dr_icon_report_problem
import com.cafarovceyxun.anamuslim.resources.ic_arrow_up
import com.cafarovceyxun.anamuslim.resources.strLabelCancel
import com.cafarovceyxun.anamuslim.resources.strLabelRetry
import com.cafarovceyxun.anamuslim.resources.strTitleFailed
import com.cafarovceyxun.anamuslim.resources.suggestionsAdminNoteLabel
import com.cafarovceyxun.anamuslim.resources.suggestionsEmpty
import com.cafarovceyxun.anamuslim.resources.suggestionsMine
import com.cafarovceyxun.anamuslim.resources.suggestionsMineEmpty
import com.cafarovceyxun.anamuslim.resources.suggestionsPrivacyNote
import com.cafarovceyxun.anamuslim.resources.suggestionsReportAction
import com.cafarovceyxun.anamuslim.resources.suggestionsReportFailed
import com.cafarovceyxun.anamuslim.resources.suggestionsReportMessage
import com.cafarovceyxun.anamuslim.resources.suggestionsReportSend
import com.cafarovceyxun.anamuslim.resources.suggestionsReportSent
import com.cafarovceyxun.anamuslim.resources.suggestionsReportTitle
import com.cafarovceyxun.anamuslim.resources.suggestionsReported
import com.cafarovceyxun.anamuslim.resources.suggestionsSectionDone
import com.cafarovceyxun.anamuslim.resources.suggestionsSectionOpen
import com.cafarovceyxun.anamuslim.resources.suggestionsSectionRejected
import com.cafarovceyxun.anamuslim.resources.suggestionsSortNewest
import com.cafarovceyxun.anamuslim.resources.suggestionsSortPopular
import com.cafarovceyxun.anamuslim.resources.suggestionsSubmit
import com.cafarovceyxun.anamuslim.resources.suggestionsTitle
import com.cafarovceyxun.anamuslim.resources.suggestionsVoteAction
import com.cafarovceyxun.anamuslim.utils.supabase.Suggestion
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionCategory
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionReportReason
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionStatus
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionSubmissionStatus
import com.cafarovceyxun.anamuslim.utils.supabase.SuggestionTicket
import com.cafarovceyxun.anamuslim.viewModels.SuggestionSort
import com.cafarovceyxun.anamuslim.viewModels.SuggestionsViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * İstifadəçi təklifləri: təsdiqlənmiş siyahı, səsvermə və göndərmə.
 *
 * Siyahıda yalnız moderasiyadan keçmiş təkliflər var (`suggestions` cədvəli) — növbədəki mətnlər
 * heç kimə görünmür. «Mənim təkliflərim» tabı isə bu cihazdan göndərilənlərin statusudur; onu
 * cihazdakı qəbzlər açır, serverdə istifadəçi kimliyi saxlanmır.
 */
@Composable
fun SuggestionsScreen() {
    val viewModel = viewModel { SuggestionsViewModel() }

    val suggestions by viewModel.suggestions.collectAsState()
    val myTickets by viewModel.myTickets.collectAsState()
    val votedIds by viewModel.votedIds.collectAsState()
    val reportedIds by viewModel.reportedIds.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val sort by viewModel.sort.collectAsState()
    val categoryFilter by viewModel.categoryFilter.collectAsState()

    var showMine by rememberSaveable { mutableStateOf(false) }
    var showSubmitSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    val visible = remember(suggestions, sort, categoryFilter) {
        suggestions
            .filter { it.category == categoryFilter }
            .let { list ->
                when (sort) {
                    SuggestionSort.Popular -> list
                    SuggestionSort.Newest -> list.sortedByDescending { it.created_at.orEmpty() }
                }
            }
    }

    // «Əlavə olunub» artıq səs verilən bir şey deyil — hazır iş qalan təkliflərlə eyni siyahıda
    // yarışmasın deyə öz bölməsinə ayrılır və aşağı düşür. Rədd edilənlər də eyni səbəbdən
    // ayrıdır və ən aşağıda durur.
    //
    // ⚠️ İdarəetmə paneli ilə bölgü artıq **eyni deyil**: orada status yuxarıdakı çiplə seçilir
    // (ekranda həmişə bir status var), burada isə seçim kateqoriyadır və status bölmə başlığıdır.
    // İkisi bir-birini əvəz edir — panelə status bölməsi qaytarmaq istəsən çipləri də götürməlisən.
    val openItems = remember(visible) {
        visible.filter {
            it.status != SuggestionStatus.DONE && it.status != SuggestionStatus.REJECTED
        }
    }
    val doneItems = remember(visible) { visible.filter { it.status == SuggestionStatus.DONE } }
    val rejectedItems = remember(visible) {
        visible.filter { it.status == SuggestionStatus.REJECTED }
    }

    // Kartdakı mediaya toxunanda açılan hekayə — admin nə qoşubsa istifadəçi burada da görür.
    var storyFor by remember { mutableStateOf<Suggestion?>(null) }

    // «Şikayət et» dialoqunun hədəfi. Toast mətnləri əvvəlcədən oxunur: nəticə dialoq artıq
    // bağlananda gəlir (docs/DEVELOPMENT.md — sonradan `getString` yox, əvvəlcədən `stringResource`).
    var reportFor by remember { mutableStateOf<Suggestion?>(null) }
    val reportSentMsg = stringResource(Res.string.suggestionsReportSent)
    val reportFailedMsg = stringResource(Res.string.suggestionsReportFailed)

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            Column(modifier = Modifier.background(colorScheme.surfaceContainer)) {
                AppBar(
                    title = stringResource(Res.string.suggestionsTitle),
                    shadowElevation = 0.dp,
                    actions = {
                        IconButton(
                            painter = painterResource(Res.drawable.dr_icon_refresh),
                        ) { viewModel.refresh() }
                    },
                )

                ModeRow(
                    showMine = showMine,
                    sort = sort,
                    onSelectSort = {
                        showMine = false
                        viewModel.setSort(it)
                    },
                    onSelectMine = { showMine = true },
                )

                if (!showMine) {
                    CategoryRow(
                        selected = categoryFilter,
                        countOf = { category -> suggestions.count { it.category == category } },
                        onSelect = { viewModel.setCategoryFilter(it) },
                    )
                }

                HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.5f))
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showSubmitSheet = true },
                modifier = Modifier.padding(bottom = mainBottomNavigationOuterHeight()),
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                icon = {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_feature),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                text = {
                    Text(
                        text = stringResource(Res.string.suggestionsSubmit),
                        style = typography.labelLarge,
                    )
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                isLoading && suggestions.isEmpty() && myTickets.isEmpty() -> Loader(fill = true)

                error != null && suggestions.isEmpty() -> MessageCard(
                    icon = Res.drawable.dr_icon_info,
                    title = stringResource(Res.string.strTitleFailed),
                    message = error.orEmpty(),
                    style = MessageCardStyle.Error,
                    primaryAction = MessageCardAction(
                        textRes = Res.string.strLabelRetry,
                        onClick = { viewModel.refresh() },
                    ),
                )

                showMine && myTickets.isEmpty() -> MessageCard(
                    icon = Res.drawable.dr_icon_info,
                    message = stringResource(Res.string.suggestionsMineEmpty),
                    style = MessageCardStyle.Info,
                )

                !showMine && visible.isEmpty() -> MessageCard(
                    icon = Res.drawable.dr_icon_feature,
                    message = stringResource(Res.string.suggestionsEmpty),
                    style = MessageCardStyle.Info,
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = mainBottomNavigationOuterHeight() + 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (showMine) {
                        items(myTickets, key = { it.ticket }) { ticket ->
                            MySuggestionCard(ticket)
                        }
                    } else {
                        if (openItems.isNotEmpty()) {
                            item(key = "header-open") {
                                SectionHeader(stringResource(Res.string.suggestionsSectionOpen))
                            }

                            items(openItems, key = { it.id }) { suggestion ->
                                SuggestionCard(
                                    suggestion = suggestion,
                                    voted = suggestion.id in votedIds,
                                    onVote = { viewModel.toggleVote(suggestion) },
                                    onOpenStory = { storyFor = suggestion },
                                    reported = suggestion.id in reportedIds,
                                    onReport = { reportFor = suggestion },
                                )
                            }
                        }

                        if (doneItems.isNotEmpty()) {
                            item(key = "header-done") {
                                SectionHeader(stringResource(Res.string.suggestionsSectionDone))
                            }

                            items(doneItems, key = { it.id }) { suggestion ->
                                SuggestionCard(
                                    suggestion = suggestion,
                                    voted = suggestion.id in votedIds,
                                    // Hazır işə səs vermək mənasızdır: sayğac qalır, düymə yox.
                                    onVote = null,
                                    onOpenStory = { storyFor = suggestion },
                                    reported = suggestion.id in reportedIds,
                                    onReport = { reportFor = suggestion },
                                )
                            }
                        }

                        if (rejectedItems.isNotEmpty()) {
                            item(key = "header-rejected") {
                                SectionHeader(stringResource(Res.string.suggestionsSectionRejected))
                            }

                            items(rejectedItems, key = { it.id }) { suggestion ->
                                SuggestionCard(
                                    suggestion = suggestion,
                                    voted = suggestion.id in votedIds,
                                    // Rədd edilmiş təklifə səs vermək mənasızdır.
                                    onVote = null,
                                    onOpenStory = { storyFor = suggestion },
                                    reported = suggestion.id in reportedIds,
                                    onReport = { reportFor = suggestion },
                                )
                            }
                        }

                        item {
                            Text(
                                text = stringResource(Res.string.suggestionsPrivacyNote),
                                style = typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    storyFor?.let { suggestion ->
        FeatureStoryViewer(
            features = listOf(suggestion),
            startIndex = 0,
            // Baxış sayğacı yalnız ana ekrandakı zolaqdan artır: burada hekayə siyahıdan açılır,
            // «Yeniliklər» dairəsi görünməyib.
            onSeen = {},
            onClose = { storyFor = null },
        )
    }

    reportFor?.let { suggestion ->
        SuggestionReportDialog(
            onClose = { reportFor = null },
            onSend = { reason ->
                viewModel.report(suggestion, reason) { ok ->
                    PlatformUtils.showLongToast(if (ok) reportSentMsg else reportFailedMsg)
                }
            },
        )
    }

    SuggestionSubmitSheet(
        isOpen = showSubmitSheet,
        viewModel = viewModel,
        onDismiss = { showSubmitSheet = false },
    )
}

@Composable
private fun ModeRow(
    showMine: Boolean,
    sort: SuggestionSort,
    onSelectSort: (SuggestionSort) -> Unit,
    onSelectMine: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Chip(
            selected = !showMine && sort == SuggestionSort.Popular,
            onClick = { onSelectSort(SuggestionSort.Popular) },
            label = { Text(stringResource(Res.string.suggestionsSortPopular), style = typography.labelMedium) },
        )

        Chip(
            selected = !showMine && sort == SuggestionSort.Newest,
            onClick = { onSelectSort(SuggestionSort.Newest) },
            label = { Text(stringResource(Res.string.suggestionsSortNewest), style = typography.labelMedium) },
        )

        Chip(
            selected = showMine,
            onClick = onSelectMine,
            label = { Text(stringResource(Res.string.suggestionsMine), style = typography.labelMedium) },
        )
    }
}

/**
 * Kateqoriya çipləri — «Hamısı» **yoxdur**, yəni həmişə bir kateqoriya seçilidir (panel ilə eyni
 * qayda). Süzgəc bölmələri əvəz etmir: hər kateqoriyanın içində «Təklif olunub / Əlavə olunanlar /
 * Rədd edilənlər» bölgüsü qalır.
 */
@Composable
private fun CategoryRow(
    selected: String,
    countOf: (String) -> Int,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SuggestionCategory.ALL.forEach { category ->
            val label = suggestionCategoryLabel(category)
            val count = countOf(category)

            Chip(
                selected = selected == category,
                onClick = { onSelect(category) },
                label = {
                    Text(
                        text = if (count > 0) "$label $count" else label,
                        style = typography.labelMedium,
                        maxLines = 1,
                    )
                },
            )
        }
    }
}

@Composable
private fun SuggestionCard(
    suggestion: Suggestion,
    voted: Boolean,
    /** `null` → səs düyməsi əvəzinə sadəcə say (bax «Əlavə olunanlar» bölməsi). */
    onVote: (() -> Unit)?,
    /** Mediaya toxunanda həmin təklifin hekayəsini açır. */
    onOpenStory: () -> Unit,
    /** Bu cihaz artıq bildiribmi — düymə «Şikayət edildi» olur və bir daha açılmır. */
    reported: Boolean,
    onReport: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceContainerLow)
            .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        VoteButton(count = suggestion.vote_count, voted = voted, onClick = onVote)

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Badge(
                    text = suggestionCategoryLabel(suggestion.category),
                    color = colorScheme.secondary,
                )

                if (suggestion.status != SuggestionStatus.OPEN) {
                    Spacer(Modifier.width(6.dp))
                    Badge(
                        text = suggestionStatusLabel(suggestion.status),
                        color = if (suggestion.status == SuggestionStatus.DONE) {
                            colorScheme.primary
                        } else {
                            colorScheme.tertiary
                        },
                    )
                }

                Spacer(Modifier.weight(1f))

                ReportButton(reported = reported, onClick = onReport)
            }

            Spacer(Modifier.height(8.dp))

            val note = suggestion.note?.takeIf { it.isNotBlank() }
            val rejected = suggestion.status == SuggestionStatus.REJECTED

            // Adminin qeydi — hekayədəki ilə **eyni mətn**. Əvvəllər yalnız hekayədə görünürdü,
            // yəni hekayə zolağını açmayan istifadəçi «funksiya haradadır» izahını heç görmürdü.
            if (note != null && !rejected) {
                Text(
                    text = note,
                    style = typography.bodySmall.withContentDirection(),
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary,
                )

                Spacer(Modifier.height(6.dp))
            }

            Text(
                text = suggestion.body,
                style = typography.bodyMedium.withContentDirection(),
                color = colorScheme.onSurface.alpha(0.9f),
            )

            // Rədd səbəbi mətnin **altındadır** və öz etiketi var: yuxarıdakı yer «bu funksiya
            // haradadır» qeydinindir (yaşıl, qalın) — rədd cavabını orada göstərmək onu əlavə
            // olunmuş funksiya kimi oxudardı. Mətn «Mənim təkliflərim» kartındakı ilə eynidir,
            // sadəcə orada yalnız göndərən görür, burada isə hamı: bölmənin mənası elə odur ki,
            // eyni təklif təkrar-təkrar gəlməsin.
            if (note != null && rejected) {
                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(Res.string.suggestionsAdminNoteLabel),
                    style = typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurfaceVariant,
                )

                Text(
                    text = note,
                    style = typography.bodySmall.withContentDirection(),
                    color = colorScheme.onSurface.alpha(0.85f),
                )
            }

            if (suggestion.media.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestion.media.forEach { item ->
                        CardMediaThumbnail(item = item, onClick = onOpenStory)
                    }
                }
            }
        }
    }
}

/**
 * Hər ictimai təklifin «Şikayət et» düyməsi (App Review 1.2 — istifadəçi məzmununu bildirmə yolu).
 *
 * Gizli menyuda deyil, kartın özündədir və mətnlə yazılıb: rəyçi də, istifadəçi də onu axtarmadan
 * görməlidir. Bildirildikdən sonra düymə sönür — eyni cihazın təkrarını serverdə kimlik olmadığı üçün
 * yalnız cihaz süzür.
 */
@Composable
private fun ReportButton(reported: Boolean, onClick: () -> Unit) {
    val label = stringResource(
        if (reported) Res.string.suggestionsReported else Res.string.suggestionsReportAction
    )
    val tint = colorScheme.onSurfaceVariant.alpha(if (reported) 0.6f else 0.9f)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = !reported, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(
                if (reported) Res.drawable.dr_icon_check else Res.drawable.dr_icon_report_problem
            ),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = label,
            style = typography.labelSmall,
            color = tint,
            maxLines = 1,
        )
    }
}

/** Səbəb seçimi. Səbəb məcburidir, amma «Başqa səbəb» də qəbul olunur — mətn sahəsi yoxdur. */
@Composable
private fun SuggestionReportDialog(onClose: () -> Unit, onSend: (String) -> Unit) {
    var reason by rememberSaveable { mutableStateOf(SuggestionReportReason.OFFENSIVE) }

    AlertDialog(
        isOpen = true,
        onClose = onClose,
        title = stringResource(Res.string.suggestionsReportTitle),
        actions = listOf(
            AlertDialogAction(
                text = stringResource(Res.string.strLabelCancel),
                style = AlertDialogActionStyle.Default,
            ),
            AlertDialogAction(
                text = stringResource(Res.string.suggestionsReportSend),
                style = AlertDialogActionStyle.Primary,
                onClick = { onSend(reason) },
            ),
        ),
    ) {
        Column {
            Text(
                text = stringResource(Res.string.suggestionsReportMessage),
                style = typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            SuggestionReportReason.ALL.forEach { value ->
                RadioItem(
                    titleStr = suggestionReportReasonLabel(value),
                    selected = reason == value,
                    onClick = { reason = value },
                )
            }
        }
    }
}

/**
 * Kartdakı kiçik media önizləməsi — toxunanda təklifin hekayəsi açılır.
 * Videonun qapağı üstündə oynatma nişanı ilə görünür.
 */
@Composable
private fun CardMediaThumbnail(item: SuggestionMedia, onClick: () -> Unit) {
    val preview = rememberStoryCover(item)

    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (preview != null) {
            Image(
                bitmap = preview,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        if (item.isVideo || preview == null) {
            Icon(
                painter = painterResource(
                    if (item.isVideo) Res.drawable.ic_play else Res.drawable.dr_icon_feature
                ),
                contentDescription = null,
                tint = if (preview != null) Color.White else colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun VoteButton(count: Int, voted: Boolean, onClick: (() -> Unit)?) {
    val done = onClick == null
    val filled = voted && !done
    val tint = if (filled) colorScheme.onPrimary else colorScheme.primary

    Surface(
        modifier = Modifier
            .width(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = if (filled) colorScheme.primary else colorScheme.primary.alpha(0.1f),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(
                    if (done) Res.drawable.dr_icon_check else Res.drawable.ic_arrow_up
                ),
                contentDescription = if (done) null else stringResource(Res.string.suggestionsVoteAction),
                tint = tint,
                modifier = Modifier.size(18.dp),
            )

            Text(
                text = count.toString(),
                style = typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
        }
    }
}

@Composable
private fun MySuggestionCard(ticket: SuggestionTicket) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceContainerLow)
            .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge(
                text = suggestionCategoryLabel(ticket.category),
                color = colorScheme.secondary,
            )

            Spacer(Modifier.width(6.dp))

            Badge(
                text = suggestionSubmissionStatusLabel(ticket.status),
                color = when (ticket.status) {
                    SuggestionSubmissionStatus.APPROVED -> colorScheme.primary
                    SuggestionSubmissionStatus.REJECTED -> colorScheme.error
                    else -> colorScheme.tertiary
                },
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = ticket.body,
            style = typography.bodyMedium.withContentDirection(),
            color = colorScheme.onSurface.alpha(0.9f),
        )

        ticket.admin_note?.takeIf { it.isNotBlank() }?.let { note ->
            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(Res.string.suggestionsAdminNoteLabel),
                style = typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurfaceVariant,
            )

            Text(
                text = note,
                style = typography.bodySmall.withContentDirection(),
                color = colorScheme.onSurface.alpha(0.85f),
            )
        }
    }
}

/** Siyahını «Təklif olunub» və «Əlavə olunanlar» deyə ikiyə bölən başlıq. */
@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun Badge(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(color = color.alpha(0.12f), shape = RoundedCornerShape(8.dp)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
        )
    }
}
