package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = GmailPrimary,
    onPrimary = GmailOnPrimary,
    primaryContainer = GmailPrimaryContainer,
    onPrimaryContainer = GmailOnPrimaryContainer,
    secondary = GmailSecondary,
    onSecondary = GmailOnSecondary,
    secondaryContainer = GmailSecondaryContainer,
    onSecondaryContainer = GmailOnSecondaryContainer,
    tertiary = GmailTertiary,
    onTertiary = GmailOnTertiary,
    tertiaryContainer = GmailTertiaryContainer,
    onTertiaryContainer = GmailOnTertiaryContainer,
    background = GmailBackground,
    onBackground = GmailInk,
    surface = GmailSurface,
    onSurface = GmailInk,
    surfaceVariant = GmailSurfaceVariant,
    onSurfaceVariant = GmailMuted,
    outline = GmailOutline,
    outlineVariant = GmailOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = GmailDarkPrimary,
    onPrimary = GmailDarkOnPrimary,
    primaryContainer = GmailDarkPrimaryContainer,
    onPrimaryContainer = GmailDarkOnPrimaryContainer,
    secondary = GmailDarkSecondary,
    onSecondary = GmailDarkOnSecondary,
    secondaryContainer = GmailDarkSecondaryContainer,
    onSecondaryContainer = GmailDarkOnSecondaryContainer,
    tertiary = GmailDarkTertiary,
    onTertiary = GmailDarkOnTertiary,
    tertiaryContainer = GmailDarkTertiaryContainer,
    onTertiaryContainer = GmailDarkOnTertiaryContainer,
    background = GmailDarkCanvas,
    onBackground = GmailDarkInk,
    surface = GmailDarkSurface,
    onSurface = GmailDarkInk,
    surfaceVariant = GmailDarkSurfaceVariant,
    onSurfaceVariant = GmailDarkMuted,
    outline = GmailDarkOutline,
    outlineVariant = GmailDarkOutline
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PharmacyCrmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
