package com.scratchcard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.scratchcard.app.navigation.NavigationCommand
import com.scratchcard.app.navigation.NavigationManager
import com.scratchcard.app.navigation.NavRoute
import com.scratchcard.app.ui.activation.ActivationScreen
import com.scratchcard.app.ui.main.MainScreen
import com.scratchcard.app.ui.scratch.ScratchScreen
import com.scratchcard.app.ui.theme.ScratchCardTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val navigationManager: NavigationManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ScratchCardTheme {
                val statusBarColor = MaterialTheme.colorScheme.primaryContainer
                val navigationBarColor = MaterialTheme.colorScheme.background

                SideEffect {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(
                            statusBarColor.toArgb(),
                            statusBarColor.toArgb()
                        ),
                        navigationBarStyle = SystemBarStyle.auto(
                            navigationBarColor.toArgb(),
                            navigationBarColor.toArgb()
                        )
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavigationHost(navigationManager)
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NavigationHost(navigationManager: NavigationManager) {
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        navigationManager.navigationCommands.collect { command ->
            when (command) {
                is NavigationCommand.NavigateToRoute -> {
                    navController.navigate(command.route)
                }
                is NavigationCommand.NavigateUp -> {
                    navController.navigateUp()
                }
            }
        }
    }

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = NavRoute.Main.route
        ) {
            composable(NavRoute.Main.route) {
                MainScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this@composable
                )
            }
            composable(NavRoute.Scratch.route) {
                ScratchScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this@composable
                )
            }
            composable(NavRoute.Activation.route) {
                ActivationScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedContentScope = this@composable
                )
            }
        }
    }
}