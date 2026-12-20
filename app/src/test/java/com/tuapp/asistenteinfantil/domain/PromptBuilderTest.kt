package com.tuapp.asistenteinfantil.domain

import com.tuapp.asistenteinfantil.safety.PromptBuilder
import org.junit.Assert.*
import org.junit.Test

class PromptBuilderTest {
    @Test fun includesAgeAndSelectedLearningMode() {
        val prompt = PromptBuilder.build("ayúdame", age = 7, mode = LearningMode.MATH)
        assertTrue(prompt.contains("7 años"))
        assertTrue(prompt.contains("matemáticas", ignoreCase = true))
    }

    @Test fun includesRecentConversationContext() {
        val prompt = PromptBuilder.build("¿y después?", listOf("assistant" to "Primero sumamos."))
        assertTrue(prompt.contains("Primero sumamos."))
    }
}
