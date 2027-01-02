package com.cafarovceyxun.anamuslim.compose.screens.hadith

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.cafarovceyxun.anamuslim.compose.components.common.IconButton
import com.cafarovceyxun.anamuslim.compose.components.dialogs.SimpleTooltip
import com.cafarovceyxun.anamuslim.compose.utils.PlatformUtils
import com.cafarovceyxun.anamuslim.compose.utils.preferences.HadithPreferences
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.dr_icon_info
import com.cafarovceyxun.anamuslim.resources.dr_icon_open
import com.cafarovceyxun.anamuslim.resources.hadithSourceCover
import com.cafarovceyxun.anamuslim.resources.hadithSourceEdition
import com.cafarovceyxun.anamuslim.resources.hadithSourceEvidence
import com.cafarovceyxun.anamuslim.resources.hadithSourceOpenPdf
import com.cafarovceyxun.anamuslim.resources.hadithSourcePdfBody
import com.cafarovceyxun.anamuslim.resources.hadithSourcePdfTitle
import com.cafarovceyxun.anamuslim.resources.hadithSourceShamela
import com.cafarovceyxun.anamuslim.resources.hadithSourceText
import com.cafarovceyxun.anamuslim.resources.hadithSourceTextBody
import com.cafarovceyxun.anamuslim.resources.hadithSourceTextTitle
import com.cafarovceyxun.anamuslim.resources.hadithSourceTitle
import com.cafarovceyxun.anamuslim.resources.hadithSourceTranslation
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeContact
import com.cafarovceyxun.anamuslim.resources.strLabelClose
import com.cafarovceyxun.anamuslim.resources.strLabelGotIt
import com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage
import com.cafarovceyxun.anamuslim.utils.hadith.HadithSourceNotice
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Cild ilk dəfə açılanda bildirişi özü göstərir ([HadithSourceNotice]).
 *
 * Hədisə axtarışdan, ayədən və ya əlfəcindən birbaşa düşmək olur, ona görə həm cildin mündəricatında (iki görünüş), həm də
 * hədis siyahısında çağırılır. Onları içində saxlayan [HadithIndexScreen]-ə qoyma: dialoq iki dəfə üst-üstə açılardı.
 */
@Composable
fun HadithSourceNoticeOnFirstVisit(volumeSlug: String?) {
    if (!HadithSourceNotice.isFor(volumeSlug)) return

    // `answered` ayar yazılana qədər dialoqun bir kadr təkrar açılmasının qarşısını alır.
    var answered by rememberSaveable { mutableStateOf(false) }
    if (answered || HadithPreferences.observeSourceNoticeSeen()) return

    HadithSourceNoticeDialog(
        firstTime = true,
        onDismiss = {
            answered = true
            HadithSourceNotice.markSeen()
        },
    )
}

/** Cild səhifəsinin başlığındakı «ⓘ»: bildirişi yenidən açır. Bildirişi olmayan cilddə heç nə çəkmir. */
@Composable
fun HadithSourceInfoButton(volumeSlug: String) {
    if (!HadithSourceNotice.isFor(volumeSlug)) return

    var isOpen by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(Res.string.hadithSourceTitle)
    SimpleTooltip(text = label) {
        IconButton(
            onClick = { isOpen = true },
            painter = painterResource(Res.drawable.dr_icon_info),
            contentDescription = label,
        )
    }
    if (isOpen) HadithSourceNoticeDialog(firstTime = false, onDismiss = { isOpen = false })
}

/** İlk dəfə ([firstTime]) kənara toxunmaqla bağlanmır: tərcümənin necə edildiyi oxunmamış keçilməsin. */
@Composable
internal fun HadithSourceNoticeDialog(firstTime: Boolean, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!firstTime) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !firstTime, dismissOnClickOutside = !firstTime),
        title = { Text(stringResource(Res.string.hadithSourceTitle)) },
        text = { HadithSourceNoticeContent() },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (firstTime) Res.string.strLabelGotIt else Res.string.strLabelClose))
            }
        },
    )
}

@Composable
internal fun HadithSourceNoticeContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(stringResource(Res.string.hadithSourceTranslation), style = typography.bodyMedium)

        NoticeSection(stringResource(Res.string.hadithSourceTextTitle)) {
            Text(stringResource(Res.string.hadithSourceTextBody), style = typography.bodyMedium)
        }

        NoticeSection(stringResource(Res.string.hadithSourcePdfTitle)) {
            Text(stringResource(Res.string.hadithSourcePdfBody), style = typography.bodyMedium)
            SourceLink(stringResource(Res.string.hadithSourceOpenPdf), HadithSourceNotice.PDF_URL)
        }

        NoticeSection(stringResource(Res.string.hadithSourceEvidence)) {
            SourceLink(stringResource(Res.string.hadithSourceText), HadithSourceNotice.TEXT_URL)
            SourceLink(stringResource(Res.string.hadithSourceShamela), HadithSourceNotice.SHAMELA_URL)
            SourceLink(stringResource(Res.string.hadithSourceCover), HadithSourceNotice.PDF_COVER_URL)
            SourceLink(stringResource(Res.string.hadithSourceEdition), HadithSourceNotice.PDF_EDITION_URL)
        }

        // Ünvan mətn kimi də görünür: telefonda poçt proqramı yoxdursa düymə heç nə açmır.
        TextButton(onClick = { PlatformUtils.browseLink("mailto:${HadithContentLanguage.CONTACT_EMAIL}") }) {
            Text(stringResource(Res.string.hadithTrNoticeContact, HadithContentLanguage.CONTACT_EMAIL))
        }
    }
}

@Composable
private fun NoticeSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = typography.titleSmall, color = colorScheme.onSurface)
        content()
    }
}

/** Dəlilin keçidi. Saytın adı da yazılır ki, toxunmazdan əvvəl haraya aparacağı bilinsin. */
@Composable
private fun SourceLink(title: String, url: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceContainerHighest)
            .clickable(role = Role.Button) { PlatformUtils.browseLink(url) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = typography.bodyMedium, color = colorScheme.onSurface)
            Text(
                text = url.substringAfter("://").substringBefore('/'),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            painter = painterResource(Res.drawable.dr_icon_open),
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
    }
}
