package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val WalletSkinsDarkColorScheme = darkColorScheme(
    primary = LimePulse,
    onPrimary = GroundIron,
    primaryContainer = CarbonVeil,
    onPrimaryContainer = PhosphorWhite,
    secondary = Moss70,
    onSecondary = GroundIron,
    secondaryContainer = CarbonVeil,
    onSecondaryContainer = PhosphorWhite,
    tertiary = Moss80,
    onTertiary = GroundIron,
    background = VoidBlack,
    onBackground = PhosphorWhite,
    surface = GroundIron,
    onSurface = PhosphorWhite,
    surfaceVariant = CarbonVeil,
    onSurfaceVariant = Sage60,
    surfaceContainer = GroundIron,
    surfaceContainerHigh = CarbonVeil,
    surfaceContainerHighest = CarbonVeil,
    outline = CircuitBorder,
    outlineVariant = PhosphorBlueBlack,
    error = ErrorColor,
    onError = VoidBlack
)

@Composable
fun WalletSkinsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WalletSkinsDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
