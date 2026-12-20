package com.tuapp.asistenteinfantil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.asistenteinfantil.data.ChatRepository
import com.tuapp.asistenteinfantil.data.ai.*
import com.tuapp.asistenteinfantil.parent.AiProviderStore
import com.tuapp.asistenteinfantil.data.local.AppDatabase
import com.tuapp.asistenteinfantil.domain.AssistantState
import com.tuapp.asistenteinfantil.safety.SafetyFilter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ChatRepository(AppDatabase.get(app).chatDao())
    private val providerStore = AiProviderStore(app)
    private var aiConfig = providerStore.load().let { saved ->
        if (saved.provider == "demo" && BuildConfig.AI_PROVIDER.equals("gemini", true) && BuildConfig.GEMINI_API_KEY.isNotBlank()) saved.copy(provider = "gemini", geminiKey = BuildConfig.GEMINI_API_KEY)
        else if (saved.provider == "demo" && BuildConfig.AI_PROVIDER.equals("openai", true) && BuildConfig.OPENAI_API_KEY.isNotBlank()) saved.copy(provider = "openai", openAiKey = BuildConfig.OPENAI_API_KEY)
        else saved
    }
    private var provider: AiProvider = AiProviderFactory.create(aiConfig)
    private val mutable = MutableStateFlow(AssistantState(demoMode = provider.isDemo))
    val state: StateFlow<AssistantState> = combine(mutable, repo.messages) { s, messages -> s.copy(messages = messages, demoMode = provider.isDemo) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mutable.value)
    fun currentAiConfig(): AiProviderConfig = aiConfig
    fun saveAiConfig(config: AiProviderConfig) {
        aiConfig = config
        providerStore.save(config)
        provider = AiProviderFactory.create(config)
        mutable.update { it.copy(demoMode = provider.isDemo, error = null) }
    }
    suspend fun testAiConfig(config: AiProviderConfig): String = try {
        val testProvider = AiProviderFactory.create(config)
        if (testProvider.isDemo) "Modo demo listo. Añade una clave válida para probar el servicio en línea."
        else {
            val response = testProvider.answer("Saluda brevemente en español y di que la conexión funciona.")
            val safe = SafetyFilter.sanitize(response)
            if (safe.isBlank()) "El proveedor respondió, pero el filtro no aceptó el texto." else "Conexión correcta: ${safe.take(120)}"
        }
    } catch (_: Exception) { "No se pudo conectar. Comprueba la clave, el modelo y la conexión a Internet." }
    fun setListening(value: Boolean) { mutable.update { it.copy(listening = value, error = null) } }
    fun setMicEnabled(value: Boolean) { mutable.update { it.copy(microphoneEnabled = value, listening = false) } }
    fun error(message: String) { mutable.update { it.copy(error = message, listening = false, busy = false) } }
    fun send(question: String) {
        val q = question.trim(); if (q.isBlank()) return
        if (!mutable.value.microphoneEnabled && q == "__VOICE__") return
        viewModelScope.launch {
            mutable.update { it.copy(busy = true, error = null, listening = false) }
            repo.add(q, true)
            try {
                val history = state.value.messages.takeLast(8).map { (if (it.fromChild) "user" else "assistant") to it.text }
                val reply = SafetyFilter.sanitize(provider.answer(q, history))
                repo.add(reply, false)
            } catch (e: Exception) { repo.add("Ahora no puedo conectarme. Podemos intentarlo más tarde o seguir jugando en modo demo.", false); mutable.update { it.copy(error = "No hay conexión o el servicio no está disponible.") } }
            finally { mutable.update { it.copy(busy = false) } }
        }
    }
    /** Pregunta por voz: guarda el historial y devuelve la respuesta (ya filtrada) para leerla en voz alta. */
    fun ask(question: String, onReply: (String) -> Unit) {
        val q = question.trim()
        if (q.isBlank()) { onReply(""); return }
        viewModelScope.launch {
            mutable.update { it.copy(busy = true, error = null) }
            repo.add(q, true)
            val reply = try {
                val history = state.value.messages.takeLast(8).map { (if (it.fromChild) "user" else "assistant") to it.text }
                SafetyFilter.sanitize(provider.answer(q, history))
            } catch (e: Exception) {
                "Ahora no puedo conectarme. Inténtalo más tarde."
            } finally {
                mutable.update { it.copy(busy = false) }
            }
            repo.add(reply, false)
            onReply(reply)
        }
    }
    fun clearHistory() { viewModelScope.launch { repo.clear() } }
    suspend fun todayCount() = repo.countToday()
}
