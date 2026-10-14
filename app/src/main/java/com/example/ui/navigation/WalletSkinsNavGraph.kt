package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Skin
import com.example.ui.components.BottomNavDestination
import com.example.ui.components.WalletBottomBar
import com.example.ui.screens.create.CreateScreen
import com.example.ui.screens.detail.SkinDetailScreen
import com.example.ui.screens.explore.ExploreScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.CircuitBorder
import com.example.ui.theme.Moss80
import com.example.ui.theme.PhosphorWhite
import com.example.ui.theme.CarbonVeil
import com.example.ui.viewmodel.WalletSkinsViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Create : Screen("create")
    object Profile : Screen("profile")
    object SkinDetail : Screen("skin_detail")
}

@Composable
fun WalletSkinsApp(
    viewModel: WalletSkinsViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var previousScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val selectedSkinForDetail by viewModel.selectedSkinForDetail.collectAsState()

    // Show snackbar when message triggers
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearSnackbar()
        }
    }

    // Opens Google Wallet's save flow (Wallet app if installed, otherwise the browser).
    val walletSaveUrl by viewModel.walletSaveUrl.collectAsState()
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(walletSaveUrl) {
        walletSaveUrl?.let { url ->
            viewModel.consumeWalletSaveUrl()
            runCatching { uriHandler.openUri(url) }
                .onFailure { snackbarHostState.showSnackbar("No app can open Google Wallet on this device.") }
        }
    }

    val showBottomBar = currentScreen in listOf(Screen.Home, Screen.Explore, Screen.Profile)

    Scaffold(
        modifier = Modifier
            .testTag("wallet_skins_app_scaffold")
            .fillMaxSize(),
        containerColor = VoidBlack,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .padding(bottom = if (showBottomBar) 76.dp else 16.dp)
                    .navigationBarsPadding()
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CarbonVeil,
                    contentColor = PhosphorWhite,
                    actionColor = Moss80
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                WalletBottomBar(
                    currentRoute = currentScreen.route,
                    onNavigate = { destination ->
                        when (destination) {
                            BottomNavDestination.HOME -> currentScreen = Screen.Home
                            BottomNavDestination.EXPLORE -> currentScreen = Screen.Explore
                            BottomNavDestination.CREATE -> {
                                previousScreen = currentScreen
                                currentScreen = Screen.Create
                            }
                            BottomNavDestination.PROFILE -> currentScreen = Screen.Profile
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            when (val screen = currentScreen) {
                Screen.Splash -> {
                    SplashScreen(
                        onTimeout = { currentScreen = Screen.Home }
                    )
                }
                Screen.Home -> {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToCreate = {
                            previousScreen = Screen.Home
                            currentScreen = Screen.Create
                        },
                        onNavigateToExplore = { currentScreen = Screen.Explore },
                        onNavigateToDetail = { skin ->
                            viewModel.selectSkinForDetail(skin)
                            previousScreen = Screen.Home
                            currentScreen = Screen.SkinDetail
                        },
                        onNavigateToProfile = { currentScreen = Screen.Profile }
                    )
                }
                Screen.Explore -> {
                    BackHandler { currentScreen = Screen.Home }
                    ExploreScreen(
                        viewModel = viewModel,
                        onNavigateToDetail = { skin ->
                            viewModel.selectSkinForDetail(skin)
                            previousScreen = Screen.Explore
                            currentScreen = Screen.SkinDetail
                        }
                    )
                }
                Screen.Create -> {
                    BackHandler { currentScreen = previousScreen }
                    CreateScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = previousScreen }
                    )
                }
                Screen.Profile -> {
                    BackHandler { currentScreen = Screen.Home }
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToCreate = {
                            previousScreen = Screen.Profile
                            currentScreen = Screen.Create
                        },
                        onNavigateToDetail = { skin ->
                            viewModel.selectSkinForDetail(skin)
                            previousScreen = Screen.Profile
                            currentScreen = Screen.SkinDetail
                        }
                    )
                }
                Screen.SkinDetail -> {
                    BackHandler { currentScreen = previousScreen }
                    val skin = selectedSkinForDetail
                    if (skin == null) {
                        LaunchedEffect(Unit) { currentScreen = previousScreen }
                    } else SkinDetailScreen(
                        skin = skin,
                        viewModel = viewModel,
                        onBack = { currentScreen = previousScreen },
                        onCustomize = {
                            previousScreen = Screen.SkinDetail
                            currentScreen = Screen.Create
                        }
                    )
                }
            }
        }
    }
}
