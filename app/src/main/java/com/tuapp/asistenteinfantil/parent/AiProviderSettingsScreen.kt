package com.tuapp.asistenteinfantil.parent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.tuapp.asistenteinfantil.data.ai.AiProviderConfig
import com.tuapp.asistenteinfantil.ui.Appear
import com.tuapp.asistenteinfantil.ui.GaryButton
import com.tuapp.asistenteinfantil.ui.GaryOutlinedButton
import com.tuapp.asistenteinfantil.ui.GlassCard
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

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Appear(0) {
            Column {
                Text("Inteligencia artificial", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Esta sección solo está disponible dentro del panel protegido para adultos.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Appear(60) {
            GlassCard {
                Text("Proveedor principal", style = MaterialTheme.typography.titleMedium)
                listOf("demo" to "Modo Demo (sin Internet)", "gemini" to "Google Gemini", "openai" to "OpenAI").forEach { (id, label) ->
                    ProviderOption(label, provider == id) { provider = id; status = "" }
                }
            }
        }

        Appear(120) {
            GlassCard {
                Text("Google Gemini", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    geminiKey, { geminiKey = it; status = "" }, Modifier.fillMaxWidth(),
                    label = { Text("API Key de Gemini") }, singleLine = true, shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (showGemini) VisualTransformation.None else PasswordVisualTransformation()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showGemini = !showGemini }) { Text(if (showGemini) "Ocultar" else "Mostrar") }
                    TextButton(onClick = { geminiKey = ""; status = "Clave de Gemini eliminada del formulario. Guarda los cambios." }) { Text("Borrar") }
                }
                OutlinedTextField(
                    geminiModel, { geminiModel = it }, Modifier.fillMaxWidth(),
                    label = { Text("Modelo Gemini") }, singleLine = true, shape = RoundedCornerShape(14.dp)
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("gemini-2.5-flash", "gemini-2.5-flash-lite", "gemini-3.5-flash-lite", "gemini-3.8-flash").forEach { m ->
                        SuggestionChip(onClick = { geminiModel = m; status = "" }, label = { Text(m) })
                    }
                }
            }
        }

        Appear(180) {
            GlassCard {
                Text("OpenAI", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    openAiKey, { openAiKey = it; status = "" }, Modifier.fillMaxWidth(),
                    label = { Text("API Key de OpenAI") }, singleLine = true, shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (showOpenAi) VisualTransformation.None else PasswordVisualTransformation()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showOpenAi = !showOpenAi }) { Text(if (showOpenAi) "Ocultar" else "Mostrar") }
                    TextButton(onClick = { openAiKey = ""; status = "Clave de OpenAI eliminada del formulario. Guarda los cambios." }) { Text("Borrar") }
                }
                OutlinedTextField(
                    openAiModel, { openAiModel = it }, Modifier.fillMaxWidth(),
                    label = { Text("Modelo OpenAI") }, singleLine = true, shape = RoundedCornerShape(14.dp)
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SuggestionChip(onClick = { openAiModel = "gpt-4o-mini"; status = "" }, label = { Text("gpt-4o-mini") })
                }
            }
        }

        Text(
            "Las claves se guardan cifradas en este dispositivo. No las compartas ni envíes capturas donde aparezcan.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Appear(240) { GaryButton("Guardar configuración", { onSave(config()); status = "Configuración guardada en este dispositivo." }) }
        Appear(280) {
            GaryOutlinedButton(if (testing) "Probando…" else "Probar proveedor seleccionado", {
                testing = true; status = "Probando…"
                scope.launch { status = onTest(config()); testing = false }
            }, enabled = !testing)
        }
        AnimatedVisibility(status.isNotBlank()) { Text(status, color = MaterialTheme.colorScheme.secondary) }
        Appear(320) { GaryOutlinedButton("Volver al panel de padres", onBack) }
    }
}

@Composable
private fun ProviderOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val border by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant, label = "border"
    )
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent, label = "bg"
    )
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp), color = bg, border = BorderStroke(1.dp, border)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f))
            RadioButton(selected = selected, onClick = null)
        }
    }
}
