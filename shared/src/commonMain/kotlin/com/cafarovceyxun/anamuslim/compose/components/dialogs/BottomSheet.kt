package com.cafarovceyxun.anamuslim.compose.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cafarovceyxun.anamuslim.compose.theme.alpha
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetBare(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    skipPartiallyExpanded: Boolean = true,
    header: (@Composable () -> Unit)? = null,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    scrimColor: Color = colorScheme.scrim.alpha(0.5f),
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)
    if (!isOpen) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrimColor = scrimColor,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        dragHandle = dragHandle,
        // Top **şərtdir**: vərəq yuxarı çəkiləndə saat zolağına qədər qalxır və yalnız Bottom
        // verilsəydi başlıq (bağla düyməsi daxil) zolağın altına girərdi. Material3 yuxarı boşluğu
        // vərəqin yerinə görə özü udur, yəni yarıaçıq vərəqdə artıq boşluq yaranmır. Tətbiqdəki
        // bütün `ModalBottomSheet`-lər eyni dəyəri işlədir.
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Top) }
    ) {
        header?.invoke()
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    icon: DrawableResource? = null,
    title: String? = null,
    skipPartiallyExpanded: Boolean = true,
    headerArrangement: Arrangement.Horizontal = Arrangement.Center,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    scrimColor: Color = colorScheme.scrim.alpha(0.5f),
    content: @Composable () -> Unit,
) {
    BottomSheetBare(
        isOpen = isOpen,
        onDismiss = onDismiss,
        dragHandle = dragHandle,
        skipPartiallyExpanded = skipPartiallyExpanded,
        scrimColor = scrimColor,
        header = {
            BottomSheetHeader(icon, title, headerArrangement, dragHandle != null)
        },
        content = content,
    )
}

@Composable
fun BottomSheetHeader(
    icon: DrawableResource? = null,
    title: String? = null,
    headerArrangement: Arrangement.Horizontal = Arrangement.Center,
    hasDragHandle: Boolean,
) {
    if (icon != null || title != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = if (hasDragHandle) 0.dp else 16.dp,
                    bottom = 16.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
            horizontalArrangement = headerArrangement,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = title,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
