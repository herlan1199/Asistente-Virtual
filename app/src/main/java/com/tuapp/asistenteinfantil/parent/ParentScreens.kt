package com.tuapp.asistenteinfantil.parent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tuapp.asistenteinfantil.data.ai.AiProviderConfig
import com.tuapp.asistenteinfantil.domain.AssistantState
import kotlinx.coroutines.launch

@Composable
fun ParentPanel(
    pin: PinManager, state: AssistantState, count: Int,
    onMic: (Boolean) -> Unit, onClear: () -> Unit, onAi: () -> Unit,
    onDailyLimit: (Int) -> Unit, onAge: (Int) -> Unit, onMemory: (Boolean) -> Unit, onQuietHours: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val gateA = remember { (17..39).random() }
    val gateB = remember { (12..28).random() }
    var gateInput by remember { mutableStateOf("") }
    var gatePassed by remember { mutableStateOf(pin.hasPin()) }
    var showHistory by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Panel para adultos", style = MaterialTheme.typography.headlineMedium)
        if (!unlocked) {
            if (!gatePassed) {
                Text("Verificación para adultos")
                Text("Resuelve esta operación para continuar: $gateA + $gateB")
                OutlinedTextField(gateInput, { gateInput = it.filter(Char::isDigit).take(3) }, label = { Text("Resultado") })
                Button(onClick = { gatePassed = gateInput.toIntOrNull() == gateA + gateB; error = if (gatePassed) "" else "Resultado incorrecto." }) { Text("Verificar") }
            } else {
                Text(if (pin.hasPin()) "Introduce tu PIN" else "Crea un PIN de 4 a 8 dígitos. Este PIN protege el panel parental.")
                OutlinedTextField(entered, { entered = it.filter(Char::isDigit).take(8) }, label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation())
                Button(onClick = { unlocked = pin.verify(entered); error = if (unlocked) "" else "PIN no válido." }) { Text("Continuar") }
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        } else {
            Text("Interacciones de hoy: $count", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Micrófono activado"); Switch(checked = state.microphoneEnabled, onCheckedChange = onMic) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Memoria de conversación"); Switch(checked = state.memoryEnabled, onCheckedChange = onMemory) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Horario de descanso 20:00–07:00"); Switch(checked = state.quietHoursEnabled, onCheckedChange = onQuietHours) }
            Text("La memoria solo usa mensajes recientes como contexto cuando está activada. El historial local permanece hasta que lo borres.", style = MaterialTheme.typography.bodySmall)
            Text("Edad aproximada: ${state.childAge} años")
            Slider(value = state.childAge.toFloat(), onValueChange = { onAge(it.toInt()) }, valueRange = 4f..16f, steps = 11)
            Text("Límite diario: ${state.dailyLimit} interacciones")
            Slider(value = state.dailyLimit.toFloat(), onValueChange = { onDailyLimit(it.toInt()) }, valueRange = 5f..120f, steps = 22)
            Button(onClick = onAi, modifier = Modifier.fillMaxWidth()) { Text("Configurar proveedor de IA") }
            OutlinedButton(onClick = { showHistory = !showHistory }, modifier = Modifier.fillMaxWidth()) { Text(if (showHistory) "Ocultar historial" else "Revisar historial") }
            if (showHistory) {
                state.messages.takeLast(40).forEach { msg ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                        Column(Modifier.fillMaxWidth().padding(10.dp)) {
                            Text(if (msg.fromChild) "Niño" else "Gary", style = MaterialTheme.typography.labelSmall)
                            Text(msg.text)
                        }
                    }
                }
            }
            OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) { Text("Borrar todo el historial") }
            Text("Privacidad: el reconocimiento de voz depende del servicio de Android y la IA configurada puede enviar el texto a un proveedor externo. Supervisa su uso.", style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = onClose) { Text("Volver a Gary") }
    }
}

@Composable
fun AiProviderSettingsScreen(initial: AiProviderConfig, onSave: (AiProviderConfig) -> Unit, onTest: suspend (AiProviderConfig) -> String, onBack: () -> Unit) {
    var provider by remember(initial) { mutableStateOf(initial.provider) }
    var gemini by remember(initial) { mutableStateOf(initial.geminiKey) }
    var openai by remember(initial) { mutableStateOf(initial.openAiKey) }
    var model by remember(initial) { mutableStateOf(initial.model) }
    var result by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val config = { AiProviderConfig(provider, gemini, openai, model) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Configuración de IA", style = MaterialTheme.typography.headlineMedium)
        Text("Para una app infantil pública, usa un backend propio que guarde las claves y aplique límites y moderación. Una clave incluida en el APK puede extraerse.", style = MaterialTheme.typography.bodySmall)
        Text("Proveedor")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("demo", "gemini", "openai").forEach { value -> FilterChip(selected = provider == value, onClick = { provider = value }, label = { Text(value) }) } }
        OutlinedTextField(gemini, { gemini = it }, label = { Text("Clave Gemini") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(openai, { openai = it }, label = { Text("Clave OpenAI") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(model, { model = it }, label = { Text("Modelo (opcional)") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onSave(config()); result = "Configuración guardada." }, modifier = Modifier.fillMaxWidth()) { Text("Guardar") }
        OutlinedButton(enabled = !testing, onClick = { testing = true; scope.launch { result = onTest(config()); testing = false } }, modifier = Modifier.fillMaxWidth()) { Text(if (testing) "Probando…" else "Probar conexión") }
        if (result.isNotBlank()) Text(result)
        TextButton(onClick = onBack) { Text("Volver") }
    }
}
