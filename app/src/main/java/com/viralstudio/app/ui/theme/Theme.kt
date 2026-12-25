package com.viralstudio.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VsBackground = Color(0xFF080911)
val VsCard = Color(0xFF121524)
val VsCardElevated = Color(0xFF1A1E33)
val VsBorder = Color(0xFF252A45)
val VsPurple = Color(0xFF8B5CF6)
val VsBlue = Color(0xFF3B82F6)
val VsCyan = Color(0xFF06B6D4)
val VsEmerald = Color(0xFF10B981)
val VsAmber = Color(0xFFF59E0B)
val VsTextPrimary = Color(0xFFF3F4F6)
val VsTextSecondary = Color(0xFF94A3B8)

private val ViralStudioDarkColors = darkColorScheme(
    primary = VsPurple,
    secondary = VsBlue,
    tertiary = VsCyan,
    background = VsBackground,
    surface = VsCard,
    surfaceVariant = VsCardElevated,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = VsTextPrimary,
    onSurface = VsTextPrimary,
    onSurfaceVariant = VsTextSecondary,
    outline = VsBorder
)

@Composable
fun ViralStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ViralStudioDarkColors,
        content = content
    )
}
