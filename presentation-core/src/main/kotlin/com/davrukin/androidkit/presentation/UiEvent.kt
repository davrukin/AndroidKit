package com.davrukin.androidkit.presentation

/**
 * Marker for a user action a screen can dispatch back to its [Presenter]. Implementations should
 * be a sealed interface nested inside the [UiModel] they belong to.
 */
interface UiEvent
