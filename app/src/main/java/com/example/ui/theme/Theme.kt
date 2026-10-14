package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val WalletSkinsDarkColorScheme = darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = PureWhite,
    primaryContainer = PrimaryPurpleBright,
    onPrimaryContainer = PureWhite,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceStrongColor,
    onSecondaryContainer = PrimaryTextColor,
    tertiary = CyanAccent,
    onTertiary = BackgroundColor,
    background = BackgroundColor,
    onBackground = PrimaryTextColor,
    surface = SurfaceColor,
    onSurface = PrimaryTextColor,
    surfaceVariant = SurfaceElevatedColor,
    onSurfaceVariant = SecondaryTextColor,
    outline = BorderColor,
    outlineVariant = SurfaceStrongColor,
    error = ErrorColor,
    onError = BackgroundColor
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
