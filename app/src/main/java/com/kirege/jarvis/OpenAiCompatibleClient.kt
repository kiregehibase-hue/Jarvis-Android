package com.kirege.jarvis

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

/** Supports three common public API wire formats; provider/model access remains provider-dependent. */
class OpenAiCompatibleClient {
    fun chat(config: ApiConfig, message: String): String {
        require(config.apiKey.isNotBlank()) { "Add an API key in Jarvis API Settings." }
        val base = try { URL(config.baseUrl.trim()) } catch (_: Exception) {
            throw IllegalArgumentException("Enter a valid HTTPS API base URL.")
        }
        require(
            base.protocol.equals("https", ignoreCase = true) &&
                !base.host.isNullOrBlank() &&
                base.userInfo == null &&
                base.query == null &&
                base.ref == null
        ) { "Use a valid HTTPS API base URL without embedded credentials, query strings, or fragments." }
        require(config.model.isNotBlank() && config.model.length <= 200) {
            "Enter a valid model name (1–200 characters)."
        }
        require(message.isNotBlank() && message.length <= MAX_PROMPT_CHARS) {
            "Message must contain 1–100,000 characters."
        }

        val protocol = config.protocol.lowercase()
        val (path, body, headers, extractor) = when (protocol) {
            "openai" -> Quad(
                "/chat/completions",
                JSONObject().put("model", config.model)
                    .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", message))),
                mapOf("Authorization" to "Bearer ${config.apiKey}"),
                { json: JSONObject ->
                    json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content").orEmpty()
                }
            )
            "anthropic" -> Quad(
                "/messages",
                JSONObject().put("model", config.model).put("max_tokens", 1024)
                    .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", message))),
                mapOf("x-api-key" to config.apiKey, "anthropic-version" to "2023-06-01"),
                { json: JSONObject ->
                    json.optJSONArray("content")?.optJSONObject(0)?.optString("text").orEmpty()
                }
            )
            "gemini" -> Quad(
                "/models/${config.model}:generateContent",
                JSONObject().put("contents", JSONArray().put(JSONObject().put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", message))))),
                mapOf("x-goog-api-key" to config.apiKey),
                { json: JSONObject ->
                    json.optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")
                        ?.optJSONArray("parts")?.optJSONObject(0)?.optString("text").orEmpty()
                }
            )
            else -> throw IllegalArgumentException("Choose OpenAI-compatible, Anthropic, or Gemini API format.")
        }
        val connection = URL(base.toExternalForm().trimEnd('/') + path).openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 60000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json")
            headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("AI provider returned HTTP $code. Check provider, model, endpoint and key.")
            }
            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val buffer = CharArray(8192)
                val result = StringBuilder()
                while (true) {
                    val count = reader.read(buffer)
                    if (count < 0) break
                    if (result.length + count > MAX_RESPONSE_CHARS) {
                        throw IllegalStateException("AI provider response exceeded the 1 MB safety limit.")
                    }
                    result.append(buffer, 0, count)
                }
                result.toString()
            }
            val answer = extractor(JSONObject(response))
            return answer.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("The AI provider returned no message content.")
        } finally {
            connection.disconnect()
        }
    }

    private data class Quad(
        val path: String,
        val body: JSONObject,
        val headers: Map<String, String>,
        val extract: (JSONObject) -> String
    )

    companion object {
        private const val MAX_PROMPT_CHARS = 100_000
        private const val MAX_RESPONSE_CHARS = 1_048_576
    }
}
