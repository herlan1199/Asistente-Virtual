package com.tuapp.asistenteinfantil.data.ai

data class AiProviderConfig(
    val provider: String = "demo",
    val geminiKey: String = "",
    val openAiKey: String = "",
    val model: String = ""
)

interface AiProvider {
    val isDemo: Boolean
    suspend fun answer(question: String, history: List<Pair<String, String>> = emptyList()): String
}

class DemoProvider : AiProvider {
    override val isDemo = true
    override suspend fun answer(question: String, history: List<Pair<String,String>>): String {
        val q = question.lowercase()
        return when {
            "adivinanza" in q || "quiz" in q -> "¡Adivina! Tengo agujas y no sé coser. ¿Qué soy?"
            "canción" in q || "cancion" in q -> "Sol de la mañana, brilla sin parar; Gary y sus amigos salen a explorar. ¡La la la, vamos a aprender y a jugar!"
            "matemáticas" in q || "matematicas" in q || "cuánto" in q || "cuanto" in q -> "¡Vamos paso a paso! Si tienes 3 manzanas y consigues 2 más, ¿cuántas tienes?"
            "inglés" in q || "ingles" in q || "english" in q -> "En inglés, hola se dice hello. ¡Repítelo conmigo: he-lou!"
            "cuento" in q || "historia" in q -> "Había una vez una pequeña estrella que quería conocer el océano. ¿La ayudamos a encontrar el camino?"
            "curiosidad" in q -> "¡Dato curioso! Las abejas pueden comunicar dónde hay flores mediante movimientos llamados danza de las abejas."
            "animal" in q -> "¡Los pulpos tienen tres corazones! Dos ayudan a mover la sangre por las branquias y uno por el resto del cuerpo."
            "color" in q -> "¡Los colores hacen el mundo más divertido! El amarillo nos recuerda al Sol. ¿Cuál es tu favorito?"
            "hola" in q -> "¡Hola! Soy Gary. ¿Qué te gustaría descubrir hoy?"
            else -> "¡Qué buena pregunta! Ahora estoy en modo demostración. Podemos jugar con una adivinanza, aprender matemáticas o inventar un cuento."
        }
    }
}

object AiProviderFactory {
    fun create(config: AiProviderConfig): AiProvider = when (config.provider.lowercase()) {
        "gemini" -> if (config.geminiKey.isBlank()) DemoProvider() else GeminiProvider(config.geminiKey, config.model.ifBlank { "gemini-2.5-flash" })
        "openai" -> if (config.openAiKey.isBlank()) DemoProvider() else OpenAiProvider(config.openAiKey, config.model.ifBlank { "gpt-4o-mini" })
        else -> DemoProvider()
    }
}
