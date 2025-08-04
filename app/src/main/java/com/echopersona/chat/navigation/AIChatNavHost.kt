package com.echopersona.chat.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.echopersona.auth.LoginScreen
import com.echopersona.channels.ChannelScreen
import com.echopersona.chat.ui.SplashScreen
import com.echopersona.persona.PersonaGalleryScreen
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.navigation.AppComposeNavigator
import io.getstream.ai.chat.feature.messages.MessageScreen
import kotlinx.serialization.json.Json
import java.net.URLDecoder
import java.net.URLEncoder

sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
  object Gallery : BottomTab("persona_gallery", "Explore", Icons.Filled.Explore)
  object Channels : BottomTab("channels", "Chats", Icons.AutoMirrored.Filled.Chat)
}

@Composable
fun AIChatNavHost(
  composeNavigator: AppComposeNavigator<String>,
  navController: NavHostController = rememberNavController()
) {
  val tabs = listOf(BottomTab.Gallery, BottomTab.Channels)
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val currentDestination = navBackStackEntry?.destination
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  val context = LocalContext.current

  val shouldShowTopBar = currentRoute in listOf(BottomTab.Gallery.route, BottomTab.Channels.route)
  val shouldShowBottomBar = currentRoute in listOf(BottomTab.Gallery.route, BottomTab.Channels.route)

  // 🔙 Handle back press behavior
  BackHandler {
    when (currentRoute) {
      BottomTab.Gallery.route -> {
        (context as? Activity)?.finish() // Exit app
      }

      BottomTab.Channels.route -> {
        navController.navigate(BottomTab.Gallery.route) {
          launchSingleTop = true
          popUpTo(BottomTab.Gallery.route) { inclusive = true }
        }
      }

      else -> {
        navController.popBackStack()
      }
    }
  }

  Scaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      if (shouldShowTopBar) {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = when (currentRoute) {
                BottomTab.Gallery.route -> "Explore Personas"
                BottomTab.Channels.route -> "Your Chats"
                else -> ""
              }
            )
          },
          scrollBehavior = scrollBehavior,
          colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
          )
        )
      }
    },
    bottomBar = {
      if (shouldShowBottomBar) {
        NavigationBar {
          tabs.forEach { tab ->
            NavigationBarItem(
              selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
              onClick = {
                navController.navigate(tab.route) {
                  launchSingleTop = true
                  restoreState = true
                  popUpTo(BottomTab.Gallery.route) { inclusive = false }
                }
              },
              label = { Text(tab.label) },
              icon = { Icon(tab.icon, contentDescription = tab.label) }
            )
          }
        }
      }
    }
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = "splash",
      modifier = Modifier.padding(innerPadding)
    ) {
      composable(BottomTab.Gallery.route) {
        PersonaGalleryScreen(navigator = composeNavigator)
      }

      composable(BottomTab.Channels.route) {
        ChannelScreen(
          navigateToMessages = { index, channel ->
            val encoded = URLEncoder.encode(
              Json.encodeToString(Channel.serializer(), channel),
              "UTF-8"
            )
            val route = "messages/$index/$encoded"
            composeNavigator.navigate(route) {
              popUpTo(BottomTab.Channels.route) { inclusive = false }
              launchSingleTop = true
            }
          },
          navigator = composeNavigator
        )
      }

      composable(
        "messages/{index}/{channel}",
        arguments = listOf(
          navArgument("index") { type = NavType.StringType },
          navArgument("channel") { type = NavType.StringType }
        )
      ) { backStackEntry ->
        val index = backStackEntry.arguments?.getInt("index") ?: 0
        val encodedChannel = backStackEntry.arguments?.getString("channel") ?: ""
        val decoded = URLDecoder.decode(encodedChannel, "UTF-8")
        val channel = Json.decodeFromString(Channel.serializer(), decoded)

        MessageScreen(index = index, channel = channel, navigator = composeNavigator) {
          navController.popBackStack()
        }
      }

      composable("login") {
        LoginScreen(
          onLoginSuccess = {
            navController.navigateUp()
          }
        )
      }

      composable("splash") {
        SplashScreen(
          onNavigateNext = {
            navController.navigate("persona_gallery") {
              popUpTo("splash") { inclusive = true }
            }
          }
        )
      }
    }
  }
}
