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
| `:networking` | Ktor-backed `ApiClient` | `:di` |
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
   `:navigation` stay DI-framework-agnostic; only `app` runs Hilt/KSP codegen.
3. `:networking` must declare `INTERNET`/`ACCESS_NETWORK_STATE` in its own manifest so consumers
   don't have to remember to.
4. A `scripts/pre-commit` hook (ktlint/detekt/tests/assemble) is included, mirroring the reference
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
- [ ] `chore: add build-logic convention plugins`
- [ ] `chore: expand version catalog for multi-module library`
- [ ] `chore: scaffold :di module`
- [ ] `feat: add :presentation-core module (Composable Presenter contract)`
- [ ] `feat: add :networking module (Ktor-backed ApiClient)`
- [ ] `feat: add :storage module (DataStore-backed KeyValueStore)`
- [ ] `feat: add :analytics module (AnalyticsTracker/Logger)`
- [ ] `feat: add :ui-compose module (parameterized theme + CompositionLocal-driven component variants)`
- [ ] `feat: add :navigation module (AndroidKitNavigator wrapper)`
- [ ] `feat: wire sample app to all library modules (Clean Architecture + Composable Presenter)`
- [ ] `docs: add root README, CLAUDE.md, ARCHITECTURE.md, TESTING.md, PHILOSOPHY.md`
- [ ] `chore: add .editorconfig, detekt config, and pre-commit hook`

Adjacent steps may be squashed/split slightly during implementation if a module ends up trivial or
needs a fixup commit — the ordering/count is a guide, not a hard contract.

## Deviations log

None yet.
