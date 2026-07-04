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
import androidx.compose.ui.unit.dp
import com.davrukin.androidkit.ui.components.AndroidKitCard
import com.davrukin.androidkit.ui.greeting.AndroidKitSampleButton

/**
 * A second destination, proving `:navigation`'s multi-screen `AndroidKitNavHost` wiring.
 */
@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AndroidKitCard {
                Text(
                    text = "AndroidKit sample app - demonstrates di, networking, storage, " +
                        "analytics, presentation-core, ui-compose, and navigation together.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
            AndroidKitSampleButton(
                text = "Back",
                onClick = onBack,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
