package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Only two radii define the geometry: 8 (cards, inputs) and 12 (buttons). Pills for CTAs/tags only.
val SmallRadius = 8.dp
val MediumRadius = 12.dp
val LargeRadius = 12.dp
val CardRadius = 8.dp
val HeroCardRadius = 12.dp
val PillRadius = 999.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(SmallRadius),
    small = RoundedCornerShape(SmallRadius),
    medium = RoundedCornerShape(CardRadius),
    large = RoundedCornerShape(MediumRadius),
    extraLarge = RoundedCornerShape(MediumRadius)
)
