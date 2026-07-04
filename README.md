# AndroidKit

A reusable, multi-module Android library: one small Gradle module per infrastructure "stack," each
exposing a black-box public API (public interfaces and factory functions; implementations are
`internal`), following Clean Architecture and the Composable Presenter pattern (no `ViewModel`s)
for anything presentation-shaped. See [PHILOSOPHY.md](PHILOSOPHY.md) for the design rationale.

## Modules

| Module | Purpose | Public API entry point |
|---|---|---|
| [`:di`](di/README.md) | Hilt dispatcher/scope qualifiers | `AndroidKitDispatchers`, `@IoDispatcher`, `@DefaultDispatcher`, `@ApplicationScope` |
| [`:presentation-core`](presentation-core/README.md) | Composable Presenter contract | `Presenter`, `UiModel`, `UiEvent`, `EventHandler`, `launchUseCase` |
| [`:networking`](networking/README.md) | Ktor-backed HTTP client | `AndroidKitHttpClient.create`, `ApiClient`, `NetworkResult` |
| [`:storage`](storage/README.md) | DataStore-backed key-value store | `AndroidKitStorage.createKeyValueStore`, `KeyValueStore` |
| [`:analytics`](analytics/README.md) | Analytics/logging facade | `AndroidKitAnalytics`, `AnalyticsTracker`, `Logger` |
| [`:ui-compose`](ui-compose/README.md) | Parameterized theme + design-system components | `AndroidKitTheme`, `AndroidKitCard`, `AndroidKitButton` |
| [`:navigation`](navigation/README.md) | Type-safe navigation wrapper | `AndroidKitNavHost`, `rememberAndroidKitNavigator`, `AndroidKitNavigator` |
| `app` | Sample/demo consumer exercising every module above | — |

## Black-box design

Every module's public surface is a handful of interfaces and factory functions; everything else
is `internal`. You never import a concrete implementation class — only a contract and a way to
construct one. This means internals (which HTTP client, which cache) can change without breaking
consumers, and each module is independently useful: adopting `:networking` doesn't require
adopting `:ui-compose`.

**Usage note:** don't call `:ui-compose` components (`AndroidKitButton`, `AndroidKitCard`, ...)
directly from your app's screen code. Wrap each one in your own component
(`MyBudgetAppButton`, or just `Button`) the same way you'd wrap `AndroidKitTheme` in your own
theme, so your screens are written against your app's own vocabulary and a later restyle only
touches the wrapper, not every call site. See [PHILOSOPHY.md](PHILOSOPHY.md) and
[`ui-compose/README.md`](ui-compose/README.md) for the full rationale and a worked example.

## Setup

Requirements: JDK 17+, Android SDK (compileSdk 37), a device or emulator on API 26+.

```bash
git clone <this repo>
./gradlew build
```

The sample `app` runs entirely against a public, keyless demo API
([adviceslip.com](https://api.adviceslip.com)) — no configuration needed to install and run it.

## Tests and mechanical checks

```bash
./gradlew detekt build testDebugUnitTest   # full gate (detekt covers formatting - see docs/ARCHITECTURE.md)
```

See [docs/TESTING.md](docs/TESTING.md) for per-module test conventions.

## Non-goals

- **Publishing (Maven/JitPack).** Deliberately out of scope for this pass — the modules are
  consumed via project dependency (`implementation(project(":networking"))`, etc.) or Gradle's
  composite-build `includeBuild(...)`. Adding a `maven-publish` setup is a reasonable next step,
  not an oversight.
- **Configurability for every possible app.** See "What 'reusable' means here" in
  [PHILOSOPHY.md](PHILOSOPHY.md).

## Documents

- [PHILOSOPHY.md](PHILOSOPHY.md) — the design philosophy: why black-box modules, why Clean
  Architecture, why Composable Presenter over `ViewModel`, why the design system is a mechanism
  and not a brand.
- [CLAUDE.md](CLAUDE.md) — engineering conventions all code in this repo follows.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — per-module design, the dependency graph, and the
  build-logic convention-plugin setup.
- [docs/TESTING.md](docs/TESTING.md) — per-module test conventions and how to run the full gate.
- [docs/PLAN.md](docs/PLAN.md) — the living development plan the commit history follows, including
  a log of every deviation from the original plan and why.
