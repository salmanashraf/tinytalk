package io.getstream.ai.chat.core.navigation

import androidx.navigation.NavOptionsBuilder
import androidx.navigation.navOptions
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StringComposeNavigator @Inject constructor() : AppComposeNavigator<String>() {

    override fun navigate(route: String, optionsBuilder: (NavOptionsBuilder.() -> Unit)?) {
        val options = optionsBuilder?.let { navOptions(it) }
        navigationCommands.tryEmit(
            ComposeNavigationCommand.NavigateToRoute(route, options)
        )
    }

    override fun <R> navigateBackWithResult(key: String, result: R, route: String?) {
        navigationCommands.tryEmit(
            ComposeNavigationCommand.NavigateUpWithResult(key, result, route)
        )
    }

    override fun popUpTo(route: String, inclusive: Boolean) {
        navigationCommands.tryEmit(
            ComposeNavigationCommand.PopUpToRoute(route, inclusive)
        )
    }

    override fun navigateAndClearBackStack(route: String) {
        val options = navOptions {
            popUpTo(0)
        }
        navigationCommands.tryEmit(
            ComposeNavigationCommand.NavigateToRoute(route, options)
        )
    }
}
