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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.davrukin.androidkit.presentation.EventHandler
import com.davrukin.androidkit.presentation.greeting.GreetingUiModel
import com.davrukin.androidkit.ui.components.LoadingIndicator

/**
 * A pure renderer: state flows down via [model], events flow up via [model]'s event handler.
 * Calls the app's own [AndroidKitSampleButton] wrapper, never `:ui-compose`'s `AndroidKitButton`
 * directly.
 */
@Composable
fun GreetingScreen(
    model: GreetingUiModel,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        if (model.isLoading) {
            LoadingIndicator(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = model.greeting,
                    style = MaterialTheme.typography.headlineSmall,
                )
                AndroidKitSampleButton(
                    text = "Refresh",
                    onClick = { model.eventHandler.onEvent(GreetingUiModel.Event.Refresh) },
                    modifier = Modifier.padding(top = 16.dp),
                )
                AndroidKitSampleButton(
                    text = "About",
                    onClick = onOpenAbout,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GreetingScreenPreview() {
    GreetingScreen(
        model = GreetingUiModel(
            greeting = "Hello from AndroidKit!",
            isLoading = false,
            eventHandler = EventHandler {},
        ),
        onOpenAbout = {},
    )
}
