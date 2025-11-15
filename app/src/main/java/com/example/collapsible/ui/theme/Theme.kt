package com.example.collapsible.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Palette.Primary,
    onPrimary = Palette.OnSurfaceAlt,
    background = Palette.Background,
    surface = Palette.Surface,
    surfaceVariant = Palette.Surface50,
    onSurface = Palette.OnSurface,
    onSurfaceVariant = Palette.OnSurfaceVar,
    outline = Palette.Outline,
    outlineVariant = Palette.OutlineVariant,
    secondary = Palette.Blue,
    onSecondary = Palette.OnSurfaceAlt,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, typography = Typography, content = content)
}
