package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

// Skin paints: colors users print on their cards. Deliberately separate from the UI palette.
private val PrimaryPurple = Color(0xFF8B5CF6)
private val PrimaryPurpleBright = Color(0xFFA78BFA)
private val ElectricBlue = Color(0xFF4F8CFF)
private val CyanAccent = Color(0xFF35D5FF)
private val PinkAccent = Color(0xFFF472B6)
private val PeachAccent = Color(0xFFFFB07C)
private val MintAccent = Color(0xFF6EE7B7)
private val SuccessColor = Color(0xFF4ADE80)
private val SurfaceStrongColor = Color(0xFF202430)
private val BorderColor = Color(0xFF2B3040)

/** Editor presets. The skin catalog itself lives in Firestore (seeded from functions/seed/official-skins.json). */
object MockData {
    val gradientPresets = listOf(
        "Phosphor" to listOf(LimePulse, Emerald, EmeraldDeep),
        "Aurora" to listOf(PrimaryPurple, ElectricBlue),
        "Sunset" to listOf(PinkAccent, PeachAccent),
        "Ocean" to listOf(CyanAccent, ElectricBlue),
        "Mint" to listOf(MintAccent, CyanAccent),
        "Cosmic" to listOf(PrimaryPurpleBright, PinkAccent, PeachAccent),
        "Dark Aurora" to listOf(Color(0xFF281C45), Color(0xFF131D38), Color(0xFF0D0F17)),
        "Monochrome" to listOf(Color(0xFF33384A), Color(0xFF141720), Color(0xFF090A0E)),
        "Cyberpunk" to listOf(Color(0xFFFF007A), Color(0xFF7928CA), Color(0xFF0070F3))
    )

    val colorPalettePresets = listOf(
        LimePulse,
        PrimaryPurple,
        PrimaryPurpleBright,
        ElectricBlue,
        CyanAccent,
        PinkAccent,
        PeachAccent,
        MintAccent,
        SuccessColor,
        WarningColor,
        ErrorColor,
        SurfaceStrongColor,
        BorderColor,
        Color(0xFFFF5252),
        Color(0xFFFF79C6),
        Color(0xFFBD93F9),
        Color(0xFF50FA7B)
    )
}
