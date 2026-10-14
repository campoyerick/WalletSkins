package com.example.ui.screens.home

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Skin
import com.example.data.model.UserSkin
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.WalletSkinsViewModel

@Composable
fun HomeScreen(
    viewModel: WalletSkinsViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToDetail: (Skin) -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trendingSkins by viewModel.trendingSkins.collectAsState()
    val userSkins by viewModel.userSkins.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val heroSkin = trendingSkins.firstOrNull() ?: viewModel.allSkins.value.first()

    LazyColumn(
        modifier = modifier
            .testTag("home_screen")
            .fillMaxSize()
            .background(BackgroundColor),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Top App Bar / Branding
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeometricCardBadge(color = PrimaryPurpleBright)
                        Text(
                            text = "WalletSkins",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Make your wallet yours.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = SecondaryTextColor
                    )
                }

                // Profile Avatar Button
                Box(
                    modifier = Modifier
                        .testTag("profile_avatar_button")
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevatedColor)
                        .border(1.dp, BorderColor, CircleShape)
                        .clickable { onNavigateToProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Open Profile",
                        tint = PrimaryPurpleBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Hero Card Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                // Interactive 3D physical card simulation
                WalletCardPreview(
                    modifier = Modifier.fillMaxWidth(),
                    title = heroSkin.name,
                    cardholderName = heroSkin.defaultHolderName,
                    cardNumber = heroSkin.defaultCardNumber,
                    expiryDate = heroSkin.defaultExpiry,
                    style = heroSkin.style,
                    interactiveTilt = true,
                    onClick = { onNavigateToDetail(heroSkin) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Your wallet, redesigned.",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = PrimaryTextColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Create a look that feels like you with handcrafted gradients, textures, and digital wallet presets.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    color = SecondaryTextColor
                )

                Spacer(modifier = Modifier.height(18.dp))

                PrimaryButton(
                    text = "Create a Skin",
                    icon = Icons.Default.Add,
                    onClick = {
                        viewModel.resetEditorDraft()
                        onNavigateToCreate()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_create_skin_cta"
                )
            }
        }

        // Trending Skins Carousel Section
        item {
            Spacer(modifier = Modifier.height(28.dp))

            PaddingValues(horizontal = 20.dp).let {
                Column(modifier = Modifier.padding(it)) {
                    SectionHeader(
                        title = "Trending Skins",
                        subtitle = "Curated designs popular this week",
                        actionText = "See all",
                        onActionClick = onNavigateToExplore
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                items(trendingSkins, key = { it.id }) { skin ->
                    Box(modifier = Modifier.width(260.dp)) {
                        SkinCard(
                            skin = skin,
                            isFavorite = favoriteIds.contains(skin.id),
                            onCardClick = { onNavigateToDetail(skin) },
                            onFavoriteToggle = { viewModel.toggleFavorite(skin.id) }
                        )
                    }
                }
            }
        }

        // Your Creations Section
        item {
            Spacer(modifier = Modifier.height(32.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = "Your Creations",
                    subtitle = "Skins designed and saved on your device"
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (userSkins.isEmpty()) {
                    EmptyState(
                        title = "Your canvas is empty.",
                        subtitle = "Create something that belongs in your wallet.",
                        actionText = "Create your first skin",
                        onActionClick = {
                            viewModel.resetEditorDraft()
                            onNavigateToCreate()
                        }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        userSkins.forEach { userSkin ->
                            UserCreationCard(
                                userSkin = userSkin,
                                onClick = {
                                    val match = viewModel.allSkins.value.find { it.id == userSkin.originalSkinId }
                                    if (match != null) {
                                        onNavigateToDetail(match)
                                    } else {
                                        viewModel.loadSkinIntoEditor(
                                            Skin(
                                                id = userSkin.id,
                                                name = userSkin.name,
                                                category = com.example.data.model.SkinCategory.MINIMAL,
                                                primaryColor = userSkin.style.solidColor,
                                                secondaryColor = ElectricBlue,
                                                gradientColors = userSkin.style.gradientColors,
                                                style = userSkin.style,
                                                defaultHolderName = userSkin.cardholderName
                                            )
                                        )
                                        onNavigateToCreate()
                                    }
                                },
                                onEdit = {
                                    viewModel.loadSkinIntoEditor(
                                        Skin(
                                            id = userSkin.id,
                                            name = userSkin.name,
                                            category = com.example.data.model.SkinCategory.MINIMAL,
                                            primaryColor = userSkin.style.solidColor,
                                            secondaryColor = ElectricBlue,
                                            gradientColors = userSkin.style.gradientColors,
                                            style = userSkin.style,
                                            defaultHolderName = userSkin.cardholderName
                                        )
                                    )
                                    onNavigateToCreate()
                                },
                                onDelete = { viewModel.deleteUserSkin(userSkin.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
