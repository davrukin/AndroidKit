package com.davrukin.androidkit.appcomponents

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davrukin.androidkit.ui.components.LoadingIndicator

/**
 * The sample app's own wrapper around `:ui-compose`'s `LoadingIndicator`.
 */
@Composable
fun AndroidKitSampleLoadingIndicator(modifier: Modifier = Modifier) {
    LoadingIndicator(modifier = modifier)
}
