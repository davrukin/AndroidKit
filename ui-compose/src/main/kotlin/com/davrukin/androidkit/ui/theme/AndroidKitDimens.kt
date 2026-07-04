package com.davrukin.androidkit.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

/**
 * Spacing tokens. Installed by [AndroidKitTheme]; read via [LocalAndroidKitDimens] inside a
 * composable. `static` because spacing tokens don't change across recomposition, unlike a
 * component's [com.davrukin.androidkit.ui.components] `Style`.
 */
data class AndroidKitDimens(
    val spacingSmall: Dp,
    val spacingMedium: Dp,
    val spacingLarge: Dp,
    val spacingExtraLarge: Dp,
)

val LocalAndroidKitDimens = staticCompositionLocalOf { AndroidKitDefaults.dimens() }
