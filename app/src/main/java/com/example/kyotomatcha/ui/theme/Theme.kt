package com.example.kyotomatcha.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MatchaGreen,
    onPrimary = White,
    primaryContainer = CardBackground,
    onPrimaryContainer = PrimaryDarkGreen,
    secondary = PrimaryDarkGreen,
    onSecondary = White,
    background = BackgroundCream,
    onBackground = PrimaryDarkGreen,
    surface = White,
    onSurface = PrimaryDarkGreen,
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextMuted
)

@Composable
fun KyotoMatchaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
