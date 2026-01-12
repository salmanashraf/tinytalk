package com.sa.network.chat.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController

@Composable
fun HandleNavigation(
    navController: NavController,
    navigator: AppComposeNavigator<String>
) {
    LaunchedEffect(Unit) {
        navigator.navigationCommands.collect { command ->
            when (command) {
                is ComposeNavigationCommand.NavigateToRoute -> {
                    val route = command.route
                    navController.navigate(route, command.options)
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
