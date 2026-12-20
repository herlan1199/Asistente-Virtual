package com.tuapp.asistenteinfantil.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TtsManager(context: Context, private val onReady: (Boolean) -> Unit = {}) {
    private var engine: TextToSpeech? = null
    init { engine = TextToSpeech(context) { status -> val ok = status == TextToSpeech.SUCCESS; if (ok) { val result = engine?.setLanguage(Locale("es", "ES")); onReady(result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) } else onReady(false) } }
    fun speak(text: String, rate: Float = 0.95f) { engine?.setSpeechRate(rate.coerceIn(0.7f,1.2f)); engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "assistant_reply") }
    fun stop() { engine?.stop() }
    fun shutdown() { engine?.stop(); engine?.shutdown(); engine = null }
}
