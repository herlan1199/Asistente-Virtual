package com.tuapp.asistenteinfantil

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tuapp.asistenteinfantil.parent.AiProviderSettingsScreen
import com.tuapp.asistenteinfantil.parent.ParentPanel
import com.tuapp.asistenteinfantil.parent.PinManager
import com.tuapp.asistenteinfantil.ui.AssistantScreen
import com.tuapp.asistenteinfantil.ui.AsistenteTheme
import com.tuapp.asistenteinfantil.voice.TtsManager
import com.tuapp.asistenteinfantil.voice.VoiceAssistant

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()
    private lateinit var tts: TtsManager
    private lateinit var voice: VoiceAssistant
    private var panelOpen by mutableStateOf(false)
    private var uiReady = false
    private var permissionPending = false

    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionPending = false
        if (granted) resumeVoice() else voice.setNoPermission()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyImmersiveMode(true)
        tts = TtsManager(this)
        voice = VoiceAssistant(this, tts) { question, onReply -> vm.ask(question, onReply) }
        setContent {
            val state by vm.state.collectAsStateWithLifecycle()
            val phase by voice.phase.collectAsStateWithLifecycle()
            val level by voice.level.collectAsStateWithLifecycle()
            val heard by voice.heard.collectAsStateWithLifecycle()
            var aiSettings by remember { mutableStateOf(false) }
            var count by remember { mutableIntStateOf(0) }
            val pin = remember { PinManager(this) }
            LaunchedEffect(panelOpen) {
                applyImmersiveMode(!panelOpen)
                if (panelOpen) count = vm.todayCount()
            }
            // Escucha solo en la pantalla de Gary y con el micrófono permitido por un adulto.
            LaunchedEffect(panelOpen, state.microphoneEnabled) { uiReady = true; resumeVoice() }
            AsistenteTheme {
                if (panelOpen && aiSettings) AiProviderSettingsScreen(
                    initial = vm.currentAiConfig(),
                    onSave = vm::saveAiConfig,
                    onTest = vm::testAiConfig,
                    onBack = { aiSettings = false }
                )
                else if (panelOpen) ParentPanel(pin, state, count, vm::setMicEnabled, vm::clearHistory, { aiSettings = true }, vm::setDailyLimit, vm::setChildAge, vm::setMemoryEnabled, vm::setQuietHoursEnabled) { panelOpen = false }
                else AssistantScreen(state, if (state.busy) com.tuapp.asistenteinfantil.voice.Phase.Thinking else phase, level, heard, onParents = { panelOpen = true }, onRequestMic = { requestMic() }, onSend = vm::send, onMode = vm::setLearningMode, onFaceTap = { if (phase == com.tuapp.asistenteinfantil.voice.Phase.Speaking) voice.interrupt() })
            }
        }
    }

    private fun resumeVoice() {
        if (!uiReady || permissionPending) return
        if (panelOpen || !vm.state.value.microphoneEnabled) { voice.stop(); return }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) voice.start()
        else { permissionPending = true; micPermission.launch(Manifest.permission.RECORD_AUDIO) }
    }

    private fun requestMic() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> resumeVoice()
            shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO) -> {
                permissionPending = true
                micPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
            !getPreferences(MODE_PRIVATE).getBoolean("mic_permission_asked", false) -> {
                getPreferences(MODE_PRIVATE).edit().putBoolean("mic_permission_asked", true).apply()
                permissionPending = true
                micPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
            else -> startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
        }
    }

    private fun applyImmersiveMode(enabled: Boolean) {
        WindowCompat.setDecorFitsSystemWindows(window, !enabled)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode(!panelOpen)
    }

    override fun onStart() { super.onStart(); if (uiReady) resumeVoice() }
    override fun onStop() { voice.stop(); super.onStop() }
    override fun onDestroy() { voice.stop(); tts.shutdown(); super.onDestroy() }
}
