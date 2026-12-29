# Development Plan

This is the living development plan for AndroidKit, a multi-module reusable Android library. It
is updated in the same commit as the work it tracks — checkboxes get ticked, deviations get a
one-line rationale logged here — the same discipline this repo's `CLAUDE.md` mandates for all
contributors, human or AI.

## What this is

A set of small, independent library modules — one per infrastructure "stack" — each exposing a
black-box public API (interfaces + factory functions, `internal` implementations), following
Clean Architecture (domain/data separation) and the Composable Presenter pattern (no ViewModels)
for anything presentation-shaped. See [PHILOSOPHY.md](../PHILOSOPHY.md) for the full rationale and
[docs/ARCHITECTURE.md](ARCHITECTURE.md) for the per-module design.

## Architectural commitments

1. **Black boxes, not shared internals** — every module's public surface is interfaces + factory
   functions; implementations are `internal`.
2. **Clean Architecture at module granularity** — modules that adapt an external technology
   (`:networking`, `:storage`, `:analytics`, `:navigation`) split into `domain` (contract) and
   `data` (`internal` adapter). `:di`, `:presentation-core`, and `:ui-compose` are contract-only
   modules with no external technology to adapt, so they have no `data` package.
3. **Composable Presenter, not ViewModel** — `:presentation-core` ports the reference project's
   `Presenter<Model, Params>` / `UiModel` / `UiEvent` / `EventHandler` contract as a reusable
   primitive; feature/app code writes presenters against it instead of ViewModels.
4. **A design system is a mechanism, not a brand** — `:ui-compose`'s `AndroidKitTheme` takes
   `ColorScheme`/`Typography`/`Shapes` as parameters (Material3-backed) rather than hardcoding one
   visual identity; consuming apps wrap it in their own theme. Component variants
   (`AndroidKitCard`, `AndroidKitButton`, ...) use a CompositionLocal-driven `Style` pattern
   (sealed `Style` + `CompositionLocal` + provider composable + exhaustive `when`-routed
   component), mirroring SwiftUI's `.buttonStyle()`-style environment modifiers. Consuming apps
   should wrap these components in their own (`MyBudgetAppButton`, or just `Button`) rather than
   calling `AndroidKit*` components directly from screen code.

## Modules

| Module | Purpose | Depends on |
|---|---|---|
| `:di` | Hilt dispatcher/scope qualifiers | — |
| `:presentation-core` | Composable Presenter contract | — |
| `:networking` | Ktor-backed `ApiClient` | — |
| `:storage` | DataStore-backed `KeyValueStore` | — |
| `:analytics` | `AnalyticsTracker` / `Logger` | — |
| `:ui-compose` | Theme + design-system components | — |
| `:navigation` | `AndroidKitNavigator` wrapper | — |
| `app` | Sample/demo consumer | all of the above |

`:ui-compose` and `:presentation-core` are independent leaves — neither depends on the other; a
consuming feature module depends on both to write a presenter-driven screen.

## Critical review findings (resolved before implementation began)

Recorded here for traceability, not just in chat history:

1. `:ui-compose` must **not** depend on `:presentation-core` — coupling the design system to the
   presenter contract would force every atom to accept a `UiModel`.
2. Hilt/KSP scoping: only `:di` ships a Hilt module; `:networking`/`:storage`/`:analytics`/
   `:navigation` stay DI-framework-agnostic. (Revised again after actually wiring the sample app:
   `:di` itself needs `ksp` + `hilt-android-compiler`, not just `hilt-android` - see the deviations
   log. Only `app` runs the Hilt Gradle plugin, but any module declaring its own `@Module` needs
   KSP too.)
3. `:networking` must declare `INTERNET` in its own manifest so consumers don't have to remember
   to. (`ACCESS_NETWORK_STATE` was originally included too, then removed in the post-build code
   review - nothing in the module monitors connectivity.)
4. A `scripts/pre-commit` hook (detekt/tests/assemble) is included, mirroring the reference
   project, so the mechanical gate is actually enforced, not just documented.
5. `:presentation-core` is tested with Molecule + Turbine, not Turbine alone.
6. `:networking`'s Ktor engine is pinned to `ktor-client-okhttp` (interceptors/connection pooling),
   not the bare Android engine.
7. **Open risk, accepted, not silently resolved:** AGP `9.3.0-alpha11` is an alpha release. Kept
   as-is since it's what the blank project started with; revisit once a stable AGP release
   supporting compileSdk 36 ships, and re-run the full verification gate after any bump.
8. KSP version must be verified against Kotlin 2.2.10 at implementation time (not assumed from the
   reference project, which pairs KSP 2.3.9 with Kotlin 2.4.0).
9. Publishing (Maven/JitPack) is an explicit non-goal for this pass, not an oversight.

## Commit checklist

- [x] `chore: initialize git repository`
- [x] `docs: add docs/PLAN.md`
- [x] `chore: expand version catalog for multi-module library`
- [x] `chore: add build-logic convention plugins`
- [x] `chore: add detekt config and editorconfig early` (pulled forward, see deviations log)
- [x] `chore: scaffold :di module`
- [x] `feat: add :presentation-core module (Composable Presenter contract)`
- [x] `feat: add :networking module (Ktor-backed ApiClient)`
- [x] `feat: add :storage module (DataStore-backed KeyValueStore)`
- [x] `feat: add :analytics module (AnalyticsTracker/Logger)`
- [x] `feat: add :ui-compose module (parameterized theme + CompositionLocal-driven component variants)`
- [x] `feat: add :navigation module (AndroidKitNavigator wrapper)`
- [x] `feat: wire sample app to all library modules (Clean Architecture + Composable Presenter)`
- [x] `docs: add root README, CLAUDE.md, ARCHITECTURE.md, TESTING.md, PHILOSOPHY.md`
- [x] `chore: add pre-commit hook` (`.editorconfig`/detekt config already added early)
- [x] `fix(navigation): make navigate single-top so rapid repeated forward taps cannot push duplicate destinations` (+ `NavControllerNavigatorTest`, Robolectric)

Adjacent steps may be squashed/split slightly during implementation if a module ends up trivial or
needs a fixup commit — the ordering/count is a guide, not a hard contract.

## Post-build code review (2026-07-04)

A full critical review of the initial 17 commits found and fixed, in order of severity:

1. **P1** `ApiClient.post` never set `contentType(Application.Json)`, so ContentNegotiation would
   not serialize any `@Serializable` body — every real `post` call would have failed at runtime.
   Fixed + `KtorApiClientTest` (Ktor MockEngine, 4 tests) added as regression coverage.
2. **P1** `AndroidKitStorage.createKeyValueStore` built a new DataStore per call; a second call
   with the same name crashes DataStore ("multiple DataStores active for the same file"). Now
   memoized per name + `AndroidKitStorageTest` (Robolectric) added.
3. **P2** `ErrorState` hardcoded English `"Retry"` — now a required `retryLabel` parameter.
4. **P2** `:networking` declared `ACCESS_NETWORK_STATE` that nothing used — removed.
5. **P2** `AndroidKitHttpClient.create`'s app-scoped lifetime expectation documented (no close
   API; create once as a singleton).
6. **P3** Sample app brought up to gold standard (flagged directly by the user): all `:ui-compose`
   components wrapped behind app-owned `appcomponents/` wrappers (screens have zero direct
   `ui.components` imports), `rememberSaveable` for rotation-survivable presenter state, strings
   moved to resources, dp literals replaced with `LocalAndroidKitDimens`, Ktor logging gated on
   `BuildConfig.DEBUG`.
7. **P3** Dead `appcompat`/`material` catalog entries removed.

Accepted without change (with rationale): broad `Exception`→`Io` mapping in `KtorApiClient`,
`fillMaxSize()` in full-screen state components, convention-plugin namespace vs. package
mismatch, DataStore write failures propagating, and the AGP/Hilt/KSP pins already logged below.

## Spec-conformance review (2026-07-04, second pass)

A second review checked the code against every spec doc in the repo. Found and fixed:

1. **`ApiClient` leaked Ktor's `TypeInfo` into the domain contract** — contradicting
   ARCHITECTURE.md's "domain has zero framework imports" and PHILOSOPHY.md's "swap Ktor without
   breaking a single consumer." The contract now carries stdlib `kotlin.reflect.KType`;
   `KtorApiClient` converts to `TypeInfo` at the adapter boundary.
2. **`:ui-compose` had zero `@Preview` functions** despite its original commit message claiming
   them. Every component now has previews covering its meaningful states (all button/card style
   variants including the environment-inherited one, error with/without retry, empty, loading),
   and the rule is codified in CLAUDE.md. Sample-app screens got theme-wrapped previews too
   (including a loading-state preview and the previously preview-less `AboutScreen`).
3. **`docs/TESTING.md` was stale** (predated the networking/storage test suites; referenced a
   nonexistent `ktlintCheck` task) — rewritten against reality. A Turbine `observeString` test was
   added to `:storage` so the "Turbine for Flow assertions" claim is practiced, not aspirational.
4. **`docs/PLAN.md`'s own module table said `:networking` → `:di`**, contradicting its deviations
   log and ARCHITECTURE.md — fixed.
5. **Unused dependencies removed**: MockK (declared, never used — CLAUDE.md updated to describe
   the real convention: real implementations over mocks), `lifecycle-runtime-ktx`, and their
   catalog entries.
6. **`storage/README.md`** now documents the per-name factory memoization (promised in the first
   review's fix plan, missed then).

## Deviations log

- `libs.versions.toml` was committed ahead of the `build-logic` convention plugins (swapping the
  originally-listed commit order), since `build-logic`'s own build script needs to reference the
  catalog to compile.
- `config/detekt/detekt.yml` and `.editorconfig` were pulled forward from the final "mechanical
  enforcement" commit to right after `build-logic`, since the `androidkit.library` convention
  plugin already references `config/detekt/detekt.yml` - module builds would otherwise fail detekt
  with a missing config file as soon as the first library module was added.
- `:networking` does **not** have a Gradle project dependency on `:di`, despite the plan
  describing one. `AndroidKitHttpClient.create` takes a plain `CoroutineDispatcher` parameter
  (default `Dispatchers.IO`) instead - this keeps `:networking` buildable with zero required
  inter-module dependencies. An app wiring `:di`'s `@IoDispatcher`-qualified dispatcher into the
  `create(...)` call at its own Hilt `@Provides` site gets the identical effect without forcing
  every `:networking` consumer to also pull in `:di`.
- `build-logic/convention` uses `implementation(...)` (not `compileOnly`) for the AGP/Kotlin/
  ktlint/detekt plugin jars - `compileOnly` left the convention plugin classes unable to resolve
  those types at runtime when Gradle decorates the plugin class for a consuming module.
- The `androidkit.library` convention plugin does not apply `org.jetbrains.kotlin.android`
  explicitly - this AGP alpha registers Kotlin support itself, and double-applying it collides on
  the `kotlin` extension name.
- Uses `com.android.build.api.dsl.LibraryExtension` (not the older
  `com.android.build.gradle.LibraryExtension`) in the convention plugin - the public type this AGP
  alpha actually registers under.
- Added `naming > MatchingDeclarationName: active: false` to `config/detekt/detekt.yml` -
  `:ui-compose` component files deliberately bundle a sealed `Style` + `CompositionLocal` +
  provider composable + the component itself in one file (the documented four-part pattern), so
  the file name legitimately won't match a single top-level declaration name.
- **Hilt module scoping (from the critical review) was wrong in practice - reversed again.** The
  critical review claimed only `app` needs the Hilt Gradle plugin/KSP, and `:di` only needs
  `implementation(libs.hilt.android)`. Building the sample app proved this false: Dagger's Hilt
  integration aggregates `@Module @InstallIn` metadata per-module at compile time (each module
  needs its own annotation-processing pass to emit that metadata for later aggregation), so
  `:di`'s `DispatcherModule` was invisible to `app`'s generated component and failed with
  `[Dagger/MissingBinding]` until `:di` also applied `ksp` + `hilt-android-compiler`. **Fixed:**
  `:di` now applies the `ksp` plugin and `ksp(libs.hilt.compiler)`, in addition to
  `implementation(libs.hilt.android)`. `:networking`/`:storage`/`:analytics`/`:navigation` still
  correctly need no Hilt dependency at all, since they don't declare their own `@Module` - the
  app's own `appdi/` package does that binding instead.
- Hilt 2.57.1 (this project's originally-catalogued version) doesn't support AGP 9 at all
  (`Android BaseExtension not found` at plugin-apply time - a known, documented incompatibility).
  Bumped to Hilt 2.60, the first release with real AGP 9 support. Also needed
  `com.google.errorprone:error_prone_annotations` added to `app` - Hilt's AGP-9-generated component
  code references `@CanIgnoreReturnValue` from that package, which isn't pulled in transitively.
- Added `android.disallowKotlinSourceSets=false` to `gradle.properties` - AGP 9's built-in Kotlin
  support rejects the classic `kotlin.sourceSets` DSL by default, but KSP (used by Hilt's compiler)
  still adds its generated source directories that way; this is AGP's own documented escape hatch
  until KSP's Gradle plugin catches up.
- Added `testOptions.unitTests.isReturnDefaultValues = true` to the `androidkit.library` convention
  plugin - without it, `:presentation-core`'s `LaunchUseCaseTest` (Molecule + Turbine) failed with
  `android.os.Trace.beginSection` "not mocked" from the Android SDK stub jar, since Molecule's
  `Composer` calls into it during disposal. This is the standard fix for Compose-runtime JVM tests
  that don't use Robolectric.
- The app's own `di`/`ui.theme`/`ui.components`-shaped packages were renamed (`appdi`, `apptheme`)
  to avoid colliding with the identically-named packages the library modules already occupy
  (`com.davrukin.androidkit.di`, `com.davrukin.androidkit.ui.theme`) - both are legal Kotlin (packages
  span compilation units freely) but confusing to read, so avoided rather than relied upon.
- **Dropped AGP from the alpha `9.3.0-alpha11` to stable `9.2.1`, and dropped the
  `org.jlleitschuh.gradle.ktlint` plugin entirely in favor of detekt's `detekt-formatting`
  ruleset.** This AGP series wires Kotlin support into `com.android.library` directly without
  registering the `org.jetbrains.kotlin.android` plugin ID (confirmed identical on both the alpha
  and the stable release, so this isn't an alpha-only quirk - explicitly re-applying that plugin
  ID collides on the already-registered `kotlin` extension either way). ktlint-gradle's
  per-source-set task registration depends on that ID being present via `pluginManager.withId`;
  without it, `ktlintCheck` silently only checks build scripts and skips main Kotlin sources
  entirely - verified by committing an obviously-malformatted line and confirming `ktlintCheck`
  passed anyway. Switched to `io.gitlab.arturbosch.detekt:detekt-formatting` (ktlint's rules,
  wrapped for detekt) plus `io.nlopez.compose.rules:detekt` (the detekt variant of compose-rules,
  replacing the ktlint variant) - detekt scans source directories directly and isn't affected by
  the missing plugin ID. Re-verified the same malformatted line is now caught
  (`NoMultipleSpaces`). `compileSdk`/`targetSdk` bumped from 36 to 37 in the same pass, since
  `androidx.core:core-ktx:1.19.0` requires compiling against API 37.
