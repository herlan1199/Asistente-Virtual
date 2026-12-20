package com.tuapp.asistenteinfantil.data.ai

class ModoDemoProvider : AiProvider {
    override val isDemo = true
    override suspend fun answer(question: String, history: List<Pair<String, String>>): String {
        val q = question.lowercase()
        return when {
            listOf("hola", "buenos días", "buenas").any(q::contains) -> "¡Hola! Me alegra mucho hablar contigo. ¿Qué te gustaría descubrir hoy?"
            "animal" in q -> "¡Los delfines son animales muy inteligentes! Se comunican con sonidos y viven en grupos llamados manadas."
            "planeta" in q || "espacio" in q -> "La Tierra es nuestro hogar y gira alrededor del Sol. ¡En el espacio hay muchísimas cosas por descubrir!"
            "suma" in q || "cuánto es" in q -> "¡Podemos resolverlo paso a paso! Primero contamos una cantidad y después añadimos la otra."
            "cuento" in q -> "Había una vez una pequeña estrella que quería iluminar los sueños de todos. Cada noche compartía su luz y hacía sonreír al cielo. ¡Fin!"
            else -> "¡Qué buena pregunta! No tengo conexión con la inteligencia artificial ahora mismo, pero podemos explorar el tema juntas. ¿Qué más quieres saber?"
        }
    }
}
