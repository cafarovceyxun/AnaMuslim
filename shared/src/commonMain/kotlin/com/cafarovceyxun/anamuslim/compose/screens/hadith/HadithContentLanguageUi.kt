package com.cafarovceyxun.anamuslim.compose.screens.hadith

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTab
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTabIcon
import com.cafarovceyxun.anamuslim.compose.components.common.ModeTabStrip
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.PlatformUtils
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.hadithContentLangAzerbaijani
import com.cafarovceyxun.anamuslim.resources.hadithContentLangTurkish
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeBody
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeContact
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeReadAzerbaijani
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeReadTurkish
import com.cafarovceyxun.anamuslim.resources.hadithTrNoticeTitle
import com.cafarovceyxun.anamuslim.resources.strLabelClose
import com.cafarovceyxun.anamuslim.utils.hadith.HadithContentLanguage
import com.cafarovceyxun.anamuslim.utils.hadith.rememberHadithTurkish
import org.jetbrains.compose.resources.stringResource

/** Türkcə seçimi bu interfeys dilində təklif olunurmu — dil dəyişəndə yenidən çəkilir. */
@Composable
fun rememberHadithTurkishOffered(): Boolean =
    LocalAppLocale.current.language == HadithContentLanguage.TURKISH

/**
 * Türkcə tərcümə haqqında xəbərdarlıq.
 *
 * İlk dəfə ([firstTime]) seçim məcburidir: dialoq kənara toxunmaqla bağlanmır, iki düymədən biri
 * seçilməlidir. Sonradan «ⓘ» ilə açılanda adi bağlanan dialoqdur, seçim düymələri yenə də işləyir.
 */
@Composable
fun HadithTurkishNoticeDialog(
    firstTime: Boolean,
    onDismiss: () -> Unit,
) {
    fun choose(language: String) {
        onDismiss()
        HadithContentLanguage.choose(language) // öz scope-unda — dialoq bağlansa da yarıda qalmır
    }

    AlertDialog(
        onDismissRequest = { if (!firstTime) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !firstTime,
            dismissOnClickOutside = !firstTime,
        ),
        title = { Text(stringResource(Res.string.hadithTrNoticeTitle)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.hadithTrNoticeBody),
                    style = MaterialTheme.typography.bodyMedium,
                )
                // Ünvan mətn kimi də görünür: telefonda poçt proqramı yoxdursa düymə heç nə açmır.
                TextButton(
                    onClick = {
                        PlatformUtils.browseLink("mailto:${HadithContentLanguage.CONTACT_EMAIL}?subject=$CONTACT_SUBJECT")
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.hadithTrNoticeContact, HadithContentLanguage.CONTACT_EMAIL),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        // Üç düymə bir sütunda: AlertDialog-un düymə sırası (FlowRow) dismiss/confirm-u yan-yana
        // qoymağa çalışır, sığmayanda isə sütunlu düyməni hündür ölçüb sonuncunu dialoqdan kənara
        // itələyirdi (iOS-da «Kapat» kəsilirdi).
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
            ) {
                TextButton(onClick = { choose(HadithContentLanguage.TURKISH) }) {
                    Text(stringResource(Res.string.hadithTrNoticeReadTurkish))
                }
                TextButton(onClick = { choose(HadithContentLanguage.AZERBAIJANI) }) {
                    Text(stringResource(Res.string.hadithTrNoticeReadAzerbaijani))
                }
                if (!firstTime) {
                    TextButton(onClick = onDismiss) { Text(stringResource(Res.string.strLabelClose)) }
                }
            }
        },
    )
}

/**
 * «TR | AZ» məzmun dili zolağı — hədis kitablarının başlığının üstündə. Oxucu, hədis və dua
 * rejimləri ilə **eyni** [ModeTabStrip]-dir (seçilmiş tab yaşıl fonda adı ilə, digəri yalnız
 * nişanla; zolaq boyu sürüşdürmək də dəyişir). Yalnız türkcə interfeysdə çəkilir (çağıran yoxlayır).
 */
@Composable
fun HadithContentLanguageTabs(modifier: Modifier = Modifier) {
    val turkish = rememberHadithTurkish()
    val languages = listOf(HadithContentLanguage.TURKISH, HadithContentLanguage.AZERBAIJANI)
    val tabs = listOf(
        ModeTab(ModeTabIcon.Text("TR"), stringResource(Res.string.hadithContentLangTurkish)),
        ModeTab(ModeTabIcon.Text("AZ"), stringResource(Res.string.hadithContentLangAzerbaijani)),
    )
    val selected = if (turkish) 0 else 1
    ModeTabStrip(
        tabs = tabs,
        selectedIndex = selected,
        onSelect = { index -> if (index != selected) HadithContentLanguage.choose(languages[index]) },
        modifier = modifier,
    )
}

/** Seçim hələ edilməyibsə true — dialoq bu halda öz-özünə açılır. */
@Composable
fun rememberHadithTurkishChoicePending(): Boolean {
    val choice by HadithContentLanguage.choiceFlow.collectAsState(HadithContentLanguage.choiceNow())
    return rememberHadithTurkishOffered() && choice.isEmpty()
}

/** «Hadis çevirisi – yardım», URL kodlanmış. */
private const val CONTACT_SUBJECT = "Hadis%20%C3%A7evirisi%20%E2%80%93%20yard%C4%B1m"
