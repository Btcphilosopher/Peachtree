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

private val DarkColorScheme = darkColorScheme(
  primary = PeachtreePeachDark,
  secondary = Color(0xFF1E293B),
  tertiary = PeachtreeSlateDark,
  background = PeachtreeBgDark,
  surface = PeachtreeSurfaceDark,
  onPrimary = Color(0xFF0C1424),
  onSecondary = Color.White,
  onTertiary = Color(0xFF0C1424),
  onBackground = Color(0xFFE2E8F0),
  onSurface = Color(0xFFF1F5F9),
  primaryContainer = Color(0xFF2E436E),
  onPrimaryContainer = Color(0xFFFFE4E0),
  secondaryContainer = Color(0xFF1E293B)
)

private val LightColorScheme = lightColorScheme(
  primary = PeachtreeBlueLight,
  secondary = PeachtreePeachLight,
  tertiary = PeachtreeSlateLight,
  background = PeachtreeBgLight,
  surface = PeachtreeSurfaceLight,
  onPrimary = Color.White,
  onSecondary = Color.White,
  onTertiary = Color.White,
  onBackground = Color(0xFF0F172A),
  onSurface = Color(0xFF0F172A),
  primaryContainer = Color(0xFFE2E8F0),
  onPrimaryContainer = Color(0xFF0C2340),
  secondaryContainer = Color(0xFFFFEDE9),
  onSecondaryContainer = Color(0xFF0C2340)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // For Peachtree, we prefer our custom primary brand colors to stand out instead of dynamic palette override:
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
