package com.example.ui.screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Skin
import com.example.data.model.SkinCategory
import com.example.ui.components.CategoryChip
import com.example.ui.components.SkinCard
import com.example.ui.theme.BackgroundColor
import com.example.ui.theme.PrimaryTextColor
import com.example.ui.theme.SecondaryTextColor
import com.example.ui.viewmodel.WalletSkinsViewModel

@Composable
fun ExploreScreen(
    viewModel: WalletSkinsViewModel,
    onNavigateToDetail: (Skin) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredSkins by viewModel.filteredExploreSkins.collectAsState()
    val selectedCategory by viewModel.selectedExploreCategory.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .testTag("explore_screen")
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Explore",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = (-0.3).sp
                ),
                color = PrimaryTextColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Find a look worth keeping.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = SecondaryTextColor
            )
        }

        // Horizontal Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkinCategory.values().forEach { category ->
                CategoryChip(
                    label = category.displayName,
                    isSelected = category == selectedCategory,
                    onClick = { viewModel.setExploreCategory(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2-Column Responsive Card Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .testTag("explore_skin_grid"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredSkins, key = { it.id }) { skin ->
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
