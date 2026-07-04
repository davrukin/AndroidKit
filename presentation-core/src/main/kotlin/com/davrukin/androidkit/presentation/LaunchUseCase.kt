package com.davrukin.androidkit.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.flow.Flow

/**
 * Collects this flow once per composition (keyed on the flow instance) instead of restarting on
 * every recomposition, the way a bare `collectAsState()` call site can accidentally do inside a
 * presenter. This is the one sanctioned extension function in the codebase - it exists to
 * implement the Composable Presenter pattern itself, not as a general convenience.
 */
@Composable
fun <T> Flow<T>.launchUseCase(initial: T): State<T> {
    return produceState(initialValue = initial, key1 = this) {
        collect { emitted ->
            value = emitted
        }
    }
}
