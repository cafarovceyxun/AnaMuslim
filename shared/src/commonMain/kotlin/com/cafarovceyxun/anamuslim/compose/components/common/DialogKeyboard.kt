package com.cafarovceyxun.anamuslim.compose.components.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Tam ekran dialoqun ([FullScreenSurface]) məzmununu klaviaturanın üstünə sıxır — altda sabit duran panel
 * görünən qalsın.
 *
 * Android-də dialoq pəncərəsi klaviatura açılanda defolt olaraq yuxarı **sürüşür** və alt panel klaviaturanın
 * altında itir. iOS-da Compose dialoqu klaviaturaya görə özü daralır.
 */
@Composable
expect fun Modifier.dialogKeyboardPadding(): Modifier
