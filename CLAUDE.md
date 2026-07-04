# Project Conventions

This file defines the engineering conventions for this project. All code — human- or AI-authored —
must follow them.

## Project & workflow

AndroidKit is a multi-module reusable Android library (see [README.md](README.md) for the module
list). It has no external API keys or backend — the sample `app` runs against a public, keyless
demo API.

- Before starting any work, read [docs/PLAN.md](docs/PLAN.md) — the living development plan and
  its deviations log.
- Update `docs/PLAN.md` in the same commit as the work it tracks: tick checkboxes, log any
  deviation from the plan with a one-line rationale.
- Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`). Commit frequently — one
  coherent step per commit (a module, a fix, a doc), so the history reads as a reviewable train of
  thought and provides rollback points.
- **Git Hook Vigilance:** never blindly trust that a commit succeeded safely. Verify pre-commit
  hooks actually executed by checking for their expected `stdout` output. If a heavy hook finishes
  instantly, assume it silently bypassed and investigate immediately.

## Architecture: black box, Clean Architecture, Composable Presenter

See [PHILOSOPHY.md](PHILOSOPHY.md) for the full rationale; the mechanical rules:

- **Black-box module boundary.** A module's public API is its top-level package plus its `domain`
  package (if it has one). No module reaches into another module's `internal` types — cross-module
  contracts are interfaces and factory functions only, never concrete classes.
- **Clean Architecture.** A module that adapts an external technology splits into `domain`
  (contract: models + interfaces, zero Android/framework imports) and `data` (`internal` adapters).
  `data` depends on `domain`, never the reverse. A module with no external technology to adapt
  (`:di`, `:presentation-core`) has no `data` package — it *is* its own contract.
- **Composable Presenter, not `ViewModel`.** A presenter implements
  `Presenter<Model : UiModel, Params>` with a single `@Composable fun present(params: Params): Model`.
  It contains presentation logic only — it never emits UI. `present()` reads top to bottom: inputs
  → internal state (`remember` / `mutableStateOf` / `rememberSaveable`) → returned immutable
  `UiModel`. Screen state is an `@Immutable` data class implementing `UiModel`; user actions are a
  sealed interface implementing `UiEvent`, nested inside the model; the model carries a single
  `EventHandler<E>`. No `ViewModel`s, anywhere in this repo, including the sample app — presenters
  are injected via Hilt (field injection into the hosting `Activity`, then passed down as a plain
  parameter — there is no `hiltViewModel()`-equivalent for presenters). UI composables are pure
  renderers: `XScreen(model: XUiModel, modifier: Modifier = Modifier)`. State is hoisted; data
  flows down, events flow up.
- **Design-system theming is parameterized, not fixed.** `:ui-compose`'s `AndroidKitTheme` takes
  `ColorScheme`/`Typography`/`Shapes`/`AndroidKitDimens` as parameters; no component reads a
  hardcoded color. A consuming app (including this repo's own sample `app`) wraps `AndroidKitTheme`
  in its own theme rather than using it directly.
- **Component variants use the CompositionLocal-driven black-box pattern.** A sealed `Style` type,
  a `ProvidableCompositionLocal` carrying the current one, a provider composable
  (`Apply<Component>Style`) that installs a style for everything below it, and the component
  itself defaulting to the environment but overridable per call site, routing on an exhaustive
  `when (style)`. Don't grow a component's parameter list with booleans/enums for variant
  selection instead of this pattern.
- **Wrap `:ui-compose` components, don't call them directly.** Consuming code (including this
  repo's sample `app`) defines its own thin wrapper per component it uses.

## Kotlin / Compose style

- Use block body for functions instead of expression body (e.g., `fun getX(): T { return x }`
  instead of `fun getX(): T = x`).
- Specify explicit names for lambda parameters (avoid using `it`) in nested or non-obvious scopes.
- Specify data types for all public values and functions. Avoid redundant local variable type
  annotations where they can be inferred by the compiler.
- Use braces for all `if`/`else` statements, even single-line.
- Never use the non-null assertion operator (`!!`).
- Use named arguments at Compose call sites, including trailing `content = { ... }` blocks, where
  it improves clarity at multi-parameter call sites.
- Use trailing commas wherever an argument/parameter list spans multiple lines (enforced via
  `.editorconfig`).
- All Composable functions accept a `modifier: Modifier = Modifier` parameter as their first
  optional parameter and propagate it to their outermost layout component.
- Avoid extension functions; prefer member functions or top-level private functions. Exception:
  extensions that are part of the Composable Presenter pattern itself (`launchUseCase`) or
  reified-generic bridging (`ApiClient.get<T>()`/`post<T>()`, which capture the response type as a
  stdlib `KType`).
- One composable per file, with one exception: `:ui-compose`'s CompositionLocal-driven components
  deliberately bundle a sealed `Style` + `CompositionLocal` + provider composable + the component
  itself in one file (see [PHILOSOPHY.md](PHILOSOPHY.md)) — this is a documented exception, not a
  style violation, and `naming > MatchingDeclarationName` is disabled in `detekt.yml` to reflect it.
- Every public composable in `:ui-compose` (and every screen in the sample app) has `@Preview`
  functions in the same file covering its meaningful states - each style variant for
  CompositionLocal-driven components, with/without optional slots for state components. Preview
  functions are `private` and wrapped in `AndroidKitTheme` (or the app's own theme wrapper).
- No narrating comments. Comment only non-obvious constraints or rationale. KDoc on public API
  surfaces (interfaces, factory functions, the Composable Presenter core types).
- Style enforcement is mechanical wherever a check exists: detekt (`config/detekt/detekt.yml`,
  including the `detekt-formatting` ruleset for ktlint-equivalent formatting rules, plus
  `compose-rules`). Rules with no off-the-shelf check remain conventions enforced by review: block
  bodies, no nullable primitives, explicit public types, no extension functions (with the two
  exceptions above), modifiers on all Composables.

## Testing

- Presenters are unit-tested with Molecule (`moleculeFlow { presenter.present(...) }`) and Turbine,
  asserting emitted `UiModel`s and event handling.
- `:networking`/`:storage` data-layer tests use Turbine for `Flow` assertions, and prefer real
  implementations over mocks where cheap on the JVM (Ktor `MockEngine`, temp-file DataStore,
  Robolectric only where a real `Context` is unavoidable).
- `./gradlew detekt build testDebugUnitTest` must be green before every commit (`detekt` covers
  formatting - see `docs/ARCHITECTURE.md`).

## Commits

- Conventional Commits: `feat:`, `fix:`, `test:`, `chore:`, `docs:`.
- Commit frequently — one coherent step per commit, so the history reads as a reviewable train of
  thought and provides rollback points.
- Imperative subject line; body explains why when non-obvious, and cites any deviation logged in
  `docs/PLAN.md`.
