package com.tuapp.asistenteinfantil.data.ai

object AiProviderFactory {
    fun create(config: AiProviderConfig): AiProvider = when (config.provider) {
        "gemini" -> if (config.geminiKey.isNotBlank()) GeminiProvider(config.geminiKey, config.geminiModel) else ModoDemoProvider()
        "openai" -> if (config.openAiKey.isNotBlank()) OpenAiProvider(config.openAiKey, config.openAiModel) else ModoDemoProvider()
        else -> ModoDemoProvider()
    }
}
