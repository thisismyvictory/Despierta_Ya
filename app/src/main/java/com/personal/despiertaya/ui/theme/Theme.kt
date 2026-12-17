package com.personal.despiertaya.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun DespiertaYaTheme(
    accentColor: Color = AccentPalette.Default.color,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = AccentDarkText,
        secondary = MintGreen,
        onSecondary = AccentDarkText,
        error = CoralRed,
        onError = TextPrimary,
        background = MidnightBg,
        onBackground = TextPrimary,
        surface = CardSlate,
        onSurface = TextPrimary,
        surfaceVariant = SurfaceElevated,
        onSurfaceVariant = TextSecondary,
        outline = CardBorder
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DespiertaYaTypography,
        content = content
    )
}
