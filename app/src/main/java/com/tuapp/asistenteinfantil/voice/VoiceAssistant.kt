package com.tuapp.asistenteinfantil.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Phase { Starting, WaitingWake, Listening, Thinking, Speaking, Paused, NoPermission, Unavailable }

/**
 * Asistente de voz tipo Siri:
 *  1) escucha en bucle esperando oír "Gary"
 *  2) si dicen "Gary, <pregunta>" responde enseguida; si solo dicen "Gary", espera la pregunta
 *  3) pregunta a la IA y responde en voz alta; mientras habla no escucha (para no oírse a sí mismo)
 * Todo se usa desde el hilo principal.
 */
class VoiceAssistant(
    private val context: Context,
    private val tts: TtsManager,
    private val ask: (question: String, onReply: (String) -> Unit) -> Unit,
) {
    companion object {
        /** Variantes que el reconocedor suele escribir para "Gary". */
        private val WAKE = Regex("\\bg[ae]rr?[iy]\\b", RegexOption.IGNORE_CASE)

        fun cleanForSpeech(text: String): String = text
            .replace(Regex("[*_#`~>|]"), " ")
            .replace(Regex("[\\p{So}\\uFE0F\\u200D]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var running = false
    private var active = false          // true mientras el reconocedor escucha; ignora avisos viejos
    private var awaitingCommand = false // ya dijeron "Gary", falta la pregunta
    private var token = 0               // invalida tareas pendientes

    private val _phase = MutableStateFlow(Phase.Paused)
    val phase: StateFlow<Phase> = _phase.asStateFlow()
    private val _level = MutableStateFlow(0f)
    val level: StateFlow<Float> = _level.asStateFlow()
    private val _heard = MutableStateFlow("")
    val heard: StateFlow<String> = _heard.asStateFlow()

    fun start() {
        if (running) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) { _phase.value = Phase.Unavailable; return }
        running = true
        awaitingCommand = false
        _phase.value = Phase.Starting
        listen(400)
    }

    fun stop() {
        running = false
        token++
        main.removeCallbacksAndMessages(null)
        tts.stop()
        releaseRecognizer()
        setMuted(false)
        _level.value = 0f
        _heard.value = ""
        if (_phase.value != Phase.NoPermission && _phase.value != Phase.Unavailable) _phase.value = Phase.Paused
    }

    fun setNoPermission() { stop(); _phase.value = Phase.NoPermission }

    /** Permite al niño interrumpir la voz tocando la cara y hacer una nueva pregunta. */
    fun interrupt() {
        if (!running) return
        tts.stop()
        awaitingCommand = true
        releaseRecognizer()
        _phase.value = Phase.Listening
        listen(150)
    }

    // ---- bucle de escucha ----

    private fun listen(delayMs: Long) {
        val my = ++token
        main.postDelayed({ if (running && my == token) beginRecognition() }, delayMs)
    }

    private fun beginRecognition() {
        val r = recognizer ?: createRecognizer() ?: return
        _phase.value = if (awaitingCommand) Phase.Listening else Phase.WaitingWake
        // En modo "esperando a Gary" se silencia el pitido del reconocedor; al esperar la pregunta se deja sonar.
        setMuted(!awaitingCommand)
        active = true
        runCatching { r.startListening(recognizerIntent()) }.onFailure {
            active = false
            releaseRecognizer()
            listen(1500)
        }
    }

    private fun createRecognizer(): SpeechRecognizer? {
        val r = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        if (r == null) { running = false; _phase.value = Phase.Unavailable; return null }
        r.setRecognitionListener(listener)
        recognizer = r
        return r
    }

    private fun releaseRecognizer() {
        active = false
        recognizer?.let { runCatching { it.cancel() }; runCatching { it.destroy() } }
        recognizer = null
    }

    private fun recognizerIntent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
        override fun onRmsChanged(rmsdB: Float) {
            if (active && awaitingCommand) _level.value = ((rmsdB + 2f) / 10f).coerceIn(0f, 1f)
        }
        override fun onPartialResults(partialResults: Bundle?) {
            if (!active) return
            partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let { _heard.value = it }
        }
        override fun onResults(results: Bundle?) {
            if (!active) return
            active = false
            handleResults(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty())
        }
        override fun onError(error: Int) {
            if (!active) return
            active = false
            handleError(error)
        }
    }

    private fun handleResults(options: List<String>) {
        _level.value = 0f
        val best = options.firstOrNull().orEmpty().trim()
        _heard.value = best

        if (awaitingCommand) {
            awaitingCommand = false
            if (best.isBlank()) { listen(200); return }
            // Si repitieron "Gary" al inicio, se lo quitamos.
            val q = WAKE.find(best)?.let { afterWake(best, it).ifBlank { best } } ?: best
            process(q)
            return
        }

        // Modo "esperando a Gary": se revisan todas las alternativas del reconocedor.
        val text = options.firstOrNull { WAKE.containsMatchIn(it) }
        val match = text?.let { WAKE.find(it) }
        if (text == null || match == null) { listen(100); return }

        val after = afterWake(text, match)
        val before = text.substring(0, match.range.first).trim { !it.isLetterOrDigit() }
        val question = when {
            after.length >= 2 -> after   // "Gary, ¿cómo estás?"
            before.length >= 4 -> before // "¿cómo estás, Gary?"
            else -> ""                   // solo dijeron "Gary"
        }
        if (question.isNotBlank()) process(question)
        else { awaitingCommand = true; listen(0) }
    }

    private fun afterWake(text: String, match: MatchResult): String =
        text.substring(match.range.last + 1).trim { !it.isLetterOrDigit() }

    private fun handleError(code: Int) {
        _level.value = 0f
        when (code) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> setNoPermission()
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> { awaitingCommand = false; listen(150) }
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY, SpeechRecognizer.ERROR_CLIENT -> { releaseRecognizer(); listen(1000) }
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER -> {
                awaitingCommand = false; releaseRecognizer(); listen(3000)
            }
            12, 13 -> { // idioma no soportado / no disponible (Android 12+)
                running = false; releaseRecognizer(); setMuted(false); _phase.value = Phase.Unavailable
            }
            else -> { releaseRecognizer(); listen(1000) }
        }
    }

    // ---- responder ----

    private fun process(question: String) {
        awaitingCommand = false
        _phase.value = Phase.Thinking
        setMuted(false)
        val my = ++token
        ask(question) { reply -> main.post { if (running && my == token) speak(reply) } }
    }

    private fun speak(reply: String) {
        val text = cleanForSpeech(reply).ifBlank { "No supe qué decir. ¿Me lo preguntas otra vez?" }
        _phase.value = Phase.Speaking
        val my = ++token
        tts.speak(text) { main.post { if (running && my == token) { _heard.value = ""; listen(400) } } }
    }

    // No silenciar el volumen global: podría alterar la configuración de audio del dispositivo.
    private fun setMuted(mute: Boolean) = Unit
}
