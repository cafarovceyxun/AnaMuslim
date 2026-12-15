package com.cafarovceyxun.anamuslim.compose.utils

import androidx.compose.runtime.Composable

/**
 * Platform-agnostic side effect to handle system-level appearance such as status bar
 * and navigation bar colors/icons based on the theme.
 */
@Composable
expect fun SystemAppearance(isDark: Boolean)

/**
 * Fonu tətbiqin mövzusundan fərqli tonda olan bir ekran üçün status zolağının yazı rəngini dəyişir
 * və ekran bağlananda [appIsDark]-a qaytarır (tünd ana ekran, işıqlı tətbiq).
 *
 * Platforma bunu bacarmırsa `false` qaytarır — onda ekran status zolağının altını özü
 * tətbiqin fon rəngi ilə boyamalıdır, yoxsa saat və batareya oxunmur.
 */
@Composable
expect fun SystemBarsOverride(isDark: Boolean, appIsDark: Boolean): Boolean
