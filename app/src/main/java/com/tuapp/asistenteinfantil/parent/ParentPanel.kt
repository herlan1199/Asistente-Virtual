package com.tuapp.asistenteinfantil.parent

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun ParentPanel(pinManager: PinManager, micEnabled: Boolean, count: Int, onMicChange: (Boolean) -> Unit, onClear: () -> Unit, onAiSettings: () -> Unit, onClose: () -> Unit) {
    var pin by remember { mutableStateOf("") }; var unlocked by remember { mutableStateOf(false) }; var newPin by remember { mutableStateOf("") }; var message by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Panel para adultos", style = MaterialTheme.typography.headlineMedium)
        if (!unlocked) {
            Text(if (pinManager.hasPin()) "Introduce tu PIN" else "Crea un PIN de 4 a 8 dígitos")
            OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(8) }, label = { Text("PIN") })
            Button(onClick = { if (pinManager.hasPin()) { unlocked = pinManager.verify(pin); message = if (unlocked) "" else "PIN incorrecto" } else { if (pin.length in 4..8) { pinManager.setPin(pin); unlocked = true } else message = "Usa entre 4 y 8 dígitos" } }) { Text("Continuar") }
            Text(message, color = MaterialTheme.colorScheme.error)
        } else {
            Text("Mensajes guardados hoy: $count")
            Row { Text("Micrófono permitido", Modifier.weight(1f)); Switch(checked = micEnabled, onCheckedChange = onMicChange) }
            Text("El historial permanece únicamente en este dispositivo.")
            Button(onClick = onAiSettings, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("🤖 Configurar inteligencia artificial") }
            Button(onClick = onClear) { Text("Borrar todo el historial") }
        }
        OutlinedButton(onClick = onClose) { Text("Volver") }
    }
}
