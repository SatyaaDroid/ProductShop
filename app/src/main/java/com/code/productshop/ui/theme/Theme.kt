package com.code.productshop.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalProductShopGradients = staticCompositionLocalOf { LightProductShopGradients }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF220A63),
    primaryContainer = DarkContainerDeep,
    onPrimaryContainer = DarkOnSurface,
    secondary = SoftViolet,
    onSecondary = Color(0xFF1F0C52),
    secondaryContainer = DarkContainer,
    onSecondaryContainer = DarkOnSurface,
    tertiary = BrandGold,
    onTertiary = DeepIndigoText,
    background = DarkSurfaceMid,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceMid,
    onSurface = DarkOnSurface,
    surfaceContainerLow = DarkCardSurface,
    surfaceVariant = DarkContainer,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
)

private val LightColorScheme = lightColorScheme(
    primary = PriceIndigo,
    onPrimary = Color.White,
    primaryContainer = LavenderContainer,
    onPrimaryContainer = DeepIndigoText,
    secondary = RoyalPurple,
    onSecondary = Color.White,
    secondaryContainer = LavenderContainer,
    onSecondaryContainer = DeepIndigoText,
    tertiary = BrandGold,
    onTertiary = DeepIndigoText,
    background = LavenderBackgroundMid,
    onBackground = DeepIndigoText,
    surface = LavenderBackgroundMid,
    onSurface = DeepIndigoText,
    surfaceContainerLow = Color.White,
    surfaceVariant = LavenderContainer,
    onSurfaceVariant = MutedPurpleText,
    outline = LavenderBorder,
    outlineVariant = LavenderBorder,
)

@Composable
fun ProductShopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val gradients = if (darkTheme) DarkProductShopGradients else LightProductShopGradients

    CompositionLocalProvider(LocalProductShopGradients provides gradients) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}