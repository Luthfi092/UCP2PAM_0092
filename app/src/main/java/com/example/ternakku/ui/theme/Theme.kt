package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Aplikasi selalu memakai tema gelap (dominan hitam)
private val TernakColorScheme = darkColorScheme(
    primary = Emerald,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Amber,
    onSecondary = Night,
    tertiary = Coral,
    background = Night,
    onBackground = Snow,
    surface = Night,
    onSurface = Snow,
    surfaceVariant = Graphite,
    onSurfaceVariant = Ash,
    surfaceContainerLowest = Night,
    surfaceContainerLow = Charcoal,
    surfaceContainer = Charcoal,
    surfaceContainerHigh = Graphite,
    surfaceContainerHighest = Graphite,
    outline = Smoke,
    outlineVariant = Smoke,
    error = Coral,
    onError = Night
)

@Composable
fun TernakKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TernakColorScheme,
        typography = Typography,
        content = content
    )
}
