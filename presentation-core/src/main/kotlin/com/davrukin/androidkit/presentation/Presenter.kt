package com.davrukin.androidkit.presentation

import androidx.compose.runtime.Composable

/**
 * The Composable Presenter contract: presentation logic lives in a plain class with one method,
 * not in a `ViewModel`. `present()` reads top to bottom - inputs, then internal state
 * (`remember`/`rememberSaveable`), then the returned immutable [Model] - and never emits UI
 * itself. Presenters compose hierarchically: a parent presenter calls a child presenter's
 * `present()` inside `key(...)` when rendering a list of child screens.
 */
interface Presenter<Model : UiModel, Params> {

    @Composable
    fun present(params: Params): Model
}
