package com.davrukin.androidkit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.davrukin.androidkit.ui.theme.AndroidKitTheme
import com.davrukin.androidkit.ui.theme.LocalAndroidKitDimens

/**
 * The variant an [AndroidKitCard] renders as. This is the CompositionLocal-driven black-box
 * pattern used across `:ui-compose`: a sealed style, a [ProvidableCompositionLocal] carrying the
 * current one, a provider composable ([ApplyAndroidKitCardStyle]) that installs a style for
 * everything below it, and a component that defaults to reading the environment but accepts a
 * direct override - the SwiftUI `.buttonStyle()` equivalent, described in full in this module's
 * README.
 */
sealed interface AndroidKitCardStyle {

    data object Default : AndroidKitCardStyle

    data object Elevated : AndroidKitCardStyle

    data class Outlined(val strokeColor: Color) : AndroidKitCardStyle
}

val LocalAndroidKitCardStyle: ProvidableCompositionLocal<AndroidKitCardStyle> = compositionLocalOf {
    AndroidKitCardStyle.Default
}

/**
 * Installs [style] as the default [AndroidKitCardStyle] for every [AndroidKitCard] under
 * [content], so a whole screen can set a variant once instead of every call site repeating it.
 */
@Composable
fun ApplyAndroidKitCardStyle(style: AndroidKitCardStyle, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAndroidKitCardStyle provides style) {
        content()
    }
}

/**
 * A black-box card: callers choose *what* it contains via [content], never *how* [style] is
 * rendered - that routing is this composable's whole job.
 */
@Composable
fun AndroidKitCard(
    modifier: Modifier = Modifier,
    style: AndroidKitCardStyle = LocalAndroidKitCardStyle.current,
    content: @Composable () -> Unit,
) {
    when (style) {
        is AndroidKitCardStyle.Default -> {
            Card(
                modifier = modifier,
                content = { content() },
            )
        }

        is AndroidKitCardStyle.Elevated -> {
            ElevatedCard(
                modifier = modifier,
                content = { content() },
            )
        }

        is AndroidKitCardStyle.Outlined -> {
            OutlinedCard(
                modifier = modifier,
                border = BorderStroke(width = 1.dp, color = style.strokeColor),
                content = { content() },
            )
        }
    }
}

@Composable
private fun PreviewCardContent() {
    Text(
        text = "Card content",
        modifier = Modifier.padding(LocalAndroidKitDimens.current.spacingLarge),
    )
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitCardDefaultPreview() {
    AndroidKitTheme {
        AndroidKitCard {
            PreviewCardContent()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitCardElevatedPreview() {
    AndroidKitTheme {
        AndroidKitCard(style = AndroidKitCardStyle.Elevated) {
            PreviewCardContent()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitCardOutlinedPreview() {
    AndroidKitTheme {
        AndroidKitCard(style = AndroidKitCardStyle.Outlined(strokeColor = Color.Gray)) {
            PreviewCardContent()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitCardInheritedStylePreview() {
    AndroidKitTheme {
        ApplyAndroidKitCardStyle(style = AndroidKitCardStyle.Elevated) {
            AndroidKitCard {
                PreviewCardContent()
            }
        }
    }
}
