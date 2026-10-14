package com.example.ui.screens.create

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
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
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.WalletSkinsViewModel

@Composable
fun CreateScreen(
    viewModel: WalletSkinsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val draftTitle by viewModel.draftTitle.collectAsState()
    val draftCardholder by viewModel.draftCardholder.collectAsState()
    val draftSubtitle by viewModel.draftSubtitle.collectAsState()
    val draftLastDigits by viewModel.draftLastDigits.collectAsState()
    val draftStyle by viewModel.draftStyle.collectAsState()
    val selectedTab by viewModel.selectedEditorTab.collectAsState()

    var showSaveSheet by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier
            .testTag("create_screen")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        testTag = "create_back_button"
                    )
                    Text(
                        text = "Create Skin",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = PrimaryTextColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionIconButton(
                        icon = Icons.Default.RestartAlt,
                        contentDescription = "Reset Draft",
                        onClick = { viewModel.resetEditorDraft() },
                        testTag = "create_reset_button"
                    )
                    PrimaryButton(
                        text = "Save",
                        onClick = { showSaveSheet = true },
                        height = 42.dp,
                        testTag = "create_save_top_button"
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
                .padding(bottom = 96.dp)
        ) {
            // Live Interactive Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                WalletCardPreview(
                    modifier = Modifier.fillMaxWidth(),
                    title = draftTitle.ifEmpty { "MY SKIN" },
                    cardholderName = draftCardholder.ifEmpty { "ALEX MORI" },
                    cardNumber = "•••• $draftLastDigits",
                    expiryDate = "12/29",
                    style = draftStyle,
                    cornerRadius = HeroCardRadius,
                    interactiveTilt = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Editor Tab Selector
            EditorToolbar(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.setEditorTab(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Active Tab Content Container
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(LargeRadius),
                color = SurfaceElevatedColor,
                border = BorderStroke(1.dp, Brush.verticalGradient(listOf(BorderColor, SurfaceColor)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    when (selectedTab) {
                        EditorTab.BACKGROUND -> {
                            BackgroundTabContent(
                                style = draftStyle,
                                onStyleChange = { viewModel.updateDraftStyle { it } }
                            )
                        }
                        EditorTab.COLORS -> {
                            ColorsTabContent(
                                style = draftStyle,
                                onSolidColorChange = { color ->
                                    viewModel.updateDraftStyle { current ->
                                        current.copy(
                                            solidColor = color,
                                            gradientColors = listOf(color, ElectricBlue)
                                        )
                                    }
                                }
                            )
                        }
                        EditorTab.EFFECTS -> {
                            EffectsTabContent(
                                selectedEffect = draftStyle.effect,
                                onEffectSelect = { effect ->
                                    viewModel.updateDraftStyle { it.copy(effect = effect) }
                                }
                            )
                        }
                        EditorTab.TEXT -> {
                            TextTabContent(
                                title = draftTitle,
                                cardholder = draftCardholder,
                                subtitle = draftSubtitle,
                                onTitleChange = { viewModel.setDraftTitle(it) },
                                onCardholderChange = { viewModel.setDraftCardholder(it) },
                                onSubtitleChange = { viewModel.setDraftSubtitle(it) }
                            )
                        }
                        EditorTab.LAYOUT -> {
                            LayoutTabContent(
                                style = draftStyle,
                                onToggleChip = {
                                    viewModel.updateDraftStyle { it.copy(showChip = !it.showChip) }
                                },
                                onToggleContactless = {
                                    viewModel.updateDraftStyle { it.copy(showContactless = !it.showContactless) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveSheet) {
        SaveSkinBottomSheet(
            initialName = draftTitle,
            onDismiss = { showSaveSheet = false },
            onSave = { name ->
                viewModel.saveCurrentDraft(name)
                showSaveSheet = false
                onBack()
            }
        )
    }
}

@Composable
private fun BackgroundTabContent(
    style: CardStyle,
    onStyleChange: (CardStyle) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Background Type",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = PrimaryTextColor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BackgroundType.values().forEach { type ->
                val isSelected = style.backgroundType == type
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(MediumRadius))
                        .clickable { onStyleChange(style.copy(backgroundType = type)) },
                    shape = RoundedCornerShape(MediumRadius),
                    color = if (isSelected) SurfaceStrongColor else SurfaceColor,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            if (isSelected) listOf(PrimaryPurpleBright, ElectricBlue) else listOf(BorderColor, BorderColor)
                        )
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type.displayName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (isSelected) PureWhite else SecondaryTextColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Gradient Presets",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = PrimaryTextColor
        )

        GradientPresetPicker(
            selectedPresetName = style.gradientPresetName,
            onPresetSelected = { name, colors ->
                onStyleChange(
                    style.copy(
                        backgroundType = BackgroundType.GRADIENT,
                        gradientPresetName = name,
                        gradientColors = colors,
                        solidColor = colors.firstOrNull() ?: PrimaryPurple
                    )
                )
            }
        )
    }
}

@Composable
private fun ColorsTabContent(
    style: CardStyle,
    onSolidColorChange: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Primary Accent Color",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = PrimaryTextColor
        )
        Text(
            text = "Select a key color to define the hue balance of your digital pass.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = SecondaryTextColor
        )

        ColorPalettePicker(
            selectedColor = style.solidColor,
            onColorSelected = onSolidColorChange
        )
    }
}

@Composable
private fun EffectsTabContent(
    selectedEffect: SkinEffect,
    onEffectSelect: (SkinEffect) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Surface Texture & Finish",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = PrimaryTextColor
        )
        Text(
            text = "Apply physical finishes like frosted glass, metallic sheen, glow, or aerospace grain.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = SecondaryTextColor
        )

        EffectSelector(
            selectedEffect = selectedEffect,
            onEffectSelected = onEffectSelect
        )
    }
}

@Composable
private fun TextTabContent(
    title: String,
    cardholder: String,
    subtitle: String,
    onTitleChange: (String) -> Unit,
    onCardholderChange: (String) -> Unit,
    onSubtitleChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Card Information",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = PrimaryTextColor
        )

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Skin / Pass Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = customTextFieldColors()
        )

        OutlinedTextField(
            value = cardholder,
            onValueChange = onCardholderChange,
            label = { Text("Cardholder Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = customTextFieldColors()
        )

        OutlinedTextField(
            value = subtitle,
            onValueChange = onSubtitleChange,
            label = { Text("Pass Category / Subtitle") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = customTextFieldColors()
        )
    }
}

@Composable
private fun LayoutTabContent(
    style: CardStyle,
    onToggleChip: () -> Unit,
    onToggleContactless: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Card Hardware Elements",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = PrimaryTextColor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "EMV Chip Visual",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = PrimaryTextColor
                )
                Text(
                    text = "Gold-plated circuit simulation",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = SecondaryTextColor
                )
            }
            Switch(
                checked = style.showChip,
                onCheckedChange = { onToggleChip() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = PrimaryPurple,
                    uncheckedThumbColor = SecondaryTextColor,
                    uncheckedTrackColor = SurfaceStrongColor
                )
            )
        }

        HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Contactless Waves",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = PrimaryTextColor
                )
                Text(
                    text = "NFC radio waves indicator",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = SecondaryTextColor
                )
            }
            Switch(
                checked = style.showContactless,
                onCheckedChange = { onToggleContactless() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = PrimaryPurple,
                    uncheckedThumbColor = SecondaryTextColor,
                    uncheckedTrackColor = SurfaceStrongColor
                )
            )
        }
    }
}

@Composable
private fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PrimaryTextColor,
    unfocusedTextColor = PrimaryTextColor,
    focusedBorderColor = PrimaryPurpleBright,
    unfocusedBorderColor = BorderColor,
    focusedContainerColor = SurfaceStrongColor,
    unfocusedContainerColor = SurfaceStrongColor,
    focusedLabelColor = PrimaryPurpleBright,
    unfocusedLabelColor = SecondaryTextColor
)
