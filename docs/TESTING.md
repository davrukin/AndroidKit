# Testing Guide

## Commands

```bash
# Unit tests across every module - runs on the JVM
./gradlew testDebugUnitTest

# Full gate (lint + static analysis + build + unit tests)
./gradlew ktlintCheck detekt build testDebugUnitTest
```

`ktlintCheck` above is aspirational shorthand for "the formatting gate" — this project enforces
formatting through detekt's `detekt-formatting` ruleset (see `docs/ARCHITECTURE.md` for why), so
`detekt` already covers it; there is no separate `ktlintCheck` task registered.

`unitTests.isReturnDefaultValues = true` is set in the `androidkit.library` convention plugin —
without it, Compose runtime code (including `:presentation-core`'s `Presenter`/`launchUseCase` and
Molecule) throws on the Android SDK stub jar's `android.os.Trace.beginSection` when run as a plain
JVM unit test.

## Conventions

- Unit tests live under each module's own `src/test/kotlin`, mirroring its `src/main/kotlin`
  package structure.
- **Data-layer / `Flow`-returning code** (`:storage`'s `KeyValueStore`, `:networking`'s
  `ApiClient`): Turbine for `Flow` assertions, MockK for fakes where a real dependency isn't
  practical to construct.
- **Presenters and anything built on `:presentation-core`**: Molecule
  (`moleculeFlow(RecompositionMode.Immediate) { ... }`) + Turbine, asserting emitted `UiModel`s and
  event handling — not Turbine alone, since Molecule is what actually drives the `@Composable`
  `present()` function under test.
- Prefer testing against the real implementation where it's cheap to construct on the JVM without
  Robolectric (e.g. `:storage`'s `DataStoreKeyValueStore` against a real `PreferenceDataStoreFactory`
  pointed at a temp file) over mocking every collaborator.

## What exists today

| Module | Test | Covers |
|---|---|---|
| `:storage` | `DataStoreKeyValueStoreTest` | `get`/`put`/`observe` round-trip for `String`/`Int`, `remove`, `clear`, against a real `DataStore` backed by a temp file. |
| `:presentation-core` | `LaunchUseCaseTest` | `launchUseCase` emits the initial value then values collected from the source `Flow`, verified with Molecule + Turbine. |

`:di`, `:networking`, `:analytics`, `:ui-compose`, `:navigation`, and the sample `app` don't yet
have their own test suites — a reasonable next addition (dispatcher qualifier wiring for `:di`;
`ApiClient` success/error mapping against a Ktor `MockEngine` for `:networking`; a
`GreetingPresenter` Molecule/Turbine test for the sample app) is tracked as follow-up work, not
silently assumed to exist.
