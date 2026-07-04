package com.davrukin.androidkit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.davrukin.androidkit.ui.theme.AndroidKitTheme
import com.davrukin.androidkit.ui.theme.LocalAndroidKitDimens

/**
 * A centered error message with an optional retry action. [retryLabel] is a required parameter
 * (no default) so callers must supply a localized string - a reusable library must not bake in
 * untranslatable English text.
 */
@Composable
fun ErrorState(
    message: String,
    retryLabel: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(LocalAndroidKitDimens.current.spacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            AndroidKitButton(
                text = retryLabel,
                onClick = onRetry,
                modifier = Modifier.padding(top = LocalAndroidKitDimens.current.spacingMedium),
                style = AndroidKitButtonStyle.Text,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStateWithRetryPreview() {
    AndroidKitTheme {
        ErrorState(
            message = "Something went wrong",
            retryLabel = "Retry",
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStateWithoutRetryPreview() {
    AndroidKitTheme {
        ErrorState(
            message = "Something went wrong",
            retryLabel = "Retry",
        )
    }
}
