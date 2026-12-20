package com.tuapp.asistenteinfantil.parent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.tuapp.asistenteinfantil.data.ai.AiProviderConfig
import kotlinx.coroutines.launch

@Composable
fun AiProviderSettingsScreen(
    initial: AiProviderConfig,
    onSave: (AiProviderConfig) -> Unit,
    onTest: suspend (AiProviderConfig) -> String,
    onBack: () -> Unit
) {
    var provider by remember(initial) { mutableStateOf(initial.provider) }
    var geminiKey by remember(initial) { mutableStateOf(initial.geminiKey) }
    var openAiKey by remember(initial) { mutableStateOf(initial.openAiKey) }
    var geminiModel by remember(initial) { mutableStateOf(initial.geminiModel) }
    var openAiModel by remember(initial) { mutableStateOf(initial.openAiModel) }
    var showGemini by remember { mutableStateOf(false) }
    var showOpenAi by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun config() = AiProviderConfig(provider, geminiKey.trim(), openAiKey.trim(), geminiModel.trim(), openAiModel.trim())

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Inteligencia artificial", style = MaterialTheme.typography.headlineMedium)
        Text("Esta sección solo está disponible dentro del panel protegido para adultos.")
        Text("Proveedor principal", style = MaterialTheme.typography.titleMedium)
        listOf("demo" to "Modo Demo (sin Internet)", "gemini" to "Google Gemini", "openai" to "OpenAI").forEach { (id, label) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, modifier = Modifier.weight(1f))
                RadioButton(selected = provider == id, onClick = { provider = id; status = "" })
            }
        }
        HorizontalDivider()
        Text("Google Gemini", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(geminiKey, { geminiKey = it; status = "" }, Modifier.fillMaxWidth(), label = { Text("API Key de Gemini") }, singleLine = true, visualTransformation = if (showGemini) VisualTransformation.None else PasswordVisualTransformation())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { showGemini = !showGemini }) { Text(if (showGemini) "Ocultar" else "Mostrar") }
            TextButton(onClick = { geminiKey = ""; status = "Clave de Gemini eliminada del formulario. Guarda los cambios." }) { Text("Borrar") }
        }
        OutlinedTextField(geminiModel, { geminiModel = it }, Modifier.fillMaxWidth(), label = { Text("Modelo Gemini") }, singleLine = true)
        HorizontalDivider()
        Text("OpenAI", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(openAiKey, { openAiKey = it; status = "" }, Modifier.fillMaxWidth(), label = { Text("API Key de OpenAI") }, singleLine = true, visualTransformation = if (showOpenAi) VisualTransformation.None else PasswordVisualTransformation())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { showOpenAi = !showOpenAi }) { Text(if (showOpenAi) "Ocultar" else "Mostrar") }
            TextButton(onClick = { openAiKey = ""; status = "Clave de OpenAI eliminada del formulario. Guarda los cambios." }) { Text("Borrar") }
        }
        OutlinedTextField(openAiModel, { openAiModel = it }, Modifier.fillMaxWidth(), label = { Text("Modelo OpenAI") }, singleLine = true)
        Text("Las claves se guardan cifradas en este dispositivo. No las compartas ni envíes capturas donde aparezcan.", style = MaterialTheme.typography.bodySmall)
        Button(onClick = { onSave(config()); status = "Configuración guardada en este dispositivo." }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Guardar configuración") }
        OutlinedButton(onClick = {
            testing = true; status = "Probando…"
            scope.launch { status = onTest(config()); testing = false }
        }, enabled = !testing, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (testing) "Probando…" else "Probar proveedor seleccionado") }
        if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
        OutlinedButton(onClick = onBack, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Volver al panel de padres") }
    }
}
