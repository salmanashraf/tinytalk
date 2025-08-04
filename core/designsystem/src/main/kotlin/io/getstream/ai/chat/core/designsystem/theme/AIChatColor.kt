package io.getstream.ai.chat.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
public data class AIChatColor(
  val primary: Color,
  val secondary: Color,
  val background: Color,
  val tertiary: Color,
  val error: Color,
  val textHighEmphasis: Color,
  val textMediumEmphasis: Color,
  val textLowEmphasis: Color,
  val textPlaceholder: Color,
  val itemContent: Color,
  val black5: Color,
  val black10: Color,
  val black20: Color,
  val black40: Color,
  val black50: Color,
  val black60: Color,
  val black80: Color,
  val black100: Color,
  val white100: Color,
  val divider: Color,
  val disabled: Color,
  val textOverlay: Color,
  val shimmerBase: Color,
  val shimmerHighlight: Color,
  val absoluteWhite: Color,
  val absoluteBlack: Color,
  val cursorColor: Color
) {

  public companion object {
    /**
     * Provides the default colors for the light mode of the app.
     *
     * @return A [AIChatColor] instance holding our color palette.
     */
    @Composable
    public fun defaultColors(): AIChatColor = AIChatColor(
      primary = Color(0xFF8D3BEE), // Accent bubble (Bot message)
      secondary = Color(0xFF6644FF), // For buttons or highlights
      background = Color.White,
      error = Color(0xFFe93c3c),
      tertiary = Color(0xFFD5BAFF), // User bubble (soft purple)
      textHighEmphasis = Color(0xFF1A1A1A), // Rich dark for main text
      textMediumEmphasis = Color(0xFF4A4A4A),
      textLowEmphasis = Color(0xFF888888),
      textPlaceholder = Color(0xFFB0B0B0), // Lighter placeholder
      textOverlay = Color(0x0F000000),
      itemContent = Color(0xFFF9F9F9),
      black5 = Color(0xFFF7F7F7),
      black10 = Color(0xFFEFEFEF), // Input background
      black20 = Color(0xFFCCCCCC), // Disabled icon
      black40 = Color(0xFFA0A0A0),
      black50 = Color(0x80000000),
      black60 = Color(0xFF7c7e80),
      black80 = Color(0xFF515355),
      black100 = Color.Black,
      white100 = Color.White,
      divider = Color(0xFFEAEAEA),
      disabled = Color(0xFFDFDFDF),
      shimmerBase = Color(0xFFF0F0F0),
      shimmerHighlight = Color(0xFFFBFBFB),
      absoluteWhite = Color.White,
      absoluteBlack = Color.Black,
      cursorColor = Color(0xFF4A90E2)
    )


    /**
     * Provides the default colors for the dark mode of the app.
     *
     * @return A [AIChatColor] instance holding our color palette.
     */
    @Composable
    public fun defaultDarkColors(): AIChatColor = AIChatColor(
      primary = Color(0xFF8D3BEE),            // Bot bubble (purple)
      secondary = Color(0xFF9F7BFF),          // Accent highlights or headers
      background = Color(0xFF0D0D0D),         // Dark background (not pure black)
      error = Color(0xFFe93c3c),
      tertiary = Color(0xFF2F2B3A),           // User bubble (gray-purple tone)
      textHighEmphasis = Color(0xFFECECEC),   // Main white text
      textMediumEmphasis = Color(0xFFB0B0B0),
      textLowEmphasis = Color(0xFF808080),
      textPlaceholder = Color(0xFF707070),    // Muted placeholder
      textOverlay = Color(0x33FFFFFF),
      itemContent = Color(0xFF1E1E1E),
      black5 = Color(0xFF222222),
      black10 = Color(0xFF2A2A2A),            // Input bubble bg
      black20 = Color(0xFF444444),            // Disabled icon
      black40 = Color(0xFF666666),
      black50 = Color(0xFF888888),
      black60 = Color(0xFFA0A0A0),
      black80 = Color(0xFFB0B0B0),
      black100 = Color(0xFFE0E0E0),
      white100 = Color.White,
      divider = Color(0xFF2D2D2D),
      disabled = Color(0xFF3A3A3A),
      shimmerBase = Color(0xFF303030),
      shimmerHighlight = Color(0xFF4A4A4A),
      absoluteWhite = Color.White,
      absoluteBlack = Color.Black,
      cursorColor = Color(0xFF4A90E2)
    )
  }
}

private val Primary: Color = Color(0xFF8D3BEE)

public val Black5: Color = Color(0xFFf4f4f4)
public val Black10: Color = Color(0xFFE9E9EA)
public val Black20: Color = Color(0xFFd3d4d5)
public val Black40: Color = Color(0xFFa8a9aa)
public val Black50: Color = Color(0x80000000)
public val Black60: Color = Color(0xFF7c7e80)
public val Black80: Color = Color(0xFF515355)

public val Gray80: Color = Color(0xFFE8E8E8)
public val DarkGray100: Color = Color(0xFF25282B)
public val Item: Color = Color(0xFF212121)

public val ShimmerHighlight: Color = Color(0xFFDFDEDE)
public val ProgressTrack: Color = Color(0x33FFFFFF)
