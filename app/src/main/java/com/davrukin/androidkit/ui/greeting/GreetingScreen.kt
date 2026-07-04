package com.davrukin.androidkit.ui.greeting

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
import com.davrukin.androidkit.appcomponents.AndroidKitSampleLoadingIndicator
import com.davrukin.androidkit.apptheme.AndroidKitSampleTheme
import com.davrukin.androidkit.presentation.EventHandler
import com.davrukin.androidkit.presentation.greeting.GreetingUiModel
import com.davrukin.androidkit.ui.theme.LocalAndroidKitDimens

/**
 * A pure renderer: state flows down via [model], events flow up via [model]'s event handler.
 * Calls only the app's own `appcomponents` wrappers, never `:ui-compose` components directly.
 */
@Composable
fun GreetingScreen(
    model: GreetingUiModel,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = LocalAndroidKitDimens.current
    Scaffold(modifier = modifier) { innerPadding ->
        if (model.isLoading) {
            AndroidKitSampleLoadingIndicator(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(dimens.spacingExtraLarge),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = model.greeting,
                    style = MaterialTheme.typography.headlineSmall,
                )
                AndroidKitSampleButton(
                    text = stringResource(R.string.greeting_refresh),
                    onClick = { model.eventHandler.onEvent(GreetingUiModel.Event.Refresh) },
                    modifier = Modifier.padding(top = dimens.spacingLarge),
                )
                AndroidKitSampleButton(
                    text = stringResource(R.string.greeting_about),
                    onClick = onOpenAbout,
                    modifier = Modifier.padding(top = dimens.spacingMedium),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingScreenPreview() {
    AndroidKitSampleTheme {
        GreetingScreen(
            model = GreetingUiModel(
                greeting = "Hello from AndroidKit!",
                isLoading = false,
                eventHandler = EventHandler {},
            ),
            onOpenAbout = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingScreenLoadingPreview() {
    AndroidKitSampleTheme {
        GreetingScreen(
            model = GreetingUiModel(
                greeting = "",
                isLoading = true,
                eventHandler = EventHandler {},
            ),
            onOpenAbout = {},
        )
    }
}
