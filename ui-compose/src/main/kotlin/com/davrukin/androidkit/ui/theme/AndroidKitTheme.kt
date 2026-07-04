package com.davrukin.androidkit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * The theme *mechanism* every component in `:ui-compose` reads from - not a fixed brand. A
 * consuming app should wrap this in its own theme (e.g. `MyBudgetAppTheme`) supplying its own
 * `colorScheme`/`typography`, the same way it would wrap `MaterialTheme` directly:
 *
 * ```kotlin
 * @Composable
 * fun MyBudgetAppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
 *     AndroidKitTheme(
 *         colorScheme = if (darkTheme) MyBudgetAppColors.dark else MyBudgetAppColors.light,
 *         typography = MyBudgetAppTypography,
 *         content = content,
 *     )
 * }
 * ```
 *
 * Every component in this module reads colors/typography/shapes from `MaterialTheme.*` (or
 * [LocalAndroidKitDimens]) - never a hardcoded value - so whatever is passed in here restyles
 * every component without touching component code.
 */
@Composable
fun AndroidKitTheme(
    colorScheme: ColorScheme = if (isSystemInDarkTheme()) {
        AndroidKitDefaults.darkColorScheme()
    } else {
        AndroidKitDefaults.lightColorScheme()
    },
    typography: Typography = AndroidKitDefaults.typography(),
    shapes: Shapes = AndroidKitDefaults.shapes(),
    dimens: AndroidKitDimens = AndroidKitDefaults.dimens(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAndroidKitDimens provides dimens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
