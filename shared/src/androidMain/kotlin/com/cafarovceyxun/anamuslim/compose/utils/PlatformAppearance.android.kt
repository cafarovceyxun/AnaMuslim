package com.cafarovceyxun.anamuslim.compose.utils

import android.app.Activity
import android.graphics.Color
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun SystemAppearance(isDark: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.navigationBarColor = Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }

            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }
}

@Composable
actual fun SystemBarsOverride(isDark: Boolean, appIsDark: Boolean): Boolean {
    val view = LocalView.current
    if (view.isInEditMode) return true

    val window = (view.context as Activity).window
    val restoreDark by rememberUpdatedState(appIsDark)

    fun apply(dark: Boolean) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
    }

    // `SideEffect` mövzunun özü yenidən tətbiq olunandan sonra da işləsin deyə — o, kökdə eyni
    // bayrağı yazır.
    SideEffect { apply(isDark) }
    DisposableEffect(window) { onDispose { apply(restoreDark) } }

    return true
}
