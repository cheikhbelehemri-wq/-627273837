package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = DarkOnIndigoPrimary,
    primaryContainer = DarkIndigoPrimaryContainer,
    onPrimaryContainer = DarkOnIndigoPrimaryContainer,
    secondary = DarkEmeraldSecondary,
    onSecondary = DarkOnEmeraldSecondary,
    secondaryContainer = DarkEmeraldSecondaryContainer,
    onSecondaryContainer = DarkOnEmeraldSecondaryContainer,
    tertiary = DarkCyanTertiary,
    onTertiary = DarkOnCyanTertiary,
    tertiaryContainer = DarkCyanTertiaryContainer,
    onTertiaryContainer = DarkOnCyanTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = RoseErrorDark,
    errorContainer = RoseErrorContainerDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = OnIndigoPrimary,
    primaryContainer = IndigoPrimaryContainer,
    onPrimaryContainer = OnIndigoPrimaryContainer,
    secondary = EmeraldSecondary,
    onSecondary = OnEmeraldSecondary,
    secondaryContainer = EmeraldSecondaryContainer,
    onSecondaryContainer = OnEmeraldSecondaryContainer,
    tertiary = CyanTertiary,
    onTertiary = OnCyanTertiary,
    tertiaryContainer = CyanTertiaryContainer,
    onTertiaryContainer = OnCyanTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = RoseErrorLight,
    errorContainer = RoseErrorContainerLight,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
private fun animateColor(target: Color): Color {
  val color by animateColorAsState(targetValue = target, animationSpec = tween(320), label = "theme_color")
  return color
}

@Composable
fun DZGradesTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val targetScheme: ColorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  val animatedScheme =
    targetScheme.copy(
      primary = animateColor(targetScheme.primary),
      onPrimary = animateColor(targetScheme.onPrimary),
      primaryContainer = animateColor(targetScheme.primaryContainer),
      onPrimaryContainer = animateColor(targetScheme.onPrimaryContainer),
      secondary = animateColor(targetScheme.secondary),
      secondaryContainer = animateColor(targetScheme.secondaryContainer),
      background = animateColor(targetScheme.background),
      onBackground = animateColor(targetScheme.onBackground),
      surface = animateColor(targetScheme.surface),
      onSurface = animateColor(targetScheme.onSurface),
      surfaceVariant = animateColor(targetScheme.surfaceVariant),
      onSurfaceVariant = animateColor(targetScheme.onSurfaceVariant),
      outline = animateColor(targetScheme.outline),
    )

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
      }
    }
  }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = animatedScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
