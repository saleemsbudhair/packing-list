package com.generator.packing.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF1B4F8A)
private val NavyContainer = Color(0xFFD6E4F7)
private val Ink = Color(0xFF142033)

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = Color(0xFF0C2C52),
    background = Color(0xFFF4F7FB),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE1E8F2),
    onSurfaceVariant = Color(0xFF3E4E63),
    outline = Color(0xFF6E7C90),
    outlineVariant = Color(0xFFC5D0DE),
    error = Color(0xFFB42318)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C8F2),
    onPrimary = Color(0xFF08284A),
    primaryContainer = Color(0xFF1B4F8A),
    onPrimaryContainer = Color(0xFFD6E4F7),
    background = Color(0xFF10151C),
    onBackground = Color(0xFFE6EEF8),
    surface = Color(0xFF1A222C),
    onSurface = Color(0xFFE6EEF8),
    surfaceVariant = Color(0xFF2A3544),
    onSurfaceVariant = Color(0xFFC5D0DE),
    outline = Color(0xFF8B9BB0),
    outlineVariant = Color(0xFF3E4E63),
    error = Color(0xFFFFB4AB)
)

@Composable
fun PackingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
