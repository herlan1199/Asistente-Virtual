package com.tuapp.asistenteinfantil

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.tuapp.asistenteinfantil.parent.PinManager
import com.tuapp.asistenteinfantil.parent.ParentPanel
import com.tuapp.asistenteinfantil.parent.AiProviderSettingsScreen
import com.tuapp.asistenteinfantil.ui.AssistantScreen
import com.tuapp.asistenteinfantil.ui.AsistenteTheme
import com.tuapp.asistenteinfantil.voice.SpeechManager
import com.tuapp.asistenteinfantil.voice.TtsManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var speech: SpeechManager
    private lateinit var tts: TtsManager
    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (!granted) vmRef?.error("Necesitas permitir el micrófono para hablar. También puedes escribir.") else startSpeech() }
    private var vmRef: MainViewModel? = null
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); speech = SpeechManager(this); tts = TtsManager(this)
        setContent {
            val vm: MainViewModel = viewModel(); vmRef = vm
            val state by vm.state.collectAsStateWithLifecycle()
            var parents by remember { mutableStateOf(false) }; var aiSettings by remember { mutableStateOf(false) }; var count by remember { mutableIntStateOf(0) }
            val pin = remember { PinManager(this) }
            LaunchedEffect(parents) { if (parents) count = vm.todayCount() }
            AsistenteTheme {
                if (parents && aiSettings) AiProviderSettingsScreen(
                    initial = vm.currentAiConfig(),
                    onSave = vm::saveAiConfig,
                    onTest = vm::testAiConfig,
                    onBack = { aiSettings = false }
                )
                else if (parents) ParentPanel(pin, state.microphoneEnabled, count, vm::setMicEnabled, vm::clearHistory, { aiSettings = true }) { parents = false }
                else AssistantScreen(state, onMic = { if (state.listening) { speech.stop(); vm.setListening(false) } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startSpeech() else micPermission.launch(Manifest.permission.RECORD_AUDIO) }, onSend = vm::send, onParents = { parents = true }, onSpeak = { tts.speak(it) })
            }
        }
    }
    private fun startSpeech() { vmRef?.setListening(true); speech.start({ text -> vmRef?.setListening(false); vmRef?.send(text) }, { error -> vmRef?.error(error) }) }
    override fun onDestroy() { speech.destroy(); tts.shutdown(); super.onDestroy() }
}
