package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Skin
import com.example.ui.components.EmptyState
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SecondaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkinCard
import com.example.ui.components.UserCreationCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.WalletSkinsViewModel

@Composable
fun ProfileScreen(
    viewModel: WalletSkinsViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (Skin) -> Unit,
    modifier: Modifier = Modifier
) {
    val userSkins by viewModel.userSkins.collectAsState()
    val allSkins by viewModel.allSkins.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val account by viewModel.account.collectAsState()
    val isSigningIn by viewModel.isSigningIn.collectAsState()
    val context = LocalContext.current
    val favoriteSkins = allSkins.filter { favoriteIds.contains(it.id) }

    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .testTag("profile_screen")
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Header / Avatar Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Avatar with hairline ring
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(CircuitBorder)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(GroundIron),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Avatar",
                            tint = Moss70,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val isGuest = account?.isAnonymous != false
                Text(
                    text = if (isGuest) "Guest" else account?.displayName ?: "WalletSkins member",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = PhosphorWhite
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (isGuest) "Sign in to sync your designs and share them in Explore."
                    else account?.email ?: "Signed in with Google",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = Sage60
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isGuest) {
                    PrimaryButton(
                        text = if (isSigningIn) "Signing in…" else "Sign in with Google",
                        icon = Icons.Default.AccountCircle,
                        enabled = !isSigningIn,
                        onClick = { viewModel.signInWithGoogle(context) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_sign_in_button"
                    )
                } else {
                    SecondaryButton(
                        text = "Sign out",
                        icon = Icons.AutoMirrored.Filled.Logout,
                        onClick = { viewModel.signOut(context) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_sign_out_button"
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats Row: My Skins & Favorites
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "My Skins",
                        count = userSkins.size.toString(),
                        icon = Icons.Default.Style,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Favorites",
                        count = favoriteIds.size.toString(),
                        icon = Icons.Default.Favorite,
                        iconTint = Moss70,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // My Skins Section
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = "My Skins",
                    subtitle = "${userSkins.size} custom cards created"
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (userSkins.isEmpty()) {
                    EmptyState(
                        title = "No custom skins yet",
                        subtitle = "Start crafting a visual skin that belongs in your digital wallet.",
                        actionText = "Design a skin",
                        onActionClick = {
                            viewModel.resetEditorDraft()
                            onNavigateToCreate()
                        }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        userSkins.forEach { skin ->
                            UserCreationCard(
                                userSkin = skin,
                                onClick = {
                                    viewModel.loadCreationIntoEditor(skin)
                                    onNavigateToCreate()
                                },
                                onEdit = {
                                    viewModel.loadCreationIntoEditor(skin)
                                    onNavigateToCreate()
                                },
                                onDelete = { viewModel.deleteUserSkin(skin) },
                                onTogglePublish = { viewModel.togglePublished(skin) },
                                onAddToWallet = { viewModel.addCreationToWallet(skin) }
                            )
                        }
                    }
                }
            }
        }

        // Favorite Skins Carousel
        if (favoriteSkins.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(28.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(
                        title = "Favorite Designs",
                        subtitle = "${favoriteSkins.size} saved presets"
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    items(favoriteSkins, key = { it.id }) { skin ->
                        Box(modifier = Modifier.width(240.dp)) {
                            SkinCard(
                                skin = skin,
                                isFavorite = true,
                                onCardClick = { onNavigateToDetail(skin) },
                                onFavoriteToggle = { viewModel.toggleFavorite(skin.id) }
                            )
                        }
                    }
                }
            }
        }

        // Settings / Preferences Section
        item {
            Spacer(modifier = Modifier.height(32.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = "Settings",
                    subtitle = "Studio preferences and terms"
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    shape = RoundedCornerShape(LargeRadius),
                    colors = CardDefaults.cardColors(containerColor = GroundIron),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.verticalGradient(listOf(CircuitBorder, GroundIron))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            icon = Icons.Default.Palette,
                            title = "Appearance",
                            subtitle = "Phosphor Dark Theme (Default)",
                            onClick = {
                                infoDialogTitle = "Appearance"
                                infoDialogText = "WalletSkins uses the Phosphor dark theme: a near-black canvas with pale green type and a single lime accent, so your card designs stay the focus."
                            }
                        )
                        HorizontalDivider(color = CircuitBorder.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Notifications,
                            title = "Notifications",
                            subtitle = "Trending drops and wallet tips",
                            onClick = {
                                infoDialogTitle = "Notifications"
                                infoDialogText = "Stay informed whenever new seasonal presets, metallic textures, and limited skin drops arrive in the studio."
                            }
                        )
                        HorizontalDivider(color = CircuitBorder.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Info,
                            title = "About WalletSkins",
                            subtitle = "Version 1.0 • Build your digital style",
                            onClick = {
                                infoDialogTitle = "About WalletSkins"
                                infoDialogText = "WalletSkins v1.0\n\nConcept: \"Make your wallet yours.\"\n\nWalletSkins is a visual personalization studio for crafting digital pass and card skins. Note: It does not alter real bank-issued debit/credit card security chips or financial accounts."
                            }
                        )
                        HorizontalDivider(color = CircuitBorder.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Security,
                            title = "Privacy",
                            subtitle = "What we store and why",
                            onClick = {
                                infoDialogTitle = "Privacy Policy"
                                infoDialogText = "Your designs and favorites are stored in your WalletSkins account (Google Firebase) so they sync across devices. If you sign in with Google we keep your name and email to identify your account. Skins you share appear publicly in Explore with your display name until you remove them. Google Wallet passes are created only when you tap Add to Google Wallet."
                            }
                        )
                        HorizontalDivider(color = CircuitBorder.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Description,
                            title = "Terms of Service",
                            subtitle = "Digital pass usage terms",
                            onClick = {
                                infoDialogTitle = "Terms of Service"
                                infoDialogText = "WalletSkins passes and graphics are digital design assets. Users agree not to misuse generated skins for deceptive financial impersonation."
                            }
                        )
                    }
                }
            }
        }
    }

    if (infoDialogTitle != null && infoDialogText != null) {
        AlertDialog(
            onDismissRequest = {
                infoDialogTitle = null
                infoDialogText = null
            },
            title = {
                Text(text = infoDialogTitle!!, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            },
            text = {
                Text(text = infoDialogText!!, style = MaterialTheme.typography.bodyMedium.copy(color = Sage60))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        infoDialogTitle = null
                        infoDialogText = null
                    }
                ) {
                    Text("OK", color = PhosphorWhite)
                }
            },
            containerColor = CarbonVeil,
            titleContentColor = PhosphorWhite,
            shape = RoundedCornerShape(LargeRadius)
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    count: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color = Moss70
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(MediumRadius),
        colors = CardDefaults.cardColors(containerColor = GroundIron),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(listOf(CircuitBorder, CarbonVeil))
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(
                    text = count,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = PhosphorWhite
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Sage60
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Moss70,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = PhosphorWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Sage60
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Sage40,
            modifier = Modifier.size(16.dp)
        )
    }
}
