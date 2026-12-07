package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand & MIUI-inspired crisp palette
val TerracottaPrimary = Color(0xFFD84315)
val TerracottaPrimaryDark = Color(0xFFFF7043)
val WarmAmber = Color(0xFFE65100)
val WarmAmberDark = Color(0xFFFFB74D)

val LightBackground = Color(0xFFF5F6F8)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF1F5)
val LightOutline = Color(0xFFE0E4EC)
val LightTextPrimary = Color(0xFF161922)
val LightTextSecondary = Color(0xFF5F6678)

val DarkBackground = Color(0xFF0E1015)
val DarkSurface = Color(0xFF171A21)
val DarkSurfaceVariant = Color(0xFF222631)
val DarkOutline = Color(0xFF2E3442)
val DarkTextPrimary = Color(0xFFF2F4F8)
val DarkTextSecondary = Color(0xFF9BA3B4)

@Immutable
data class NusantaraSemanticColors(
  val holidayRed: Color,
  val holidayContainer: Color,
  val jointLeaveAmber: Color,
  val jointLeaveContainer: Color,
  val internationalTeal: Color,
  val internationalContainer: Color,
  val personalBlue: Color,
  val personalContainer: Color,
  val javaneseGold: Color,
  val subtleDivider: Color,
)

val LightNusantaraColors =
  NusantaraSemanticColors(
    holidayRed = Color(0xFFD32F2F),
    holidayContainer = Color(0xFFFFEBEE),
    jointLeaveAmber = Color(0xFFEF6C00),
    jointLeaveContainer = Color(0xFFFFF3E0),
    internationalTeal = Color(0xFF00897B),
    internationalContainer = Color(0xFFE0F2F1),
    personalBlue = Color(0xFF1E88E5),
    personalContainer = Color(0xFFE3F2FD),
    javaneseGold = Color(0xFF8D6E63),
    subtleDivider = Color(0xFFE6E9F0),
  )

val DarkNusantaraColors =
  NusantaraSemanticColors(
    holidayRed = Color(0xFFFF6B6B),
    holidayContainer = Color(0xFF3A1D22),
    jointLeaveAmber = Color(0xFFFFB74D),
    jointLeaveContainer = Color(0xFF382918),
    internationalTeal = Color(0xFF4DB6AC),
    internationalContainer = Color(0xFF163230),
    personalBlue = Color(0xFF64B5F6),
    personalContainer = Color(0xFF182C40),
    javaneseGold = Color(0xFFBCAAA4),
    subtleDivider = Color(0xFF272C38),
  )

val LocalNusantaraColors = staticCompositionLocalOf { LightNusantaraColors }
