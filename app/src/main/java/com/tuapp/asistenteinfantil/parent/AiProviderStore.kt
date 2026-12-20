package com.tuapp.asistenteinfantil.parent

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.tuapp.asistenteinfantil.data.ai.AiProviderConfig

/** Stores provider credentials encrypted with a key protected by Android Keystore. */
class AiProviderStore(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context.applicationContext,
        "ai_provider_secure",
        MasterKey.Builder(context.applicationContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun load(): AiProviderConfig = AiProviderConfig(
        provider = prefs.getString(KEY_PROVIDER, "demo") ?: "demo",
        geminiKey = prefs.getString(KEY_GEMINI, "") ?: "",
        openAiKey = prefs.getString(KEY_OPENAI, "") ?: "",
        geminiModel = prefs.getString(KEY_GEMINI_MODEL, "gemini-2.5-flash") ?: "gemini-2.5-flash",
        openAiModel = prefs.getString(KEY_OPENAI_MODEL, "gpt-4o-mini") ?: "gpt-4o-mini"
    )

    fun save(config: AiProviderConfig) {
        require(config.provider in setOf("demo", "gemini", "openai"))
        prefs.edit()
            .putString(KEY_PROVIDER, config.provider)
            .putString(KEY_GEMINI, config.geminiKey.trim())
            .putString(KEY_OPENAI, config.openAiKey.trim())
            .putString(KEY_GEMINI_MODEL, config.geminiModel.trim().ifBlank { "gemini-2.5-flash" })
            .putString(KEY_OPENAI_MODEL, config.openAiModel.trim().ifBlank { "gpt-4o-mini" })
            .apply()
    }

    fun clearKey(provider: String) {
        prefs.edit().remove(if (provider == "gemini") KEY_GEMINI else KEY_OPENAI).apply()
    }

    companion object {
        private const val KEY_PROVIDER = "provider"
        private const val KEY_GEMINI = "gemini_key"
        private const val KEY_OPENAI = "openai_key"
        private const val KEY_GEMINI_MODEL = "gemini_model"
        private const val KEY_OPENAI_MODEL = "openai_model"
    }
}
