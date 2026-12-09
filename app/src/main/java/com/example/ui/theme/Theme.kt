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
import com.example.domain.model.AccentPalette
import com.example.domain.model.ThemeMode

private val PlayBoxDarkColorScheme =
  darkColorScheme(
    primary = ElectricIndigoBright,
    onPrimary = DarkBackground,
    primaryContainer = ElectricIndigoDeep,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = LuminousCyan,
    onSecondary = DarkBackground,
    secondaryContainer = Color(0xFF0E3A4A),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = AccentCoral,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceLowest,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRedDark,
    onError = DarkBackground,
  )

private val PlayBoxLightColorScheme =
  lightColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = ElectricIndigoDeep,
    secondary = LuminousCyanDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF0E3A4A),
    tertiary = AccentCoral,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceLowest,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRed,
    onError = Color.White,
  )

@Composable
fun PlayBoxTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  accentPalette: AccentPalette = AccentPalette.INDIGO,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val darkTheme =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
    }

  val baseColorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> PlayBoxDarkColorScheme
      else -> PlayBoxLightColorScheme
    }

  val colorScheme =
    when (accentPalette) {
      AccentPalette.INDIGO -> baseColorScheme
      AccentPalette.EMERALD ->
        if (darkTheme) {
          baseColorScheme.copy(
            primary = EmeraldAccentBright,
            primaryContainer = EmeraldAccentDeep,
            onPrimaryContainer = Color(0xFFD1FAE5),
            secondary = LuminousCyan,
          )
        } else {
          baseColorScheme.copy(
            primary = EmeraldAccent,
            primaryContainer = Color(0xFFD1FAE5),
            onPrimaryContainer = EmeraldAccentDeep,
            secondary = LuminousCyanDark,
          )
        }
      AccentPalette.AMETHYST ->
        if (darkTheme) {
          baseColorScheme.copy(
            primary = AmethystAccentBright,
            primaryContainer = AmethystAccentDeep,
            onPrimaryContainer = Color(0xFFF3E8FF),
            secondary = AccentCoral,
          )
        } else {
          baseColorScheme.copy(
            primary = AmethystAccent,
            primaryContainer = Color(0xFFF3E8FF),
            onPrimaryContainer = AmethystAccentDeep,
            secondary = AccentCoral,
          )
        }
      AccentPalette.SUNSET ->
        if (darkTheme) {
          baseColorScheme.copy(
            primary = SunsetAccentBright,
            primaryContainer = SunsetAccentDeep,
            onPrimaryContainer = Color(0xFFFFEDD5),
            secondary = AccentCoral,
          )
        } else {
          baseColorScheme.copy(
            primary = SunsetAccent,
            primaryContainer = Color(0xFFFFEDD5),
            onPrimaryContainer = SunsetAccentDeep,
            secondary = AccentCoral,
          )
        }
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = PlayBoxTypography,
    shapes = PlayBoxShapes,
    content = content,
  )
}
