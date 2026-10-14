package com.example.data.repository

import androidx.compose.ui.graphics.Color
import com.example.data.model.BackgroundType
import com.example.data.model.CardStyle
import com.example.data.model.SkinCategory
import com.example.data.model.SkinEffect
import com.example.data.model.UserSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class FirestoreMapperTest {

    private val style = CardStyle(
        backgroundType = BackgroundType.GRADIENT,
        solidColor = Color(0xFF7FEE64),
        gradientColors = listOf(Color(0xFF7FEE64), Color(0xFF18B759)),
        gradientPresetName = "Phosphor",
        effect = SkinEffect.METALLIC,
        showChip = false
    )

    @Test
    fun colors_roundTripAsHex() {
        assertEquals("#7FEE64", FirestoreMapper.colorToHex(Color(0xFF7FEE64)))
        assertEquals(Color(0xFF18B759), FirestoreMapper.hexToColor("#18B759"))
        assertNull(FirestoreMapper.hexToColor("#FFF"))
        assertNull(FirestoreMapper.hexToColor(42))
    }

    @Test
    fun style_roundTrips() {
        val map = FirestoreMapper.styleToMap(style)
        assertEquals(listOf("#7FEE64", "#18B759"), map["gradientColors"])
        assertEquals("METALLIC", map["effect"])
        assertEquals(style, FirestoreMapper.styleFromMap(map))
    }

    @Test
    fun style_fallsBackOnBadData() {
        val parsed = FirestoreMapper.styleFromMap(mapOf("effect" to "LASERS", "gradientColors" to listOf("nope")))
        assertEquals(CardStyle().effect, parsed.effect)
        assertEquals(listOf(parsed.solidColor), parsed.gradientColors)
    }

    @Test
    fun creation_roundTripsAndSanitizes() {
        val creation = UserSkin(
            id = "c1",
            name = "  My Pass  ",
            lastDigits = "12a345",
            style = style,
            publishedSkinId = "s9"
        )
        val map = FirestoreMapper.creationToMap(creation)
        assertEquals("My Pass", map["name"])
        assertEquals("1234", map["lastDigits"])
        assertFalse(map.containsKey("createdAt"))

        val parsed = FirestoreMapper.creationFromMap("c1", map, 1_000L)!!
        assertEquals("s9", parsed.publishedSkinId)
        assertEquals(style, parsed.style)
        assertEquals(1_000L, parsed.createdAt)
    }

    @Test
    fun skin_parsesCatalogDocsAndSkipsMalformedOnes() {
        val skin = FirestoreMapper.skinFromMap(
            "skin_phosphor",
            mapOf(
                "name" to "Phosphor",
                "category" to "DARK",
                "official" to true,
                "trending" to true,
                "style" to FirestoreMapper.styleToMap(style)
            )
        )!!
        assertEquals(SkinCategory.DARK, skin.category)
        assertEquals(true, skin.isOfficial && skin.isTrending)
        assertNull(FirestoreMapper.skinFromMap("x", mapOf("category" to "DARK")))
        assertNull(FirestoreMapper.skinFromMap("x", null))
    }

    @Test
    fun communitySkin_matchesRulesShape() {
        val map = FirestoreMapper.communitySkinToMap(UserSkin(id = "c1", name = "Mine", style = style), "uid1", "Erick")
        assertEquals(
            setOf("name", "category", "description", "creator", "ownerUid", "official", "trending",
                "holderName", "style", "sourceCreationId"),
            map.keys
        )
        assertEquals(false, map["official"])
        assertEquals("GRADIENT", map["category"])
    }
}
