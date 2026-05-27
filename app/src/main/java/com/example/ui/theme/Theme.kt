package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SkyAccentNeon,
    onPrimary = SkyMidnightNavy,
    primaryContainer = SkyRoyalBlue,
    onPrimaryContainer = Color.White,
    secondary = SlateSilverText,
    onSecondary = Color.White,
    tertiary = AlertWarningGold,
    onTertiary = SkyMidnightNavy,
    background = SkyMidnightNavy,
    onBackground = CloudWhite,
    surface = CardNavySurface,
    onSurface = CloudWhite,
    surfaceVariant = SkyDeepBlue,
    onSurfaceVariant = CloudWhite,
    outline = BorderSlateBlue
)

private val LightColorScheme = lightColorScheme(
    primary = SkyRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = SkyDeepBlue,
    onPrimaryContainer = CloudWhite,
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    tertiary = GoldTier,
    onTertiary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF0F172A),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to premium dark cabin mode
    dynamicColor: Boolean = false, // Force airline branding rather than dynamic system theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
