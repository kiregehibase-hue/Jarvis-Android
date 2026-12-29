package com.kirege.jarvis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class OpenAiCompatibleClientTest {
    private val client = OpenAiCompatibleClient()

    @Test fun rejectsMissingApiKeyBeforeNetworkAccess() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            client.chat(ApiConfig(apiKey = ""), "hello")
        }
        assertEquals("Add an API key in Jarvis API Settings.", error.message)
    }

    @Test fun rejectsNonHttpsEndpoint() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            client.chat(ApiConfig(baseUrl = "http://localhost", apiKey = "test-key"), "hello")
        }
        assertEquals("API endpoint must use HTTPS.", error.message)
    }

    @Test fun rejectsUnknownProtocol() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            client.chat(ApiConfig(apiKey = "test-key", protocol = "unknown"), "hello")
        }
        assertEquals("Choose OpenAI-compatible, Anthropic, or Gemini API format.", error.message)
    }
}
