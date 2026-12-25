package com.prismlite.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PrismColors = darkColorScheme(
    primary = PrismPink,
    onPrimary = Color.White,
    secondary = PrismViolet,
    onSecondary = Color.White,
    background = PrismBg,
    onBackground = Color.White,
    surface = PrismSurface,
    onSurface = Color.White,
    surfaceVariant = PrismSurfaceVariant,
    onSurfaceVariant = PrismMuted,
    outline = PrismOutline
)

@Composable
fun PrismLiteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PrismColors,
        typography = PrismTypography,
        content = content
    )
}
