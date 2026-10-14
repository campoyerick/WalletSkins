package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Tokens
val BackgroundColor = Color(0xFF08090D)
val SurfaceColor = Color(0xFF11131A)
val SurfaceElevatedColor = Color(0xFF181B24)
val SurfaceStrongColor = Color(0xFF202430)
val BorderColor = Color(0xFF2B3040)
val PrimaryTextColor = Color(0xFFF7F7FA)
val SecondaryTextColor = Color(0xFFA6A9B8)
val MutedTextColor = Color(0xFF6F7485)

// Brand Tokens
val PrimaryPurple = Color(0xFF8B5CF6)
val PrimaryPurpleBright = Color(0xFFA78BFA)
val ElectricBlue = Color(0xFF4F8CFF)
val CyanAccent = Color(0xFF35D5FF)

// Accent Tokens
val PinkAccent = Color(0xFFF472B6)
val PeachAccent = Color(0xFFFFB07C)
val MintAccent = Color(0xFF6EE7B7)

// Status Tokens
val SuccessColor = Color(0xFF4ADE80)
val WarningColor = Color(0xFFFBBF24)
val ErrorColor = Color(0xFFFB7185)
val PureWhite = Color(0xFFFFFFFF)

// Gradients
object AppGradients {
    val Aurora = Brush.linearGradient(
        colors = listOf(PrimaryPurple, ElectricBlue)
    )
    val Sunset = Brush.linearGradient(
        colors = listOf(PinkAccent, PeachAccent)
    )
    val Ocean = Brush.linearGradient(
        colors = listOf(CyanAccent, ElectricBlue)
    )
    val Mint = Brush.linearGradient(
        colors = listOf(MintAccent, CyanAccent)
    )
    val Cosmic = Brush.linearGradient(
        colors = listOf(PrimaryPurpleBright, PinkAccent, PeachAccent)
    )
    val DarkAurora = Brush.linearGradient(
        colors = listOf(Color(0xFF18152A), Color(0xFF111827), Color(0xFF08090D))
    )
    val MetallicSheen = Brush.linearGradient(
        colors = listOf(
            Color(0x33FFFFFF),
            Color(0x05FFFFFF),
            Color(0x22FFFFFF),
            Color(0x00FFFFFF)
        )
    )
}
