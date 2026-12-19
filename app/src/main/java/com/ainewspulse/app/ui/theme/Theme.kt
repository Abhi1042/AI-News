package com.ainewspulse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GoogleBlue = Color(0xFF1A73E8)
val GoogleBlueContainer = Color(0xFFE8F0FE)
val GoogleBlueInk = Color(0xFF1967D2)
val GoogleInk = Color(0xFF202124)
val GoogleMutedInk = Color(0xFF5F6368)
val GoogleDivider = Color(0xFFE0E2E7)
val GoogleSurfaceAlt = Color(0xFFF1F3F4)
val GoogleRed = Color(0xFFEA4335)
val GoogleYellow = Color(0xFFFBBC04)
val GoogleGreen = Color(0xFF34A853)
val RedditOrange = Color(0xFFFF4500)
val XBlack = Color(0xFF111111)

private val GoogleNewsLightColors = lightColorScheme(
    primary = GoogleBlue,
    onPrimary = Color.White,
    primaryContainer = GoogleBlueContainer,
    onPrimaryContainer = GoogleBlueInk,
    secondary = GoogleInk,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = GoogleInk,
    surface = Color.White,
    onSurface = GoogleInk,
    surfaceVariant = GoogleSurfaceAlt,
    onSurfaceVariant = GoogleMutedInk,
    outline = GoogleDivider,
    outlineVariant = GoogleDivider
)

@Composable
fun AINewsPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GoogleNewsLightColors,
        content = content
    )
}
