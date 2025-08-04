package io.getstream.ai.chat.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.graphics.Color

private val LocalColors = compositionLocalOf<AIChatColor> {
  error("No colors provided! Make sure to wrap all usages of components in AIChatTheme.")
}

private val LightColors = lightColorScheme(
  primary = Color(0xFF4A90E2),
  background = Color(0xFFFFFFFF),
  surface = Color(0xFFF5F5F5),
  onPrimary = Color.White,
  onBackground = Color.Black,
  onSurface = Color.Black
)

private val DarkColors = darkColorScheme(
  primary = Color(0xFF90CAF9),
  background = Color(0xFF121212),
  surface = Color(0xFF1E1E1E),
  onPrimary = Color.Black,
  onBackground = Color.White,
  onSurface = Color.White
)

@Stable
@Composable
fun AIChatTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  colors: AIChatColor = if (darkTheme) {
    AIChatColor.defaultDarkColors()
  } else {
    AIChatColor.defaultColors()
  },
  background: AIChatBackground = AIChatBackground.defaultBackground(darkTheme),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColors else LightColors

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AIChatTypography, // replace with your custom Typography if needed
    shapes = Shapes(),         // replace with your custom Shapes if needed
  ) {
    CompositionLocalProvider(
      LocalColors provides colors,
      LocalBackgroundTheme provides background,
    ) {
      content()
    }
  }
}

private val AIChatTypography = Typography(
  displayLarge = Typography().displayLarge,
  titleLarge = Typography().titleLarge,
  bodyMedium = Typography().bodyMedium,
  bodySmall = Typography().bodySmall,
)


object AIChatTheme {
  val colors: AIChatColor
    @Composable
    @ReadOnlyComposable
    get() = LocalColors.current

  val background: AIChatBackground
    @Composable
    @ReadOnlyComposable
    get() = LocalBackgroundTheme.current

  val typography: Typography
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.typography

}
