package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

// Both are variable fonts; weight axis applies on API 26+, older devices render the default weight.
@OptIn(ExperimentalTextApi::class)
private fun variableFamily(res: Int) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium).map {
        Font(res, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    }
)

// Display face. Goga is proprietary; Inter Tight is the documented substitute.
val DisplayFontFamily = variableFamily(R.font.inter_tight)

// UI and body face.
val InterFontFamily = variableFamily(R.font.inter)

private const val INTER_FEATURES = "cv11"

private fun display(size: Int, lineHeight: Float, tracking: Float, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = DisplayFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * lineHeight).sp,
    letterSpacing = tracking.em,
    color = PhosphorWhite
)

private fun ui(size: Int, lineHeight: Float, tracking: Float, weight: FontWeight, color: androidx.compose.ui.graphics.Color) = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * lineHeight).sp,
    letterSpacing = tracking.em,
    fontFeatureSettings = INTER_FEATURES,
    color = color
)

val AppTypography = Typography(
    displayLarge = display(42, 1.05f, -0.008f, FontWeight.Medium),
    headlineLarge = display(30, 1.2f, -0.012f),
    headlineMedium = display(24, 1.3f, -0.013f),
    titleLarge = display(20, 1.25f, -0.017f, FontWeight.Medium),
    titleMedium = display(18, 1.3f, -0.017f, FontWeight.Medium),
    bodyLarge = ui(16, 1.5f, -0.022f, FontWeight.Normal, Sage60),
    bodyMedium = ui(14, 1.43f, -0.026f, FontWeight.Normal, Sage60),
    bodySmall = ui(12, 1.33f, 0f, FontWeight.Normal, Sage40),
    labelLarge = ui(14, 1.43f, -0.026f, FontWeight.Medium, PhosphorWhite),
    labelMedium = ui(12, 1.33f, 0f, FontWeight.Medium, Sage60),
    // Eyebrow: uppercase at call sites, widely tracked
    labelSmall = ui(11, 1.33f, 0.05f, FontWeight.Medium, Moss70)
)
