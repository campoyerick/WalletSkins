package com.example.ui.screens.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Skin
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.WalletSkinsViewModel

@Composable
fun SkinDetailScreen(
    skin: Skin,
    viewModel: WalletSkinsViewModel,
    onBack: () -> Unit,
    onCustomize: (Skin) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isFavorite = favoriteIds.contains(skin.id)
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier
            .testTag("skin_detail_screen")
            .fillMaxSize(),
        containerColor = BackgroundColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    testTag = "detail_back_button"
                )

                Text(
                    text = "Skin Details",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    ),
                    color = PrimaryTextColor
                )

                ActionIconButton(
                    icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    onClick = { viewModel.toggleFavorite(skin.id) },
                    tint = if (isFavorite) PinkAccent else PrimaryTextColor,
                    testTag = "detail_favorite_button"
                )
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = SurfaceColor,
                border = BorderStroke(1.dp, Brush.verticalGradient(listOf(BorderColor, SurfaceColor)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = "Customize",
                        icon = Icons.Default.Edit,
                        onClick = {
                            viewModel.loadSkinIntoEditor(skin)
                            onCustomize(skin)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "detail_customize_button"
                    )

                    PrimaryButton(
                        text = "Use this skin",
                        icon = Icons.Default.Wallet,
                        onClick = {
                            viewModel.saveCurrentDraft(skin.name)
                            viewModel.exportToWallet(skin)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "detail_use_skin_button"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Large Hero Card Preview
            WalletCardPreview(
                modifier = Modifier.fillMaxWidth(),
                title = skin.name,
                cardholderName = skin.defaultHolderName,
                cardNumber = skin.defaultCardNumber,
                expiryDate = skin.defaultExpiry,
                style = skin.style,
                cornerRadius = HeroCardRadius,
                interactiveTilt = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Wallet endorsement badge
            Surface(
                shape = RoundedCornerShape(PillRadius),
                color = SurfaceStrongColor,
                border = BorderStroke(1.dp, Brush.linearGradient(listOf(BorderColor, PrimaryPurpleBright.copy(alpha = 0.3f))))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PrimaryPurpleBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Looks good in your wallet.",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = PureWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Title & Creator
            Text(
                text = skin.name,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = (-0.3).sp
                ),
                color = PrimaryTextColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Created by ${skin.creator}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp
                ),
                color = SecondaryTextColor
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Description
            Text(
                text = skin.description,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                ),
                color = SecondaryTextColor
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Skin Specifications Card
            Card(
                shape = RoundedCornerShape(LargeRadius),
                colors = CardDefaults.cardColors(containerColor = SurfaceElevatedColor),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.verticalGradient(listOf(BorderColor, SurfaceStrongColor))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Design Specifications",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = PrimaryTextColor
                    )

                    SpecRow(label = "Category", value = skin.category.displayName)
                    SpecRow(label = "Visual Effect", value = skin.style.effect.displayName)
                    SpecRow(label = "Background Type", value = skin.style.backgroundType.displayName)
                    SpecRow(label = "Preset Palette", value = skin.style.gradientPresetName)
                    SpecRow(label = "Contactless Symbol", value = if (skin.style.showContactless) "Enabled" else "Hidden")
                    SpecRow(label = "EMV Chip Visual", value = if (skin.style.showChip) "Simulated" else "Hidden")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Disclaimer banner
            Text(
                text = "Note: WalletSkins designs custom visual passes and card art. It does not access or modify real banking credentials or financial transactions.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                ),
                color = MutedTextColor
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = SecondaryTextColor
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = PrimaryTextColor
        )
    }
}
