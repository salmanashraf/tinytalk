package io.getstream.ai.chat.core.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onSubscription

abstract class Navigator {
  val navigationCommands = MutableSharedFlow<NavigationCommand>(extraBufferCapacity = Int.MAX_VALUE)

  val navControllerFlow = MutableStateFlow<NavController?>(null)

  fun navigateUp() {
    navigationCommands.tryEmit(NavigationCommand.NavigateUp)
  }
}

abstract class AppComposeNavigator<T : Any> : Navigator() {
  abstract fun navigate(route: T, optionsBuilder: (NavOptionsBuilder.() -> Unit)? = null)
  abstract fun <R> navigateBackWithResult(key: String, result: R, route: T?)
  abstract fun popUpTo(route: T, inclusive: Boolean)
  abstract fun navigateAndClearBackStack(route: T)

  suspend fun handleNavigationCommands(navController: NavController) {
    navigationCommands
      .onSubscription { navControllerFlow.value = navController }
      .onCompletion { navControllerFlow.value = null }
      .collect { navController.handleComposeNavigationCommand(it) }
  }

  private fun NavController.handleComposeNavigationCommand(navigationCommand: NavigationCommand) {
    when (navigationCommand) {
      is ComposeNavigationCommand.NavigateToRoute -> {
        navigate(navigationCommand.route, navigationCommand.options)
      }

      is ComposeNavigationCommand.PopUpToRoute -> {
        popBackStack(navigationCommand.route, navigationCommand.inclusive)
      }

      is ComposeNavigationCommand.NavigateUpWithResult<*> -> {
        navUpWithResult(navigationCommand)
      }

      NavigationCommand.NavigateUp -> navigateUp()

      else -> {
        Log.d("Error", "Unhandled navigation command: $navigationCommand")
      }
    }
  }

  private fun <R> NavController.navUpWithResult(
    navigationCommand: ComposeNavigationCommand.NavigateUpWithResult<R>,
  ) {
    val backStackEntry =
      navigationCommand.route?.let { getBackStackEntry(it) }
        ?: previousBackStackEntry

    backStackEntry?.savedStateHandle?.set(
      navigationCommand.key,
      navigationCommand.result
    )

    navigationCommand.route?.let {
      popBackStack(it, false)
    } ?: navigateUp()
  }
}
