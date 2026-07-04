package com.davrukin.androidkit.navigation.domain

/**
 * Navigation as an interface, so screens/presenters depend on this contract instead of holding a
 * `NavController` directly - a plain fake can stand in for tests. Obtain an instance via
 * `rememberAndroidKitNavigator`. `route` is any `@Serializable` type-safe route object, matching
 * `androidx.navigation`'s type-safe navigation support.
 */
interface AndroidKitNavigator {

    fun navigate(route: Any)

    fun navigateBack()

    fun navigateAndClearBackStack(route: Any)
}
