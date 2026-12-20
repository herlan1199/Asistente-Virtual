package com.tuapp.asistenteinfantil.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.tuapp.asistenteinfantil.voice.Phase

private fun hint(phase: Phase): String = when (phase) {
    Phase.Starting -> ""
    Phase.WaitingWake -> "Di “Gary” para hablar conmigo"
    Phase.Listening -> "Te escucho…"
    Phase.Thinking -> "Pensando…"
    Phase.Speaking -> ""
    Phase.Paused -> "Micrófono desactivado"
    Phase.NoPermission -> "Necesito permiso para usar el micrófono"
    Phase.Unavailable -> "Este teléfono no tiene reconocimiento de voz"
}

@Composable
fun AssistantScreen(
    phase: Phase,
    level: Float,
    heard: String,
    onParents: () -> Unit,
    onRequestMic: () -> Unit,
) {
    // Fondo oscuro: iconos claros en la barra de estado mientras se ve la carita.
    val view = LocalView.current
    val activity = LocalContext.current as? Activity
    DisposableEffect(activity) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevStatus = controller?.isAppearanceLightStatusBars
        val prevNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            prevStatus?.let { controller?.isAppearanceLightStatusBars = it }
            prevNav?.let { controller?.isAppearanceLightNavigationBars = it }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1030), Color(0xFF1A1F4D))))
            .systemBarsPadding()
    ) {
        GaryFace(phase, level, Modifier.fillMaxSize())

        TextButton(onClick = onParents, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
            Text("Adultos", color = Color.White.copy(alpha = 0.35f))
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (phase == Phase.NoPermission) {
                Button(onClick = onRequestMic) { Text("Permitir micrófono") }
            }
            val message = hint(phase)
            if (message.isNotEmpty()) {
                Text(message, color = Color.White.copy(alpha = 0.6f), fontSize = 16.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
            }
            if (heard.isNotBlank() && phase != Phase.NoPermission && phase != Phase.Unavailable) {
                Text(heard, color = Color.White.copy(alpha = 0.3f), fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}
