package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Skin
import com.example.data.model.UserSkin
import com.example.ui.theme.*

@Composable
fun SkinCard(
    skin: Skin,
    isFavorite: Boolean,
    onCardClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "skin_card"
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .clickable { onCardClick() },
        shape = RoundedCornerShape(CardRadius),
        colors = CardDefaults.cardColors(
            containerColor = GroundIron
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(
                colors = listOf(CircuitBorder, CarbonVeil)
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Realistic Compact Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                WalletCardPreview(
                    title = skin.name,
                    cardholderName = skin.defaultHolderName,
                    cardNumber = skin.defaultCardNumber,
                    expiryDate = skin.defaultExpiry,
                    style = skin.style,
                    cornerRadius = MediumRadius,
                    interactiveTilt = false,
                    watermarkText = "SKIN PREVIEW",
                    onClick = onCardClick
                )

                // Favorite Heart Button in top corner
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (isFavorite) LimePulse else PhosphorWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = skin.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = PhosphorWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = skin.creator,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp
                        ),
                        color = Sage40,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Category pill tag
                Surface(
                    shape = RoundedCornerShape(PillRadius),
                    color = CarbonVeil,
                    border = BorderStroke(1.dp, CircuitBorder)
                ) {
                    Text(
                        text = skin.category.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Moss70,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UserCreationCard(
    userSkin: UserSkin,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onTogglePublish: () -> Unit,
    onAddToWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPublished = userSkin.publishedSkinId != null
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .clickable { onClick() },
        shape = RoundedCornerShape(CardRadius),
        colors = CardDefaults.cardColors(containerColor = GroundIron),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(listOf(CircuitBorder, GroundIron))
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            WalletCardPreview(
                title = userSkin.name,
                cardholderName = userSkin.cardholderName,
                cardNumber = "•••• " + userSkin.lastDigits,
                style = userSkin.style,
                cornerRadius = MediumRadius,
                interactiveTilt = false,
                watermarkText = "YOUR PASS SKIN",
                onClick = onClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userSkin.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = PhosphorWhite
                    )
                    Text(
                        text = if (isPublished) "${userSkin.cardSubtitle} · Shared" else userSkin.cardSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Sage60
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onAddToWallet,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wallet,
                            contentDescription = "Add to Google Wallet",
                            tint = Sage60,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onTogglePublish,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isPublished) Icons.Default.Public else Icons.Default.PublicOff,
                            contentDescription = if (isPublished) "Remove from Explore" else "Share to Explore",
                            tint = if (isPublished) PhosphorWhite else Sage60,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Skin",
                            tint = Sage60,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Skin",
                            tint = ErrorColor.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkinGrid(
    skins: List<Skin>,
    favoriteIds: Set<String>,
    onSkinClick: (Skin) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    columns: Int = 2
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.testTag("skin_grid"),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(skins, key = { it.id }) { skin ->
            SkinCard(
                skin = skin,
                isFavorite = favoriteIds.contains(skin.id),
                onCardClick = { onSkinClick(skin) },
                onFavoriteToggle = { onFavoriteToggle(skin.id) }
            )
        }
    }
}
