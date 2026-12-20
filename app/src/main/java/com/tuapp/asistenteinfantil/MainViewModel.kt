package com.tuapp.asistenteinfantil

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.asistenteinfantil.data.ChatRepository
import com.tuapp.asistenteinfantil.data.ai.*
import com.tuapp.asistenteinfantil.data.local.AppDatabase
import com.tuapp.asistenteinfantil.domain.AssistantState
import com.tuapp.asistenteinfantil.domain.LearningMode
import com.tuapp.asistenteinfantil.parent.AiProviderStore
import com.tuapp.asistenteinfantil.safety.PromptBuilder
import com.tuapp.asistenteinfantil.safety.SafetyFilter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ChatRepository(AppDatabase.get(app).chatDao())
    private val prefs = app.getSharedPreferences("gary_parent", Application.MODE_PRIVATE)
    private val providerStore = AiProviderStore(app)
    private var aiConfig = providerStore.load().let { saved ->
        if (saved.provider == "demo" && BuildConfig.AI_PROVIDER.equals("gemini", true) && BuildConfig.GEMINI_API_KEY.isNotBlank()) saved.copy(provider = "gemini", geminiKey = BuildConfig.GEMINI_API_KEY)
        else if (saved.provider == "demo" && BuildConfig.AI_PROVIDER.equals("openai", true) && BuildConfig.OPENAI_API_KEY.isNotBlank()) saved.copy(provider = "openai", openAiKey = BuildConfig.OPENAI_API_KEY)
        else saved
    }
    private var provider: AiProvider = AiProviderFactory.create(aiConfig)
    private val mutable = MutableStateFlow(AssistantState(
        demoMode = provider.isDemo,
        microphoneEnabled = prefs.getBoolean("mic_enabled", false),
        dailyLimit = prefs.getInt("daily_limit", 30).coerceIn(5, 120),
        childAge = prefs.getInt("child_age", 8).coerceIn(4, 16),
        memoryEnabled = prefs.getBoolean("memory_enabled", false),
        quietHoursEnabled = prefs.getBoolean("quiet_hours", false),
        selectedMode = LearningMode.entries.firstOrNull { it.name == prefs.getString("learning_mode", "FRIEND") } ?: LearningMode.FRIEND
    ))
    init { mutable.update { it.copy(dailyCount = todayUsageCount()) } }

    val state: StateFlow<AssistantState> = combine(mutable, repo.messages) { s, messages -> s.copy(messages = messages, demoMode = provider.isDemo) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mutable.value)

    fun currentAiConfig(): AiProviderConfig = aiConfig
    fun saveAiConfig(config: AiProviderConfig) { aiConfig = config; providerStore.save(config); provider = AiProviderFactory.create(config); mutable.update { it.copy(demoMode = provider.isDemo, error = null) } }
    suspend fun testAiConfig(config: AiProviderConfig): String = try {
        val p = AiProviderFactory.create(config)
        if (p.isDemo) "Modo demo listo. Para usar IA en línea, configura un proveedor." else {
            val response = SafetyFilter.sanitize(p.answer("Saluda brevemente en español."))
            "Conexión correcta: ${response.take(100)}"
        }
    } catch (_: Exception) { "No se pudo conectar. Comprueba la clave, el modelo y la conexión." }

    fun setMicEnabled(value: Boolean) { prefs.edit().putBoolean("mic_enabled", value).apply(); mutable.update { it.copy(microphoneEnabled = value, listening = false) } }
    fun setDailyLimit(value: Int) { val v = value.coerceIn(5, 120); prefs.edit().putInt("daily_limit", v).apply(); mutable.update { it.copy(dailyLimit = v) } }
    fun setChildAge(value: Int) { val v = value.coerceIn(4, 16); prefs.edit().putInt("child_age", v).apply(); mutable.update { it.copy(childAge = v) } }
    fun setMemoryEnabled(value: Boolean) { prefs.edit().putBoolean("memory_enabled", value).apply(); mutable.update { it.copy(memoryEnabled = value) } }
    fun setQuietHoursEnabled(value: Boolean) { prefs.edit().putBoolean("quiet_hours", value).apply(); mutable.update { it.copy(quietHoursEnabled = value) } }
    fun setLearningMode(mode: LearningMode) { prefs.edit().putString("learning_mode", mode.name).apply(); mutable.update { it.copy(selectedMode = mode) } }
    fun setListening(value: Boolean) { mutable.update { it.copy(listening = value, error = null) } }
    fun error(message: String) { mutable.update { it.copy(error = message, listening = false, busy = false) } }

    fun send(question: String) {
        val q = question.trim().take(500); if (q.isBlank()) return
        if (SafetyFilter.shouldBlockInput(q)) { viewModelScope.launch { respondPrivately(q, null) }; return }
        viewModelScope.launch { respond(q, null) }
    }
    fun ask(question: String, onReply: (String) -> Unit) {
        val q = question.trim().take(500)
        if (q.isBlank()) { onReply(""); return }
        if (SafetyFilter.shouldBlockInput(q)) { viewModelScope.launch { respondPrivately(q, onReply) }; return }
        viewModelScope.launch { respond(q, onReply) }
    }
    private suspend fun respondPrivately(question: String, onReply: ((String) -> Unit)?) {
        val today = todayUsageCount()
        val response = if (today >= mutable.value.dailyLimit) "¡Hicimos muchas actividades por hoy! Es hora de descansar y volver mañana." else SafetyFilter.SAFE_REPLY
        if (today < mutable.value.dailyLimit) {
            repo.add("Mensaje ocultado por protección de privacidad", true); repo.add(response, false)
            val updated = incrementUsage(); mutable.update { it.copy(dailyCount = updated) }
        }
        onReply?.invoke(response)
    }

    private suspend fun respond(question: String, onReply: ((String) -> Unit)?) {
        val today = todayUsageCount()
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        if (mutable.value.quietHoursEnabled && (hour >= 20 || hour < 7)) {
            onReply?.invoke("¡Es hora de descansar! Podemos seguir aprendiendo mañana.")
            mutable.update { it.copy(error = "Horario de descanso activo (20:00–07:00).", dailyCount = today) }; return
        }
        if (today >= mutable.value.dailyLimit) {
            val limitReply = "¡Hicimos muchas actividades por hoy! Es hora de descansar y volver mañana."
            onReply?.invoke(limitReply); mutable.update { it.copy(error = "Se alcanzó el límite diario configurado por los adultos.", dailyCount = today) }; return
        }
        mutable.update { it.copy(busy = true, error = null) }
        repo.add(question, true)
        val reply = try {
            val history = if (mutable.value.memoryEnabled) state.value.messages.takeLast(8).map { (if (it.fromChild) "user" else "assistant") to it.text } else emptyList()
            val prompt = PromptBuilder.build(question, history, mutable.value.childAge, mutable.value.selectedMode)
            SafetyFilter.sanitize(provider.answer(prompt, emptyList()))
        } catch (_: Exception) {
            "Ahora no puedo conectarme. Podemos intentarlo más tarde o jugar con otra actividad."
        }
        repo.add(reply, false)
        val newCount = incrementUsage()
        mutable.update { it.copy(busy = false, dailyCount = newCount) }
        onReply?.invoke(reply)
    }
    fun clearHistory() { viewModelScope.launch { repo.clear() } }
    private fun usageKey() = "usage_" + SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    private fun todayUsageCount() = prefs.getInt(usageKey(), 0)
    private fun incrementUsage(): Int = (todayUsageCount() + 1).also { prefs.edit().putInt(usageKey(), it).apply() }
    suspend fun todayCount() = todayUsageCount()
}
