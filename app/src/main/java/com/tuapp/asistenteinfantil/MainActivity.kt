package com.tuapp.asistenteinfantil

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.tuapp.asistenteinfantil.ui.GaryColors
import com.tuapp.asistenteinfantil.voice.TtsManager
import com.tuapp.asistenteinfantil.voice.VoiceAssistant

private enum class Screen { Face, Panel, AiSettings }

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
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) // la pantalla no se apaga mientras Gary escucha
        setupImmersive()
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
            LaunchedEffect(panelOpen) { if (panelOpen) count = vm.todayCount() }
            // Escucha solo en la pantalla de Gary y con el micrófono permitido por un adulto.
            LaunchedEffect(panelOpen, state.microphoneEnabled) { uiReady = true; resumeVoice() }
            BackHandler(enabled = panelOpen) { if (aiSettings) aiSettings = false else panelOpen = false }

            val screen = when {
                panelOpen && aiSettings -> Screen.AiSettings
                panelOpen -> Screen.Panel
                else -> Screen.Face
            }

            AsistenteTheme {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(GaryColors.Bg, GaryColors.BgDeep)))) {
                    AnimatedContent(
                        targetState = screen,
                        transitionSpec = {
                            (fadeIn(tween(350)) + scaleIn(tween(350), initialScale = 0.96f)) togetherWith fadeOut(tween(200))
                        },
                        label = "screen"
                    ) { s ->
                        when (s) {
                            Screen.AiSettings -> AiProviderSettingsScreen(
                                initial = vm.currentAiConfig(),
                                onSave = vm::saveAiConfig,
                                onTest = vm::testAiConfig,
                                onBack = { aiSettings = false }
                            )
                            Screen.Panel -> ParentPanel(pin, state.microphoneEnabled, count, vm::setMicEnabled, vm::clearHistory, { aiSettings = true }) { panelOpen = false }
                            Screen.Face -> AssistantScreen(phase, level, heard, onParents = { panelOpen = true }, onRequestMic = { requestMic() })
                        }
                    }
                }
            }
        }
    }

    /** Modo inmersivo: sin barra de estado ni de navegación (se muestran un momento al deslizar desde el borde). */
    private fun setupImmersive() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= 28) {
            val attrs = window.attributes
            attrs.layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= 30)
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            else WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = attrs
        }
        hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun resumeVoice() {
        if (!uiReady || permissionPending) return
        if (panelOpen || !vm.state.value.microphoneEnabled) { voice.stop(); return }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) voice.start()
        else { permissionPending = true; micPermission.launch(Manifest.permission.RECORD_AUDIO) }
    }

    private fun requestMic() {
        if (shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) resumeVoice()
        else startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
    }

    override fun onStart() { super.onStart(); if (uiReady) resumeVoice() }
    override fun onStop() { voice.stop(); super.onStop() }
    override fun onDestroy() { voice.stop(); tts.shutdown(); super.onDestroy() }
}
