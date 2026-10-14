package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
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
import com.example.data.model.MockData
import com.example.data.model.SkinEffect
import com.example.ui.theme.*

enum class EditorTab(val label: String) {
    BACKGROUND("Background"),
    COLORS("Colors"),
    EFFECTS("Effects"),
    TEXT("Text"),
    LAYOUT("Layout")
}

@Composable
fun EditorToolbar(
    selectedTab: EditorTab,
    onTabSelected: (EditorTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EditorTab.values().forEach { tab ->
            val isSelected = tab == selectedTab
            val backgroundColor = if (isSelected) SurfaceStrongColor else SurfaceElevatedColor
            val borderColor = if (isSelected) PrimaryPurpleBright else BorderColor
            val textColor = if (isSelected) PureWhite else SecondaryTextColor

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(PillRadius))
                    .clickable { onTabSelected(tab) },
                shape = RoundedCornerShape(PillRadius),
                color = backgroundColor,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(borderColor, borderColor))
                )
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun ColorPalettePicker(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    colors: List<Color> = MockData.colorPalettePresets,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(colors) { color ->
            val isSelected = color == selectedColor
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) PureWhite else BorderColor,
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(color) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected Color",
                        tint = if (color == PureWhite) BackgroundColor else PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GradientPresetPicker(
    selectedPresetName: String,
    onPresetSelected: (String, List<Color>) -> Unit,
    presets: List<Pair<String, List<Color>>> = MockData.gradientPresets,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(presets) { (name, colors) ->
            val isSelected = name == selectedPresetName
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(MediumRadius))
                    .clickable { onPresetSelected(name, colors) }
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 44.dp)
                        .clip(RoundedCornerShape(MediumRadius))
                        .background(Brush.linearGradient(colors))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) PureWhite else BorderColor,
                            shape = RoundedCornerShape(MediumRadius)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected Gradient",
                            tint = PureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 11.sp
                    ),
                    color = if (isSelected) PrimaryPurpleBright else SecondaryTextColor
                )
            }
        }
    }
}

@Composable
fun EffectSelector(
    selectedEffect: SkinEffect,
    onEffectSelected: (SkinEffect) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(SkinEffect.values()) { effect ->
            val isSelected = effect == selectedEffect
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(MediumRadius))
                    .clickable { onEffectSelected(effect) },
                shape = RoundedCornerShape(MediumRadius),
                color = if (isSelected) SurfaceStrongColor else SurfaceElevatedColor,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        if (isSelected) listOf(PrimaryPurpleBright, ElectricBlue) else listOf(BorderColor, BorderColor)
                    )
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PrimaryPurpleBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = effect.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = if (isSelected) PureWhite else SecondaryTextColor
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveSkinBottomSheet(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var skinName by remember { mutableStateOf(initialName) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevatedColor,
        scrimColor = Color.Black.copy(alpha = 0.7f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = BorderColor)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Name your skin",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = PrimaryTextColor
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = SecondaryTextColor
                    )
                }
            }

            Text(
                text = "Give your custom digital pass skin a recognizable title. It will be saved into Your Creations.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = SecondaryTextColor
            )

            OutlinedTextField(
                value = skinName,
                onValueChange = { skinName = it },
                label = { Text("Skin Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("skin_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PrimaryTextColor,
                    unfocusedTextColor = PrimaryTextColor,
                    focusedBorderColor = PrimaryPurpleBright,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = SurfaceStrongColor,
                    unfocusedContainerColor = SurfaceStrongColor,
                    focusedLabelColor = PrimaryPurpleBright,
                    unfocusedLabelColor = SecondaryTextColor
                ),
                shape = RoundedCornerShape(MediumRadius)
            )

            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                text = "Save Skin",
                onClick = {
                    if (skinName.isNotBlank()) {
                        onSave(skinName.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_skin_confirm_button"
            )
        }
    }
}
