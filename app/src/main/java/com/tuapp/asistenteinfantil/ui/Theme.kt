package com.tuapp.asistenteinfantil.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val palette = lightColorScheme(primary = Color(0xFF5267C8), secondary = Color(0xFF38A99B), background = Color(0xFFFFF9F0), surface = Color.White, onPrimary = Color.White, onBackground = Color(0xFF243047), onSurface = Color(0xFF243047))
@Composable fun AsistenteTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = palette, typography = Typography(), content = content) }
