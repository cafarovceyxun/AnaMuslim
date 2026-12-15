package com.cafarovceyxun.anamuslim.compose.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.compose.components.common.AppBar
import com.cafarovceyxun.anamuslim.compose.components.common.IconButton
import com.cafarovceyxun.anamuslim.compose.components.common.Loader
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialog
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogAction
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogActionStyle
import com.cafarovceyxun.anamuslim.compose.components.mainBottomNavigationOuterHeight
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_refresh
import com.cafarovceyxun.anamuslim.utils.app.ApkInfo
import com.cafarovceyxun.anamuslim.utils.app.AppUpdateChecker
import com.cafarovceyxun.anamuslim.utils.app.ReleaseBuild
import com.cafarovceyxun.anamuslim.utils.app.UpdatePolicy
import com.cafarovceyxun.anamuslim.utils.univ.rememberLargeFilePicker
import com.cafarovceyxun.anamuslim.viewModels.AdminNote
import com.cafarovceyxun.anamuslim.viewModels.ApkUploadState
import com.cafarovceyxun.anamuslim.viewModels.AppReleaseAdminViewModel
import org.jetbrains.compose.resources.painterResource

/** Languages the notes and the forced-update message are written in — the app's four locales. */
private val NOTE_LANGUAGES = listOf("az" to "Azərbaycanca", "en" to "İngiliscə", "tr" to "Türkcə", "ru" to "Rusca")

private const val APK = AppUpdateChecker.CHANNEL_ANDROID_APK

/**
 * Three channels, three histories. `android` is Google Play: Play installs read it, and so does the
 * 2026.11.15 APK (it predates the APK channel). `android_apk` is the `direct` build that updates
 * itself; `ios` is the App Store.
 */
private val CHANNELS = listOf(APK to "APK", "android" to "Google Play", "ios" to "App Store")

private val ROLLOUT_STEPS = listOf(1, 5, 10, 25, 50, 100)

/** What a dialog is open for. */
private sealed interface Pending {
    data class Publish(val build: ReleaseBuild) : Pending
    data class Halt(val build: ReleaseBuild) : Pending
    data class Delete(val build: ReleaseBuild) : Pending
    data class Edit(val build: ReleaseBuild) : Pending
    data class Policy(val policy: UpdatePolicy, val previousMin: Long) : Pending
}

/**
 * Admin → «Buraxılışlar»: every build of a channel is its own row (`app_builds`) — draft, published to
 * a share of installs, halted — and the channel's forced-update minimum is a separate policy
 * (`app_update_policy`). Builds up to 2026.12.07 read the older `app_releases`, which the server keeps
 * in step by itself.
 */
@Composable
fun AppReleaseManagementScreen() {
    val vm = viewModel { AppReleaseAdminViewModel() }
    val allBuilds by vm.builds.collectAsState()
    val policies by vm.policies.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val isBusy by vm.isBusy.collectAsState()
    val note by vm.note.collectAsState()
    val apkState by vm.apkState.collectAsState()

    var channel by rememberSaveable { mutableStateOf(APK) }
    var pending by remember { mutableStateOf<Pending?>(null) }

    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppBar(
                title = "Buraxılışlar",
                actions = { IconButton(painter = painterResource(Res.drawable.dr_icon_refresh)) { vm.load() } },
            )
        },
    ) { padding ->
        if (isLoading && allBuilds.isEmpty()) {
            Loader(fill = true)
            return@Scaffold
        }
        val builds = allBuilds.filter { it.platform == channel }
        val policy = policies[channel] ?: UpdatePolicy(platform = channel)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                // The bottom nav floats over this destination; the scroll has to end above it.
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = mainBottomNavigationOuterHeight() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CHANNELS.forEach { (key, label) ->
                    FilterChip(
                        selected = channel == key,
                        onClick = { channel = key; vm.clearNote() },
                        label = { Text(label) },
                    )
                }
            }

            note?.let { ResultNote(it) }

            if (channel == APK) {
                ApkUploadCard(
                    state = apkState,
                    canInspect = vm.canInspectApk,
                    onPicked = vm::inspectApk,
                    onUpload = vm::uploadApk,
                    onCancel = vm::cancelApk,
                )
            } else {
                StoreDraftCard(
                    key = channel,
                    busy = isBusy,
                    onCreate = { code, name, notes -> vm.createStoreDraft(channel, code, name, notes) },
                )
            }

            SectionTitle("Tarixçə")
            if (builds.isEmpty()) {
                Hint("Hələ build yoxdur.")
            }
            builds.forEach { build ->
                BuildCard(build = build, busy = isBusy, onAction = { pending = it })
            }

            // `key(channel)` inside: switching tabs rebuilds the form from the other channel's policy.
            PolicyCard(
                key = channel,
                policy = policy,
                busy = isBusy,
                onSave = { pending = Pending.Policy(it, policy.min_supported_version_code) },
            )
        }
    }

    PendingDialog(
        pending = pending,
        onClose = { pending = null },
        onPublish = vm::publish,
        onHalt = vm::halt,
        onDelete = vm::deleteDraft,
        onSaveNotes = vm::saveNotes,
        onSavePolicy = vm::savePolicy,
    )
}

// ---------------------------------------------------------------------------------------- APK

@Composable
private fun ApkUploadCard(
    state: ApkUploadState,
    canInspect: Boolean,
    onPicked: (com.cafarovceyxun.anamuslim.utils.univ.PickedLargeFile) -> Unit,
    onUpload: (Map<String, List<String>>) -> Unit,
    onCancel: () -> Unit,
) {
    Card {
        SectionTitle("Yeni APK")
        if (!canInspect) {
            Hint("APK yalnız Android-dən yüklənir: fayldan paket, versiya və imza oxunur.")
            return@Card
        }
        Hint(
            "«direct» release build-in APK-sını seçin. Versiya, paket və imza fayldan oxunur və " +
                "yoxlanır; APK qaralama kimi yüklənir, dərc etmək ayrıca addımdır."
        )
        val picker = rememberLargeFilePicker { picked -> if (picked != null) onPicked(picked) }

        when (state) {
            ApkUploadState.Idle, is ApkUploadState.Failed -> {
                if (state is ApkUploadState.Failed) ResultNote(AdminNote(state.message, true))
                OutlinedButton(onClick = { picker.pick() }, shape = shapes.small, modifier = Modifier.fillMaxWidth()) {
                    Text("APK seç")
                }
            }

            ApkUploadState.Inspecting -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Hint("APK oxunur və yoxlanır…")
            }

            is ApkUploadState.Ready -> {
                ApkFacts(state.info)
                val notes = rememberNotes(key = "apk-${state.info.versionCode}", initial = emptyMap())
                NotesFields(notes)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onCancel, shape = shapes.small, modifier = Modifier.weight(1f)) {
                        Text("Ləğv et")
                    }
                    Button(onClick = { onUpload(notes.collect()) }, shape = shapes.small, modifier = Modifier.weight(1f)) {
                        Text("Yüklə (qaralama)")
                    }
                }
            }

            is ApkUploadState.Uploading -> {
                ApkFacts(state.info)
                LinearProgressIndicator(progress = { state.fraction }, modifier = Modifier.fillMaxWidth())
                Hint("Yüklənir… ${(state.fraction * 100).toInt()}%")
            }
        }
    }
}

@Composable
private fun ApkFacts(info: ApkInfo) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Fact("Versiya", "${info.versionName} (${info.versionCode})")
        Fact("Paket", info.packageName)
        Fact("minSdk", info.minSdk.toString())
        Fact("Ölçü", megabytes(info.size))
        Fact("İmza", info.signerSha256.singleOrNull()?.let { "${it.take(8)}…${it.takeLast(6)}" } ?: "—")
        Fact("SHA-256", "${info.sha256.take(8)}…${info.sha256.takeLast(6)}")
    }
}

// ---------------------------------------------------------------------------------------- store

@Composable
private fun StoreDraftCard(
    key: String,
    busy: Boolean,
    onCreate: (Long, String, Map<String, List<String>>) -> Unit,
) {
    var open by rememberSaveable(key) { mutableStateOf(false) }
    Card {
        SectionTitle(if (key == "ios") "Yeni App Store buraxılışı" else "Yeni Play buraxılışı")
        Hint(
            "Mağazaya göndərdiyiniz build-i qaralama kimi yazın; mağaza onu buraxandan sonra «Dərc et». " +
                "Dərc olunmamış build heç kimə göstərilmir."
        )
        if (!open) {
            OutlinedButton(onClick = { open = true }, shape = shapes.small, modifier = Modifier.fillMaxWidth()) {
                Text("Qaralama yarat")
            }
            return@Card
        }
        var code by rememberSaveable(key) { mutableStateOf("") }
        var name by rememberSaveable(key) { mutableStateOf("") }
        Field(code, { code = it.filter(Char::isDigit) }, if (key == "ios") "CFBundleVersion" else "versionCode", numeric = true)
        Field(name, { name = it }, "Versiya adı (məs. 2026.12.15)")
        val notes = rememberNotes(key = "store-$key", initial = emptyMap())
        NotesFields(notes)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open = false }, shape = shapes.small, modifier = Modifier.weight(1f)) { Text("Bağla") }
            Button(
                onClick = { onCreate(code.toLongOrNull() ?: 0L, name, notes.collect()) },
                enabled = !busy,
                shape = shapes.small,
                modifier = Modifier.weight(1f),
            ) { Text("Yarat") }
        }
    }
}

// ---------------------------------------------------------------------------------------- history

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildCard(build: ReleaseBuild, busy: Boolean, onAction: (Pending) -> Unit) {
    val isApk = build.platform == APK
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${build.version_name}  ·  ${build.version_code}",
                style = typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StatusChip(build)
        }
        val dates = buildList {
            build.published_at?.let { add("dərc: ${shortDate(it)}") }
            build.created_at?.let { add("yaradılıb: ${shortDate(it)}") }
        }
        if (dates.isNotEmpty()) Hint(dates.joinToString("  ·  "))
        if (isApk) {
            Hint(
                listOfNotNull(
                    build.apk_size?.let(::megabytes),
                    "minSdk ${build.min_sdk}",
                    build.apk_sha256?.let { "sha ${it.take(8)}…" },
                    build.signer_sha256?.let { "imza ${it.take(8)}…" },
                ).joinToString("  ·  ")
            )
        }
        build.releaseNotesFor(sequenceOf("az")).takeIf { it.isNotEmpty() }?.let { lines ->
            Text(
                text = lines.joinToString("\n") { "• $it" },
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            when (build.status) {
                ReleaseBuild.STATUS_DRAFT -> {
                    ActionButton("Dərc et", busy) { onAction(Pending.Publish(build)) }
                    ActionButton("Redaktə", busy) { onAction(Pending.Edit(build)) }
                    ActionButton("Sil", busy, danger = true) { onAction(Pending.Delete(build)) }
                }
                ReleaseBuild.STATUS_PUBLISHED -> {
                    if (isApk) ActionButton("Rollout", busy) { onAction(Pending.Publish(build)) }
                    ActionButton("Redaktə", busy) { onAction(Pending.Edit(build)) }
                    ActionButton("Dayandır", busy, danger = true) { onAction(Pending.Halt(build)) }
                }
                else -> {
                    ActionButton("Yenidən dərc et", busy) { onAction(Pending.Publish(build)) }
                    ActionButton("Redaktə", busy) { onAction(Pending.Edit(build)) }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(build: ReleaseBuild) {
    val (label, color) = when (build.status) {
        ReleaseBuild.STATUS_PUBLISHED ->
            (if (build.platform == APK && build.rollout_percent < 100) "Dərc · ${build.rollout_percent}%" else "Dərc olunub") to
                colorScheme.primary
        ReleaseBuild.STATUS_HALTED -> "Dayandırılıb" to colorScheme.error
        else -> "Qaralama" to colorScheme.onSurfaceVariant
    }
    Text(
        text = label,
        style = typography.labelSmall,
        color = color,
        modifier = Modifier
            .background(color.alpha(0.12f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

// ---------------------------------------------------------------------------------------- policy

@Composable
private fun PolicyCard(key: String, policy: UpdatePolicy, busy: Boolean, onSave: (UpdatePolicy) -> Unit) {
    // Keyed on the stored values too: a save (or a reload) refills the form from what the server kept.
    val stamp = "$key-${policy.updated_at}"
    var min by rememberSaveable(stamp) { mutableStateOf(policy.min_supported_version_code.toString()) }
    var storeUrl by rememberSaveable(stamp) { mutableStateOf(policy.store_url.orEmpty()) }
    val messages = NOTE_LANGUAGES.associate { (code, _) ->
        code to rememberSaveable(stamp, code) { mutableStateOf(policy.message[code].orEmpty()) }
    }

    Card {
        SectionTitle("Məcburi yeniləmə")
        Hint(
            "Bu nömrədən aşağı quraşdırmalar açılışda bloklanır və yeniləməyə yönləndirilir — yalnız " +
                "həddə çatan dərc olunmuş build varsa (yoxdursa yadda saxlanmır). 0 = blok yoxdur."
        )
        if (key == "android") {
            Hint("Bu kanalı Play quraşdırmaları və 2026.11.15 APK-sı oxuyur (o, APK kanalından əvvəlkidir).")
        }
        Field(min, { min = it.filter(Char::isDigit) }, "Minimum versiya", numeric = true)
        if (key != APK) {
            Field(storeUrl, { storeUrl = it }, "Mağaza linki (boş = tətbiqin öz linki)")
        }
        Text("Blok ekranındakı izah (boş = standart mətn)", style = typography.labelMedium, color = colorScheme.onSurface)
        NOTE_LANGUAGES.forEach { (code, label) ->
            val state = messages.getValue(code)
            Field(state.value, { state.value = it }, label, singleLine = false)
        }
        Button(
            onClick = {
                onSave(
                    policy.copy(
                        min_supported_version_code = min.toLongOrNull() ?: 0L,
                        store_url = storeUrl.trim().takeIf { key != APK && it.isNotEmpty() },
                        message = messages.mapValues { it.value.value.trim() }.filterValues(String::isNotEmpty),
                    )
                )
            },
            enabled = !busy,
            shape = shapes.small,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Siyasəti yadda saxla") }
        policy.updated_at?.let { Hint("Son dəyişiklik: ${shortDate(it)}") }
    }
}

// ---------------------------------------------------------------------------------------- dialogs

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PendingDialog(
    pending: Pending?,
    onClose: () -> Unit,
    onPublish: (ReleaseBuild, Int) -> Unit,
    onHalt: (ReleaseBuild) -> Unit,
    onDelete: (ReleaseBuild) -> Unit,
    onSaveNotes: (ReleaseBuild, String, Map<String, List<String>>) -> Unit,
    onSavePolicy: (UpdatePolicy) -> Unit,
) {
    when (pending) {
        null -> Unit

        is Pending.Publish -> {
            val build = pending.build
            val isApk = build.platform == APK
            var percent by remember(build.id) {
                mutableIntStateOf(if (build.status == ReleaseBuild.STATUS_PUBLISHED) build.rollout_percent else if (isApk) 10 else 100)
            }
            AlertDialog(
                isOpen = true,
                onClose = onClose,
                title = if (build.status == ReleaseBuild.STATUS_PUBLISHED) "Rollout — ${build.version_name}" else "Dərc et — ${build.version_name}",
                actions = listOf(
                    AlertDialogAction("Ləğv et", onClick = onClose),
                    AlertDialogAction("Təsdiqlə", AlertDialogActionStyle.Primary) { onPublish(build, percent) },
                ),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isApk) {
                        Hint("Quraşdırmaların neçə faizi bu yeniləməni görsün? Hər cihazın sabit nömrəsi var — faizi artırdıqca yeni cihazlar qoşulur, görənlər görməyə davam edir.")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ROLLOUT_STEPS.forEach { step ->
                                FilterChip(selected = percent == step, onClick = { percent = step }, label = { Text("$step%") })
                            }
                        }
                        Hint("Məcburi yeniləmə (minimum) rollout-a baxmır: həddən aşağı hər kəs bu build-ə yönləndirilir.")
                    } else {
                        Hint("Mağaza bu build-i artıq buraxıbmı? Dərc olunanda bütün quraşdırmalar onu yeniləmə kimi görür.")
                    }
                }
            }
        }

        is Pending.Halt -> AlertDialog(
            isOpen = true,
            onClose = onClose,
            title = "Dayandır — ${pending.build.version_name}",
            actions = listOf(
                AlertDialogAction("Ləğv et", onClick = onClose),
                AlertDialogAction("Dayandır", AlertDialogActionStyle.Danger) { onHalt(pending.build) },
            ),
        ) {
            Hint("Yeni cihazlara təklif olunmayacaq; əvvəlki dərc olunmuş build yenidən ən sonuncu olur. Sonra yenidən dərc etmək olar.")
        }

        is Pending.Delete -> AlertDialog(
            isOpen = true,
            onClose = onClose,
            title = "Qaralamanı sil — ${pending.build.version_name}",
            actions = listOf(
                AlertDialogAction("Ləğv et", onClick = onClose),
                AlertDialogAction("Sil", AlertDialogActionStyle.Danger) { onDelete(pending.build) },
            ),
        ) {
            Hint(if (pending.build.apk_path != null) "Sətir və serverdəki APK faylı silinir." else "Sətir silinir.")
        }

        is Pending.Edit -> {
            val build = pending.build
            var name by remember(build.id) { mutableStateOf(build.version_name) }
            val notes = rememberNotes(key = "edit-${build.id}", initial = build.release_notes)
            AlertDialog(
                isOpen = true,
                onClose = onClose,
                title = "Redaktə — ${build.version_code}",
                actions = listOf(
                    AlertDialogAction("Ləğv et", onClick = onClose),
                    AlertDialogAction("Yadda saxla", AlertDialogActionStyle.Primary) { onSaveNotes(build, name, notes.collect()) },
                ),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(name, { name = it }, "Versiya adı")
                    NotesFields(notes)
                }
            }
        }

        is Pending.Policy -> {
            val raised = pending.policy.min_supported_version_code > pending.previousMin
            AlertDialog(
                isOpen = true,
                onClose = onClose,
                title = "Siyasəti yadda saxla",
                actions = listOf(
                    AlertDialogAction("Ləğv et", onClick = onClose),
                    AlertDialogAction(
                        "Yadda saxla",
                        if (raised) AlertDialogActionStyle.Danger else AlertDialogActionStyle.Primary,
                    ) { onSavePolicy(pending.policy) },
                ),
            ) {
                Hint(
                    if (raised) "${pending.policy.min_supported_version_code}-dən aşağı bütün quraşdırmalar növbəti açılışda bloklanacaq və yeniləməyə yönləndiriləcək."
                    else "Minimum ${pending.policy.min_supported_version_code} olacaq."
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------- pieces

private class NotesState(val lines: Map<String, MutableState<String>>) {
    fun collect(): Map<String, List<String>> = lines.mapNotNull { (code, state) ->
        val items = state.value.lines().map(String::trim).filter(String::isNotEmpty)
        if (items.isEmpty()) null else code to items
    }.toMap()
}

/** Saveable: the system file picker can rebuild the screen, and typed notes must survive it. */
@Composable
private fun rememberNotes(key: String, initial: Map<String, List<String>>): NotesState {
    val lines = NOTE_LANGUAGES.associate { (code, _) ->
        code to rememberSaveable(key, code) { mutableStateOf(initial[code]?.joinToString("\n").orEmpty()) }
    }
    return remember(lines) { NotesState(lines) }
}

@Composable
private fun NotesFields(notes: NotesState) {
    Text("Yeniliklər — hər sətir bir bənd", style = typography.labelMedium, color = colorScheme.onSurface)
    NOTE_LANGUAGES.forEach { (code, label) ->
        val state = notes.lines.getValue(code)
        Field(state.value, { state.value = it }, label, singleLine = false)
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.onSurface.alpha(0.035f), shapes.large)
            .border(0.8.dp, colorScheme.onSurface.alpha(0.08f), shapes.large)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colorScheme.onSurface)
}

@Composable
private fun Hint(text: String) {
    Text(text, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
}

@Composable
private fun Fact(label: String, value: String) {
    Row {
        Text(label, style = typography.bodySmall, color = colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.35f))
        Text(value, style = typography.bodySmall, fontFamily = FontFamily.Monospace, color = colorScheme.onSurface, modifier = Modifier.weight(0.65f))
    }
}

@Composable
private fun ActionButton(text: String, busy: Boolean, danger: Boolean = false, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = !busy) {
        Text(text, color = if (busy) Color.Unspecified else if (danger) colorScheme.error else colorScheme.primary)
    }
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    numeric: Boolean = false,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = typography.bodySmall) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ResultNote(note: AdminNote) {
    Text(
        text = note.text,
        style = typography.bodySmall,
        color = if (note.isError) colorScheme.error else colorScheme.primary,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun megabytes(bytes: Long): String {
    val tenths = bytes * 10 / (1024 * 1024)
    return "${tenths / 10}.${tenths % 10} MB"
}

/** `2026-12-15T01:42:27.123+00:00` → `2026-12-15 01:42`. */
private fun shortDate(iso: String): String = iso.replace("T", " ").take(16)
