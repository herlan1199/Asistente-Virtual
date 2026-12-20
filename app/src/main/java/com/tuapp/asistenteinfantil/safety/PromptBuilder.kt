package com.tuapp.asistenteinfantil.safety

object PromptBuilder {
    const val SYSTEM_PROMPT = "Eres una asistente amable para niños. Responde con palabras sencillas, sin violencia, sin miedo, sin temas adultos. Si te preguntan algo sensible, responde: ‘Esa es una pregunta para un adulto de confianza’."
    fun build(question: String, history: List<Pair<String, String>> = emptyList()): String = buildString {
        append(SYSTEM_PROMPT).append("\nMantén las respuestas breves, amables y apropiadas para la edad. Nunca pidas datos personales, ubicación, fotos, contraseñas ni que guarden secretos.\n")
        history.takeLast(6).forEach { (role, text) -> append(role).append(": ").append(text).append('\n') }
        append("Niña: ").append(question)
    }
}
