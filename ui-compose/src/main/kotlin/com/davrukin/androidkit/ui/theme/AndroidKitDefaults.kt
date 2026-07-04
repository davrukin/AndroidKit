package com.davrukin.androidkit.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Default token values for [AndroidKitTheme], usable out of the box. Every one of these is a
 * plain default parameter, not a constant baked into a component - a consuming app is expected to
 * supply its own values instead, the same way it would supply its own `ColorScheme` to
 * `MaterialTheme`.
 */
object AndroidKitDefaults {

    fun lightColorScheme(): ColorScheme {
        return androidx.compose.material3.lightColorScheme(primary = Color(0xFF3D5AFE))
    }

    fun darkColorScheme(): ColorScheme {
        return androidx.compose.material3.darkColorScheme(primary = Color(0xFF8C9EFF))
    }

    @Composable
    fun typography(): Typography {
        return Typography()
    }

    @Composable
    fun shapes(): Shapes {
        return Shapes()
    }

    fun dimens(): AndroidKitDimens {
        return AndroidKitDimens(
            spacingSmall = 4.dp,
            spacingMedium = 8.dp,
            spacingLarge = 16.dp,
            spacingExtraLarge = 24.dp,
        )
    }
}
