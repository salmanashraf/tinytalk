package com.echopersona.chat.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.DisposableEffect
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
import com.echopersona.chat.ui.SplashScreen
import com.echopersona.persona.PersonaGalleryScreen
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.sa.network.chat.core.model.Channel
import com.google.firebase.auth.FirebaseAuth
import com.sa.network.chat.core.navigation.AppComposeNavigator
import com.sa.network.chat.feature.messages.MessageScreen
import kotlinx.serialization.json.Json
import java.net.URLDecoder
import java.net.URLEncoder

sealed class BottomTab(val route: String, val label: String, val icon: ImageVector) {
	object Gallery : BottomTab("persona_gallery", "Explore", Icons.Filled.Explore)
	object Channels : BottomTab("channels", "Chats", Icons.AutoMirrored.Filled.Chat)
	object Create : BottomTab("create_persona", "Create", Icons.Filled.Add)
}

@Composable
fun AIChatNavHost(
    composeNavigator: AppComposeNavigator<String>,
    navController: NavHostController = rememberNavController()
) {
	val auth = FirebaseAuth.getInstance()
	var isLoggedIn by remember { mutableStateOf(auth.currentUser?.isAnonymous == false) }
	DisposableEffect(Unit) {
		val listener = FirebaseAuth.AuthStateListener { fa ->
			isLoggedIn = fa.currentUser?.isAnonymous == false
		}
		auth.addAuthStateListener(listener)
		onDispose { auth.removeAuthStateListener(listener) }
	}

	val tabs = if (isLoggedIn) listOf(BottomTab.Gallery, BottomTab.Create, BottomTab.Channels) else listOf(BottomTab.Gallery, BottomTab.Channels)
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
    val currentDestination = navBackStackEntry?.destination
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val context = LocalContext.current

    val tabRoutes = if (isLoggedIn) listOf(BottomTab.Gallery.route, BottomTab.Create.route, BottomTab.Channels.route) else listOf(BottomTab.Gallery.route, BottomTab.Channels.route)
    val messagesPattern = "messages/{index}/{channel}"
    val personaDetailPattern = "persona_detail/{channel}"
    val editPersonaPattern = "edit_persona/{id}"
    val topBarRoutes = tabRoutes + listOf("settings", "terms", "login", "profile", messagesPattern, editPersonaPattern, personaDetailPattern)

	val isTabRoute = currentRoute in tabRoutes
	val shouldShowTopBar = currentRoute in topBarRoutes
	val shouldShowBottomBar = isTabRoute

    // Derive channel name for messages route
    val messageChannelName: String? = if (currentDestination?.route == messagesPattern) {
        navBackStackEntry?.arguments?.getString("channel")?.let { enc ->
            kotlin.runCatching {
                val decoded = URLDecoder.decode(enc, "UTF-8")
                val ch = Json.decodeFromString(Channel.serializer(), decoded)
                ch.name
            }.getOrNull()
        }
    } else null

    // Derive name for persona detail route
    val personaDetailName: String? = if (currentDestination?.route == personaDetailPattern) {
        navBackStackEntry?.arguments?.getString("channel")?.let { enc ->
            kotlin.runCatching {
                val decoded = URLDecoder.decode(enc, "UTF-8")
                val ch = Json.decodeFromString(Channel.serializer(), decoded)
                ch.name
            }.getOrNull()
        }
    } else null

    val topBarTitle = when (currentDestination?.route) {
        BottomTab.Gallery.route -> "Explore Personas"
        BottomTab.Channels.route -> "Your Chats"
        "terms" -> "Terms & Conditions"
        "settings" -> "Settings"
        "profile" -> "Profile"
        "login" -> "Sign in"
        BottomTab.Create.route -> "Create Persona"
        editPersonaPattern -> "Edit Persona"
        messagesPattern -> messageChannelName ?: "Chat"
        personaDetailPattern -> personaDetailName ?: "Persona"
        else -> "Echo Persona"
    }

	// Track screen views on destination change
	LaunchedEffect(currentRoute) {
		val screenName = when (currentRoute) {
			BottomTab.Gallery.route -> "PersonaGallery"
			BottomTab.Channels.route -> "Channels"
			BottomTab.Create.route -> "CreatePersona"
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

    var openMessageSettings by remember { mutableStateOf(false) }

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
								Icon(
									Icons.AutoMirrored.Filled.ArrowBack,
									contentDescription = "Back"
								)
							}
						}
					},
					actions = {
                    if (currentDestination?.route == messagesPattern) {
                        IconButton(onClick = { openMessageSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Message settings")
                        }
                    } else {
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
					},
					scrollBehavior = scrollBehavior,
					colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
						containerColor = MaterialTheme.colorScheme.background,
						titleContentColor = MaterialTheme.colorScheme.onBackground
					),
					windowInsets = TopAppBarDefaults.windowInsets
				)
			}
		},
		bottomBar = {
			if (shouldShowBottomBar) {
				NavigationBar(windowInsets = WindowInsets.navigationBars) {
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
		}, contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
			NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.fillMaxSize()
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

				if (tabs.contains(BottomTab.Create)) {
					composable(BottomTab.Create.route) {
						if (!isLoggedIn) {
							navController.navigate("login")
						} else {
							com.echopersona.persona.CreatePersonaScreen(
								navigator = composeNavigator
							)
						}
					}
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

                    MessageScreen(
                        index = index,
                        channel = channel,
                        navigator = composeNavigator,
                        onBackClick = { navController.popBackStack() },
                        openSettingsSignal = openMessageSettings,
                        onConsumeOpenSettings = { openMessageSettings = false }
                    )
                }

                composable(
                    route = personaDetailPattern,
                    arguments = listOf(
                        navArgument("channel") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val encodedChannel = backStackEntry.arguments?.getString("channel") ?: ""
                    val decoded = URLDecoder.decode(encodedChannel, "UTF-8")
                    val channel = Json.decodeFromString(Channel.serializer(), decoded)
                    val vm: com.echopersona.persona.PersonaViewModel = androidx.hilt.navigation.compose.hiltViewModel()
                    com.echopersona.persona.PersonaDetailScreen(
                        baseUrl = vm.firebaseBaseUrl,
                        channel = channel,
                        navigator = composeNavigator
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

				composable(
					route = editPersonaPattern,
					arguments = listOf(
						navArgument("id") { type = NavType.StringType }
					)
				) { backStackEntry ->
					val id = backStackEntry.arguments?.getString("id")
					com.echopersona.persona.CreatePersonaScreen(
						navigator = composeNavigator,
						personaId = id
					)
				}


			}
		}
	}
}
