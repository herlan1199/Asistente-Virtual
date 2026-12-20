package com.tuapp.asistenteinfantil.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Paleta oscura de Gary. */
object GaryColors {
    val Bg = Color(0xFF070A18)
    val BgDeep = Color(0xFF141A44)
    val Surface = Color(0xFF111632)
    val SurfaceHigh = Color(0xFF1A2048)
    val Indigo = Color(0xFF7C8CFF)
    val Cyan = Color(0xFF5CF2E0)
    val Pink = Color(0xFFFF7FA8)
}

private val palette = darkColorScheme(
    primary = GaryColors.Indigo,
    onPrimary = Color(0xFF0B1030),
    primaryContainer = Color(0xFF2A3380),
    onPrimaryContainer = Color(0xFFE0E4FF),
    secondary = GaryColors.Cyan,
    onSecondary = Color(0xFF00201C),
    secondaryContainer = Color(0xFF0F3B3A),
    onSecondaryContainer = Color(0xFFBFFBF3),
    background = GaryColors.Bg,
    onBackground = Color(0xFFE8ECFF),
    surface = GaryColors.Surface,
    onSurface = Color(0xFFE8ECFF),
    surfaceVariant = GaryColors.SurfaceHigh,
    onSurfaceVariant = Color(0xFFA9B2D6),
    surfaceContainerLowest = Color(0xFF05070F),
    surfaceContainerLow = Color(0xFF0D122B),
    surfaceContainer = GaryColors.Surface,
    surfaceContainerHigh = GaryColors.SurfaceHigh,
    surfaceContainerHighest = Color(0xFF222A5A),
    outline = Color(0xFF3A4378),
    outlineVariant = Color(0xFF262E5E),
    error = Color(0xFFFF8A9B),
    onError = Color(0xFF3B0010),
)

private val shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

private val typography = Typography().let {
    it.copy(
        headlineMedium = it.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        titleLarge = it.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = it.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun AsistenteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = palette, typography = typography, shapes = shapes, content = content)
}
