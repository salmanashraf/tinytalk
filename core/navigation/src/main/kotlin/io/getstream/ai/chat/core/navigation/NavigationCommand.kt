package io.getstream.ai.chat.core.navigation

import androidx.navigation.NavOptions

sealed interface NavigationCommand {
  data object NavigateUp : NavigationCommand
}

sealed interface ComposeNavigationCommand : NavigationCommand {

  data class NavigateToRoute(val route: String, val options: NavOptions? = null) :
    ComposeNavigationCommand

  data class NavigateUpWithResult<R>(
    val key: String,
    val result: R,
    val route: String? = null
  ) : ComposeNavigationCommand

  data class PopUpToRoute(val route: String, val inclusive: Boolean) :
    ComposeNavigationCommand
}
