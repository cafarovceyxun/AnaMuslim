package com.cafarovceyxun.anamuslim.compose.components.reader.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cafarovceyxun.anamuslim.resources.Res
import com.cafarovceyxun.anamuslim.resources.hajjAddToGuide
import com.cafarovceyxun.anamuslim.resources.dr_logo_hajj
import com.cafarovceyxun.anamuslim.resources.dr_logo_salah
import com.cafarovceyxun.anamuslim.resources.dr_logo_zakat
import com.cafarovceyxun.anamuslim.resources.dr_logo_fasting
import com.cafarovceyxun.anamuslim.resources.dr_logo_iman
import com.cafarovceyxun.anamuslim.resources.salahAddToGuide
import com.cafarovceyxun.anamuslim.resources.zakatAddToGuide
import com.cafarovceyxun.anamuslim.resources.fastingAddToGuide
import com.cafarovceyxun.anamuslim.resources.imanAddToGuide
import com.cafarovceyxun.anamuslim.resources.dr_logo_asma
import com.cafarovceyxun.anamuslim.resources.dr_logo_dua
import com.cafarovceyxun.anamuslim.resources.duaAddToAsma
import com.cafarovceyxun.anamuslim.resources.duaAddToDua
import com.cafarovceyxun.anamuslim.resources.dr_icon_heart_filled
import com.cafarovceyxun.anamuslim.resources.dr_icon_report_problem
import com.cafarovceyxun.anamuslim.resources.hadithLinksNone
import com.cafarovceyxun.anamuslim.resources.hadithLinksOption
import com.cafarovceyxun.anamuslim.resources.ic_book_copy
import com.cafarovceyxun.anamuslim.resources.ic_mode_book
import com.cafarovceyxun.anamuslim.resources.noSimilarVerses
import com.cafarovceyxun.anamuslim.resources.similarVerses
import com.cafarovceyxun.anamuslim.resources.strLabelReport
import com.cafarovceyxun.anamuslim.resources.strTitleReaderVerseInformation
import com.cafarovceyxun.anamuslim.resources.strTitleVOTD
import com.cafarovceyxun.anamuslim.resources.dailyContentAddVerse
import com.cafarovceyxun.anamuslim.resources.dailyContentVerseEndLabel
import com.cafarovceyxun.anamuslim.resources.dailyContentVerseCount
import com.cafarovceyxun.anamuslim.resources.strLabelCancel
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialog
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogAction
import com.cafarovceyxun.anamuslim.compose.components.dialogs.AlertDialogActionStyle
import com.cafarovceyxun.anamuslim.compose.components.dialogs.BottomSheetHeader
import com.cafarovceyxun.anamuslim.compose.components.reader.LocalReaderViewModel
import com.cafarovceyxun.anamuslim.compose.screens.hadith.FormTextField
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import com.cafarovceyxun.anamuslim.compose.utils.PlatformUtils
import com.cafarovceyxun.anamuslim.db.relations.VerseWithDetails
import com.cafarovceyxun.anamuslim.utils.hadith.rememberHadithVerseLinks
import com.cafarovceyxun.anamuslim.utils.reader.LocalVerseActions
import com.cafarovceyxun.anamuslim.viewModels.AuthViewModel
import com.cafarovceyxun.anamuslim.viewModels.DailyContentViewModel

data class VerseOptionsData(
    val verse: VerseWithDetails,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseOptionsSheet(
    data: VerseOptionsData?,
    /**
     * Ayənin dua olan hissəsini işarələyib «Dualar» bölməsinə əlavə edir.
     *
     * ⚠️ Defolt **yoxdur** (docs/DEVELOPMENT.md, «paylaşılan ekrana default-lu davranış callback-i vermə»):
     * seçim ekranı vərəq bağlandıqdan sonra açılmalıdır, ona görə vəziyyət vərəqdə yox,
     * `ReaderProvider`-də yaşayır.
     */
    onAddToDua: (VerseWithDetails) -> Unit,
    /** Eyni seçim, hədəfi isə Əsmaül Hüsnədəki adlardan biri. Defolt yoxdur — bax [onAddToDua]. */
    onAddToAsma: (VerseWithDetails) -> Unit,
    /** Eyni seçim, hədəfi isə Həcc bələdçisinin mövzusu. Defolt yoxdur — bax [onAddToDua]. */
    onAddToHajj: (VerseWithDetails) -> Unit,
    /** Eyni seçim, hədəfi isə Namaz bələdçisinin mövzusu. Defolt yoxdur — bax [onAddToDua]. */
    onAddToSalah: (VerseWithDetails) -> Unit,
    onAddToZakat: (VerseWithDetails) -> Unit,
    onAddToFasting: (VerseWithDetails) -> Unit,
    onAddToIman: (VerseWithDetails) -> Unit,
    onClose: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(true)

    if (data == null) {
        return
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        scrimColor = colorScheme.scrim.alpha(0.5f),
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Top) },
    ) {
        VodSheetContent(
            verse = data.verse,
            onAddToDua = onAddToDua,
            onAddToAsma = onAddToAsma,
            onAddToHajj = onAddToHajj,
            onAddToSalah = onAddToSalah,
            onAddToZakat = onAddToZakat,
            onAddToFasting = onAddToFasting,
            onAddToIman = onAddToIman,
            onDismiss = onClose,
        )
    }
}

@Composable
private fun VodSheetContent(
    verse: VerseWithDetails,
    onAddToDua: (VerseWithDetails) -> Unit,
    onAddToAsma: (VerseWithDetails) -> Unit,
    onAddToHajj: (VerseWithDetails) -> Unit,
    onAddToSalah: (VerseWithDetails) -> Unit,
    onAddToZakat: (VerseWithDetails) -> Unit,
    onAddToFasting: (VerseWithDetails) -> Unit,
    onAddToIman: (VerseWithDetails) -> Unit,
    onDismiss: () -> Unit,
) {
    val repository = LocalReaderViewModel.current.repository
    val verseActions = LocalVerseActions.current

    val dailyContentViewModel = viewModel { DailyContentViewModel() }
    val authViewModel = viewModel { AuthViewModel() }
    val session by authViewModel.session.collectAsStateWithLifecycle()
    val isAuthorized = session != null

    val title = stringResource(
        Res.string.strTitleReaderVerseInformation,
        verse.chapter.getCurrentName(),
        verse.verseNo
    )

    val noSimilarVersesMsg = stringResource(Res.string.noSimilarVerses)
    val noHadithsMsg = stringResource(Res.string.hadithLinksNone)
    val hasHadiths = rememberHadithVerseLinks().countForVerse(verse.chapterNo, verse.verseNo) > 0

    val hasSimilarVerses by produceState(false, verse.id) {
        value = repository.extrasDao.countSimilarVerses(verse.id) > 0
    }

    var showRangeDialog by rememberSaveable { mutableStateOf(false) }

    if (showRangeDialog) {
        DailyContentRangeDialog(
            verse = verse,
            onDismiss = { showRangeDialog = false },
            onConfirm = { verseEnd ->
                showRangeDialog = false
                onDismiss()
                dailyContentViewModel.enqueueVerses(verse.chapterNo, verse.verseNo, verseEnd)
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        BottomSheetHeader(
            title = title,
            hasDragHandle = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VodOptionItem(
                iconRes = Res.drawable.ic_book_copy,
                labelRes = Res.string.similarVerses,
                enabled = hasSimilarVerses,
                onClick = {
                    if (hasSimilarVerses) {
                        onDismiss()
                        verseActions.onSimilarVerses?.invoke(verse)
                    } else {
                        PlatformUtils.showLongToast(noSimilarVersesMsg)
                    }
                }
            )

            VodOptionItem(
                iconRes = Res.drawable.ic_mode_book,
                labelRes = Res.string.hadithLinksOption,
                enabled = hasHadiths,
                onClick = {
                    if (hasHadiths) {
                        onDismiss()
                        verseActions.onVerseHadiths?.invoke(verse)
                    } else {
                        PlatformUtils.showLongToast(noHadithsMsg)
                    }
                },
            )

            if (isAuthorized) {
                VodOptionItem(
                    iconRes = Res.drawable.dr_icon_heart_filled,
                    labelRes = Res.string.strTitleVOTD,
                    tint = colorScheme.primary,
                    // Vərəq açıq qalır: aralıq dialoqu onun üstündə öz pəncərəsində açılır və
                    // admin bir neçə ayəni birdən növbəyə sala bilir.
                    onClick = { showRangeDialog = true },
                )

                // Giriş etmədən görünmür: `dua` / `asma_evidence` cədvəllərinə yazma da bazada
                // giriş etmiş istifadəçiyə bağlıdır (RLS), ona görə düymə boş vəd verməməlidir.
                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_dua,
                    labelRes = Res.string.duaAddToDua,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToDua(verse)
                    },
                )

                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_asma,
                    labelRes = Res.string.duaAddToAsma,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToAsma(verse)
                    },
                )

                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_hajj,
                    labelRes = Res.string.hajjAddToGuide,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToHajj(verse)
                    },
                )

                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_salah,
                    labelRes = Res.string.salahAddToGuide,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToSalah(verse)
                    },
                )

                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_zakat,
                    labelRes = Res.string.zakatAddToGuide,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToZakat(verse)
                    },
                )

                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_fasting,
                    labelRes = Res.string.fastingAddToGuide,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToFasting(verse)
                    },
                )

                VodOptionItem(
                    iconRes = Res.drawable.dr_logo_iman,
                    labelRes = Res.string.imanAddToGuide,
                    tint = colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onAddToIman(verse)
                    },
                )
            }

            VodOptionItem(
                iconRes = Res.drawable.dr_icon_report_problem,
                labelRes = Res.string.strLabelReport,
                onClick = {
                    onDismiss()
                    verseActions.onReportRequest?.invoke(verse)
                },
            )
        }
    }
}

@Composable
private fun VodOptionItem(
    iconRes: DrawableResource,
    labelRes: StringResource,
    enabled: Boolean = true,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.5f
    val defaultTint = colorScheme.onBackground.alpha(0.7f)
    val iconTint = tint ?: defaultTint

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .alpha(alpha)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = stringResource(labelRes),
                modifier = Modifier.size(26.dp),
                tint = iconTint,
            )
        }
        Text(
            text = stringResource(labelRes),
            style = typography.labelMedium,
            color = defaultTint,
            modifier = Modifier.padding(top = 5.dp),
        )
    }
}

/**
 * Ayəni növbəyə salmazdan əvvəl **aralığın sonunu** soruşur — «bir neçə ayəni birdən günün ayəsi
 * etmək» tələbi buradadır. Boş buraxılanda tək ayə düşür.
 *
 * Öz `Dialog` pəncərəsindədir (docs/DEVELOPMENT.md, «tam ekran səth `Dialog` olmalıdır» ilə eyni səbəb):
 * onu açan səth modal vərəqdir, inline emit edilsə vərəqin pəncərəsinin altında qalardı.
 */
@Composable
private fun DailyContentRangeDialog(
    verse: VerseWithDetails,
    onDismiss: () -> Unit,
    onConfirm: (Int?) -> Unit,
) {
    val repository = LocalReaderViewModel.current.repository
    var endText by rememberSaveable { mutableStateOf("") }

    val verseCount by produceState(0, verse.chapterNo) {
        value = repository.getChapterVerseCount(verse.chapterNo)
    }

    val parsedEnd = endText.toIntOrNull()

    // Boş sahə tək ayə deməkdir; dolu sahə isə cari ayədən sonra və surənin sonundan əvvəl olmalıdır.
    val isValid = endText.isBlank() ||
        (parsedEnd != null && parsedEnd > verse.verseNo && (verseCount <= 0 || parsedEnd <= verseCount))

    val selectedCount = if (endText.isBlank()) 1 else (parsedEnd ?: verse.verseNo) - verse.verseNo + 1

    AlertDialog(
        isOpen = true,
        onClose = onDismiss,
        title = stringResource(Res.string.strTitleVOTD),
        actions = listOf(
            AlertDialogAction(
                text = stringResource(Res.string.strLabelCancel),
                onClick = onDismiss,
            ),
            AlertDialogAction(
                text = stringResource(Res.string.dailyContentAddVerse),
                style = AlertDialogActionStyle.Primary,
                onClick = { if (isValid) onConfirm(parsedEnd) },
            ),
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormTextField(
                value = endText,
                onValueChange = { input -> endText = input.filter { it.isDigit() } },
                label = stringResource(Res.string.dailyContentVerseEndLabel),
                icon = Res.drawable.ic_book_copy,
                keyboardType = KeyboardType.Number,
                error = !isValid,
                supportingText = stringResource(Res.string.dailyContentVerseCount, selectedCount),
            )
        }
    }
}
