package com.kirege.jarvis

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class OpenAiCompatibleClient {
    fun chat(config: ApiConfig, message: String): String {
        require(config.apiKey.isNotBlank()) { "Add an API key in Jarvis API Settings." }
        require(config.baseUrl.startsWith("https://", ignoreCase = true)) { "API endpoint must use HTTPS." }
        val endpoint = config.baseUrl.trimEnd('/') + "/chat/completions"
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 60000
            connection.doOutput = true
            connection.setRequestProperty("Authorization", "Bearer ${config.apiKey}")
            connection.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject()
                .put("model", config.model)
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", message)))
                .toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("AI provider returned HTTP $code. Check provider, model, endpoint and key.")
            }
            val json = JSONObject(response)
            return json.optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                ?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("The AI provider returned no message content.")
        } finally {
            connection.disconnect()
        }
    }
}
