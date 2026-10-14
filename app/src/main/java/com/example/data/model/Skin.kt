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
    val solidColor: Color = LimePulse,
    val gradientColors: List<Color> = listOf(LimePulse, Emerald),
    val gradientPresetName: String = "Phosphor",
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
    val style: CardStyle,
    val isTrending: Boolean = false,
    val isOfficial: Boolean = true,
    /** Set for community skins; the publisher's uid. */
    val ownerUid: String? = null,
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
    val createdAt: Long = System.currentTimeMillis(),
    /** Id of the community copy in `skins/` while this creation is published. */
    val publishedSkinId: String? = null
)

/** Signed-in Firebase user as the UI needs it. Anonymous users can save privately but not publish. */
data class Account(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val isAnonymous: Boolean
)
