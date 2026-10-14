package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SmallRadius = 10.dp
val MediumRadius = 14.dp
val LargeRadius = 18.dp
val CardRadius = 22.dp
val HeroCardRadius = 26.dp
val PillRadius = 999.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(SmallRadius),
    small = RoundedCornerShape(SmallRadius),
    medium = RoundedCornerShape(MediumRadius),
    large = RoundedCornerShape(LargeRadius),
    extraLarge = RoundedCornerShape(HeroCardRadius)
)
