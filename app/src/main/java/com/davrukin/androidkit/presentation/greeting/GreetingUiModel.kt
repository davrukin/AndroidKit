package com.davrukin.androidkit.presentation.greeting

import androidx.compose.runtime.Immutable
import com.davrukin.androidkit.presentation.EventHandler
import com.davrukin.androidkit.presentation.UiEvent
import com.davrukin.androidkit.presentation.UiModel

@Immutable
data class GreetingUiModel(
    val greeting: String,
    val isLoading: Boolean,
    val eventHandler: EventHandler<Event>,
) : UiModel {

    sealed interface Event : UiEvent {
        data object Refresh : Event
    }
}
