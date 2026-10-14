package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*

/**
 * Hero Card Preview Component for WalletSkins.
 * Accurately mimics standard ID-1 card dimensions (approx 1.586:1 aspect ratio),
 * with realistic metallic/glass overlays, EMV chip, contactless NFC wave rendering,
 * and interactive 3D tilt effects.
 */
@Composable
fun WalletCardPreview(
    modifier: Modifier = Modifier,
    title: String = "MIDNIGHT AURORA",
    cardholderName: String = "ALEX MORI",
    cardNumber: String = "•••• 4281",
    expiryDate: String = "12/29",
    style: CardStyle = CardStyle(),
    cornerRadius: Dp = HeroCardRadius,
    interactiveTilt: Boolean = true,
    showDetailedBadges: Boolean = true,
    watermarkText: String = "WALLET DESIGN PREVIEW",
    onClick: (() -> Unit)? = null
) {
    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f) }
    var isPressed by remember { mutableStateOf(false) }

    val animatedRotX by animateFloatAsState(
        targetValue = rotationX,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "rotX"
    )
    val animatedRotY by animateFloatAsState(
        targetValue = rotationY,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "rotY"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "scale"
    )

    // Construct background brush based on style
    val backgroundBrush = remember(style) {
        when (style.backgroundType) {
            BackgroundType.SOLID -> Brush.linearGradient(
                colors = listOf(style.solidColor, style.solidColor)
            )
            BackgroundType.GRADIENT -> Brush.linearGradient(
                colors = if (style.gradientColors.size > 1) style.gradientColors else listOf(style.solidColor, ElectricBlue),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
            BackgroundType.IMAGE -> Brush.radialGradient(
                colors = listOf(
                    style.gradientColors.firstOrNull() ?: PrimaryPurpleBright,
                    Color(0xFF0F172A),
                    BackgroundColor
                )
            )
        }
    }

    // Outer Glow wrapper if Glow effect enabled
    val glowColor = style.gradientColors.firstOrNull() ?: PrimaryPurple
    val glowModifier = if (style.effect == SkinEffect.GLOW) {
        Modifier.drawBehind {
            drawRoundRect(
                color = glowColor.copy(alpha = 0.35f),
                cornerRadius = CornerRadius(cornerRadius.toPx() + 10f, cornerRadius.toPx() + 10f),
                size = Size(size.width + 16f, size.height + 16f),
                topLeft = Offset(-8f, -8f)
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .testTag("wallet_card_preview")
            .then(glowModifier)
            .graphicsLayer {
                this.rotationX = animatedRotX
                this.rotationY = animatedRotY
                this.scaleX = animatedScale
                this.scaleY = animatedScale
                this.cameraDistance = 16f * density
            }
            .pointerInput(interactiveTilt) {
                if (!interactiveTilt) return@pointerInput
                detectDragGestures(
                    onDragStart = { isPressed = true },
                    onDragEnd = {
                        rotationX = 0f
                        rotationY = 0f
                        isPressed = false
                    },
                    onDragCancel = {
                        rotationX = 0f
                        rotationY = 0f
                        isPressed = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        // Subtle tilt clamped to max 12 degrees
                        rotationY = (rotationY + dragAmount.x * 0.12f).coerceIn(-12f, 12f)
                        rotationX = (rotationX - dragAmount.y * 0.12f).coerceIn(-10f, 10f)
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick?.invoke() }
                )
            }
            .aspectRatio(1.586f)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x66FFFFFF),
                        Color(0x1AFFFFFF),
                        Color(0x334F8CFF),
                        Color(0x15FFFFFF)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        // Effect Overlay Layer
        EffectOverlayLayer(effect = style.effect)

        // Specular Diagonal Light Reflection Sheen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sheenBrush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                start = Offset(-size.width * 0.3f, -size.height * 0.3f),
                end = Offset(size.width * 0.85f, size.height * 0.85f)
            )
            drawRect(brush = sheenBrush)
        }

        // Inner Card Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP ROW: Logo & Contactless / Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand / Pass Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GeometricCardBadge(color = style.gradientColors.firstOrNull() ?: PrimaryPurple)
                    Column {
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 13.sp
                            ),
                            color = PureWhite
                        )
                        Text(
                            text = "DIGITAL PASS SKIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            ),
                            color = PureWhite.copy(alpha = 0.7f)
                        )
                    }
                }

                // Contactless Symbol
                if (style.showContactless) {
                    ContactlessIcon(modifier = Modifier.size(24.dp))
                }
            }

            // MIDDLE ROW: EMV Chip & Geometric Pattern
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (style.showChip) {
                    EmvChipVisual(modifier = Modifier.size(width = 44.dp, height = 34.dp))
                } else {
                    Spacer(modifier = Modifier.size(1.dp))
                }

                // Subtle watermark indicator (emphasizing non-financial digital pass mockup)
                Surface(
                    shape = RoundedCornerShape(PillRadius),
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = watermarkText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        ),
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
            }

            // BOTTOM ROW: Masked Number, Cardholder Name & Expiry
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Masked Number (fictitious sample format)
                Text(
                    text = cardNumber,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp,
                        fontSize = 17.sp
                    ),
                    color = PureWhite
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "CARDHOLDER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = PureWhite.copy(alpha = 0.65f)
                        )
                        Text(
                            text = cardholderName.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = PureWhite
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "EXPIRES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = PureWhite.copy(alpha = 0.65f)
                        )
                        Text(
                            text = expiryDate,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws realistic textures according to the selected effect.
 */
@Composable
private fun EffectOverlayLayer(effect: SkinEffect) {
    when (effect) {
        SkinEffect.NONE -> {}
        SkinEffect.BLUR -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.08f))
            )
        }
        SkinEffect.GLASS -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.03f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    )
            )
        }
        SkinEffect.GRAIN, SkinEffect.NOISE -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 14f
                val dotSize = 1.2f
                var x = 0f
                while (x < size.width) {
                    var y = 0f
                    while (y < size.height) {
                        if (((x + y * 3) % 29).toInt() < 12) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.06f),
                                radius = dotSize,
                                center = Offset(x, y)
                            )
                        }
                        y += step
                    }
                    x += step
                }
            }
        }
        SkinEffect.METALLIC -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Fine diagonal luster lines
                val strokeW = 1f
                for (offsetVal in 0..(size.width + size.height).toInt() step 12) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.05f),
                        start = Offset(offsetVal.toFloat(), 0f),
                        end = Offset(0f, offsetVal.toFloat()),
                        strokeWidth = strokeW
                    )
                }
            }
        }
        SkinEffect.GLOW -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = Offset.Zero,
                            radius = 400f
                        )
                    )
            )
        }
    }
}

/**
 * Realistic Gold/Silver EMV Chip Visual
 */
@Composable
fun EmvChipVisual(
    modifier: Modifier = Modifier,
    isSilver: Boolean = false
) {
    val baseGold1 = if (isSilver) Color(0xFFD6DBE4) else Color(0xFFFFE082)
    val baseGold2 = if (isSilver) Color(0xFF9EABB8) else Color(0xFFFFB300)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(baseGold1, baseGold2, baseGold1)
                )
            )
            .border(0.7.dp, Color(0x66000000), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 1.2f)
            val lineColor = Color(0x77000000)

            // Center rect
            val midW = size.width * 0.44f
            val midH = size.height * 0.55f
            val left = (size.width - midW) / 2
            val top = (size.height - midH) / 2

            drawRoundRect(
                color = lineColor,
                topLeft = Offset(left, top),
                size = Size(midW, midH),
                cornerRadius = CornerRadius(3f, 3f),
                style = stroke
            )

            // Horizontal connection lines
            drawLine(lineColor, Offset(0f, size.height * 0.35f), Offset(left, size.height * 0.35f), strokeWidth = 1.2f)
            drawLine(lineColor, Offset(0f, size.height * 0.65f), Offset(left, size.height * 0.65f), strokeWidth = 1.2f)
            drawLine(lineColor, Offset(left + midW, size.height * 0.35f), Offset(size.width, size.height * 0.35f), strokeWidth = 1.2f)
            drawLine(lineColor, Offset(left + midW, size.height * 0.65f), Offset(size.width, size.height * 0.65f), strokeWidth = 1.2f)

            // Vertical center line
            drawLine(lineColor, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, top), strokeWidth = 1.2f)
            drawLine(lineColor, Offset(size.width * 0.5f, top + midH), Offset(size.width * 0.5f, size.height), strokeWidth = 1.2f)
        }
    }
}

/**
 * NFC Contactless Waves
 */
@Composable
fun ContactlessIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val waveColor = Color.White.copy(alpha = 0.9f)
        val radii = listOf(size.width * 0.28f, size.width * 0.46f, size.width * 0.64f, size.width * 0.82f)

        for (r in radii) {
            drawArc(
                color = waveColor,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(-r * 0.5f, size.height * 0.5f - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = strokeWidth)
            )
        }
    }
}

/**
 * Geometric Card Badge / Brand Mark
 */
@Composable
fun GeometricCardBadge(
    modifier: Modifier = Modifier,
    color: Color = PrimaryPurple
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "WalletSkins Badge",
            tint = PureWhite,
            modifier = Modifier.size(14.dp)
        )
    }
}
