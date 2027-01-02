package com.cafarovceyxun.anamuslim.compose.screens.hajj

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialog
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogAction
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogActionStyle
import com.cafarovceyxun.anamuslim.compose.components.reference.ReferencePeek
import com.cafarovceyxun.anamuslim.compose.components.reference.ReferencePeekItem
import com.cafarovceyxun.anamuslim.compose.screens.dua.DuaActions
import com.cafarovceyxun.anamuslim.compose.screens.dua.HajjEvidenceEditDialog
import com.cafarovceyxun.anamuslim.compose.screens.dua.LocalDuaActions
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.duaDeleteConfirmTitle
import com.cafarovceyxun.anamuslim.resources.duaDeleteEvidenceConfirm
import com.cafarovceyxun.anamuslim.resources.strLabelCancel
import com.cafarovceyxun.anamuslim.resources.strLabelDelete
import com.cafarovceyxun.anamuslim.utils.reader.ReaderUiHooks
import com.cafarovceyxun.anamuslim.utils.supabase.GuideEvidence
import com.cafarovceyxun.anamuslim.viewModels.AuthViewModel
import com.cafarovceyxun.anamuslim.viewModels.GuideEvidenceViewModel
import org.jetbrains.compose.resources.stringResource

/**
 * Bələdçilərin (Həcc, Namaz, Zəkat, Oruc, İman) ortaq qabığı: dəlillərin yüklənməsi, qaynaq vərəqi, admin redaktəsi və
 * silmə təsdiqi. Bələdçi yalnız səhifələrini verir ([content]).
 *
 * **Mənbəni oxucuda açmaq bələdçini bağlayır.** Bələdçi `Dialog`-dur: oxucu onun **altında** açılır və iOS-da
 * route push olunsa da dialoq üstdə qalır — «heç nə olmadı» kimi görünür. Ona görə qaynaq vərəqinə
 * (`DuaSourcePeekContent`) verilən [DuaActions] əvvəlcə [onLeave]-i çağırır; oxucudan qayıdanda bələdçi
 * həmin səhifədə, həmin yerdə yenidən açılır (`HomeGuidesViewModel`). [path] açıq səhifəyə aparan yoldur
 * ([GuidePlaces]).
 */
@Composable
internal fun GuideEvidenceHost(
    guideViewModel: GuideEvidenceViewModel,
    places: GuidePlaces,
    path: List<Any>,
    onLeave: () -> Unit,
    content: @Composable (byTopic: Map<String, List<GuideEvidence>>, actions: EvidenceActions) -> Unit,
) {
    // ⚠️ `viewModel { … }` — factory-siz `viewModel<T>()` iOS-da çökür (docs/DEVELOPMENT.md).
    val authViewModel = viewModel { AuthViewModel() }

    val evidence by guideViewModel.evidence.collectAsStateWithLifecycle()
    val isSaving by guideViewModel.isLoading.collectAsStateWithLifecycle()
    val revision by guideViewModel.revision.collectAsStateWithLifecycle()
    val session by authViewModel.session.collectAsStateWithLifecycle()

    // Oxucudakı seçim ekranı başqa instansiyadan yazır — bax `GuideEvidenceViewModel`-in sayğacı.
    LaunchedEffect(revision) { if (revision > 0) guideViewModel.refresh() }

    val byTopic = remember(evidence) { evidence.groupBy { it.topic } }

    // Qaynaq vərəqi bölmənin siyahısı ilə açılır — sürüşdürmə zikrlər və dəlillər boyu gedir.
    var peekItems by remember { mutableStateOf<List<ReferencePeekItem>>(emptyList()) }
    var peekIndex by remember { mutableStateOf<Int?>(null) }
    var editing by remember { mutableStateOf<GuideEvidence?>(null) }
    var deleting by remember { mutableStateOf<GuideEvidence?>(null) }

    val actions = remember(session != null) {
        EvidenceActions(
            isAuthorized = session != null,
            onOpenSource = { item, siblings ->
                // Zikrin qaynağı «Duanın qaynağı», qalanı «Dəlilin qaynağı» başlığı ilə açılır.
                peekItems = siblings.map { ReferencePeekItem.Source(it, isEvidence = !it.isDhikr) }
                peekIndex = siblings.indexOf(item).takeIf { it >= 0 }
            },
            onEdit = { editing = it },
            onDelete = { deleting = it },
        )
    }

    val outer = LocalDuaActions.current
    val guideActions = remember(outer, onLeave) {
        DuaActions(
            onOpenHadith = outer.onOpenHadith?.let { open -> { id: Long -> onLeave(); open(id) } },
            onOpenVerse = outer.onOpenVerse?.let { open -> { chapter: Int, verse: Int -> onLeave(); open(chapter, verse) } },
        )
    }

    CompositionLocalProvider(LocalDuaActions provides guideActions) {
        GuidePlaceHost(places, path) { content(byTopic, actions) }

        // Dua ekranının öz qaynaq vərəqi: tam hədis cihazdakı bazadan, çıxarış sarı vurğu ilə.
        // Provider-in **içindədir**: «aç» düyməsi bələdçini bağlayan `guideActions`-ı oxuyur.
        ReferencePeek(
            items = peekItems,
            index = peekIndex,
            onIndexChange = { peekIndex = it },
            hasMore = false,
            onOpenVerse = { chapterNo, range ->
                peekIndex = null
                onLeave()
                ReaderUiHooks.openVerseRange?.invoke(chapterNo, range.first, range.last)
            },
            onOpenHadith = null,
            onClose = { peekIndex = null },
        )
    }

    editing?.let { item ->
        HajjEvidenceEditDialog(
            evidence = item,
            isSaving = isSaving,
            onSave = { updated -> guideViewModel.updateEvidence(updated) { editing = null } },
            onDismiss = { editing = null },
        )
    }

    // Düymənin lambdası vəziyyəti basılan anda oxuyur; dialoq bağlananda `deleting` sıfırlanır —
    // id əvvəlcədən götürülür ki, ardıcıllıqdan asılı olmasın.
    val pendingDelete = deleting
    AlertDialog(
        isOpen = pendingDelete != null,
        onClose = { deleting = null },
        title = stringResource(Res.string.duaDeleteConfirmTitle),
        actions = listOf(
            AlertDialogAction(text = stringResource(Res.string.strLabelCancel)),
            AlertDialogAction(
                text = stringResource(Res.string.strLabelDelete),
                style = AlertDialogActionStyle.Danger,
                onClick = { pendingDelete?.id?.let { id -> guideViewModel.deleteEvidence(id) } },
            ),
        ),
    ) {
        Text(
            text = stringResource(Res.string.duaDeleteEvidenceConfirm),
            style = contentStyle(typography.bodyMedium),
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}
