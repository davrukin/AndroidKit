package com.davrukin.androidkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.davrukin.androidkit.apptheme.AndroidKitSampleTheme
import com.davrukin.androidkit.navigation.AndroidKitNavHost
import com.davrukin.androidkit.navigation.rememberAndroidKitNavigator
import com.davrukin.androidkit.presentation.greeting.GreetingPresenter
import com.davrukin.androidkit.ui.about.AboutScreen
import com.davrukin.androidkit.ui.greeting.GreetingScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The presenter is field-injected by Hilt directly into the Activity and passed down as a plain
 * parameter - there is no `ViewModel` anywhere in this app, per the Composable Presenter pattern.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var greetingPresenter: GreetingPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidKitSampleTheme {
                val navController = rememberNavController()
                val navigator = rememberAndroidKitNavigator(navController)

                AndroidKitNavHost(startDestination = HomeRoute, navController = navController) {
                    composable<HomeRoute> {
                        val model = greetingPresenter.present(Unit)
                        GreetingScreen(
                            model = model,
                            onOpenAbout = { navigator.navigate(AboutRoute) },
                        )
                    }
                    composable<AboutRoute> {
                        AboutScreen(onBack = navigator::navigateBack)
                    }
                }
            }
        }
    }
}
