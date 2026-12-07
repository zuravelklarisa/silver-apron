package com.Towbive9.Kammel.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SilverApronColorScheme = darkColorScheme(
    primary = AppPalette.PrimaryAccent,
    onPrimary = AppPalette.OnAccent,
    primaryContainer = AppPalette.SurfaceAlt,
    onPrimaryContainer = AppPalette.TextPrimary,
    secondary = AppPalette.SecondaryAccent,
    onSecondary = AppPalette.OnAccent,
    secondaryContainer = AppPalette.Surface,
    onSecondaryContainer = AppPalette.TextSecondary,
    tertiary = AppPalette.SignalOk,
    onTertiary = AppPalette.OnAccent,
    background = AppPalette.BackgroundBase,
    onBackground = AppPalette.TextPrimary,
    surface = AppPalette.Surface,
    onSurface = AppPalette.TextPrimary,
    surfaceVariant = AppPalette.SurfaceAlt,
    onSurfaceVariant = AppPalette.TextSecondary,
    outline = AppPalette.TextTertiary,
    outlineVariant = AppPalette.GlassBorder,
    error = AppPalette.SignalDanger,
    onError = AppPalette.OnAccent,
    scrim = AppPalette.BackgroundDeep
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SilverApronColorScheme,
        typography = AppTypography,
        content = content
    )
}
