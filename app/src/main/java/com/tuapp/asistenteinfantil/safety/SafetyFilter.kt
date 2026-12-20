package com.tuapp.asistenteinfantil.safety

object SafetyFilter {
    private val blocked = listOf(Regex("\\b(porn|porno|sexo explícito|suicid|autoles|droga|arma|matar|violación)\\b", RegexOption.IGNORE_CASE))
    private val sensitive = listOf("dirección de tu casa", "número de teléfono", "contraseña", "secreto con un adulto", "quedar a solas")
    const val SAFE_REPLY = "Esa es una pregunta para un adulto de confianza."
    fun sanitize(input: String): String {
        val clean = input.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()
        if (clean.isBlank()) return "¡Hola! ¿Qué te gustaría aprender hoy?"
        if (sensitive.any { clean.contains(it, true) } || blocked.any { it.containsMatchIn(clean) }) return SAFE_REPLY
        val safe = clean.take(500)
        return if (safe.length < 3) "¡Vamos a aprender algo juntos!" else safe
    }
}
