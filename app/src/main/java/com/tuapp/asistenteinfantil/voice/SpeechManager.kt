package com.tuapp.asistenteinfantil.voice

import android.content.Context
import android.content.Intent
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

class SpeechManager(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null
    fun start(onResult: (String) -> Unit, reportError: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) { reportError("El reconocimiento de voz no está disponible en este dispositivo."); return }
        runCatching { recognizer?.destroy(); recognizer = SpeechRecognizer.createSpeechRecognizer(context) }.onFailure { reportError("No se pudo iniciar el micrófono."); return }
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: android.os.Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { reportError("No pude entenderte. Inténtalo otra vez.") }
            override fun onResults(results: android.os.Bundle?) { onResult(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()) }
            override fun onPartialResults(partialResults: android.os.Bundle?) {}
            override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES"); putExtra(RecognizerIntent.EXTRA_PROMPT, "Te escucho") }
        recognizer?.startListening(intent)
    }
    fun stop() { recognizer?.stopListening() }
    fun destroy() { recognizer?.destroy(); recognizer = null }
}
