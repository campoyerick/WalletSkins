package com.example.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.SkinRepository
import com.example.data.service.MockWalletPassServiceImpl
import com.example.data.service.WalletPassService
import com.example.ui.components.EditorTab
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrimaryPurple
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class WalletSkinsViewModel(
    private val repository: SkinRepository = SkinRepository(),
    private val walletPassService: WalletPassService = MockWalletPassServiceImpl()
) : ViewModel() {

    val allSkins: StateFlow<List<Skin>> = repository.skins
    val userSkins: StateFlow<List<UserSkin>> = repository.userSkins
    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds

    val trendingSkins: StateFlow<List<Skin>> = repository.skins
        .map { list -> list.filter { it.isTrending } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Explore Screen Category Filter
    private val _selectedExploreCategory = MutableStateFlow(SkinCategory.ALL)
    val selectedExploreCategory: StateFlow<SkinCategory> = _selectedExploreCategory.asStateFlow()

    val filteredExploreSkins: StateFlow<List<Skin>> = combine(
        allSkins,
        selectedExploreCategory
    ) { skins, category ->
        if (category == SkinCategory.ALL) skins else skins.filter { it.category == category }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Active Detail Screen Skin
    private val _selectedSkinForDetail = MutableStateFlow<Skin?>(MockData.initialSkins.firstOrNull())
    val selectedSkinForDetail: StateFlow<Skin?> = _selectedSkinForDetail.asStateFlow()

    // Create / Editor Draft State
    private val _draftTitle = MutableStateFlow("Midnight Aurora")
    val draftTitle: StateFlow<String> = _draftTitle.asStateFlow()

    private val _draftCardholder = MutableStateFlow("ALEX MORI")
    val draftCardholder: StateFlow<String> = _draftCardholder.asStateFlow()

    private val _draftSubtitle = MutableStateFlow("Digital Pass")
    val draftSubtitle: StateFlow<String> = _draftSubtitle.asStateFlow()

    private val _draftLastDigits = MutableStateFlow("4281")
    val draftLastDigits: StateFlow<String> = _draftLastDigits.asStateFlow()

    private val _draftStyle = MutableStateFlow(
        CardStyle(
            backgroundType = BackgroundType.GRADIENT,
            gradientColors = listOf(PrimaryPurple, ElectricBlue),
            gradientPresetName = "Aurora",
            effect = SkinEffect.GLOW
        )
    )
    val draftStyle: StateFlow<CardStyle> = _draftStyle.asStateFlow()

    private val _selectedEditorTab = MutableStateFlow(EditorTab.BACKGROUND)
    val selectedEditorTab: StateFlow<EditorTab> = _selectedEditorTab.asStateFlow()

    // Snackbar Message Event
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun setExploreCategory(category: SkinCategory) {
        _selectedExploreCategory.value = category
    }

    fun toggleFavorite(skinId: String) {
        repository.toggleFavorite(skinId)
    }

    fun selectSkinForDetail(skin: Skin) {
        _selectedSkinForDetail.value = skin
    }

    fun selectSkinForDetailById(skinId: String) {
        _selectedSkinForDetail.value = repository.getSkinById(skinId)
    }

    fun loadSkinIntoEditor(skin: Skin) {
        _draftTitle.value = skin.name
        _draftStyle.value = skin.style.copy()
        _draftCardholder.value = skin.defaultHolderName
    }

    fun resetEditorDraft() {
        _draftTitle.value = "New Skin"
        _draftCardholder.value = "ALEX MORI"
        _draftStyle.value = CardStyle(
            backgroundType = BackgroundType.GRADIENT,
            gradientColors = listOf(PrimaryPurple, ElectricBlue),
            gradientPresetName = "Aurora",
            effect = SkinEffect.GLOW
        )
        _selectedEditorTab.value = EditorTab.BACKGROUND
    }

    fun setEditorTab(tab: EditorTab) {
        _selectedEditorTab.value = tab
    }

    fun updateDraftStyle(update: (CardStyle) -> CardStyle) {
        _draftStyle.value = update(_draftStyle.value)
    }

    fun setDraftTitle(title: String) {
        _draftTitle.value = title
    }

    fun setDraftCardholder(name: String) {
        _draftCardholder.value = name
    }

    fun setDraftSubtitle(subtitle: String) {
        _draftSubtitle.value = subtitle
    }

    fun saveCurrentDraft(name: String) {
        val newSkin = UserSkin(
            id = "user_skin_${UUID.randomUUID().toString().take(8)}",
            name = name,
            cardholderName = _draftCardholder.value,
            cardSubtitle = _draftSubtitle.value,
            lastDigits = _draftLastDigits.value,
            style = _draftStyle.value
        )
        repository.saveUserSkin(newSkin)
        _snackbarMessage.value = "Skin \"$name\" saved to Your Creations."
    }

    fun deleteUserSkin(id: String) {
        repository.deleteUserSkin(id)
        _snackbarMessage.value = "Skin removed."
    }

    fun exportToWallet(skin: Skin) {
        viewModelScope.launch {
            val result = walletPassService.generateWalletPassDraft(
                skin = skin,
                cardholderName = _draftCardholder.value,
                passSubtitle = "WalletSkins Digital Pass"
            )
            _snackbarMessage.value = result.message
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
