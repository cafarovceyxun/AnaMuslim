package com.cafarovceyxun.anamuslim.activities

import android.os.Bundle
import android.view.View
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.activities.base.BaseActivity
import com.cafarovceyxun.anamuslim.compose.theme.QuranAppTheme
import com.cafarovceyxun.anamuslim.compose.utils.PlatformUtils
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.apkRetiredBackup
import com.cafarovceyxun.anamuslim.resources.apkRetiredBackupDone
import com.cafarovceyxun.anamuslim.resources.apkRetiredMessage
import com.cafarovceyxun.anamuslim.resources.apkRetiredOpenPlay
import com.cafarovceyxun.anamuslim.resources.apkRetiredStepBackup
import com.cafarovceyxun.anamuslim.resources.apkRetiredStepInstall
import com.cafarovceyxun.anamuslim.resources.apkRetiredStepRestore
import com.cafarovceyxun.anamuslim.resources.apkRetiredTitle
import com.cafarovceyxun.anamuslim.resources.msgExportFailed
import com.cafarovceyxun.anamuslim.utils.app.PlayStore
import com.cafarovceyxun.anamuslim.utils.univ.ExportImportManager
import com.cafarovceyxun.anamuslim.utils.univ.ExportKeys
import com.cafarovceyxun.anamuslim.utils.univ.rememberTextDocumentSaver
import org.jetbrains.compose.resources.stringResource

/**
 * The only screen of the last APK handed out outside Play (see `RetiredApk`).
 *
 * The backup comes first for a reason: Play re-signs the app with Google's key, so its build cannot
 * be installed over this one. The user has to uninstall, and that erases bookmarks and history.
 */
class ActivityApkRetired : BaseActivity() {

    override fun getLayoutResource() = 0

    override fun onActivityInflated(activityView: View, savedInstanceState: Bundle?) {
        setContent {
            QuranAppTheme {
                ApkRetiredScreen(onOpenPlay = { PlayStore.open(this) })
            }
        }
    }
}

@Composable
private fun ApkRetiredScreen(onOpenPlay: () -> Unit) {
    val msgSaved = stringResource(Res.string.apkRetiredBackupDone)
    val msgFailed = stringResource(Res.string.msgExportFailed)

    val saver = rememberTextDocumentSaver { saved ->
        PlatformUtils.showToast(if (saved) msgSaved else msgFailed)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.apkRetiredTitle),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Body(stringResource(Res.string.apkRetiredMessage))

            Body(stringResource(Res.string.apkRetiredStepBackup))
            OutlinedButton(
                onClick = {
                    ExportImportManager.export(
                        mapOf(
                            ExportKeys.SETTINGS to true,
                            ExportKeys.BOOKMARKS to true,
                            ExportKeys.HISTORY to true,
                        )
                    ) { content ->
                        if (content == null) PlatformUtils.showToast(msgFailed)
                        else saver.save(ExportImportManager.exportFileName(), content)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(Res.string.apkRetiredBackup))
            }

            Body(stringResource(Res.string.apkRetiredStepInstall))
            Button(onClick = onOpenPlay, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.apkRetiredOpenPlay))
            }

            Body(stringResource(Res.string.apkRetiredStepRestore))
        }
    }
}

@Composable
private fun Body(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
