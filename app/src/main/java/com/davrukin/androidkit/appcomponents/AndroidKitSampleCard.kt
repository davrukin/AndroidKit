package com.davrukin.androidkit.appcomponents

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davrukin.androidkit.ui.components.AndroidKitCard

/**
 * The sample app's own wrapper around `:ui-compose`'s `AndroidKitCard`.
 */
@Composable
fun AndroidKitSampleCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    AndroidKitCard(modifier = modifier, content = content)
}
