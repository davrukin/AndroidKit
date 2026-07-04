package com.davrukin.androidkit.apptheme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.davrukin.androidkit.ui.theme.AndroidKitDefaults
import com.davrukin.androidkit.ui.theme.AndroidKitTheme

/**
 * The sample app's own theme wrapper around `:ui-compose`'s [AndroidKitTheme] - proving the
 * "wrap it, don't call it directly" pattern the library documents, the same way a real consuming
 * app (e.g. a hypothetical `MyBudgetApp`) would define `MyBudgetAppTheme`.
 */
@Composable
fun AndroidKitSampleTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    AndroidKitTheme(
        colorScheme = if (darkTheme) {
            AndroidKitDefaults.darkColorScheme()
        } else {
            AndroidKitDefaults.lightColorScheme()
        },
        content = content,
    )
}
