package com.davrukin.androidkit.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.davrukin.androidkit.ui.theme.AndroidKitTheme

/**
 * The variant an [AndroidKitButton] renders as - the same CompositionLocal-driven pattern as
 * [com.davrukin.androidkit.ui.components.AndroidKitCardStyle].
 */
sealed interface AndroidKitButtonStyle {

    data object Filled : AndroidKitButtonStyle

    data object Outlined : AndroidKitButtonStyle

    data object Text : AndroidKitButtonStyle
}

val LocalAndroidKitButtonStyle: ProvidableCompositionLocal<AndroidKitButtonStyle> = compositionLocalOf {
    AndroidKitButtonStyle.Filled
}

/**
 * Installs [style] as the default [AndroidKitButtonStyle] for every [AndroidKitButton] under
 * [content].
 */
@Composable
fun ApplyAndroidKitButtonStyle(style: AndroidKitButtonStyle, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAndroidKitButtonStyle provides style) {
        content()
    }
}

/**
 * A black-box button: callers choose the label and click behavior, never how [style] renders.
 */
@Composable
fun AndroidKitButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: AndroidKitButtonStyle = LocalAndroidKitButtonStyle.current,
) {
    when (style) {
        is AndroidKitButtonStyle.Filled -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                content = { Text(text = text) },
            )
        }

        is AndroidKitButtonStyle.Outlined -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                content = { Text(text = text) },
            )
        }

        is AndroidKitButtonStyle.Text -> {
            TextButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                content = { Text(text = text) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitButtonFilledPreview() {
    AndroidKitTheme {
        AndroidKitButton(text = "Filled", onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitButtonOutlinedPreview() {
    AndroidKitTheme {
        AndroidKitButton(text = "Outlined", onClick = {}, style = AndroidKitButtonStyle.Outlined)
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitButtonTextPreview() {
    AndroidKitTheme {
        AndroidKitButton(text = "Text", onClick = {}, style = AndroidKitButtonStyle.Text)
    }
}

@Preview(showBackground = true)
@Composable
private fun AndroidKitButtonDisabledPreview() {
    AndroidKitTheme {
        AndroidKitButton(text = "Disabled", onClick = {}, enabled = false)
    }
}
