package com.sa.network.chat.core.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.sa.network.chat.core.designsystem.ads.InterstitialController

@Composable
fun HandleNavigation(
    navController: NavController,
    navigator: AppComposeNavigator<String>
) {
    val context = LocalContext.current
    val interstitial = remember { InterstitialController(context) }
    LaunchedEffect(Unit) {
        interstitial.preload()
        navigator.navigationCommands.collect { command ->
            when (command) {
                is ComposeNavigationCommand.NavigateToRoute -> {
                    val route = command.route
                    if (route.startsWith("messages/")) {
                        val act = context as? Activity
                        if (act != null) {
                            interstitial.maybeShow(
                                act,
                                frequency = 5,
                                onDismiss = { navController.navigate(route, command.options) },
                                blockUntilShown = true
                            )
                        } else {
                            navController.navigate(route, command.options)
                        }
                    } else {
                        navController.navigate(route, command.options)
                    }
                }
                is ComposeNavigationCommand.PopUpToRoute -> {
                    navController.popBackStack(command.route, command.inclusive)
                }
                is ComposeNavigationCommand.NavigateUpWithResult<*> -> {
                    val backStackEntry = command.route?.let {
                        navController.getBackStackEntry(it)
                    } ?: navController.previousBackStackEntry

                    backStackEntry?.savedStateHandle?.set(command.key, command.result)

                    if (command.route != null) {
                        navController.popBackStack(command.route, false)
                    } else {
                        navController.popBackStack()
                    }
                }
                is NavigationCommand.NavigateUp -> {
                    navController.navigateUp()
                }
            }
        }
    }
}
