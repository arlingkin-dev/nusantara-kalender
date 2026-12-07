package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.example.data.ThemeMode

private val DarkColorScheme =
  darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = Color(0xFF280B04),
    primaryContainer = Color(0xFF4D1E12),
    onPrimaryContainer = Color(0xFFFFDAD0),
    secondary = WarmAmberDark,
    onSecondary = Color(0xFF2E1500),
    secondaryContainer = Color(0xFF3E2610),
    onSecondaryContainer = Color(0xFFFFE0B2),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF370005),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5DC),
    onPrimaryContainer = Color(0xFF5E1603),
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF0DB),
    onSecondaryContainer = Color(0xFF4A2200),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = Color(0xFFD32F2F),
    onError = Color.White,
  )

@Composable
fun KalenderNusantaraTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val useDarkTheme =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (useDarkTheme) DarkNusantaraColors else LightNusantaraColors

  CompositionLocalProvider(LocalNusantaraColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
