package com.tuapp.asistenteinfantil.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    Box(Modifier.fillMaxSize()) {
        // El fondo oscuro lo pone MainActivity; la carita ocupa toda la pantalla (también bajo la muesca).
        GaryFace(phase, level, Modifier.fillMaxSize())

        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            TextButton(onClick = onParents, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                Text("🔒 Adultos", color = Color.White.copy(alpha = 0.35f), fontSize = 13.sp)
            }

            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (phase == Phase.NoPermission) {
                    GaryButton("Permitir micrófono", onRequestMic, Modifier.padding(bottom = 12.dp))
                }
                Box(Modifier.heightIn(min = 28.dp), contentAlignment = Alignment.Center) {
                    Crossfade(targetState = hint(phase), animationSpec = tween(400), label = "hint") { message ->
                        if (message.isNotEmpty()) {
                            Text(message, color = Color.White.copy(alpha = 0.62f), fontSize = 16.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (heard.isNotBlank() && phase != Phase.NoPermission && phase != Phase.Unavailable) {
                    Text(
                        heard, color = Color.White.copy(alpha = 0.3f), fontSize = 13.sp, textAlign = TextAlign.Center,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}
