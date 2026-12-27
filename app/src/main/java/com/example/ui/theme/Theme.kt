package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = RoyalNavyPrimary,
    primaryContainer = RoyalNavySecondary,
    onPrimaryContainer = GoldAccentLight,
    secondary = GoldAccentLight,
    onSecondary = RoyalNavyPrimary,
    background = RoyalNavyPrimary,
    onBackground = PureWhite,
    surface = RoyalNavySecondary,
    onSurface = PureWhite,
    surfaceVariant = RoyalNavyLight,
    onSurfaceVariant = BorderSubtle,
    error = CrimsonError,
    onError = PureWhite
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalNavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = RoyalNavySecondary,
    onPrimaryContainer = PureWhite,
    secondary = GoldAccent,
    onSecondary = RoyalNavyPrimary,
    secondaryContainer = Color(0xFFFFF7DF),
    onSecondaryContainer = GoldAccentDark,
    tertiary = EmeraldSuccess,
    background = SlateBackground,
    onBackground = TextPrimary,
    surface = CardSurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = CrimsonError,
    onError = PureWhite
)

@Composable
fun PlumbingProTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    PlumbingProTheme(darkTheme = darkTheme, content = content)
}
