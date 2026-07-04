package com.davrukin.androidkit.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.davrukin.androidkit.navigation.data.NavControllerNavigator
import com.davrukin.androidkit.navigation.domain.AndroidKitNavigator

/**
 * A thin wrapper over `androidx.navigation.compose.NavHost`. This and [rememberAndroidKitNavigator]
 * are the only public entry points into `:navigation` - the underlying `NavController` is never
 * exposed to callers that only depend on [AndroidKitNavigator].
 */
@Composable
fun AndroidKitNavHost(
    startDestination: Any,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    builder: NavGraphBuilder.() -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        builder = builder,
    )
}

/**
 * Remembers an [AndroidKitNavigator] backed by [navController] - construct one for the same
 * `navController` passed to [AndroidKitNavHost] so navigation calls act on the host's back stack.
 */
@Composable
fun rememberAndroidKitNavigator(navController: NavHostController): AndroidKitNavigator {
    return remember(navController) { NavControllerNavigator(navController) }
}
