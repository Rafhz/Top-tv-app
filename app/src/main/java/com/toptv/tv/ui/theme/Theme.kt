package com.toptv.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgTop = Color(0xFF0B101C)
val BgBottom = Color(0xFF070A11)
val Surface = Color(0xFF111723)
val SurfaceHigh = Color(0xFF1A2130)
val Accent = Color(0xFFE11D48)
val Gold = Color(0xFFF5B301)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF5B6779)

private val TopTvColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    background = BgBottom,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = TextSecondary,
)

@Composable
fun TopTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TopTvColors, content = content)
}
