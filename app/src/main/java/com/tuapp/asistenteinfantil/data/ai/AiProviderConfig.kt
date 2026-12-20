package com.tuapp.asistenteinfantil.data.ai

data class AiProviderConfig(
    val provider: String = "demo",
    val geminiKey: String = "",
    val openAiKey: String = "",
    val geminiModel: String = "gemini-2.5-flash",
    val openAiModel: String = "gpt-4o-mini"
) {
    val hasActiveKey: Boolean get() = when (provider) {
        "gemini" -> geminiKey.isNotBlank()
        "openai" -> openAiKey.isNotBlank()
        else -> true
    }
}
