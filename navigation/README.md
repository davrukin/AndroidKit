# :navigation

A thin wrapper over `androidx.navigation.compose`, so screens and presenters depend on an
`AndroidKitNavigator` interface instead of holding a `NavController` directly - useful for testing
navigation logic with a fake.

## Public API

- `AndroidKitNavigator` - `navigate(route)`, `navigateBack()`, `navigateAndClearBackStack(route)`.
  `route` is any `@Serializable` type-safe route object (`androidx.navigation`'s type-safe
  navigation). `navigate` is single-top: navigating to the destination already on top of the
  back stack refreshes its arguments instead of pushing a duplicate, so rapid repeated taps on
  a forward/"Next" button cannot stack multiple copies of the same screen.
- `AndroidKitNavHost(startDestination, navController, modifier, builder)` - thin wrapper over
  `NavHost`.
- `rememberAndroidKitNavigator(navController): AndroidKitNavigator` - obtain a navigator backed by
  the same `NavHostController` passed to `AndroidKitNavHost`.

## Usage

```kotlin
@Serializable object Home
@Serializable data class Detail(val id: String)

@Composable
fun App() {
    val navController = rememberNavController()
    val navigator = rememberAndroidKitNavigator(navController)

    AndroidKitNavHost(startDestination = Home, navController = navController) {
        composable<Home> { HomeScreen(onOpenDetail = { id -> navigator.navigate(Detail(id)) }) }
        composable<Detail> { backStackEntry ->
            val detail: Detail = backStackEntry.toRoute()
            DetailScreen(id = detail.id, onBack = navigator::navigateBack)
        }
    }
}
```
