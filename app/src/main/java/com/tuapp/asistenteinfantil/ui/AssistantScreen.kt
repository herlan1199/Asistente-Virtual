package com.tuapp.asistenteinfantil.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.asistenteinfantil.domain.AssistantState
import com.tuapp.asistenteinfantil.domain.LearningMode
import com.tuapp.asistenteinfantil.voice.Phase

private fun hint(phase: Phase): String = when (phase) {
    Phase.Starting -> "Preparándome…"
    Phase.WaitingWake -> "Di «Gary» para hablar conmigo"
    Phase.Listening -> "Te escucho…"
    Phase.Thinking -> "Estoy pensando…"
    Phase.Speaking -> "Toca mi carita para interrumpirme"
    Phase.Paused -> "Micrófono en pausa"
    Phase.NoPermission -> "El micrófono necesita permiso"
    Phase.Unavailable -> "El reconocimiento de voz no está disponible"
}

@Composable
fun AssistantScreen(
    state: AssistantState,
    phase: Phase,
    level: Float,
    heard: String,
    onParents: () -> Unit,
    onRequestMic: () -> Unit,
    onSend: (String) -> Unit,
    onMode: (LearningMode) -> Unit,
    onFaceTap: () -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0B1030), Color(0xFF1A1F4D))))) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("¡Hola! Soy Gary", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text(if (state.demoMode) "Modo sin conexión / demostración" else "Listo para aprender contigo", color = Color.White.copy(.65f), style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onParents) { Text("Adultos", color = Color.White.copy(.8f)) }
            }
            Box(Modifier.weight(0.9f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                GaryFace(phase, level, Modifier.fillMaxSize(), onFaceTap)
            }
            Text(hint(phase), color = Color.White.copy(.82f), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            state.messages.takeLast(2).forEach { message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromChild) Arrangement.End else Arrangement.Start) {
                    Surface(color = if (message.fromChild) Color(0xFF344A82) else Color(0xFF27315D), shape = RoundedCornerShape(16.dp), modifier = Modifier.widthIn(max = 300.dp)) {
                        Text(message.text, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
                    }
                }
            }
            if (phase == Phase.NoPermission) Button(onClick = onRequestMic, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Permitir micrófono") }
            if (heard.isNotBlank()) Text(heard, color = Color.White.copy(.55f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LearningMode.entries.forEach { mode ->
                    FilterChip(selected = state.selectedMode == mode, onClick = { onMode(mode) }, label = { Text(mode.label, fontSize = 11.sp) })
                }
            }
            if (state.error != null) Text(state.error, color = Color(0xFFFFC5C5), style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it.take(500) }, modifier = Modifier.weight(1f), placeholder = { Text("Escribe o habla con Gary") }, maxLines = 3, shape = RoundedCornerShape(24.dp))
                Spacer(Modifier.width(8.dp))
                Button(enabled = draft.isNotBlank() && !state.busy, onClick = { onSend(draft); draft = "" }, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)) { Text(if (state.busy) "…" else "Enviar") }
            }
            Text("Actividad de hoy: ${state.dailyCount}/${state.dailyLimit}", color = Color.White.copy(.45f), fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 5.dp))
        }
    }
}
