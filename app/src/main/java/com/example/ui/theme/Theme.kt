package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val DarkColorScheme =
  darkColorScheme(
    primary = ChorneBluePrimary,
    onPrimary = Color.White,
    primaryContainer = ChorneBlueBrand,
    onPrimaryContainer = Color.White,
    secondary = ChorneCyanAccent,
    onSecondary = Color.White,
    tertiary = ChorneGoldBookmark,
    onTertiary = ChorneOnGold,
    background = ChorneBgDark,
    onBackground = ChorneTextPrimary,
    surface = ChorneSurfaceDark,
    onSurface = ChorneTextPrimary,
    surfaceVariant = ChorneSurfaceElevated,
    onSurfaceVariant = ChorneTextSecondary,
    outline = ChorneOutlineDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ChorneBluePrimary,
    onPrimary = Color.White,
    primaryContainer = ChorneBlueBrand,
    onPrimaryContainer = Color.White,
    secondary = ChorneCyanAccent,
    onSecondary = Color.White,
    tertiary = ChorneGoldBookmark,
    onTertiary = ChorneOnGold,
    background = ChorneBgLight,
    onBackground = ChorneTextLightPrimary,
    surface = ChorneSurfaceLight,
    onSurface = ChorneTextLightPrimary,
    surfaceVariant = ChorneSurfaceVariantLight,
    onSurfaceVariant = ChorneTextLightSecondary,
    outline = Color(0xFFD0D5E0),
  )

val ChorneShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun ChorneBrowserTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = ChorneShapes,
    content = content,
  )
}
