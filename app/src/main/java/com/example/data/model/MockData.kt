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
private val BackgroundColor = Color(0xFF08090D)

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

    val initialSkins: List<Skin> = listOf(
        Skin(
            id = "skin_midnight_aurora",
            name = "Midnight Aurora",
            category = SkinCategory.GRADIENT,
            description = "Ethereal violet and electric blue streaks designed to illuminate your digital wallet with galactic depth.",
            creator = "WalletSkins",
            primaryColor = PrimaryPurple,
            secondaryColor = ElectricBlue,
            gradientColors = listOf(PrimaryPurple, ElectricBlue),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(PrimaryPurple, ElectricBlue),
                gradientPresetName = "Aurora",
                effect = SkinEffect.GLOW,
                showChip = true,
                showContactless = true
            ),
            isTrending = true
        ),
        Skin(
            id = "skin_ocean_glass",
            name = "Ocean Glass",
            category = SkinCategory.ABSTRACT,
            description = "Deep cyan aqua and electric azure with frosted glass refraction and liquid depth.",
            creator = "Studio Hydro",
            primaryColor = CyanAccent,
            secondaryColor = ElectricBlue,
            gradientColors = listOf(CyanAccent, ElectricBlue),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(CyanAccent, ElectricBlue),
                gradientPresetName = "Ocean",
                effect = SkinEffect.GLASS,
                showChip = true,
                showContactless = true
            ),
            isTrending = true
        ),
        Skin(
            id = "skin_sunset_bloom",
            name = "Sunset Bloom",
            category = SkinCategory.GRADIENT,
            description = "Warm neon twilight blending blush magenta into soft peach horizon hues.",
            creator = "Aura Lab",
            primaryColor = PinkAccent,
            secondaryColor = PeachAccent,
            gradientColors = listOf(PinkAccent, PeachAccent),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(PinkAccent, PeachAccent),
                gradientPresetName = "Sunset",
                effect = SkinEffect.GLOW,
                showChip = true,
                showContactless = true
            ),
            isTrending = true
        ),
        Skin(
            id = "skin_lavender_chrome",
            name = "Lavender Chrome",
            category = SkinCategory.LUXURY,
            description = "Reflective metallic sheen with soothing lavender undertones and polished mirror edges.",
            creator = "Prestige Elements",
            primaryColor = PrimaryPurpleBright,
            secondaryColor = PinkAccent,
            gradientColors = listOf(PrimaryPurpleBright, PinkAccent),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(PrimaryPurpleBright, PinkAccent),
                gradientPresetName = "Sunset",
                effect = SkinEffect.METALLIC,
                showChip = true,
                showContactless = true
            ),
            isTrending = true
        ),
        Skin(
            id = "skin_carbon_shadow",
            name = "Carbon Shadow",
            category = SkinCategory.DARK,
            description = "Ultra-matte stealth texture inspired by aerospace carbon composite and deep night.",
            creator = "Kevlar & Co.",
            primaryColor = SurfaceStrongColor,
            secondaryColor = BackgroundColor,
            gradientColors = listOf(Color(0xFF232736), Color(0xFF13151D), Color(0xFF090A0E)),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(Color(0xFF232736), Color(0xFF13151D), Color(0xFF090A0E)),
                gradientPresetName = "Monochrome",
                effect = SkinEffect.GRAIN,
                showChip = true,
                showContactless = true
            ),
            isTrending = true
        ),
        Skin(
            id = "skin_arctic_mint",
            name = "Arctic Mint",
            category = SkinCategory.NATURE,
            description = "Crisp mint breeze meeting crystalline aqua highlights for an ultra-clean appearance.",
            creator = "Nordic Wave",
            primaryColor = MintAccent,
            secondaryColor = CyanAccent,
            gradientColors = listOf(MintAccent, CyanAccent),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(MintAccent, CyanAccent),
                gradientPresetName = "Mint",
                effect = SkinEffect.BLUR,
                showChip = true,
                showContactless = true
            ),
            isTrending = true
        ),
        Skin(
            id = "skin_solar_peach",
            name = "Solar Peach",
            category = SkinCategory.MINIMAL,
            description = "Minimalist warm solar gradient designed for simplicity and modern warmth.",
            creator = "Minimalist Studio",
            primaryColor = PeachAccent,
            secondaryColor = PinkAccent,
            gradientColors = listOf(PeachAccent, PinkAccent),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(PeachAccent, PinkAccent),
                gradientPresetName = "Sunset",
                effect = SkinEffect.NONE,
                showChip = true,
                showContactless = true
            ),
            isTrending = false
        ),
        Skin(
            id = "skin_cosmic_dream",
            name = "Cosmic Dream",
            category = SkinCategory.NEON,
            description = "Trifecta spectrum blending deep lilac, neon magenta, and luminous amber stars.",
            creator = "Starlight Club",
            primaryColor = PrimaryPurpleBright,
            secondaryColor = PeachAccent,
            gradientColors = listOf(PrimaryPurpleBright, PinkAccent, PeachAccent),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(PrimaryPurpleBright, PinkAccent, PeachAccent),
                gradientPresetName = "Cosmic",
                effect = SkinEffect.GLASS,
                showChip = true,
                showContactless = true
            ),
            isTrending = false
        ),
        Skin(
            id = "skin_minimal_white",
            name = "Minimal Quartz",
            category = SkinCategory.MINIMAL,
            description = "Pristine white ceramic look with subtle iridescent refraction lines.",
            creator = "Pure Design",
            primaryColor = PureWhite,
            secondaryColor = Color(0xFFD6DBE8),
            gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E6F2), Color(0xFFCBD2E4)),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E6F2), Color(0xFFCBD2E4)),
                gradientPresetName = "Monochrome",
                effect = SkinEffect.METALLIC,
                showChip = true,
                showContactless = true
            ),
            isTrending = false
        ),
        Skin(
            id = "skin_obsidian_luxe",
            name = "Obsidian Luxe",
            category = SkinCategory.LUXURY,
            description = "Polished dark volcanic glass with fine gold circuit veins and sleek borders.",
            creator = "Atelier Noir",
            primaryColor = Color(0xFF222634),
            secondaryColor = Color(0xFFE5B55A),
            gradientColors = listOf(Color(0xFF2C3142), Color(0xFF161922), Color(0xFF090A0E)),
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(Color(0xFF2C3142), Color(0xFF161922), Color(0xFF090A0E)),
                gradientPresetName = "Monochrome",
                effect = SkinEffect.METALLIC,
                showChip = true,
                showContactless = true
            ),
            isTrending = false
        )
    )

    val sampleUserSkins: List<UserSkin> = listOf(
        UserSkin(
            id = "user_skin_1",
            originalSkinId = "skin_midnight_aurora",
            name = "Personal Aurora",
            cardholderName = "ALEX MORI",
            cardSubtitle = "Primary Pass",
            lastDigits = "4281",
            style = CardStyle(
                backgroundType = BackgroundType.GRADIENT,
                gradientColors = listOf(PrimaryPurple, ElectricBlue),
                gradientPresetName = "Aurora",
                effect = SkinEffect.GLOW
            )
        )
    )
}
