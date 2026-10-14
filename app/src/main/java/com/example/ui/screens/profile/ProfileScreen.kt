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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Skin
import com.example.ui.components.EmptyState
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
    val favoriteSkins = allSkins.filter { favoriteIds.contains(it.id) }

    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .testTag("profile_screen")
            .fillMaxSize()
            .background(BackgroundColor),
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
                // Large Avatar with gradient border
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryPurpleBright, ElectricBlue, CyanAccent)
                            )
                        )
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(SurfaceColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Avatar",
                            tint = PrimaryPurpleBright,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Alex Mori",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = PrimaryTextColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Designer your wallet.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = SecondaryTextColor
                )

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
                        iconTint = PinkAccent,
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
                                    viewModel.loadSkinIntoEditor(
                                        Skin(
                                            id = skin.id,
                                            name = skin.name,
                                            category = com.example.data.model.SkinCategory.MINIMAL,
                                            primaryColor = skin.style.solidColor,
                                            secondaryColor = ElectricBlue,
                                            gradientColors = skin.style.gradientColors,
                                            style = skin.style,
                                            defaultHolderName = skin.cardholderName
                                        )
                                    )
                                    onNavigateToCreate()
                                },
                                onEdit = {
                                    viewModel.loadSkinIntoEditor(
                                        Skin(
                                            id = skin.id,
                                            name = skin.name,
                                            category = com.example.data.model.SkinCategory.MINIMAL,
                                            primaryColor = skin.style.solidColor,
                                            secondaryColor = ElectricBlue,
                                            gradientColors = skin.style.gradientColors,
                                            style = skin.style,
                                            defaultHolderName = skin.cardholderName
                                        )
                                    )
                                    onNavigateToCreate()
                                },
                                onDelete = { viewModel.deleteUserSkin(skin.id) }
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
                    colors = CardDefaults.cardColors(containerColor = SurfaceElevatedColor),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.verticalGradient(listOf(BorderColor, SurfaceColor))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRow(
                            icon = Icons.Default.Palette,
                            title = "Appearance",
                            subtitle = "Deep Space Dark Theme (Default)",
                            onClick = {
                                infoDialogTitle = "Appearance"
                                infoDialogText = "WalletSkins is exclusively styled in Deep Space Dark Theme with soft violet and electric blue highlights for an optimal card studio atmosphere."
                            }
                        )
                        HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Notifications,
                            title = "Notifications",
                            subtitle = "Trending drops and wallet tips",
                            onClick = {
                                infoDialogTitle = "Notifications"
                                infoDialogText = "Stay informed whenever new seasonal presets, metallic textures, and limited skin drops arrive in the studio."
                            }
                        )
                        HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Info,
                            title = "About WalletSkins",
                            subtitle = "Version 1.0 • Build your digital style",
                            onClick = {
                                infoDialogTitle = "About WalletSkins"
                                infoDialogText = "WalletSkins v1.0\n\nConcept: \"Make your wallet yours.\"\n\nWalletSkins is a visual personalization studio for crafting digital pass and card skins. Note: It does not alter real bank-issued debit/credit card security chips or financial accounts."
                            }
                        )
                        HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                        SettingsRow(
                            icon = Icons.Default.Security,
                            title = "Privacy",
                            subtitle = "Local storage & privacy policy",
                            onClick = {
                                infoDialogTitle = "Privacy Policy"
                                infoDialogText = "Your designs and customizations are stored privately on your device. WalletSkins does not transmit personal identity data or cardholder information to any external tracking services."
                            }
                        )
                        HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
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
                Text(text = infoDialogText!!, style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryTextColor))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        infoDialogTitle = null
                        infoDialogText = null
                    }
                ) {
                    Text("OK", color = PrimaryPurpleBright)
                }
            },
            containerColor = SurfaceStrongColor,
            titleContentColor = PrimaryTextColor,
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
    iconTint: Color = PrimaryPurpleBright
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(MediumRadius),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevatedColor),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(listOf(BorderColor, SurfaceStrongColor))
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
                    color = PrimaryTextColor
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = SecondaryTextColor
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
                tint = PrimaryPurpleBright,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = PrimaryTextColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = SecondaryTextColor
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MutedTextColor,
            modifier = Modifier.size(16.dp)
        )
    }
}
