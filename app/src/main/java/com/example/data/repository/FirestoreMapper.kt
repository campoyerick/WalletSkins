package com.example.data.repository

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.data.model.BackgroundType
import com.example.data.model.CardStyle
import com.example.data.model.Skin
import com.example.data.model.SkinCategory
import com.example.data.model.UserSkin

/**
 * Converts models to and from Firestore maps. Field names and limits must match firestore.rules.
 * Timestamps are handled by [SkinRepository] so this stays pure and unit-testable.
 */
object FirestoreMapper {

    fun colorToHex(color: Color): String = "#%06X".format(color.toArgb() and 0xFFFFFF)

    fun hexToColor(value: Any?): Color? {
        val hex = (value as? String)?.removePrefix("#")?.takeIf { it.length == 6 } ?: return null
        return hex.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
    }

    private inline fun <reified T : Enum<T>> enumOr(value: Any?, default: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: default

    fun styleToMap(style: CardStyle): Map<String, Any> = mapOf(
        "backgroundType" to style.backgroundType.name,
        "solidColor" to colorToHex(style.solidColor),
        "gradientColors" to style.gradientColors.take(4).map(::colorToHex).ifEmpty { listOf(colorToHex(style.solidColor)) },
        "gradientPresetName" to style.gradientPresetName.take(40),
        "effect" to style.effect.name,
        "showChip" to style.showChip,
        "showContactless" to style.showContactless,
        "logoPosition" to style.logoPosition.name,
        "cardAlignment" to style.cardAlignment.name,
        "imagePatternIndex" to style.imagePatternIndex.coerceIn(0, 15)
    )

    fun styleFromMap(map: Map<*, *>?): CardStyle {
        val defaults = CardStyle()
        if (map == null) return defaults
        val solid = hexToColor(map["solidColor"]) ?: defaults.solidColor
        val gradient = (map["gradientColors"] as? List<*>)?.mapNotNull(::hexToColor).orEmpty()
        return CardStyle(
            backgroundType = enumOr(map["backgroundType"], defaults.backgroundType),
            solidColor = solid,
            gradientColors = gradient.ifEmpty { listOf(solid) },
            gradientPresetName = map["gradientPresetName"] as? String ?: "",
            effect = enumOr(map["effect"], defaults.effect),
            showChip = map["showChip"] as? Boolean ?: defaults.showChip,
            showContactless = map["showContactless"] as? Boolean ?: defaults.showContactless,
            logoPosition = enumOr(map["logoPosition"], defaults.logoPosition),
            cardAlignment = enumOr(map["cardAlignment"], defaults.cardAlignment),
            imagePatternIndex = (map["imagePatternIndex"] as? Number)?.toInt() ?: 0
        )
    }

    /** Returns null for malformed documents so one bad row can't break the catalog. */
    fun skinFromMap(id: String, map: Map<String, Any?>?): Skin? {
        if (map == null) return null
        val name = map["name"] as? String ?: return null
        val official = map["official"] as? Boolean ?: false
        return Skin(
            id = id,
            name = name,
            category = enumOr(map["category"], SkinCategory.MINIMAL),
            description = map["description"] as? String ?: "",
            creator = map["creator"] as? String ?: "WalletSkins",
            style = styleFromMap(map["style"] as? Map<*, *>),
            isTrending = map["trending"] as? Boolean ?: false,
            isOfficial = official,
            ownerUid = map["ownerUid"] as? String,
            defaultHolderName = map["holderName"] as? String ?: "ALEX MORI"
        )
    }

    /** Creation fields without `createdAt` (set on create only, never rewritten). */
    fun creationToMap(skin: UserSkin): Map<String, Any?> = mapOf(
        "name" to skin.name.trim().take(40).ifEmpty { "Untitled" },
        "cardholderName" to skin.cardholderName.take(26),
        "cardSubtitle" to skin.cardSubtitle.take(40),
        "lastDigits" to skin.lastDigits.filter(Char::isDigit).take(4),
        "style" to styleToMap(skin.style),
        "originalSkinId" to skin.originalSkinId,
        "publishedSkinId" to skin.publishedSkinId
    )

    fun creationFromMap(id: String, map: Map<String, Any?>?, createdAtMillis: Long?): UserSkin? {
        if (map == null) return null
        val name = map["name"] as? String ?: return null
        return UserSkin(
            id = id,
            originalSkinId = map["originalSkinId"] as? String,
            name = name,
            cardholderName = map["cardholderName"] as? String ?: "",
            cardSubtitle = map["cardSubtitle"] as? String ?: "",
            lastDigits = map["lastDigits"] as? String ?: "",
            style = styleFromMap(map["style"] as? Map<*, *>),
            createdAt = createdAtMillis ?: 0L,
            publishedSkinId = map["publishedSkinId"] as? String
        )
    }

    /** Community copy of a creation, without `createdAt`. */
    fun communitySkinToMap(skin: UserSkin, ownerUid: String, creator: String): Map<String, Any?> = mapOf(
        "name" to skin.name.trim().take(40).ifEmpty { "Untitled" },
        "category" to (if (skin.style.backgroundType == BackgroundType.SOLID) SkinCategory.MINIMAL else SkinCategory.GRADIENT).name,
        "description" to "Community design shared from the WalletSkins studio.",
        "creator" to creator.trim().take(60).ifEmpty { "WalletSkins member" },
        "ownerUid" to ownerUid,
        "official" to false,
        "trending" to false,
        "holderName" to skin.cardholderName.take(26),
        "style" to styleToMap(skin.style),
        "sourceCreationId" to skin.id
    )
}
