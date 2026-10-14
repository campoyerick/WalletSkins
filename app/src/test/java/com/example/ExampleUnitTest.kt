package com.example

import com.example.data.model.CardStyle
import com.example.data.model.SkinCategory
import com.example.data.model.UserSkin
import com.example.data.repository.SkinRepository
import com.example.data.service.MockWalletPassServiceImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun repository_initializes_with_skins() {
        val repository = SkinRepository()
        val skins = repository.skins.value
        assertTrue("Repository should have at least 8 initial skins", skins.size >= 8)

        val trending = repository.getTrendingSkins()
        assertTrue("Should have trending skins", trending.isNotEmpty())
    }

    @Test
    fun repository_category_filtering_works() {
        val repository = SkinRepository()
        val gradientSkins = repository.getSkinsByCategory(SkinCategory.GRADIENT)
        assertTrue(gradientSkins.all { it.category == SkinCategory.GRADIENT })

        val allSkins = repository.getSkinsByCategory(SkinCategory.ALL)
        assertEquals(repository.skins.value.size, allSkins.size)
    }

    @Test
    fun repository_user_skin_saving_and_deletion() {
        val repository = SkinRepository()
        val initialCount = repository.userSkins.value.size

        val newSkin = UserSkin(
            id = "test_custom_skin",
            name = "Test Glow Pass",
            style = CardStyle()
        )
        repository.saveUserSkin(newSkin)
        assertEquals(initialCount + 1, repository.userSkins.value.size)
        assertEquals("Test Glow Pass", repository.userSkins.value.first().name)

        repository.deleteUserSkin("test_custom_skin")
        assertEquals(initialCount, repository.userSkins.value.size)
    }

    @Test
    fun wallet_pass_service_generates_draft() = runBlocking {
        val service = MockWalletPassServiceImpl()
        val repository = SkinRepository()
        val skin = repository.skins.value.first()

        val result = service.generateWalletPassDraft(skin, "ALEX MORI", "Pass Subtitle")
        assertTrue(result.success)
        assertNotNull(result.passUri)
    }
}
