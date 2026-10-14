package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class SkinCategory(val displayName: String) {
    ALL("All"),
    MINIMAL("Minimal"),
    GRADIENT("Gradient"),
    ABSTRACT("Abstract"),
    NATURE("Nature"),
    DARK("Dark"),
    NEON("Neon"),
    LUXURY("Luxury")
}

enum class SkinEffect(val displayName: String) {
    NONE("None"),
    BLUR("Blur"),
    GRAIN("Grain"),
    GLOW("Glow"),
    GLASS("Glass"),
    NOISE("Noise"),
    METALLIC("Metallic")
}

enum class BackgroundType(val displayName: String) {
    SOLID("Solid"),
    GRADIENT("Gradient"),
    IMAGE("Image")
}

enum class LogoPosition {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

enum class CardAlignment {
    LEFT,
    CENTER,
    RIGHT
}

data class CardStyle(
    val backgroundType: BackgroundType = BackgroundType.GRADIENT,
    val solidColor: Color = PrimaryPurple,
    val gradientColors: List<Color> = listOf(PrimaryPurple, ElectricBlue),
    val gradientPresetName: String = "Aurora",
    val effect: SkinEffect = SkinEffect.GLOW,
    val showChip: Boolean = true,
    val showContactless: Boolean = true,
    val logoPosition: LogoPosition = LogoPosition.TOP_RIGHT,
    val cardAlignment: CardAlignment = CardAlignment.LEFT,
    val imagePatternIndex: Int = 0
)

data class Skin(
    val id: String,
    val name: String,
    val category: SkinCategory,
    val description: String = "A clean digital pass skin designed for modern digital wallets.",
    val creator: String = "WalletSkins Studio",
    val primaryColor: Color,
    val secondaryColor: Color,
    val gradientColors: List<Color>,
    val style: CardStyle,
    val isFavorite: Boolean = false,
    val isTrending: Boolean = false,
    val defaultHolderName: String = "ALEX MORI",
    val defaultCardNumber: String = "•••• 4281",
    val defaultExpiry: String = "12/29"
)

data class UserSkin(
    val id: String,
    val originalSkinId: String? = null,
    val name: String,
    val cardholderName: String = "ALEX MORI",
    val cardSubtitle: String = "Digital Pass",
    val lastDigits: String = "4281",
    val style: CardStyle,
    val createdAt: Long = System.currentTimeMillis()
)
