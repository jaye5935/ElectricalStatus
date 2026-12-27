package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class PowerStatusColors(
  val on: Color,
  val onContainer: Color,
  val onContent: Color,
  val off: Color,
  val offContainer: Color,
  val offContent: Color,
  val unknown: Color,
  val unknownContainer: Color,
  val unknownContent: Color,
  val isDark: Boolean,
)

private val LightPowerStatusColors =
  PowerStatusColors(
    on = StatusOnLight,
    onContainer = StatusOnContainerLight,
    onContent = StatusOnContentLight,
    off = StatusOffLight,
    offContainer = StatusOffContainerLight,
    offContent = StatusOffContentLight,
    unknown = StatusUnknownLight,
    unknownContainer = StatusUnknownContainerLight,
    unknownContent = StatusUnknownContentLight,
    isDark = false,
  )

private val DarkPowerStatusColors =
  PowerStatusColors(
    on = StatusOnDark,
    onContainer = StatusOnContainerDark,
    onContent = StatusOnContentDark,
    off = StatusOffDark,
    offContainer = StatusOffContainerDark,
    offContent = StatusOffContentDark,
    unknown = StatusUnknownDark,
    unknownContainer = StatusUnknownContainerDark,
    unknownContent = StatusUnknownContentDark,
    isDark = true,
  )

val LocalPowerStatusColors = staticCompositionLocalOf { LightPowerStatusColors }

private val DarkColorScheme =
  darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealPrimaryContainerDark,
    onPrimaryContainer = TealOnPrimaryContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = SlateOnSecondaryDark,
    secondaryContainer = SlateSecondaryContainerDark,
    onSecondaryContainer = SlateOnSecondaryContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberTertiaryContainerDark,
    onTertiaryContainer = AmberOnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = StatusOffDark,
    errorContainer = StatusOffContainerDark,
    onErrorContainer = StatusOffContentDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = TealOnPrimaryLight,
    primaryContainer = TealPrimaryContainerLight,
    onPrimaryContainer = TealOnPrimaryContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = SlateOnSecondaryLight,
    secondaryContainer = SlateSecondaryContainerLight,
    onSecondaryContainer = SlateOnSecondaryContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = AmberOnTertiaryLight,
    tertiaryContainer = AmberTertiaryContainerLight,
    onTertiaryContainer = AmberOnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = StatusOffLight,
    errorContainer = StatusOffContainerLight,
    onErrorContainer = StatusOffContentLight,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

object PowerTheme {
  val statusColors: PowerStatusColors
    @Composable get() = LocalPowerStatusColors.current
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val statusColors = if (darkTheme) DarkPowerStatusColors else LightPowerStatusColors

  CompositionLocalProvider(
    LocalLayoutDirection provides LayoutDirection.Rtl,
    LocalPowerStatusColors provides statusColors,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
