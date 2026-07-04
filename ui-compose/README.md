# :ui-compose

A design system: a parameterized theme mechanism plus a small set of black-box components. Does
**not** depend on `:presentation-core` - components here are stateless (plain params/callbacks);
presenter-driven screens are built by feature code that depends on both modules.

## Two independent axes

**Theming** (whole-app brand) - `AndroidKitTheme` wraps `MaterialTheme`, taking `ColorScheme`/
`Typography`/`Shapes`/`AndroidKitDimens` as parameters, each defaulted from `AndroidKitDefaults` so
the library is usable out of the box. No component reads a hardcoded color - swapping what you
pass into `AndroidKitTheme` restyles everything.

**Component variants** (one component's look) - components like `AndroidKitCard` and
`AndroidKitButton` use a CompositionLocal-driven black-box pattern, the SwiftUI `.buttonStyle()`
equivalent:

1. A `sealed interface <Component>Style`.
2. A `ProvidableCompositionLocal<Style>` (`Local<Component>Style`).
3. A provider composable (`Apply<Component>Style(style) { content() }`) that installs a style for
   everything below it.
4. The component itself, defaulting to `style: Style = Local<Component>Style.current` but
   overridable per call site, routing on an exhaustive `when (style)`.

```kotlin
// Set a default for a whole screen:
ApplyAndroidKitCardStyle(style = AndroidKitCardStyle.Elevated) {
    AndroidKitCard { Text("Uses Elevated, inherited from the environment") }
    AndroidKitCard(style = AndroidKitCardStyle.Outlined(strokeColor = Color.Red)) {
        Text("Overridden locally")
    }
}
```

## Public API

- `AndroidKitTheme`, `AndroidKitDefaults`, `AndroidKitDimens` / `LocalAndroidKitDimens`.
- `AndroidKitCard` / `AndroidKitCardStyle` / `ApplyAndroidKitCardStyle`.
- `AndroidKitButton` / `AndroidKitButtonStyle` / `ApplyAndroidKitButtonStyle`.
- `LoadingIndicator`, `EmptyState`, `ErrorState` (plain params - no style variant; these have one
  reasonable rendering). `ErrorState`'s `retryLabel` is deliberately required with no default:
  a reusable library must not bake in untranslatable English text, so the caller supplies a
  localized string.

## Usage: wrap it, don't call it directly

Don't call `AndroidKitButton`/`AndroidKitCard` directly from your app's screen code. Wrap
`AndroidKitTheme` in your own theme, and wrap each component you use in your own version:

```kotlin
@Composable
fun MyBudgetAppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    AndroidKitTheme(
        colorScheme = if (darkTheme) MyBudgetAppColors.dark else MyBudgetAppColors.light,
        typography = MyBudgetAppTypography,
        content = content,
    )
}

@Composable
fun MyBudgetAppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AndroidKitButton(text = text, onClick = onClick, modifier = modifier)
}
```

Screens then call `MyBudgetAppButton`, not `AndroidKitButton` - so your screens are written
against your app's own vocabulary, and a later restyle (a new variant, a spacing change) means
editing one wrapper instead of every call site.
