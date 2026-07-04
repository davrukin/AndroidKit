package com.davrukin.androidkit.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.davrukin.androidkit.R
import com.davrukin.androidkit.appcomponents.AndroidKitSampleButton
import com.davrukin.androidkit.appcomponents.AndroidKitSampleCard
import com.davrukin.androidkit.apptheme.AndroidKitSampleTheme
import com.davrukin.androidkit.ui.theme.LocalAndroidKitDimens

/**
 * A second destination, proving `:navigation`'s multi-screen `AndroidKitNavHost` wiring.
 */
@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val dimens = LocalAndroidKitDimens.current
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(dimens.spacingExtraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AndroidKitSampleCard {
                Text(
                    text = stringResource(R.string.about_blurb),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(dimens.spacingLarge),
                )
            }
            AndroidKitSampleButton(
                text = stringResource(R.string.about_back),
                onClick = onBack,
                modifier = Modifier.padding(top = dimens.spacingLarge),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    AndroidKitSampleTheme {
        AboutScreen(onBack = {})
    }
}
