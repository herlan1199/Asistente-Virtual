package com.tuapp.asistenteinfantil.domain

import com.tuapp.asistenteinfantil.data.local.ChatMessage

data class AssistantState(
    val messages: List<ChatMessage> = emptyList(),
    val demoMode: Boolean = true,
    val listening: Boolean = false,
    val microphoneEnabled: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
    val dailyCount: Int = 0,
    val dailyLimit: Int = 30,
    val childAge: Int = 8,
    val memoryEnabled: Boolean = false,
    val quietHoursEnabled: Boolean = false,
    val selectedMode: LearningMode = LearningMode.FRIEND,
)

enum class LearningMode(val label: String, val instruction: String) {
    FRIEND("Charlar", "Conversa de forma amable y breve."),
    STORIES("Cuentos", "Crea una historia infantil breve, positiva y participativa."),
    MATH("Matemáticas", "Enseña matemáticas con un ejemplo sencillo y una pregunta para practicar."),
    ENGLISH("Inglés", "Enseña inglés básico con una palabra o frase, traducción y pronunciación aproximada."),
    QUIZ("Adivinanzas", "Propón una adivinanza infantil y espera la respuesta antes de revelar la solución."),
    SONGS("Canciones", "Crea una canción infantil original, breve, alegre y fácil de repetir."),
    CURIOSITY("Curiosidades", "Comparte una curiosidad educativa apropiada para niños."),
}
