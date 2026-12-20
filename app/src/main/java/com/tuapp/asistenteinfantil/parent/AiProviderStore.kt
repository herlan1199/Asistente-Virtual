package com.tuapp.asistenteinfantil.parent

import android.content.Context
import com.tuapp.asistenteinfantil.data.ai.AiProviderConfig

class AiProviderStore(context: Context) {
    private val prefs = context.getSharedPreferences("gary_parent", Context.MODE_PRIVATE)
    fun load(): AiProviderConfig {
        val oldGemini = prefs.getString("gemini", "") ?: ""
        val oldOpenAi = prefs.getString("openai", "") ?: ""
        val geminiCipher = prefs.getString("gemini_enc", null)
        val openAiCipher = prefs.getString("openai_enc", null)
        val gemini = geminiCipher?.let(KeyVault::decrypt) ?: oldGemini
        val openai = openAiCipher?.let(KeyVault::decrypt) ?: oldOpenAi
        if (geminiCipher == null && oldGemini.isNotBlank() || openAiCipher == null && oldOpenAi.isNotBlank()) save(AiProviderConfig(prefs.getString("provider", "demo") ?: "demo", gemini, openai, prefs.getString("model", "") ?: ""))
        return AiProviderConfig(prefs.getString("provider", "demo") ?: "demo", gemini, openai, prefs.getString("model", "") ?: "")
    }
    fun save(c: AiProviderConfig) {
        prefs.edit().putString("provider", c.provider).putString("gemini_enc", KeyVault.encrypt(c.geminiKey)).putString("openai_enc", KeyVault.encrypt(c.openAiKey))
            .remove("gemini").remove("openai").putString("model", c.model).apply()
    }
}
