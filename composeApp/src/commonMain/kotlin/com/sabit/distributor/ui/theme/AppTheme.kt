package com.sabit.distributor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2E5BFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE3FF),
    onPrimaryContainer = Color(0xFF001A6E),
    secondary = Color(0xFF5B6273),
    background = Color(0xFFFAFBFF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEEF1F8),
    onSurface = Color(0xFF1A1C1E),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB6C4FF),
    onPrimary = Color(0xFF002B85),
    primaryContainer = Color(0xFF1E40C2),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFFC3C7D6),
    background = Color(0xFF101216),
    surface = Color(0xFF181B20),
    surfaceVariant = Color(0xFF2A2D33),
    onSurface = Color(0xFFE3E2E6),
    error = Color(0xFFF2B8B5),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}