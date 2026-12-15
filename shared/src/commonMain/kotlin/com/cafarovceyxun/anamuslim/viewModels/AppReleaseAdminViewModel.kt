package com.cafarovceyxun.anamuslim.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cafarovceyxun.anamuslim.utils.app.ApkInfo
import com.cafarovceyxun.anamuslim.utils.app.ApkInspectorProvider
import com.cafarovceyxun.anamuslim.utils.app.AppUpdateChecker
import com.cafarovceyxun.anamuslim.utils.app.ReleaseAdminRepository
import com.cafarovceyxun.anamuslim.utils.app.ReleaseBuild
import com.cafarovceyxun.anamuslim.utils.app.UpdatePolicy
import com.cafarovceyxun.anamuslim.utils.app.apkRejection
import com.cafarovceyxun.anamuslim.utils.app.policyRejection
import com.cafarovceyxun.anamuslim.utils.extensions.runCatchingCancellable
import com.cafarovceyxun.anamuslim.utils.supabase.ApkStorage
import com.cafarovceyxun.anamuslim.utils.univ.AppFileSystem
import com.cafarovceyxun.anamuslim.utils.univ.PickedLargeFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath

/** The APK tab's upload pipeline: pick → inspect → (admin confirms) → upload → draft row. */
sealed interface ApkUploadState {
    data object Idle : ApkUploadState
    data object Inspecting : ApkUploadState

    /** Read and accepted; waits for the admin to write the notes and press "Yüklə". */
    data class Ready(val file: PickedLargeFile, val info: ApkInfo) : ApkUploadState
    data class Uploading(val info: ApkInfo, val fraction: Float) : ApkUploadState
    data class Failed(val message: String) : ApkUploadState
}

/** One line under the list: what the last action did. */
data class AdminNote(val text: String, val isError: Boolean)

/**
 * Settings → Admin → «Buraxılışlar»: the release history of each channel (`app_builds`) and its
 * forced-update policy (`app_update_policy`), edited in the app — the same model as Lisany's web panel.
 *
 * Every build is its own row: an APK goes up as a **draft** (file read and checked first), is then
 * **published** to a share of installs (rollout), and can be **halted** and published again. Store
 * channels get draft rows too, published once the store has released that build.
 */
class AppReleaseAdminViewModel : ViewModel() {
    private val _builds = MutableStateFlow<List<ReleaseBuild>>(emptyList())
    val builds = _builds.asStateFlow()

    private val _policies = MutableStateFlow<Map<String, UpdatePolicy>>(emptyMap())
    val policies = _policies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    /** A write is in flight; the screen disables its buttons meanwhile. */
    private val _isBusy = MutableStateFlow(false)
    val isBusy = _isBusy.asStateFlow()

    private val _note = MutableStateFlow<AdminNote?>(null)
    val note = _note.asStateFlow()

    private val _apkState = MutableStateFlow<ApkUploadState>(ApkUploadState.Idle)
    val apkState = _apkState.asStateFlow()

    val canInspectApk: Boolean get() = ApkInspectorProvider.inspector.isAvailable

    fun buildsOf(platform: String): List<ReleaseBuild> = _builds.value.filter { it.platform == platform }

    fun clearNote() {
        _note.value = null
    }

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            runCatchingCancellable {
                _builds.value = ReleaseAdminRepository.fetchBuilds()
                _policies.value = ReleaseAdminRepository.fetchPolicies().associateBy { it.platform }
            }.onFailure { fail("Yüklənmədi", it) }
            _isLoading.value = false
        }
    }

    // ------------------------------------------------------------------ APK

    /**
     * Reads the picked file and checks it before anything is uploaded. The version is taken from the
     * APK itself, never from a form (docs/DEVELOPMENT.md → «Sistem seçicisinin nəticəsi …»).
     */
    fun inspectApk(file: PickedLargeFile) {
        val current = _apkState.value
        if (current is ApkUploadState.Uploading || current is ApkUploadState.Inspecting) return deleteCopy(file)
        (current as? ApkUploadState.Ready)?.let { if (it.file.path != file.path) deleteCopy(it.file) }
        _apkState.value = ApkUploadState.Inspecting
        viewModelScope.launch {
            val info = withContext(Dispatchers.IO) { ApkInspectorProvider.inspector.inspect(file.path) }
            val rejection = if (info == null) {
                "Fayl oxunmadı — APK deyil və ya zədəlidir (${file.name})."
            } else {
                apkRejection(info, buildsOf(AppUpdateChecker.CHANNEL_ANDROID_APK))
            }
            if (info == null || rejection != null) {
                _apkState.value = ApkUploadState.Failed(rejection ?: "")
                deleteCopy(file)
            } else {
                _apkState.value = ApkUploadState.Ready(file, info)
            }
        }
    }

    fun cancelApk() {
        (_apkState.value as? ApkUploadState.Ready)?.let { deleteCopy(it.file) }
        _apkState.value = ApkUploadState.Idle
    }

    /** Uploads the inspected APK and records it as a draft; the file is removed again if the row fails. */
    fun uploadApk(notes: Map<String, List<String>>) {
        val ready = _apkState.value as? ApkUploadState.Ready ?: return
        val info = ready.info
        val name = ApkStorage.fileName(info.versionCode)
        _apkState.value = ApkUploadState.Uploading(info, 0f)
        viewModelScope.launch {
            var lastPercent = -1
            try {
                val sentSha = ApkStorage.upload(ready.file.path, name) { fraction ->
                    val percent = (fraction * 100).toInt()
                    if (percent != lastPercent) {
                        lastPercent = percent
                        _apkState.value = ApkUploadState.Uploading(info, percent / 100f)
                    }
                }.getOrThrow()
                if (sentSha != info.sha256) {
                    ApkStorage.delete(name)
                    error("göndərilən fayl yoxlanandan fərqlidir")
                }
                val row = runCatchingCancellable {
                    ReleaseAdminRepository.insertDraft(
                        platform = AppUpdateChecker.CHANNEL_ANDROID_APK,
                        versionCode = info.versionCode,
                        versionName = info.versionName,
                        notes = notes,
                        apk = info,
                    )
                }.onFailure { ApkStorage.delete(name) }.getOrThrow()
                _builds.value = listOf(row) + _builds.value
                _apkState.value = ApkUploadState.Idle
                _note.value = AdminNote("Qaralama yaradıldı: ${info.versionName} ($name). Siyahıda «Dərc et».", false)
            } catch (e: CancellationException) {
                _apkState.value = ApkUploadState.Idle
                throw e
            } catch (e: Exception) {
                _apkState.value = ApkUploadState.Failed("Yüklənmədi: ${e.message ?: e::class.simpleName}")
            } finally {
                deleteCopy(ready.file)
            }
        }
    }

    private fun deleteCopy(file: PickedLargeFile) {
        AppFileSystem.delete(file.path.toPath())
    }

    // ------------------------------------------------------------------ store drafts

    fun createStoreDraft(platform: String, versionCode: Long, versionName: String, notes: Map<String, List<String>>) {
        if (versionCode <= 0 || versionName.isBlank()) {
            _note.value = AdminNote("Versiya nömrəsi və adı lazımdır.", true)
            return
        }
        if (buildsOf(platform).any { it.version_code == versionCode }) {
            _note.value = AdminNote("$versionCode artıq var.", true)
            return
        }
        write("Qaralama yaradıldı: $versionName") {
            val row = ReleaseAdminRepository.insertDraft(platform, versionCode, versionName.trim(), notes)
            _builds.value = listOf(row) + _builds.value
        }
    }

    // ------------------------------------------------------------------ status

    /**
     * Publishes [build] to [rolloutPercent] of installs (always 100 on a store channel). For an APK the
     * file is checked first: a published row whose file is missing would offer a download that fails.
     * Also used to change the rollout of a build that is already published.
     */
    fun publish(build: ReleaseBuild, rolloutPercent: Int) {
        val id = build.id ?: return
        val isApk = build.platform == AppUpdateChecker.CHANNEL_ANDROID_APK
        val percent = if (isApk) rolloutPercent.coerceIn(1, 100) else 100
        write("Dərc olundu: ${build.version_name} — $percent%") {
            build.apk_path?.let { if (!ApkStorage.exists(it)) error("APK faylı serverdə yoxdur ($it)") }
            replace(ReleaseAdminRepository.setStatus(id, ReleaseBuild.STATUS_PUBLISHED, percent))
        }
    }

    fun halt(build: ReleaseBuild) {
        val id = build.id ?: return
        write("Dayandırıldı: ${build.version_name}") {
            replace(ReleaseAdminRepository.setStatus(id, ReleaseBuild.STATUS_HALTED, build.rollout_percent))
        }
    }

    fun saveNotes(build: ReleaseBuild, versionName: String, notes: Map<String, List<String>>) {
        val id = build.id ?: return
        if (versionName.isBlank()) {
            _note.value = AdminNote("Versiya adı boş ola bilməz.", true)
            return
        }
        write("Yadda saxlanıldı: $versionName") { replace(ReleaseAdminRepository.setNotes(id, versionName.trim(), notes)) }
    }

    /** Drafts only; an APK draft's file goes with it. */
    fun deleteDraft(build: ReleaseBuild) {
        val id = build.id ?: return
        write("Qaralama silindi: ${build.version_name}") {
            ReleaseAdminRepository.deleteDraft(id)
            _builds.value = _builds.value.filterNot { it.id == id }
            build.apk_path?.let { ApkStorage.delete(it) }
        }
    }

    // ------------------------------------------------------------------ policy

    fun savePolicy(policy: UpdatePolicy) {
        policyRejection(policy.min_supported_version_code, buildsOf(policy.platform))?.let {
            _note.value = AdminNote(it, true)
            return
        }
        write("Siyasət yadda saxlanıldı") {
            val saved = ReleaseAdminRepository.savePolicy(policy)
            _policies.value = _policies.value + (saved.platform to saved)
        }
    }

    // ------------------------------------------------------------------

    private fun replace(row: ReleaseBuild) {
        _builds.value = _builds.value.map { if (it.id == row.id) row else it }
    }

    private fun write(success: String, block: suspend () -> Unit) {
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            runCatchingCancellable { block() }
                .onSuccess {
                    _note.value = AdminNote(success, false)
                    // The admin's own device should see the change now, not after the six-hour throttle.
                    AppUpdateChecker.invalidateThrottle()
                    AppUpdateChecker.refresh(force = true)
                }
                .onFailure { fail("Alınmadı", it) }
            _isBusy.value = false
        }
    }

    private fun fail(prefix: String, e: Throwable) {
        val text = if (e is ReleaseAdminRepository.BlockedException) {
            "$prefix: yazılmadı — admin hesabı ilə giriş etdiyinizə əmin olun (RLS)."
        } else {
            "$prefix: ${e.message ?: e::class.simpleName}"
        }
        _note.value = AdminNote(text, true)
    }
}
