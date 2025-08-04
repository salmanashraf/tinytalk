package com.echopersona.chat

import android.os.Bundle
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.rememberNavController
import com.echopersona.chat.navigation.AIChatNavHost
import dagger.hilt.android.AndroidEntryPoint
import io.getstream.ai.chat.core.designsystem.theme.AIChatTheme
import io.getstream.ai.chat.core.navigation.AppComposeNavigator
import io.getstream.ai.chat.core.navigation.HandleNavigation
import io.getstream.ai.chat.core.navigation.LocalComposeNavigator
import javax.inject.Inject
import javax.inject.Named
import androidx.compose.foundation.isSystemInDarkTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    @Named("string_compose")
    lateinit var navigator: AppComposeNavigator<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContent {
            AIChatTheme {
                val navController = rememberNavController()
                val view = LocalView.current
                val isDarkTheme = isSystemInDarkTheme()

                SideEffect {
                    val insetsController = WindowInsetsControllerCompat(window, view)
                    insetsController.isAppearanceLightStatusBars = !isDarkTheme
                    window.statusBarColor = Color.Transparent.toArgb() // optional transparent
                }

                CompositionLocalProvider(LocalComposeNavigator provides navigator) {
                    AIChatNavHost(
                        composeNavigator = navigator,
                        navController = navController
                    )
                    HandleNavigation(
                        navController = navController,
                        navigator = navigator
                    )
                }
            }
        }
    }
}
