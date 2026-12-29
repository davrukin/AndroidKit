package com.davrukin.androidkit.navigation.data

import androidx.navigation.NavHostController
import com.davrukin.androidkit.navigation.domain.AndroidKitNavigator

/**
 * Adapts an `androidx.navigation` [NavHostController] to the [AndroidKitNavigator] contract.
 * Never exported - obtain an [AndroidKitNavigator] via `rememberAndroidKitNavigator`.
 */
internal class NavControllerNavigator(
    private val navController: NavHostController,
) : AndroidKitNavigator {

    override fun navigate(route: Any) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    override fun navigateBack() {
        navController.popBackStack()
    }

    override fun navigateAndClearBackStack(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) {
                inclusive = true
            }
        }
    }
}
