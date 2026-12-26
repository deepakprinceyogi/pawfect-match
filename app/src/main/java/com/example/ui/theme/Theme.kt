package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.model.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmIvory,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = TerracottaOrange,
    onSecondary = Color.White,
    secondaryContainer = PeachContainer,
    onSecondaryContainer = OnPeachContainer,
    tertiary = AmberWarm,
    onTertiary = EspressoInk,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = EspressoInk,
    background = WarmCream,
    onBackground = EspressoInk,
    surface = WarmIvory,
    onSurface = EspressoInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = MossSlate,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmIvory,
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = SoftLinen,
    surfaceContainerHighest = WarmBorder,
    outline = WarmBorder,
    outlineVariant = SoftLinen,
    error = ErrorBerry,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousSage,
    onPrimary = OnLuminousSage,
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = OnDarkForestContainer,
    secondary = SoftApricot,
    onSecondary = OnSoftApricot,
    secondaryContainer = DarkPeachContainer,
    onSecondaryContainer = OnDarkPeachContainer,
    tertiary = AmberWarm,
    onTertiary = EspressoInk,
    tertiaryContainer = Color(0xFF473517),
    onTertiaryContainer = AmberContainer,
    background = WoodlandCanvas,
    onBackground = BirchText,
    surface = WoodlandSurface,
    onSurface = BirchText,
    surfaceVariant = WoodlandElevated,
    onSurfaceVariant = FernMuted,
    surfaceContainerLowest = Color(0xFF0C120E),
    surfaceContainerLow = WoodlandSurface,
    surfaceContainer = WoodlandElevated,
    surfaceContainerHigh = WoodlandHighest,
    surfaceContainerHighest = WoodlandBorder,
    outline = WoodlandBorder,
    outlineVariant = WoodlandElevated,
    error = ErrorCoral,
    onError = Color(0xFF3E0A08),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFCDAD6)
)

@Composable
fun PawfectMatchTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = PawfectTypography,
        shapes = PawfectShapes,
        content = content
    )
}
