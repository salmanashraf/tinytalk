package com.echopersona.chat.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.echopersona.auth.ProfileScreen
import com.echopersona.auth.SettingsScreen
import com.echopersona.auth.SignInScreen
import com.echopersona.auth.TermsScreen
import com.echopersona.channels.ChannelScreen
import com.echopersona.chat.ads.InterstitialAdManager
import com.echopersona.chat.ui.SplashScreen
import com.echopersona.persona.PersonaGalleryScreen
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.navigation.AppComposeNavigator
import com.sa.network.chat.feature.messages.MessageScreen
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
    val interstitial = remember { InterstitialAdManager(context) }
    // Preload once
    LaunchedEffect(Unit) { interstitial.preload() }

	val tabRoutes = listOf(BottomTab.Gallery.route, BottomTab.Channels.route)
	val topBarRoutes = tabRoutes + listOf("settings", "terms", "login") // show top bar here too

	val isTabRoute = currentRoute in tabRoutes
	val shouldShowTopBar = currentRoute in topBarRoutes
	val shouldShowBottomBar = isTabRoute

    val topBarTitle = when (currentRoute) {
        BottomTab.Gallery.route -> "Explore Personas"
        BottomTab.Channels.route -> "Your Chats"
        "terms" -> "Terms & Conditions"
        "settings" -> "Settings"
        "login" -> "Sign in"
        else -> "Echo Persona"
    }

    // Track screen views on destination change
    LaunchedEffect(currentRoute) {
        val screenName = when (currentRoute) {
            BottomTab.Gallery.route -> "PersonaGallery"
            BottomTab.Channels.route -> "Channels"
            "settings" -> "Settings"
            "terms" -> "Terms"
            "login" -> "Login"
            "messages/{index}/{channel}" -> "Messages"
            else -> currentRoute ?: "Unknown"
        }
        kotlin.runCatching {
            Firebase.analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
                param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                param(FirebaseAnalytics.Param.SCREEN_CLASS, "AIChatNavHost")
            }
        }
    }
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
				var showMenu by remember { mutableStateOf(false) }

                CenterAlignedTopAppBar(
                    title = { Text(topBarTitle) },
                    navigationIcon = {
                        if (!isTabRoute) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    windowInsets = WindowInsets(0)
                )
            }
        },
        bottomBar = {
            if (shouldShowBottomBar) {
                NavigationBar(windowInsets = WindowInsets(0)) {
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
                        val activity = context as? Activity
                        if (activity != null) {
                            interstitial.maybeShow(activity, frequency = 5) {
                                composeNavigator.navigate(route) {
                                    popUpTo(BottomTab.Channels.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            composeNavigator.navigate(route) {
                                popUpTo(BottomTab.Channels.route) { inclusive = false }
                                launchSingleTop = true
                            }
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

			composable("splash") {
				SplashScreen(
					onNavigateNext = {
						navController.navigate("persona_gallery") {
							popUpTo("splash") { inclusive = true }
						}
					}
				)
			}
			composable("login") {
				SignInScreen(
					onLoginSuccess = {
						navController.navigate(BottomTab.Gallery.route) {
							popUpTo(0)            // wipe stack so old Message VM (guest UID) is destroyed
							launchSingleTop = true
						}
					}
				)
			}

			composable("profile") {
				ProfileScreen(onLogout = {
					navController.navigate("login") {
						popUpTo("profile") { inclusive = true }
					}
				})
			}

			composable("settings") {
				SettingsScreen(
					navigator = composeNavigator
				)
			}

			composable("terms") {
				TermsScreen()
			}


		}
	}
}
