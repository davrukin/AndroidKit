# :presentation-core

The Composable Presenter contract, ported from the [Doximity engineering blog's Composable
Presenter pattern](https://technology.doximity.com/articles/simplifying-state-management-with-compose)
as a reusable library primitive. Depends only on `androidx.compose.runtime` - no `compose-ui`,
no Material, no drawing capability. This module does not depend on `:ui-compose`, and
`:ui-compose` does not depend on this module: one is the presentation contract, the other is the
design system, and they're consumed together by feature code, not coupled to each other.

## Public API

- `Presenter<Model : UiModel, Params>` - implement this with a single
  `@Composable fun present(params: Params): Model` containing presentation logic only.
- `UiModel` - marker for the immutable state a presenter returns.
- `UiEvent` - marker for a user action a screen dispatches back to its presenter.
- `EventHandler<E : UiEvent>` - the single typed way a `UiModel` carries its event-dispatch
  callback.
- `Flow<T>.launchUseCase(initial: T): State<T>` - collects a flow once per composition instead of
  restarting it on every recomposition.

## Usage

```kotlin
data class GreetingUiModel(
    val name: String,
    val eventHandler: EventHandler<Event>,
) : UiModel {
    sealed interface Event : UiEvent {
        data object Refresh : Event
    }
}

class GreetingPresenter @Inject constructor(
    private val observeName: ObserveNameUseCase,
) : Presenter<GreetingUiModel, Unit> {

    @Composable
    override fun present(params: Unit): GreetingUiModel {
        val name by observeName().launchUseCase(initial = "")
        val eventHandler = remember {
            EventHandler<GreetingUiModel.Event> { event ->
                when (event) {
                    is GreetingUiModel.Event.Refresh -> { /* ... */ }
                }
            }
        }
        return GreetingUiModel(name = name, eventHandler = eventHandler)
    }
}
```

No `ViewModel`, no `SavedStateHandle` boilerplate - just `remember`/`rememberSaveable` and a model
that's an immutable snapshot of everything the screen needs.
