package com.tuapp.asistenteinfantil.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/** Habla en español y avisa cuando termina (onDone se llama desde un hilo secundario). */
class TtsManager(context: Context, private val onReady: (Boolean) -> Unit = {}) {
    private var engine: TextToSpeech? = null
    private var initialized = false
    private var ready = false
    private var pendingText: String? = null
    private var pendingRate = 0.95f
    private var onDone: (() -> Unit)? = null

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            val e = engine
            ready = status == TextToSpeech.SUCCESS && e != null
            if (ready && e != null) {
                val locales = listOf(Locale("es", "ES"), Locale("es", "US"), Locale("es", "MX"), Locale("es"))
                ready = locales.any { l ->
                    val r = e.setLanguage(l)
                    r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                }
                e.setPitch(1.1f)
                e.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) { finish() }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { finish() }
                    override fun onError(utteranceId: String?, errorCode: Int) { finish() }
                    override fun onStop(utteranceId: String?, interrupted: Boolean) { if (!interrupted) finish() }
                })
            }
            initialized = true
            onReady(ready)
            pendingText?.let { text -> pendingText = null; speak(text, pendingRate, onDone) }
        }
    }

    private fun finish() {
        val cb = onDone
        onDone = null
        cb?.invoke()
    }

    fun speak(text: String, rate: Float = 0.95f, done: (() -> Unit)? = null) {
        onDone = done
        if (!initialized) { pendingText = text; pendingRate = rate; return }
        if (!ready) { finish(); return }
        engine?.setSpeechRate(rate.coerceIn(0.7f, 1.2f))
        engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "assistant_reply")
    }

    /** Detiene la voz sin disparar el aviso de "terminé". */
    fun stop() { onDone = null; pendingText = null; engine?.stop() }
    fun shutdown() { onDone = null; engine?.stop(); engine?.shutdown(); engine = null }
}
