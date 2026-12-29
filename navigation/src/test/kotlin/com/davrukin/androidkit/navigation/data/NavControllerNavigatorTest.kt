package com.davrukin.androidkit.navigation.data

import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.composable
import androidx.navigation.createGraph
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@Serializable
object NavigatorTestHomeRoute

@Serializable
object NavigatorTestDetailRoute

@RunWith(RobolectricTestRunner::class)
class NavControllerNavigatorTest {

    @Test
    fun `rapid repeated navigate calls to the same route push a single destination`() {
        val navController = createNavController()
        val navigator = NavControllerNavigator(navController)

        repeat(3) {
            navigator.navigate(NavigatorTestDetailRoute)
        }

        assertEquals(
            NavigatorTestDetailRoute::class.qualifiedName,
            navController.currentDestination?.route,
        )
        assertEquals(
            1,
            navController.currentBackStack.value.count { entry ->
                entry.destination.route == NavigatorTestDetailRoute::class.qualifiedName
            },
        )
    }

    @Test
    fun `navigate to the same route works again after navigating back`() {
        val navController = createNavController()
        val navigator = NavControllerNavigator(navController)

        navigator.navigate(NavigatorTestDetailRoute)
        navigator.navigateBack()
        navigator.navigate(NavigatorTestDetailRoute)

        assertEquals(
            NavigatorTestDetailRoute::class.qualifiedName,
            navController.currentDestination?.route,
        )
        assertEquals(
            1,
            navController.currentBackStack.value.count { entry ->
                entry.destination.route == NavigatorTestDetailRoute::class.qualifiedName
            },
        )
    }

    private fun createNavController(): NavHostController {
        val navController = NavHostController(RuntimeEnvironment.getApplication())
        navController.navigatorProvider.addNavigator(ComposeNavigator())
        navController.setGraph(
            navController.createGraph(startDestination = NavigatorTestHomeRoute) {
                composable<NavigatorTestHomeRoute> {}
                composable<NavigatorTestDetailRoute> {}
            },
            null,
        )
        return navController
    }
}
