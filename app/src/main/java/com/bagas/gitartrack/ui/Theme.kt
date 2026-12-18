package com.bagas.gitartrack.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Orange = Color(0xFFF59E0B)
val BgBlack = Color(0xFF121212)
val Surface1 = Color(0xFF1E1E1E)
val Surface2 = Color(0xFF2C2C2C)
val MutedText = Color(0xFFA3A3A3)
val GtGreen = Color(0xFF22C55E)
val GtRed = Color(0xFFEF4444)

private val GtColors = darkColorScheme(
    primary = Orange,
    onPrimary = Color.Black,
    secondary = Orange,
    onSecondary = Color.Black,
    background = BgBlack,
    onBackground = Color.White,
    surface = Surface1,
    onSurface = Color.White,
    surfaceVariant = Surface2,
    onSurfaceVariant = MutedText,
    error = GtRed,
    outline = Color(0xFF555555)
)

@Composable
fun GitarTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GtColors, content = content)
}
