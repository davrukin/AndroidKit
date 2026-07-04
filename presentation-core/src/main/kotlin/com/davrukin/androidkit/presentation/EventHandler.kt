package com.davrukin.androidkit.presentation

/**
 * The single typed way a [UiModel] lets its screen send [UiEvent]s back to the [Presenter] that
 * produced it. `remember` the backing lambda in the presenter so the same instance is reused
 * across recompositions - otherwise every produced model compares unequal and the screen
 * re-renders on every recomposition instead of skipping unchanged parts.
 */
class EventHandler<E : UiEvent>(private val handle: (E) -> Unit) {

    fun onEvent(event: E) {
        handle(event)
    }
}
