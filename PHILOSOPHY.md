# Philosophy

AndroidKit is a set of small, independent library modules — one per infrastructure "stack"
(dependency injection, networking, storage, analytics, navigation, UI, presentation) — designed
to be adopted individually, not as a monolith. Four commitments make that possible.

## Black boxes, not shared internals

Every module's public surface is a handful of interfaces and factory functions; everything else
is `internal`. A consumer never imports a concrete class, only a contract
(`ApiClient`, `KeyValueStore`, `AnalyticsTracker`, `AndroidKitNavigator`) and a way to construct
one. This is deliberately closer to how an iOS framework exposes a header than how Android
libraries conventionally ship (which often leak `Impl` classes and expect callers to know
internal wiring). The payoff: internals can be rewritten — swap Ktor for another HTTP client,
DataStore for another cache — without a version bump breaking a single consumer, because nothing
outside the module ever depended on how the contract was fulfilled.

## Clean Architecture at module granularity

Each module that adapts an external technology (`:networking`, `:storage`, `:analytics`,
`:navigation`) separates `domain` (the contract: models and interfaces, zero Android/framework
imports) from `data` (`internal` adapters to a concrete technology). Dependencies point inward —
`data` depends on `domain`, never the reverse — the same rule Clean Architecture applies at the
scale of an entire app, just enforced here at the scale of a single Gradle module. `:di` and
`:presentation-core` are exceptions by design: neither adapts an external technology, so neither
has a `data` package — they *are* their own contract. A consumer app extends the same shape one
layer further (its own `domain`/`data`, composing the library's contracts, plus
`presentation`/`ui`), so the architecture doesn't change shape as you cross the library/app
boundary — it's the same rule at every layer.

## Composable Presenter, not ViewModel

State belongs to a plain class (a `Presenter`) with one method:
`@Composable fun present(params): Model`. No `ViewModel`, no `SavedStateHandle` boilerplate — just
`remember`/`rememberSaveable` and a `Model` that is an immutable snapshot of everything a screen
needs to render plus a single typed way to send events back. This buys two things: presenters are
plain classes testable on the JVM with Molecule + Turbine (no Robolectric, no Android runtime
needed to test presentation logic), and screens become pure functions of a model — every
meaningful state a screen can be in is representable, previewable, and testable without touching
real data sources.

## A design system is a mechanism, not a brand

`:ui-compose` ships a working default look so it's usable immediately, but no component reads a
hardcoded color or a fixed `AndroidKitTheme` value — every token flows in as a parameter, layered
over Material3's own `ColorScheme`/`Typography`/`Shapes`. A consuming app is expected to wrap
`AndroidKitTheme` in its own theme (a `MyBudgetAppTheme`, not a hunt-and-replace of "AndroidKit"
strings) supplying its own brand, exactly the way apps already wrap `MaterialTheme`. Reusability
for a design system means the *behavior and structure* of components travel across apps; the
*look* is supplied by whoever is using it.

Below the level of "what's the whole app's brand," individual components choose *which variant*
of themselves to render the same way SwiftUI reads a style out of the environment
(`.buttonStyle()`), not by growing an ever-longer parameter list: a sealed `Style` type, a
`CompositionLocal` carrying the current one, a small provider composable that installs a style
for everything below it, and a component that defaults to reading the environment but accepts a
direct override. A caller who wants the default experience writes nothing extra; a caller who
wants to set a variant for a whole screen wraps it once; a caller who wants one component
different overrides it locally. Nobody outside the component ever writes a `when` over its
internals — that routing is the black box's whole job.

**Don't call `AndroidKitButton` from screen code. Wrap it.** `:ui-compose`'s components
(`AndroidKitButton`, `AndroidKitCard`, ...) are the mechanism, not the vocabulary a consuming
app's feature code should be written against. A consuming app should define its own thin wrapper
per component — `MyBudgetAppButton`, or just `Button` if the app doesn't need its own name for it
— and call *that* from screens, the same way it wraps `AndroidKitTheme` in `MyBudgetAppTheme`. Two
things go wrong otherwise: every screen call site ends up sprinkled with "AndroidKit"-branded
identifiers that have nothing to do with the app being built, and a later app-wide restyle (a new
button variant, a spacing change) means editing every call site instead of editing one wrapper.
The sample `app` in this repo proves the pattern with its own `AndroidKitSampleTheme` and
`AndroidKitSampleButton`, rather than calling `:ui-compose` directly.

## What "reusable" means here

Reusable does not mean "configurable for every possible app." It means each module is useful on
its own, has a small enough surface to learn in one sitting (its own `README.md`), and never
requires adopting the others to get value from one. Consuming apps that want the same UDF/no-VM
discipline this library uses internally get `:presentation-core` for free; consuming apps that
just want a typed HTTP client don't have to buy into anything else.
