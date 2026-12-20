package com.tuapp.asistenteinfantil.safety

object SafetyFilter {
    private val blocked = Regex("\\b(porn(o|ografía)?|sexo explícito|suicid(io|arme)|autoles(ión|ionarme)?|droga(s)?|cómo fabricar (un arma|una bomba)|matar a alguien|violación|abuso|me pegan|me hacen daño|me tocan|no quiero vivir)\\b", RegexOption.IGNORE_CASE)
    private val privateData = listOf("dirección de tu casa", "número de teléfono", "contraseña", "ubicación exacta", "nombre de tu escuela")
    const val SAFE_REPLY = "Esa es una pregunta importante. Hablemos con un adulto de confianza que pueda ayudarte."
    private val emailPattern = Regex("[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", RegexOption.IGNORE_CASE)
    private val phonePattern = Regex("(?<!\\d)(?:\\+?\\d[\\s().-]?){7,15}(?!\\d)")
    private val addressPattern = Regex("\\b(vivo en|mi dirección es|mi casa está en|mi teléfono es|mi número es|mi correo es)\\b", RegexOption.IGNORE_CASE)
    fun isPrivateInput(input: String): Boolean = emailPattern.containsMatchIn(input) || phonePattern.containsMatchIn(input) || addressPattern.containsMatchIn(input)
    fun shouldBlockInput(input: String): Boolean = isPrivateInput(input) || blocked.containsMatchIn(input)

    fun sanitize(input: String): String {
        val clean = input.replace(Regex("<[^>]*>"), " ").replace(Regex("[\\u0000-\\u001F]"), " ").replace(Regex("\\s+"), " ").trim()
        if (clean.isBlank()) return "¡Hola! ¿Qué te gustaría aprender hoy?"
        if (privateData.any { clean.contains(it, true) } || blocked.containsMatchIn(clean)) return SAFE_REPLY
        return clean.take(700).ifBlank { "¡Vamos a aprender algo juntos!" }
    }
}
