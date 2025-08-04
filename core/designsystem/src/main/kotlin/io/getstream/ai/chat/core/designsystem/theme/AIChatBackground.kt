package io.getstream.ai.chat.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
public data class AIChatBackground(
  val color: Color = Color.Unspecified,
  val tonalElevation: Dp = Dp.Unspecified,
) {
  public companion object {
    public fun defaultBackground(darkTheme: Boolean): AIChatBackground {
      return if (darkTheme) {
        AIChatBackground(
          color = Color.Black,
          tonalElevation = 0.dp,
        )
      } else {
        AIChatBackground(
          color = Color.White,
          tonalElevation = 0.dp,
        )
      }
    }
  }
}

public val LocalBackgroundTheme: ProvidableCompositionLocal<AIChatBackground> =
  staticCompositionLocalOf { AIChatBackground() }
