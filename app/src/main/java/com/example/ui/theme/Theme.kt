package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = DeepTeal,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = WarmSand,
    onSecondaryContainer = InkDark,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = Color(0xFF78350F),
    background = AlabasterBg,
    onBackground = InkDark,
    surface = PurePaper,
    onSurface = InkDark,
    surfaceVariant = WarmSand,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PurePaper,
    surfaceContainerLow = AlabasterBg,
    surfaceContainer = WarmSand,
    surfaceContainerHigh = WarmSandDark,
    outline = HairlineLight,
    outlineVariant = Color(0xFFE6E4DC),
    error = CrimsonRed,
    onError = Color.White,
    errorContainer = CrimsonSoft,
    onErrorContainer = Color(0xFF7F1D1D),
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = MintLight,
    onPrimary = Color(0xFF032829),
    primaryContainer = DeepTeal,
    onPrimaryContainer = EmeraldSoft,
    secondary = DeepTealLight,
    onSecondary = InkLight,
    secondaryContainer = PineSurfaceHigh,
    onSecondaryContainer = InkLight,
    tertiary = AmberLight,
    onTertiary = Color(0xFF332000),
    tertiaryContainer = Color(0xFF4B3004),
    onTertiaryContainer = AmberSoft,
    background = SlateTealBg,
    onBackground = InkLight,
    surface = PineSurface,
    onSurface = InkLight,
    surfaceVariant = PineSurfaceHigh,
    onSurfaceVariant = InkLightMuted,
    surfaceContainerLowest = SlateTealBg,
    surfaceContainerLow = PineSurface,
    surfaceContainer = PineSurfaceHigh,
    surfaceContainerHigh = Color(0xFF213A3D),
    outline = HairlineDark,
    outlineVariant = Color(0xFF1F3234),
    error = CoralLight,
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5F1512),
    onErrorContainer = CrimsonSoft,
  )

val BusinessShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun SmartBusinessProTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = BusinessTypography,
    shapes = BusinessShapes,
    content = content,
  )
}
