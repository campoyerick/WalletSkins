package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.AuthRepository
import com.example.data.repository.SkinRepository
import com.example.data.service.FirebaseWalletPassService
import com.example.data.service.PassSource
import com.example.data.service.WalletPassService
import com.example.ui.components.EditorTab
import com.example.ui.theme.Emerald
import com.example.ui.theme.LimePulse
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class WalletSkinsViewModel(
    private val repository: SkinRepository = SkinRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val walletPassService: WalletPassService = FirebaseWalletPassService()
) : ViewModel() {

    val account: StateFlow<Account?> = authRepository.account

    private val uid: Flow<String?> = account.map { it?.uid }.distinctUntilChanged()

    val allSkins: StateFlow<List<Skin>> = repository.skins
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val userSkins: StateFlow<List<UserSkin>> = uid
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.creations(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favoriteIds: StateFlow<Set<String>> = uid
        .flatMapLatest { id -> if (id == null) flowOf(emptySet()) else repository.favoriteIds(id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val trendingSkins: StateFlow<List<Skin>> = allSkins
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
    private val _selectedSkinForDetail = MutableStateFlow<Skin?>(null)
    val selectedSkinForDetail: StateFlow<Skin?> = _selectedSkinForDetail.asStateFlow()

    // Create / Editor Draft State
    private val _draftTitle = MutableStateFlow("New Skin")
    val draftTitle: StateFlow<String> = _draftTitle.asStateFlow()

    private val _draftCardholder = MutableStateFlow("ALEX MORI")
    val draftCardholder: StateFlow<String> = _draftCardholder.asStateFlow()

    private val _draftSubtitle = MutableStateFlow("Digital Pass")
    val draftSubtitle: StateFlow<String> = _draftSubtitle.asStateFlow()

    private val _draftLastDigits = MutableStateFlow("4281")
    val draftLastDigits: StateFlow<String> = _draftLastDigits.asStateFlow()

    private val _draftStyle = MutableStateFlow(defaultDraftStyle())
    val draftStyle: StateFlow<CardStyle> = _draftStyle.asStateFlow()

    /** Creation being edited; null means the draft saves as a new creation. */
    private var editingCreationId: String? = null
    private var draftOriginalSkinId: String? = null

    private val _selectedEditorTab = MutableStateFlow(EditorTab.BACKGROUND)
    val selectedEditorTab: StateFlow<EditorTab> = _selectedEditorTab.asStateFlow()

    // Snackbar Message Event
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    /** "Add to Google Wallet" URL waiting to be opened by the UI. */
    private val _walletSaveUrl = MutableStateFlow<String?>(null)
    val walletSaveUrl: StateFlow<String?> = _walletSaveUrl.asStateFlow()

    private val _isPreparingPass = MutableStateFlow(false)
    val isPreparingPass: StateFlow<Boolean> = _isPreparingPass.asStateFlow()

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { authRepository.ensureSignedIn() }
                .onFailure { fail("Couldn't connect to WalletSkins. Check your connection.", "ensureSignedIn", it) }
        }
    }

    override fun onCleared() {
        authRepository.close()
    }

    private fun fail(userMessage: String, operation: String, error: Throwable) {
        Log.e(TAG, "$operation failed", error)
        _snackbarMessage.value = userMessage
    }

    /** Runs a write that needs the current uid; reports failures through the snackbar. */
    private fun withUid(operation: String, failureMessage: String, block: suspend (String) -> Unit) {
        val currentUid = account.value?.uid
        if (currentUid == null) {
            _snackbarMessage.value = "Still connecting, try again in a moment."
            return
        }
        viewModelScope.launch {
            runCatching { block(currentUid) }.onFailure { fail(failureMessage, operation, it) }
        }
    }

    // Account

    fun signInWithGoogle(activityContext: Context) {
        if (_isSigningIn.value) return
        viewModelScope.launch {
            _isSigningIn.value = true
            runCatching { authRepository.signInWithGoogle(activityContext) }
                .onSuccess { signedIn -> if (signedIn) _snackbarMessage.value = "Signed in. Your designs are synced." }
                .onFailure { fail("Google sign-in failed. Try again.", "signInWithGoogle", it) }
            _isSigningIn.value = false
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            runCatching { authRepository.signOut(context) }
                .onSuccess { _snackbarMessage.value = "Signed out." }
                .onFailure { fail("Couldn't sign out. Try again.", "signOut", it) }
        }
    }

    // Catalog

    fun setExploreCategory(category: SkinCategory) {
        _selectedExploreCategory.value = category
    }

    fun toggleFavorite(skinId: String) {
        val makeFavorite = skinId !in favoriteIds.value
        withUid("toggleFavorite", "Couldn't update favorites.") { uid ->
            repository.setFavorite(uid, skinId, makeFavorite)
        }
    }

    fun selectSkinForDetail(skin: Skin) {
        _selectedSkinForDetail.value = skin
    }

    // Editor

    fun loadSkinIntoEditor(skin: Skin) {
        editingCreationId = null
        draftOriginalSkinId = skin.id
        _draftTitle.value = skin.name
        _draftStyle.value = skin.style.copy()
        _draftCardholder.value = skin.defaultHolderName
        _selectedEditorTab.value = EditorTab.BACKGROUND
    }

    fun loadCreationIntoEditor(creation: UserSkin) {
        editingCreationId = creation.id
        draftOriginalSkinId = creation.originalSkinId
        _draftTitle.value = creation.name
        _draftStyle.value = creation.style.copy()
        _draftCardholder.value = creation.cardholderName
        _draftSubtitle.value = creation.cardSubtitle
        _draftLastDigits.value = creation.lastDigits
        _selectedEditorTab.value = EditorTab.BACKGROUND
    }

    fun resetEditorDraft() {
        editingCreationId = null
        draftOriginalSkinId = null
        _draftTitle.value = "New Skin"
        _draftCardholder.value = "ALEX MORI"
        _draftSubtitle.value = "Digital Pass"
        _draftLastDigits.value = "4281"
        _draftStyle.value = defaultDraftStyle()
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
        withUid("saveCreation", "Couldn't save \"$name\". Try again.") { uid ->
            val existing = editingCreationId?.let { id -> userSkins.value.find { it.id == id } }
            val creation = UserSkin(
                id = existing?.id ?: repository.newCreationId(uid),
                originalSkinId = existing?.originalSkinId ?: draftOriginalSkinId,
                name = name,
                cardholderName = _draftCardholder.value,
                cardSubtitle = _draftSubtitle.value,
                lastDigits = _draftLastDigits.value,
                style = _draftStyle.value,
                publishedSkinId = existing?.publishedSkinId
            )
            editingCreationId = creation.id
            _snackbarMessage.value = "Skin \"$name\" saved to Your Creations."
            repository.saveCreation(uid, creation, isNew = existing == null)
        }
    }

    fun deleteUserSkin(creation: UserSkin) {
        if (editingCreationId == creation.id) editingCreationId = null
        withUid("deleteCreation", "Couldn't delete \"${creation.name}\".") { uid ->
            repository.deleteCreation(uid, creation)
            _snackbarMessage.value = "Skin removed."
        }
    }

    // Community

    fun togglePublished(creation: UserSkin) {
        val current = account.value
        if (current == null || current.isAnonymous) {
            _snackbarMessage.value = "Sign in with Google on your Profile to share skins with the community."
            return
        }
        withUid("togglePublished", "Couldn't update sharing for \"${creation.name}\".") { uid ->
            if (creation.publishedSkinId == null) {
                repository.publish(uid, current.displayName ?: "WalletSkins member", creation)
                _snackbarMessage.value = "\"${creation.name}\" is now in Explore."
            } else {
                repository.unpublish(uid, creation)
                _snackbarMessage.value = "\"${creation.name}\" removed from Explore."
            }
        }
    }

    // Google Wallet

    fun addSkinToWallet(skin: Skin) = requestWalletPass(PassSource.SKIN, skin.id)

    fun addCreationToWallet(creation: UserSkin) = requestWalletPass(PassSource.CREATION, creation.id)

    private fun requestWalletPass(source: PassSource, id: String) {
        if (_isPreparingPass.value) return
        if (account.value == null) {
            _snackbarMessage.value = "Still connecting, try again in a moment."
            return
        }
        viewModelScope.launch {
            _isPreparingPass.value = true
            runCatching { walletPassService.createSaveUrl(source, id) }
                .onSuccess { _walletSaveUrl.value = it }
                .onFailure { error ->
                    // The function returns user-facing messages for expected failures.
                    val message = (error as? FirebaseFunctionsException)?.message
                        ?: "Couldn't prepare the Google Wallet pass. Check your connection."
                    fail(message, "createWalletPass($source, $id)", error)
                }
            _isPreparingPass.value = false
        }
    }

    fun consumeWalletSaveUrl() {
        _walletSaveUrl.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private companion object {
        const val TAG = "WalletSkinsViewModel"

        fun defaultDraftStyle() = CardStyle(
            backgroundType = BackgroundType.GRADIENT,
            gradientColors = listOf(LimePulse, Emerald),
            gradientPresetName = "Phosphor",
            effect = SkinEffect.GLOW
        )
    }
}
