package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80)

private val LightColorScheme =
  lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Turn off dynamic color to respect custom selected theme color
  primaryColorOverride: Color? = null,
  content: @Composable () -> Unit,
) {
  val primaryColor = primaryColorOverride ?: if (darkTheme) Color(0xFFADC6FF) else Color(0xFF415F91)
  val colorScheme = if (darkTheme) {
    darkColorScheme(
      primary = primaryColor,
      secondary = PurpleGrey80,
      tertiary = Pink80,
      background = Color(0xFF121212),
      surface = Color(0xFF1E1E1E),
      onBackground = Color.White,
      onSurface = Color.White
    )
  } else {
    lightColorScheme(
      primary = primaryColor,
      secondary = Color(0xFF44474E),
      tertiary = Color(0xFF415F91),
      primaryContainer = Color(0xFFD6E3FF),
      onPrimaryContainer = Color(0xFF001B3E),
      surfaceVariant = Color(0xFFF0F0F7),
      outline = Color(0xFFADC6FF),
      outlineVariant = Color(0xFFE0E2EC),
      background = Color(0xFFF8F9FF), // Cool tinted off-white
      surface = Color.White,
      onBackground = Color(0xFF191C20),
      onSurface = Color(0xFF191C20)
    )
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
