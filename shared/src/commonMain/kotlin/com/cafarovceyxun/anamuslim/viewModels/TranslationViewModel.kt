package com.cafarovceyxun.anamuslim.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cafarovceyxun.anamuslim.api.JsonHelper
import com.cafarovceyxun.anamuslim.api.models.translation.TranslationBookInfoModel
import com.cafarovceyxun.anamuslim.components.transls.TranslModel
import com.cafarovceyxun.anamuslim.components.transls.TranslationGroupModel
import com.cafarovceyxun.anamuslim.compose.utils.DataLoadError
import com.cafarovceyxun.anamuslim.compose.utils.preferences.ReaderPreferences
import com.cafarovceyxun.anamuslim.repository.RepositoryProvider
import com.cafarovceyxun.anamuslim.repository.supabase.TranslationCatalogBook
import com.cafarovceyxun.anamuslim.repository.supabase.TranslationCatalogRepository
import com.cafarovceyxun.anamuslim.utils.supabase.SupabaseProvider
import io.github.jan.supabase.auth.auth
import com.cafarovceyxun.anamuslim.utils.AppLogger
import com.cafarovceyxun.anamuslim.utils.managers.HadithSyncProvider
import com.cafarovceyxun.anamuslim.utils.managers.ResourceDownloadStatus
import com.cafarovceyxun.anamuslim.utils.managers.TranslationDownloadProvider
import com.cafarovceyxun.anamuslim.utils.managers.TranslationPlatformHooks
import com.cafarovceyxun.anamuslim.utils.managers.TranslationVisibilitySync
import com.cafarovceyxun.anamuslim.utils.network.canProceedOnline
import com.cafarovceyxun.anamuslim.utils.reader.TranslUtils
import com.cafarovceyxun.anamuslim.utils.reader.factory.QuranTranslationFactory
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.strMsgTranslDownloaded
import com.cafarovceyxun.anamuslim.resources.strMsgTranslFailedToDownload
import com.cafarovceyxun.anamuslim.resources.strMsgTranslSelectionLimit
import com.cafarovceyxun.anamuslim.resources.strMsgTryLater
import com.cafarovceyxun.anamuslim.resources.strTitleFailed
import com.cafarovceyxun.anamuslim.resources.strTitleInfo
import com.cafarovceyxun.anamuslim.resources.strTitleSuccess
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.getString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

data class TranslationUiState(
    val isLoading: Boolean = true,
    val translationGroups: List<TranslationGroupModel> = emptyList(),
    val selectedSlugs: Set<String> = emptySet(),
    val saveTranslationChanges: Boolean = true,
    val searchQuery: String = "",
    val error: DataLoadError? = null,
    val isForceUpdating: Boolean = false,
    val isForceUpdated: Boolean = false,
    val downloadStates: Map<String, ResourceDownloadStatus> = emptyMap(),
    val hadithSyncStatus: ResourceDownloadStatus = ResourceDownloadStatus.Idle,
    val isHadithDownloaded: Boolean = false
)

sealed interface TranslationEvent {
    object Refresh : TranslationEvent
    object RefreshQuiet : TranslationEvent
    data class Initialize(
        val initialSlugs: Set<String>,
        val saveTranslationChanges: Boolean
    ) : TranslationEvent

    data class ToggleGroup(val langCode: String) : TranslationEvent
    data class SelectionChanged(val translation: TranslModel, val isSelected: Boolean) :
        TranslationEvent

    data class Search(val query: String) : TranslationEvent
    data class DeleteTranslation(val slug: String) : TranslationEvent
    data class ForceUpdateTranslation(val slug: String) : TranslationEvent
    data class DownloadTranslation(val slug: String) : TranslationEvent
    data class CancelDownload(val slug: String) : TranslationEvent
    object SyncHadiths : TranslationEvent
    object CancelHadithSync : TranslationEvent
    object DeleteHadiths : TranslationEvent
}

sealed interface TranslationUiEvent {
    /**
     * [isError] ayırır: onbordinqin tərcümə addımı uğuru kartın özündə göstərir və yalnız alınmayan
     * yükləmə üçün dialoq açır.
     */
    data class ShowMessage(
        val title: String,
        val message: String?,
        val isError: Boolean = false,
    ) : TranslationUiEvent
}

class TranslationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TranslationUiState())
    val uiState: StateFlow<TranslationUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TranslationUiEvent>()
    val events: SharedFlow<TranslationUiEvent> = _events.asSharedFlow()

    /**
     * Slugs whose checkbox must be (re)applied once their download lands: a book the user asked to
     * download, or the one a force update deleted before re-fetching it.
     *
     * The selection is restored here rather than in the downloader because only the ViewModel knows
     * the selection limit and whether the caller wanted the change persisted.
     */
    private val pendingSelection = mutableSetOf<String>()

    /** The slug a force update is currently rebuilding, so its overlay can be closed on completion. */
    private var forceUpdatingSlug: String? = null

    init {
        TranslationDownloadProvider.source.initialize()
        HadithSyncProvider.source.initialize()

        viewModelScope.launch {
            val initialSlugs = ReaderPreferences.getTranslations()
            _uiState.update { it.copy(selectedSlugs = initialSlugs) }

            loadTranslations()
            observeDownloadStates()
            observeHadithState()
        }
    }

    private fun observeDownloadStates() {
        viewModelScope.launch {
            TranslationDownloadProvider.source.observeDownloads().collect { (key, status) ->
                updateDownloadStatus(key, status)
            }
        }
    }

    private fun observeHadithState() {
        val hadithDao = RepositoryProvider.hadithDatabase.hadithDao()
        viewModelScope.launch {
            hadithDao.getAllBooksFlow().collect { entities ->
                _uiState.update { it.copy(isHadithDownloaded = entities.isNotEmpty()) }
            }
        }
        viewModelScope.launch {
            HadithSyncProvider.source.observeSyncStatus().collect { status ->
                _uiState.update { it.copy(hadithSyncStatus = status) }
            }
        }
    }

    fun onEvent(event: TranslationEvent) {
        when (event) {
            is TranslationEvent.Refresh -> loadTranslations(force = true)
            is TranslationEvent.RefreshQuiet -> loadTranslations(silent = true)
            is TranslationEvent.Initialize -> _uiState.update {
                it.copy(
                    selectedSlugs = event.initialSlugs,
                    saveTranslationChanges = event.saveTranslationChanges
                )
            }

            is TranslationEvent.ToggleGroup -> toggleGroup(event.langCode)
            is TranslationEvent.SelectionChanged -> onSelectionChanged(
                event.translation,
                event.isSelected
            )

            is TranslationEvent.Search -> _uiState.update { it.copy(searchQuery = event.query) }
            is TranslationEvent.DeleteTranslation -> deleteTranslation(event.slug)
            is TranslationEvent.ForceUpdateTranslation -> forceUpdateTranslation(event.slug)
            is TranslationEvent.DownloadTranslation -> downloadTranslation(event.slug)
            is TranslationEvent.CancelDownload -> cancelDownload(event.slug)
            is TranslationEvent.SyncHadiths -> HadithSyncProvider.source.startSync()
            is TranslationEvent.CancelHadithSync -> HadithSyncProvider.source.stopSync()
            is TranslationEvent.DeleteHadiths -> deleteHadiths()
        }
    }

    private fun deleteHadiths() {
        viewModelScope.launch(Dispatchers.IO) {
            val hadithDao = RepositoryProvider.hadithDatabase.hadithDao()
            hadithDao.clearAll()
            RepositoryProvider.userRepository.deleteAllHadithHistories()
            // Məzmun getdi — ✓ nişanları artıq mövcud olmayan slug-lara işarə edirdi.
            RepositoryProvider.userRepository.deleteAllHadithReadProgress()
        }
    }


    private fun toggleGroup(langCode: String) {
        _uiState.update { state ->
            val updatedGroups = state.translationGroups.map { group ->
                if (group.langCode == langCode) {
                    group.copy(
                        isExpanded = !group.isExpanded
                    )
                } else {
                    group
                }
            }
            state.copy(translationGroups = updatedGroups)
        }
    }

    private fun onSelectionChanged(translation: TranslModel, isSelected: Boolean) {
        val slug = translation.bookInfo.slug

        if (!translation.isDownloaded && isSelected) {
            val currentSlugs = _uiState.value.selectedSlugs.toMutableSet()
            val succeed = TranslUtils.resolveSelectionChange(currentSlugs, slug, true)
            if (succeed) {
                _uiState.update { it.copy(selectedSlugs = currentSlugs.toSet()) }
                downloadTranslation(slug)
            } else {
                emitSelectionLimitMessage()
            }
            return
        }

        val state = _uiState.value
        val newSlugs = state.selectedSlugs.toMutableSet()
        val succeed = TranslUtils.resolveSelectionChange(newSlugs, slug, isSelected)
        if (!succeed) emitSelectionLimitMessage()

        if (succeed && state.saveTranslationChanges) {
            viewModelScope.launch {
                ReaderPreferences.setTranslations(newSlugs)
                if (newSlugs.isEmpty()) resetTranslationPrompt()
            }
        }

        if (succeed) {
            val selectedSlugs = newSlugs.toSet()
            _uiState.update { current ->
                current.copy(
                    selectedSlugs = selectedSlugs,
                    translationGroups = current.translationGroups.map { group ->
                        group.copy(
                            translations = ArrayList(
                                group.translations.map { t ->
                                    t.apply { isChecked = selectedSlugs.contains(t.bookInfo.slug) }
                                }
                            )
                        )
                    }
                )
            }
        }
    }

    /** The selection-limit dialog the former `TranslUtilsAndroid.resolveSelectionChange` popped. */
    private fun emitSelectionLimitMessage() {
        viewModelScope.launch {
            _events.emit(
                TranslationUiEvent.ShowMessage(
                    title = getString(Res.string.strTitleInfo),
                    message = getString(
                        Res.string.strMsgTranslSelectionLimit,
                        TranslUtils.TRANSL_MAX_SELECTION_LIMIT,
                    ),
                )
            )
        }
    }

    private fun forceUpdateTranslation(slug: String) {
        if (slug != "az") return

        // The book is deleted and re-downloaded, so its checkbox has to survive the round trip:
        // remember it here and let [onDownloadCompleted] put it back. Completion is handled by the
        // single [observeDownloadStates] collector — a second `collectLatest` per force update was
        // never cancelled, so every update leaked a collector that then re-fired with a stale
        // `wasSelected`.
        if (_uiState.value.selectedSlugs.contains(slug)) pendingSelection.add(slug)
        forceUpdatingSlug = slug
        _uiState.update { it.copy(isForceUpdating = true, isForceUpdated = false) }

        deleteTranslation(slug)

        val azBookInfo = TranslationBookInfoModel("az").apply {
            langCode = "az"
            langName = "Azərbaycan"
            bookName = "Azərbaycan dili"
            authorName = "Mürşüd Yusifoğlu"
            displayName = "Azərbaycan dili"
        }

        TranslationDownloadProvider.source.startDownload(azBookInfo)
    }

    private fun deleteTranslation(slug: String) {
        if (TranslUtils.isPrebuilt(slug)) {
            return
        }

        var updatedSelectedSlugs: Set<String> = emptySet()
        QuranTranslationFactory().use {
            it.deleteTranslation(slug)
            TranslationPlatformHooks.removeSlugFromSearchIndex?.invoke(slug)

            _uiState.update { current ->
                // Sətir siyahıdan **atılmır**, «yüklənməyib» olur: əvvəl atılırdı və kataloq kitabı
                // (məs. `az`) yeniləməyə qədər ekrandan itirdi, qrupu boşalan dil də ilə birlikdə.
                // Kataloqda olmayan yerli kitab isə aşağıdakı səssiz yeniləmədə düzəlir.
                val updatedGroups = current.translationGroups.map { group ->
                    group.copy(
                        translations = ArrayList(group.translations.map { t ->
                            if (t.bookInfo.slug == slug) {
                                TranslModel(t.bookInfo).apply {
                                    isDownloaded = false
                                    isChecked = false
                                }
                            } else t
                        })
                    )
                }

                updatedSelectedSlugs = current.selectedSlugs - slug
                current.copy(
                    translationGroups = updatedGroups,
                    selectedSlugs = updatedSelectedSlugs
                )
            }
        }

        viewModelScope.launch {
            ReaderPreferences.setTranslations(updatedSelectedSlugs)
            val readable = withContext(Dispatchers.IO) { hasReadableTranslation(updatedSelectedSlugs) }
            if (!readable) resetTranslationPrompt()
        }

        // Force update özü yeniləyir (yükləmə bitəndə); burada təkrarlasaq yarımçıq vəziyyət görünər.
        if (forceUpdatingSlug != slug) loadTranslations(silent = true)
    }

    private fun hasReadableTranslation(slugs: Set<String>): Boolean {
        if (slugs.isEmpty()) return false
        return QuranTranslationFactory().use { factory -> slugs.any { factory.isTranslationDownloaded(it) } }
    }

    /**
     * İstifadəçi tərcüməni bilərəkdən götürüb (silib və ya seçimi boşaldıb): oxucudakı xəbərdarlığın
     * əvvəlki «×»/«Sonra» bayraqları artıq köhnədir — onlar qalsa kart heç görünmürdü.
     */
    private suspend fun resetTranslationPrompt() {
        ReaderPreferences.setTranslationPromptDismissed(false)
        ReaderPreferences.setTranslationPromptSnoozeUntil(0L)
    }


    fun loadTranslations(
        silent: Boolean = false,
        @Suppress("UNUSED_PARAMETER") force: Boolean = false
    ) {
        _uiState.update { it.copy(isLoading = !silent, error = null) }

        viewModelScope.launch {
            val currentSlugs = _uiState.value.selectedSlugs

            try {
                // Translations come only from Supabase: the single `az` book from the Postgres
                // `translations` table, added inside mergeTranslations. There is no remote
                // manifest to fetch, so the list is built entirely from local state and works
                // offline (the actual `az` download still needs the network, separately).
                // Kataloq serverdən gəlir (`quran_translation_books`): hansı kitabların olduğunu
                // və hansının artıq hamıya açıq olduğunu o deyir. Şəbəkə yoxdursa keş, keş də
                // boşdursa `FALLBACK` qalır — siyahı heç vaxt boşalmır.
                // IO-da: `cached()` DataStore isinməyibsə `runBlocking`-ə düşür, bu isə əsas ipdir.
                val catalog = withContext(Dispatchers.IO) { TranslationCatalogRepository.refresh() }
                val signedIn = SupabaseProvider.client.auth.currentSessionOrNull() != null

                // Kataloqda bağlanmış kitab (`is_public = false`) cihazda qalıbsa burada silinir:
                // əks halda siyahı onu «kataloqdan çıxarılmış yerli kitab» sayıb geri qaytarır,
                // oxucu isə yerli bazadan oxuduğu üçün mətn ekranda qalırdı.
                TranslationVisibilitySync.purgeHidden(catalog, signedIn)
                val hiddenSlugs = TranslationVisibilitySync.hiddenSlugs(catalog, signedIn)
                val effectiveSlugs = currentSlugs - hiddenSlugs

                val translationGroups = withContext(Dispatchers.IO) {
                    mergeTranslations(
                        catalog = catalog,
                        signedIn = signedIn,
                        oldGroups = _uiState.value.translationGroups,
                        selectedSlugs = effectiveSlugs
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        translationGroups = translationGroups,
                        selectedSlugs = effectiveSlugs,
                        error = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.saveError(e, "TranslationViewModel.loadTranslations")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = DataLoadError.Failed
                    )
                }
            }
        }
    }

    /**
     * Kataloqdakı kitabları cihazda quraşdırılmış nüsxə ilə birləşdirir.
     *
     * Əvvəl burada koda yazılmış tək `az` girişi vardı; indi siyahı serverdəndir. Hazır olmayan
     * kitab (`is_public = false`) **yalnız girişdən sonra** görünür ki, admin onu yayımdan əvvəl
     * özü sınaya bilsin.
     */
    private fun mergeTranslations(
        catalog: List<TranslationCatalogBook>,
        signedIn: Boolean,
        oldGroups: List<TranslationGroupModel>,
        selectedSlugs: Set<String>
    ): List<TranslationGroupModel> {
        val translFactory = QuranTranslationFactory()
        val oldExpandedState = oldGroups.associate { it.langCode to it.isExpanded }
        val mergedGroups = mutableListOf<TranslationGroupModel>()

        try {
            val visible = catalog.filter { it.is_public || signedIn }
            val hidden = TranslationVisibilitySync.hiddenSlugs(catalog, signedIn)
            val localBooks = translFactory.getAvailableTranslationBooksInfo()
            val availableMap = mutableMapOf<String, MutableList<TranslModel>>()

            visible.forEach { book ->
                // Cihazdakı nüsxə varsa onun adları saxlanılır (istifadəçi onu belə tanıyır),
                // yoxdursa kataloqdakı yazı işlədilir.
                val bookInfo = localBooks[book.slug] ?: book.toBookInfo()
                val model = TranslModel(bookInfo).apply {
                    isDownloaded = translFactory.isTranslationDownloaded(book.slug)
                    isChecked = selectedSlugs.contains(book.slug)
                }
                availableMap.getOrPut(book.lang_code) { mutableListOf() }.add(model)
            }

            // Kataloqda olmayan, amma cihazda qalan kitab (məs. kataloqdan çıxarılıb) itməsin —
            // istifadəçi onu özü silənə qədər siyahıda qalır.
            localBooks.forEach { (slug, bookInfo) ->
                if (visible.any { it.slug == slug }) return@forEach
                // Kataloq onu qəsdən bağlayıb — «kataloqda yoxdur» deyil, «hələ hazır deyil».
                if (slug in hidden) return@forEach
                val model = TranslModel(bookInfo).apply {
                    isDownloaded = true
                    isChecked = selectedSlugs.contains(slug)
                }
                availableMap.getOrPut(bookInfo.langCode.ifBlank { "az" }) { mutableListOf() }.add(model)
            }

            availableMap.forEach { (langCode, translations) ->
                val groupModel = TranslationGroupModel(langCode)
                groupModel.langName = translations.firstOrNull()?.bookInfo?.langName ?: langCode
                groupModel.translations = ArrayList(translations)

                val wasExpanded = oldExpandedState[langCode] ?: false
                groupModel.isExpanded = wasExpanded || translations.any { it.isChecked }
                mergedGroups.add(groupModel)
            }
        } finally {
            translFactory.close()
        }

        return mergedGroups
    }

    private fun readTranslInfo(
        langCode: String,
        slug: String,
        translObject: JsonObject
    ): TranslModel {
        val bookInfo = TranslationBookInfoModel(slug)
        bookInfo.langCode = langCode
        bookInfo.bookName = translObject["book"]?.jsonPrimitive?.contentOrNull ?: ""
        bookInfo.authorName = translObject["author"]?.jsonPrimitive?.contentOrNull ?: ""
        bookInfo.displayName = translObject["displayName"]?.jsonPrimitive?.contentOrNull ?: ""
        bookInfo.langName = translObject["langName"]?.jsonPrimitive?.contentOrNull ?: ""
        bookInfo.lastUpdated = translObject["lastUpdated"]?.jsonPrimitive?.longOrNull ?: -1
        bookInfo.downloadPath = translObject["downloadPath"]?.jsonPrimitive?.contentOrNull ?: ""
        return TranslModel(bookInfo)
    }

    private fun downloadTranslation(slug: String) {
        val model = findTranslationBySlug(slug) ?: return
        val bookInfo = model.bookInfo

        // A book the user just asked to download should come back checked. The row shows a download
        // icon instead of a checkbox until the book is stored, so this tap is the only place the
        // intent can be recorded; [onDownloadCompleted] applies it.
        pendingSelection.add(bookInfo.slug)

        if (TranslationDownloadProvider.source.isDownloading(bookInfo.slug)) {
            updateDownloadStatus(bookInfo.slug, ResourceDownloadStatus.Started)
            return
        }

        if (isTranslationDownloaded(bookInfo.slug)) {
            updateDownloadStatus(bookInfo.slug, ResourceDownloadStatus.Completed)
            return
        }

        viewModelScope.launch {
            if (!canProceedOnline()) {
                pendingSelection.remove(bookInfo.slug)
                return@launch
            }

            updateDownloadStatus(bookInfo.slug, ResourceDownloadStatus.Started)
            TranslationDownloadProvider.source.startDownload(bookInfo)
        }
    }

    private fun cancelDownload(key: String) {
        TranslationDownloadProvider.source.stopDownload(key)
        updateDownloadStatus(key, ResourceDownloadStatus.Cancelled)
    }

    private fun updateDownloadStatus(slug: String, status: ResourceDownloadStatus) {
        when (status) {
            is ResourceDownloadStatus.Completed -> onDownloadCompleted(slug)

            is ResourceDownloadStatus.Failed -> {
                onDownloadEnded(slug)
                viewModelScope.launch {
                    val bookName = findTranslationBySlug(slug)?.bookInfo?.bookName ?: slug
                    _events.emit(
                        TranslationUiEvent.ShowMessage(
                            title = getString(Res.string.strTitleFailed),
                            message = getString(
                                Res.string.strMsgTranslFailedToDownload,
                                bookName
                            ) + " " + getString(Res.string.strMsgTryLater),
                            isError = true,
                        )
                    )
                }
            }

            is ResourceDownloadStatus.Cancelled -> onDownloadEnded(slug)

            else -> _uiState.update { it.copy(downloadStates = it.downloadStates + (slug to status)) }
        }
    }

    /** Clears the row's progress and any pending selection after a download that produced no book. */
    private fun onDownloadEnded(slug: String) {
        pendingSelection.remove(slug)
        val wasForceUpdating = forceUpdatingSlug == slug
        if (wasForceUpdating) forceUpdatingSlug = null

        _uiState.update { state ->
            state.copy(
                downloadStates = state.downloadStates - slug,
                isForceUpdating = if (wasForceUpdating) false else state.isForceUpdating,
                isForceUpdated = if (wasForceUpdating) false else state.isForceUpdated,
            )
        }
    }

    /**
     * Marks the book as downloaded and restores the checkbox [pendingSelection] was holding for it,
     * so a fresh download comes back checked and a force update keeps the selection it had.
     */
    private fun onDownloadCompleted(slug: String) {
        val wantsSelection = pendingSelection.remove(slug)
        val wasForceUpdating = forceUpdatingSlug == slug
        if (wasForceUpdating) forceUpdatingSlug = null

        val state = _uiState.value
        val newSlugs = state.selectedSlugs.toMutableSet()
        // Silently skipped when the limit is already reached: the download itself succeeded, and the
        // limit dialog belongs to an explicit tap on a checkbox, not to a finishing transfer.
        if (wantsSelection) TranslUtils.resolveSelectionChange(newSlugs, slug, true)
        val selectedSlugs = newSlugs.toSet()

        _uiState.update { current ->
            current.copy(
                downloadStates = current.downloadStates - slug,
                selectedSlugs = selectedSlugs,
                translationGroups = current.translationGroups.map { group ->
                    group.copy(translations = ArrayList(group.translations.map { t ->
                        if (t.bookInfo.slug == slug) {
                            t.apply {
                                isDownloaded = true
                                isChecked = selectedSlugs.contains(slug)
                            }
                        } else t
                    }))
                },
                isForceUpdating = if (wasForceUpdating) false else current.isForceUpdating,
                isForceUpdated = if (wasForceUpdating) true else current.isForceUpdated,
            )
        }

        viewModelScope.launch {
            if (state.saveTranslationChanges && selectedSlugs.contains(slug)) {
                ReaderPreferences.setTranslations(selectedSlugs)
            }

            val bookName = findTranslationBySlug(slug)?.bookInfo?.bookName ?: slug
            _events.emit(
                TranslationUiEvent.ShowMessage(
                    title = getString(Res.string.strTitleSuccess),
                    message = getString(Res.string.strMsgTranslDownloaded, bookName)
                )
            )
        }

        if (wasForceUpdating) {
            // The row was removed from the groups by `deleteTranslation`; rebuild it, then let the
            // "updated" overlay linger briefly before it fades.
            loadTranslations(silent = true)
            viewModelScope.launch {
                delay(2000)
                _uiState.update { it.copy(isForceUpdated = false) }
            }
        }
    }

    private fun findTranslationBySlug(slug: String): TranslModel? {
        return _uiState.value.translationGroups.flatMap { it.translations }.find { it.bookInfo.slug == slug }
    }

    private fun isTranslationDownloaded(slug: String): Boolean {
        val translFactory = QuranTranslationFactory()
        try {
            return translFactory.isTranslationDownloaded(slug) == true
        } finally {
            translFactory.close()
        }
    }
}
