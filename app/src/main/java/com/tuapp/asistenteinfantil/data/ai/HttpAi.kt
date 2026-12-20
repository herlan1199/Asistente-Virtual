package com.tuapp.asistenteinfantil.data.ai

import com.tuapp.asistenteinfantil.safety.PromptBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal suspend fun postJson(endpoint: String, key: String, body: JSONObject, headers: Map<String,String> = emptyMap()): String = withContext(Dispatchers.IO) {
    val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"; connectTimeout = 15000; readTimeout = 20000; doOutput = true
        setRequestProperty("Content-Type", "application/json")
        if (key.isNotBlank()) setRequestProperty("x-goog-api-key", key)
        headers.forEach { (k,v) -> setRequestProperty(k,v) }
    }
    try {
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        if (connection.responseCode !in 200..299) throw IllegalStateException("El servicio de IA no pudo responder (${connection.responseCode}).")
        response
    } finally { connection.disconnect() }
}

class GeminiProvider(private val apiKey: String, private val model: String = "gemini-2.5-flash") : AiProvider {
    override val isDemo = false
    override suspend fun answer(question: String, history: List<Pair<String,String>>): String {
        val safety = JSONArray().apply {
            listOf("HARM_CATEGORY_HARASSMENT", "HARM_CATEGORY_HATE_SPEECH", "HARM_CATEGORY_SEXUALLY_EXPLICIT", "HARM_CATEGORY_DANGEROUS_CONTENT", "HARM_CATEGORY_CIVIC_INTEGRITY").forEach { put(JSONObject().put("category", it).put("threshold", "BLOCK_LOW_AND_ABOVE")) }
        }
        val prompt = PromptBuilder.build(question, history)
        val body = JSONObject().put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", PromptBuilder.SYSTEM_PROMPT))))
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
            .put("safetySettings", safety).put("generationConfig", JSONObject().put("temperature", 0.4).put("maxOutputTokens", 1024))
        val raw = postJson("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent", apiKey, body)
        val obj = JSONObject(raw)
        return obj.optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text").orEmpty().ifBlank { "Esa es una pregunta para un adulto de confianza." }
    }
}

class OpenAiProvider(private val apiKey: String, private val model: String = "gpt-4o-mini") : AiProvider {
    override val isDemo = false
    override suspend fun answer(question: String, history: List<Pair<String,String>>): String {
        val messages = JSONArray().put(JSONObject().put("role", "system").put("content", PromptBuilder.SYSTEM_PROMPT))
        history.takeLast(6).forEach { (role, text) -> messages.put(JSONObject().put("role", if (role == "assistant") "assistant" else "user").put("content", text)) }
        messages.put(JSONObject().put("role", "user").put("content", question))
        val body = JSONObject().put("model", model).put("messages", messages).put("max_tokens", 220).put("temperature", 0.4)
        val raw = postJson("https://api.openai.com/v1/chat/completions", "", body, mapOf("Authorization" to "Bearer $apiKey"))
        return JSONObject(raw).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content").orEmpty()
    }
}
