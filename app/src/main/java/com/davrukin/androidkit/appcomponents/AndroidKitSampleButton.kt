package com.davrukin.androidkit.appcomponents

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davrukin.androidkit.ui.components.AndroidKitButton

/**
 * The sample app's own wrapper around `:ui-compose`'s `AndroidKitButton` - screens call this, not
 * `AndroidKitButton` directly, per the library's "wrap it, don't call it directly" convention.
 * Every `:ui-compose` component this app uses has a wrapper in this package; feature screens
 * never import from `com.davrukin.androidkit.ui.components` directly.
 */
@Composable
fun AndroidKitSampleButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AndroidKitButton(text = text, onClick = onClick, modifier = modifier)
}
