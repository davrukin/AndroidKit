package com.davrukin.androidkit.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.davrukin.androidkit.ui.theme.AndroidKitTheme

/**
 * A centered, indeterminate loading state. Takes no style variant - a loading spinner has one
 * reasonable rendering, unlike [AndroidKitCard] or [AndroidKitButton].
 */
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingIndicatorPreview() {
    AndroidKitTheme {
        LoadingIndicator()
    }
}
