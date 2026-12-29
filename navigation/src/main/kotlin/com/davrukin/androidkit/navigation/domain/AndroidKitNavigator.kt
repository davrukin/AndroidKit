package com.davrukin.androidkit.navigation.domain

/**
 * Navigation as an interface, so screens/presenters depend on this contract instead of holding a
 * `NavController` directly - a plain fake can stand in for tests. Obtain an instance via
 * `rememberAndroidKitNavigator`. `route` is any `@Serializable` type-safe route object, matching
 * `androidx.navigation`'s type-safe navigation support.
 */
interface AndroidKitNavigator {

    /**
     * Navigates to [route]. Single-top: if [route]'s destination is already on top of the back
     * stack, no second copy is pushed (its arguments are refreshed instead), so rapid repeated
     * calls - e.g. a double-tap on a "Next"/forward button before the first navigation has
     * finished removing the previous screen - navigate once, not once per tap.
     */
    fun navigate(route: Any)

    fun navigateBack()

    fun navigateAndClearBackStack(route: Any)
}
