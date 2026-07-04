# Architecture

See [PHILOSOPHY.md](../PHILOSOPHY.md) for the *why*; this document covers the *what* — per-module
design, the dependency graph, and the build setup.

## Per-module design

### `:di`

No `data` package — it *is* its own contract. Hilt qualifiers (`@IoDispatcher`,
`@DefaultDispatcher`, `@ApplicationScope`) and a `DispatcherModule` Hilt module providing
`CoroutineDispatcher`s, an `AndroidKitDispatchers` binding, and an application-scoped
`CoroutineScope`. Applies the `ksp` plugin + `ksp(libs.hilt.compiler)` in addition to
`implementation(libs.hilt.android)` — see "Hilt wiring," below, for why.

### `:presentation-core`

No `data` package. Ports the reference project's `presentation/core/` package as a reusable
primitive: `Presenter<Model, Params>`, `UiModel`, `UiEvent`, `EventHandler<E>`, `launchUseCase`.
Depends only on `androidx.compose.runtime` — no `compose-ui`, no Material. Has **no** dependency on
`:ui-compose`: the presenter contract and the design system are orthogonal, and coupling them would
force every design-system atom to accept a `UiModel`.

### `:networking`

`domain`: `ApiClient` (`get<T>`/`post<T>`, reified sugar capturing the response type as a stdlib
`KType` — deliberately not a Ktor type, so the contract stays free of the underlying HTTP
technology; the `data` adapter converts to Ktor's `TypeInfo` at the boundary), `NetworkResult<T>`
(`Success`/`Error`),
`NetworkFailure` (`Io`/`HttpError`/`Serialization`), `NetworkConfig`. `data` (`internal`):
`KtorApiClient`, built on Ktor's OkHttp engine (interceptors/connection pooling — the
production-appropriate choice over the bare Android engine). Public factory:
`AndroidKitHttpClient.create(config, dispatcher = Dispatchers.IO)`. Declares
`INTERNET` in its own manifest, merged automatically into any consumer's manifest
(`ACCESS_NETWORK_STATE` was originally declared too, but removed in code review - nothing in the
module monitors connectivity, so it was permission bloat for every consumer). No Gradle dependency on `:di` — the factory takes a plain `CoroutineDispatcher`
parameter instead, so `:networking` has zero required inter-module dependencies (a consuming app
wires `:di`'s qualified dispatcher into the `create(...)` call at its own Hilt `@Provides` site).

### `:storage`

`domain`: `KeyValueStore` (typed `get`/`put`/`observe` for `String`/`Int`/`Long`/`Boolean`,
`remove`, `clear`). `data` (`internal`): `DataStoreKeyValueStore`, backed by Jetpack DataStore
Preferences. Public factory: `AndroidKitStorage.createKeyValueStore(context, name)`. Room is
deliberately excluded — it needs per-entity schemas defined by the consuming app, so it isn't
generalizable behind one black-box interface the way a key-value store is. An app needing
relational storage adds Room directly in its own `data` layer.

### `:analytics`

`domain`: `AnalyticsTracker` (`trackEvent`/`trackScreen`), `Logger` (`d`/`i`/`w`/`e`). `data`
(`internal`): `NoOpAnalyticsTracker`/`NoOpLogger`, `CompositeAnalyticsTracker` (fan-out), and
`LogcatLogger` — the one place in the codebase `android.util.Log` is intentional
(`@file:Suppress("ForbiddenImport")`, since `detekt.yml` forbids that import everywhere else).
Public factories on `AndroidKitAnalytics`.

### `:ui-compose`

No `data` package — its black-box mechanism is the CompositionLocal-driven `Style` pattern, not a
domain/data split. Two independent axes:

- **Theming** (whole-app brand): `AndroidKitTheme` wraps `MaterialTheme`, taking `ColorScheme`/
  `Typography`/`Shapes`/`AndroidKitDimens` as parameters, defaulted from `AndroidKitDefaults`. No
  component reads a hardcoded value.
- **Component variants** (one component's look): a sealed `<Component>Style`, a
  `ProvidableCompositionLocal<Style>`, a provider composable (`Apply<Component>Style`), and the
  component itself defaulting to `Local<Component>Style.current` but overridable per call site,
  routing on an exhaustive `when (style)`. Worked example (`AndroidKitCard`):

  ```kotlin
  sealed interface AndroidKitCardStyle {
      data object Default : AndroidKitCardStyle
      data object Elevated : AndroidKitCardStyle
      data class Outlined(val strokeColor: Color) : AndroidKitCardStyle
  }

  val LocalAndroidKitCardStyle = compositionLocalOf<AndroidKitCardStyle> { AndroidKitCardStyle.Default }

  @Composable
  fun ApplyAndroidKitCardStyle(style: AndroidKitCardStyle, content: @Composable () -> Unit) {
      CompositionLocalProvider(LocalAndroidKitCardStyle provides style) { content() }
  }

  @Composable
  fun AndroidKitCard(
      modifier: Modifier = Modifier,
      style: AndroidKitCardStyle = LocalAndroidKitCardStyle.current,
      content: @Composable () -> Unit,
  ) {
      when (style) {
          is AndroidKitCardStyle.Default -> Card(modifier = modifier, content = { content() })
          is AndroidKitCardStyle.Elevated -> ElevatedCard(modifier = modifier, content = { content() })
          is AndroidKitCardStyle.Outlined -> OutlinedCard(
              modifier = modifier,
              border = BorderStroke(1.dp, style.strokeColor),
              content = { content() },
          )
      }
  }
  ```

  Plain stateless components with no meaningful variant (`LoadingIndicator`, `EmptyState`,
  `ErrorState`) skip the pattern entirely — it exists for components that actually have more than
  one reasonable rendering.

### `:navigation`

`domain`: `AndroidKitNavigator` (`navigate`/`navigateBack`/`navigateAndClearBackStack` over
type-safe `@Serializable` routes). `data` (`internal`): `NavControllerNavigator`, adapting a
`NavHostController`. Public API: `AndroidKitNavHost` (thin `NavHost` wrapper) and
`rememberAndroidKitNavigator`.

## Hilt wiring

Only `app` applies the Hilt Gradle plugin (`com.google.dagger.hilt.android`) and declares
`@HiltAndroidApp` — that's where the final Dagger component gets assembled. But **any module that
declares its own `@Module @InstallIn(...)` also needs `ksp` + `hilt-android-compiler`**, not just
`implementation(hilt-android)`: Dagger's Hilt integration aggregates `@Module` metadata per-module
at compile time, and a module compiled without running the annotation processor never emits that
metadata for the app's component to pick up (confirmed the hard way — see `docs/PLAN.md`'s
deviations log for the `[Dagger/MissingBinding]` failure this caused before the fix). Concretely:

- `:di` declares `DispatcherModule` → needs `ksp` + `hilt-android-compiler`.
- `:networking`, `:storage`, `:analytics`, `:navigation` declare **no** `@Module` — they're plain
  interfaces + factory functions, usable with any DI framework or none — so they need **no** Hilt
  dependency at all.
- `app` binds those plain factories into the graph itself, in its own `appdi/` package
  (`NetworkModule`, `StorageModule`, `AnalyticsModule`, `RepositoryModule`) — mirroring how the
  reference project's own `app/di/DataModule` wires Retrofit/Room via Koin, just with Hilt.

## Dependency graph

- `app` → all 7 library modules.
- `:networking`, `:storage`, `:analytics`, `:navigation`, `:di` → no inter-module dependencies.
- `:ui-compose` and `:presentation-core` → no dependency on each other; both are leaves, consumed
  independently by feature/app code.

## Build-logic

A `build-logic` included build (composite build, `kotlin-dsl` precompiled script plugins) with two
convention plugins:

- `androidkit.library` — applies `com.android.library`, sets namespace (derived from the Gradle
  project name)/compileSdk 37/minSdk 26/Java 17, wires detekt against `config/detekt/detekt.yml`
  plus `detekt-formatting` and `compose-rules`' detekt ruleset.
- `androidkit.compose` — adds the Compose compiler plugin + BOM.

Formatting (ktlint-equivalent) is enforced through detekt's `detekt-formatting` ruleset rather
than the separate `org.jlleitschuh.gradle.ktlint` plugin: this AGP series wires Kotlin support into
`com.android.library` directly without registering the `org.jetbrains.kotlin.android` plugin ID
that ktlint-gradle's source-set detection depends on — without it, `ktlintCheck` silently only
checks build scripts and skips main Kotlin sources. detekt scans source directories directly and
isn't affected. See `docs/PLAN.md`'s deviations log for the full story and how it was verified.

## Non-goal: publishing

Maven/JitPack publishing is out of scope for this pass. Modules are consumed via project
dependency (`implementation(project(":networking"))`) or `includeBuild(...)` from another Gradle
build. Adding `maven-publish` coordinates is a reasonable next step, not an oversight.
