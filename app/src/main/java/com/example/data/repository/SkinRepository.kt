package com.example.data.repository

import com.example.data.model.MockData
import com.example.data.model.Skin
import com.example.data.model.SkinCategory
import com.example.data.model.UserSkin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SkinRepository {
    private val _skins = MutableStateFlow<List<Skin>>(MockData.initialSkins)
    val skins: StateFlow<List<Skin>> = _skins.asStateFlow()

    private val _userSkins = MutableStateFlow<List<UserSkin>>(MockData.sampleUserSkins)
    val userSkins: StateFlow<List<UserSkin>> = _userSkins.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(setOf("skin_midnight_aurora", "skin_sunset_bloom"))
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    fun getTrendingSkins(): List<Skin> {
        return _skins.value.filter { it.isTrending }
    }

    fun getSkinsByCategory(category: SkinCategory): List<Skin> {
        return if (category == SkinCategory.ALL) {
            _skins.value
        } else {
            _skins.value.filter { it.category == category }
        }
    }

    fun getSkinById(id: String): Skin? {
        return _skins.value.find { it.id == id }
    }

    fun toggleFavorite(skinId: String) {
        _favoriteIds.update { current ->
            if (current.contains(skinId)) {
                current - skinId
            } else {
                current + skinId
            }
        }
    }

    fun isFavorite(skinId: String): Boolean {
        return _favoriteIds.value.contains(skinId)
    }

    fun saveUserSkin(skin: UserSkin) {
        _userSkins.update { current ->
            // If already exists with same ID, replace it; otherwise prepend to list
            val index = current.indexOfFirst { it.id == skin.id }
            if (index >= 0) {
                current.toMutableList().apply { set(index, skin) }
            } else {
                listOf(skin) + current
            }
        }
    }

    fun deleteUserSkin(id: String) {
        _userSkins.update { current ->
            current.filterNot { it.id == id }
        }
    }
}
