package com.code.productshop.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand royal purple -> vibrant violet palette
val RoyalIndigo = Color(0xFF3A0CA3)
val RoyalPurple = Color(0xFF5616D6)
val ElectricViolet = Color(0xFF7B2FF7)
val SoftViolet = Color(0xFFA78BFA)
val BrandGold = Color(0xFFFFD53D)
val StarGold = Color(0xFFF5B400)

// Light surfaces & accents
val LavenderBackgroundTop = Color(0xFFF2EDFF)
val LavenderBackgroundMid = Color(0xFFF8F6FF)
val LavenderBackgroundBottom = Color(0xFFFFFFFF)
val LavenderContainer = Color(0xFFECE6FF)
val LavenderContainerDeep = Color(0xFFDFD4FF)
val LavenderBorder = Color(0xFFDAD0F8)
val DeepIndigoText = Color(0xFF1A103D)
val MutedPurpleText = Color(0xFF5D5478)
val PriceIndigo = Color(0xFF4312B8)

// Dark surfaces & accents
val DarkSurfaceTop = Color(0xFF161028)
val DarkSurfaceMid = Color(0xFF120D21)
val DarkSurfaceBottom = Color(0xFF0E0A1A)
val DarkCardSurface = Color(0xFF211A38)
val DarkContainer = Color(0xFF2D2250)
val DarkContainerDeep = Color(0xFF3A2C66)
val DarkBorder = Color(0xFF3F3366)
val DarkPrimary = Color(0xFFC4B5FD)
val DarkOnSurface = Color(0xFFF3F0FF)
val DarkMutedText = Color(0xFFB5AACF)

data class ProductShopGradients(
    val topBar: Brush,
    val primaryButton: Brush,
    val primaryButtonDisabled: Brush,
    val screenBackground: Brush,
    val imageBackdrop: Brush,
    val accentCard: Brush,
)

val LightProductShopGradients = ProductShopGradients(
    topBar = Brush.horizontalGradient(
        colors = listOf(RoyalIndigo, RoyalPurple, ElectricViolet),
    ),
    primaryButton = Brush.horizontalGradient(
        colors = listOf(RoyalPurple, ElectricViolet),
    ),
    primaryButtonDisabled = Brush.horizontalGradient(
        colors = listOf(
            RoyalPurple.copy(alpha = 0.45f),
            ElectricViolet.copy(alpha = 0.45f),
        ),
    ),
    screenBackground = Brush.verticalGradient(
        colors = listOf(
            LavenderBackgroundTop,
            LavenderBackgroundMid,
            LavenderBackgroundBottom,
        ),
    ),
    imageBackdrop = Brush.verticalGradient(
        colors = listOf(Color(0xFFF4EEFF), Color.White),
    ),
    accentCard = Brush.horizontalGradient(
        colors = listOf(LavenderContainer, LavenderContainerDeep),
    ),
)

val DarkProductShopGradients = ProductShopGradients(
    topBar = Brush.horizontalGradient(
        colors = listOf(Color(0xFF280875), RoyalIndigo, RoyalPurple),
    ),
    primaryButton = Brush.horizontalGradient(
        colors = listOf(RoyalPurple, ElectricViolet),
    ),
    primaryButtonDisabled = Brush.horizontalGradient(
        colors = listOf(
            RoyalPurple.copy(alpha = 0.4f),
            ElectricViolet.copy(alpha = 0.4f),
        ),
    ),
    screenBackground = Brush.verticalGradient(
        colors = listOf(
            DarkSurfaceTop,
            DarkSurfaceMid,
            DarkSurfaceBottom,
        ),
    ),
    imageBackdrop = Brush.verticalGradient(
        colors = listOf(Color(0xFFECE6FF), Color.White),
    ),
    accentCard = Brush.horizontalGradient(
        colors = listOf(DarkContainer, DarkContainerDeep),
    ),
)