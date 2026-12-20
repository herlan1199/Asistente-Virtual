package com.tuapp.asistenteinfantil.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GaryColors = darkColorScheme(
    primary = Color(0xFF79D9F2), secondary = Color(0xFFB7A1FF), background = Color(0xFF0B1030),
    surface = Color(0xFF171D3D), onPrimary = Color(0xFF07111B), onBackground = Color(0xFFF4F5FF), onSurface = Color(0xFFF4F5FF)
)

@Composable
fun AsistenteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GaryColors, content = content)
}
