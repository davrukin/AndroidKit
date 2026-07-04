package com.davrukin.androidkit.ui.greeting

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davrukin.androidkit.ui.components.AndroidKitButton

/**
 * The sample app's own wrapper around `:ui-compose`'s `AndroidKitButton` - screens call this, not
 * `AndroidKitButton` directly, per the library's "wrap it, don't call it directly" convention.
 */
@Composable
fun AndroidKitSampleButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AndroidKitButton(text = text, onClick = onClick, modifier = modifier)
}
