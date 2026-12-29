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
        assertEquals("Use a valid HTTPS API base URL without embedded credentials, query strings, or fragments.", error.message)
    }

    @Test fun rejectsEndpointWithEmbeddedCredentials() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            client.chat(ApiConfig(baseUrl = "https://user:pass@example.com/v1", apiKey = "test-key"), "hello")
        }
        assertEquals("Use a valid HTTPS API base URL without embedded credentials, query strings, or fragments.", error.message)
    }

    @Test fun rejectsEndpointWithQueryOrFragment() {
        listOf("https://example.com/v1?token=secret", "https://example.com/v1#fragment").forEach { endpoint ->
            val error = assertThrows(IllegalArgumentException::class.java) {
                client.chat(ApiConfig(baseUrl = endpoint, apiKey = "test-key"), "hello")
            }
            assertEquals("Use a valid HTTPS API base URL without embedded credentials, query strings, or fragments.", error.message)
        }
    }

    @Test fun rejectsUnknownProtocol() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            client.chat(ApiConfig(apiKey = "test-key", protocol = "unknown"), "hello")
        }
        assertEquals("Choose OpenAI-compatible, Anthropic, or Gemini API format.", error.message)
    }

    @Test fun rejectsBlankPromptBeforeNetworkAccess() {
        val error = assertThrows(IllegalArgumentException::class.java) {
            client.chat(ApiConfig(apiKey = "test-key"), " ")
        }
        assertEquals("Message must contain 1–100,000 characters.", error.message)
    }
}
