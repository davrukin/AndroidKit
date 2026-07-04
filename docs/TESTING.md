# Testing Guide

## Commands

```bash
# Unit tests across every module - runs on the JVM
./gradlew testDebugUnitTest

# Full gate (static analysis + formatting + build + unit tests)
./gradlew detekt build testDebugUnitTest
```

Formatting is enforced through detekt's `detekt-formatting` ruleset (see `docs/ARCHITECTURE.md`
for why there is no separate ktlint task), so `detekt` covers both static analysis and formatting.

`unitTests.isReturnDefaultValues = true` is set in the `androidkit.library` convention plugin —
without it, Compose runtime code (including `:presentation-core`'s `Presenter`/`launchUseCase` and
Molecule) throws on the Android SDK stub jar's `android.os.Trace.beginSection` when run as a plain
JVM unit test.

## Conventions

- Unit tests live under each module's own `src/test/kotlin`, mirroring its `src/main/kotlin`
  package structure.
- **Data-layer / `Flow`-returning code** (`:storage`'s `KeyValueStore`, `:networking`'s
  `ApiClient`): Turbine for `Flow` assertions. Prefer real implementations over mocks where they're
  cheap to construct on the JVM — `:networking` tests run against Ktor's `MockEngine` (a real
  `HttpClient` with a scripted transport), `:storage` tests against a real DataStore backed by a
  temp file, and `AndroidKitStorageTest` uses Robolectric where a real `Context` is unavoidable.
- **Presenters and anything built on `:presentation-core`**: Molecule
  (`moleculeFlow(RecompositionMode.Immediate) { ... }`) + Turbine, asserting emitted `UiModel`s and
  event handling — not Turbine alone, since Molecule is what actually drives the `@Composable`
  `present()` function under test.

## What exists today

| Module | Suite | Tests | Covers |
|---|---|---|---|
| `:networking` | `KtorApiClientTest` | 4 | `post` JSON body serialization + content type (regression for the review-found bug), `get` deserialization, HTTP-error mapping with body, malformed JSON → `Serialization` failure — all against Ktor `MockEngine`. |
| `:storage` | `DataStoreKeyValueStoreTest` | 6 | `get`/`put` round-trip for `String`/`Int`, `observeString` emission sequence via Turbine, `remove`, `clear` — against a real DataStore on a temp file. |
| `:storage` | `AndroidKitStorageTest` | 1 | Factory memoization: repeated `createKeyValueStore` calls with one name return the same usable instance (regression for the review-found multiple-DataStores crash). Robolectric. |
| `:presentation-core` | `LaunchUseCaseTest` | 1 | `launchUseCase` emits the initial value then values collected from the source `Flow`, via Molecule + Turbine. |

`:di`, `:analytics`, `:ui-compose`, `:navigation`, and the sample `app` don't yet have their own
test suites — reasonable next additions (dispatcher qualifier wiring for `:di`; a
`GreetingPresenter` Molecule/Turbine test for the sample app; Compose UI tests for `:ui-compose`
components and screen navigation) are tracked as follow-up work, not silently assumed to exist.
