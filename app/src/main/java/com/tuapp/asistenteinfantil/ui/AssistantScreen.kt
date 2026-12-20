package com.tuapp.asistenteinfantil.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.tuapp.asistenteinfantil.domain.AssistantState
import com.tuapp.asistenteinfantil.domain.ChatMessage

@Composable fun AssistantScreen(state: AssistantState, onMic: () -> Unit, onSend: (String) -> Unit, onParents: () -> Unit, onSpeak: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("¡Hola, exploradora!", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Tu compañera para aprender", color = MaterialTheme.colorScheme.secondary) }
            TextButton(onClick = onParents, modifier = Modifier.heightIn(min = 48.dp)) { Text("Adultos") }
        }
        if (state.demoMode) Text("Modo de prueba", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp), reverseLayout = false) {
            items(state.messages, key = { it.id }) { MessageBubble(it, onSpeak) }
            if (state.busy) item { Text("Estoy pensando…", Modifier.padding(12.dp)) }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(6.dp)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.weight(1f), placeholder = { Text("Escribe aquí…") }, maxLines = 2)
            Spacer(Modifier.width(8.dp)); Button(onClick = { onSend(text); text = "" }, enabled = text.isNotBlank() && !state.busy, modifier = Modifier.heightIn(min = 48.dp)) { Text("Enviar") }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onMic, enabled = state.microphoneEnabled && !state.busy, modifier = Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(22.dp)) { Text(if (state.listening) "Escuchando…" else "🎤  Hablar", fontSize = 21.sp) }
        if (!state.microphoneEnabled) Text("El micrófono está desactivado por un adulto.", modifier = Modifier.padding(8.dp))
    }
}

@Composable private fun MessageBubble(message: ChatMessage, onSpeak: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromChild) Arrangement.End else Arrangement.Start) {
        Surface(color = if (message.fromChild) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp), modifier = Modifier.padding(vertical = 5.dp).widthIn(max = 310.dp)) {
            Column(Modifier.padding(13.dp)) {
                Text(if (message.fromChild) "Tú" else "Asistente", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(message.text, fontSize = 16.sp)
                if (!message.fromChild) TextButton(onClick = { onSpeak(message.text) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Escuchar") }
            }
        }
    }
}
