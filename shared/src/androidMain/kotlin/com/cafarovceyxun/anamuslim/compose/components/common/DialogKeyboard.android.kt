package com.cafarovceyxun.anamuslim.compose.components.common

import android.view.WindowManager
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

/**
 * Pəncərənin özü daralır (Android 14 və köhnələrdə boşluğu `DecorView` qoyur, `imePadding` onda sıfırdır);
 * Android 15-dən dialoq da kənardan-kənara çəkilir və boşluğu `imePadding` verir.
 */
@Composable
actual fun Modifier.dialogKeyboardPadding(): Modifier {
    val view = LocalView.current
    SideEffect {
        @Suppress("DEPRECATION")
        (view.parent as? DialogWindowProvider)?.window
            ?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }
    return imePadding()
}
