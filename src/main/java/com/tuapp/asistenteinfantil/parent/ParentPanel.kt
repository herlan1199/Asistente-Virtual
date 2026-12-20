package com.tuapp.asistenteinfantil.parent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuapp.asistenteinfantil.ui.Appear
import com.tuapp.asistenteinfantil.ui.GaryButton
import com.tuapp.asistenteinfantil.ui.GaryOutlinedButton
import com.tuapp.asistenteinfantil.ui.GlassCard

@Composable
fun ParentPanel(
    pinManager: PinManager,
    micEnabled: Boolean,
    count: Int,
    onMicChange: (Boolean) -> Unit,
    onClear: () -> Unit,
    onAiSettings: () -> Unit,
    onClose: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val shownCount by animateIntAsState(count, tween(700), label = "count")

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Appear(0) {
            Column {
                Text("Panel para adultos", style = MaterialTheme.typography.headlineMedium)
                Text("Controles protegidos para la familia", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (!unlocked) {
            Appear(80) {
                GlassCard {
                    Text(if (pinManager.hasPin()) "🔒 Introduce tu PIN" else "🔒 Crea un PIN de 4 a 8 dígitos", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("PIN") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    )
                    GaryButton("Continuar", {
                        if (pinManager.hasPin()) {
                            unlocked = pinManager.verify(pin)
                            message = if (unlocked) "" else "PIN incorrecto"
                        } else {
                            if (pin.length in 4..8) { pinManager.setPin(pin); unlocked = true } else message = "Usa entre 4 y 8 dígitos"
                        }
                    })
                    AnimatedVisibility(message.isNotEmpty()) { Text(message, color = MaterialTheme.colorScheme.error) }
                }
            }
        } else {
            Appear(0) {
                GlassCard {
                    Text("Mensajes guardados hoy", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$shownCount", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text("El historial permanece únicamente en este dispositivo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Appear(80) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Micrófono permitido", style = MaterialTheme.typography.titleMedium)
                            Text("Gary solo escucha si esto está activado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = micEnabled, onCheckedChange = onMicChange)
                    }
                }
            }
            Appear(160) { GaryButton("🤖  Configurar inteligencia artificial", onAiSettings) }
            Appear(220) { GaryOutlinedButton("Borrar todo el historial", { confirmClear = true }, danger = true) }
        }

        Appear(280) { GaryOutlinedButton("Volver", onClose) }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("¿Borrar el historial?") },
            text = { Text("Se eliminarán todos los mensajes guardados en este dispositivo.") },
            confirmButton = { TextButton({ onClear(); confirmClear = false }) { Text("Borrar", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton({ confirmClear = false }) { Text("Cancelar") } },
        )
    }
}
