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
    primary = ChampagneAmber,
    onPrimary = Color(0xFF1A1205),
    primaryContainer = ChampagneAmberContainer,
    onPrimaryContainer = ChampagneAmberOnContainer,
    secondary = SandGold,
    onSecondary = Color(0xFF1B140A),
    secondaryContainer = Color(0xFF282118),
    onSecondaryContainer = Color(0xFFEDE0CE),
    tertiary = SoftCoral,
    onTertiary = Color(0xFF240907),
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
    onError = Color.Black,
  )

private val PlayBoxLightColorScheme =
  lightColorScheme(
    primary = ChampagneAmberLightMode,
    onPrimary = Color.White,
    primaryContainer = ChampagneAmberLightContainer,
    onPrimaryContainer = ChampagneAmberLightOnContainer,
    secondary = SandGoldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3ECE1),
    onSecondaryContainer = Color(0xFF362612),
    tertiary = SoftCoralLightMode,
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
            secondary = ChampagneAmber,
          )
        } else {
          baseColorScheme.copy(
            primary = EmeraldAccent,
            primaryContainer = Color(0xFFD1FAE5),
            onPrimaryContainer = EmeraldAccentDeep,
            secondary = ChampagneAmberLightMode,
          )
        }
      AccentPalette.AMETHYST ->
        if (darkTheme) {
          baseColorScheme.copy(
            primary = AmethystAccentBright,
            primaryContainer = AmethystAccentDeep,
            onPrimaryContainer = Color(0xFFF3E8FF),
            secondary = SoftCoral,
          )
        } else {
          baseColorScheme.copy(
            primary = AmethystAccent,
            primaryContainer = Color(0xFFF3E8FF),
            onPrimaryContainer = AmethystAccentDeep,
            secondary = SoftCoralLightMode,
          )
        }
      AccentPalette.SUNSET ->
        if (darkTheme) {
          baseColorScheme.copy(
            primary = SunsetAccentBright,
            primaryContainer = SunsetAccentDeep,
            onPrimaryContainer = Color(0xFFFFEDD5),
            secondary = SoftCoral,
          )
        } else {
          baseColorScheme.copy(
            primary = SunsetAccent,
            primaryContainer = Color(0xFFFFEDD5),
            onPrimaryContainer = SunsetAccentDeep,
            secondary = SoftCoralLightMode,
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
