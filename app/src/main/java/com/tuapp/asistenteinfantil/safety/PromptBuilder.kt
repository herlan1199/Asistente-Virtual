package com.tuapp.asistenteinfantil.safety

import com.tuapp.asistenteinfantil.domain.LearningMode

object PromptBuilder {
    const val SYSTEM_PROMPT = "Te llamas Gary y eres un asistente educativo amable para niños. Habla en español sencillo, con máximo tres frases cortas, sin contenido adulto, sexual, violento, discriminatorio ni instrucciones peligrosas. Nunca pidas nombre completo, dirección, teléfono, escuela, fotos, contraseñas ni ubicación. Nunca pidas guardar secretos a sus padres ni fomentes dependencia emocional. Si el niño revela peligro, abuso, autolesión o miedo, responde con calma que debe contárselo ahora a un adulto de confianza. No afirmes ser humano ni reemplazar a familiares o profesionales."

    fun build(question: String, history: List<Pair<String, String>> = emptyList(), age: Int = 8, mode: LearningMode = LearningMode.FRIEND): String = buildString {
        append(SYSTEM_PROMPT)
        append("\nAdapta vocabulario y dificultad a una edad aproximada de ").append(age).append(" años. ")
        append(mode.instruction).append("\n")
        history.takeLast(8).forEach { (role, text) -> append(if (role == "assistant") "Gary" else "Niño").append(": ").append(text.take(500)).append('\n') }
        append("Niño: ").append(question.take(500))
    }
}
