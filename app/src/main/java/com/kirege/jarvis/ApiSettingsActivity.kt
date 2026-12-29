package com.kirege.jarvis

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future

class ApiSettingsActivity : Activity() {
    private val testExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var testRequest: Future<*>? = null
    private lateinit var endpoint: EditText
    private lateinit var model: EditText
    private lateinit var key: EditText
    private lateinit var protocol: EditText
    private lateinit var store: ApiConfigStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = ApiConfigStore(this)
        val config = store.load()
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
        }
        page.addView(TextView(this).apply {
            text = "AI PROVIDER SETTINGS\nOpenAI-compatible, Anthropic, or Gemini"
            textSize = 22f
        })
        page.addView(TextView(this).apply {
            text = "Choose protocol openai, anthropic, or gemini. Enter the matching HTTPS base URL and model name from your provider. Testing sends a short prompt and may incur provider usage charges."
            textSize = 14f
        })
        endpoint = field("Base URL", config.baseUrl)
        model = field("Model name", config.model)
        protocol = field("API format: openai / anthropic / gemini", config.protocol)
        key = field("API key (leave blank to keep the saved key)", "").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        page.addView(endpoint)
        page.addView(model)
        page.addView(protocol)
        page.addView(key)
        page.addView(Button(this).apply {
            text = "Save API settings"
            setOnClickListener {
                try {
                    store.save(endpoint.text.toString(), model.text.toString(), key.text.toString(), protocol.text.toString())
                    key.setText("")
                    Toast.makeText(this@ApiSettingsActivity, "API settings saved securely.", Toast.LENGTH_SHORT).show()
                } catch (e: IllegalArgumentException) {
                    Toast.makeText(this@ApiSettingsActivity, e.message, Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this@ApiSettingsActivity, "Could not save settings securely.", Toast.LENGTH_LONG).show()
                }
            }
        })
        page.addView(Button(this).apply {
            text = "Test API connection"
            setOnClickListener { testConnection() }
        })
        page.addView(Button(this).apply {
            text = "Remove saved API key"
            setOnClickListener {
                store.clearApiKey()
                key.setText("")
                Toast.makeText(this@ApiSettingsActivity, "Saved API key removed.", Toast.LENGTH_SHORT).show()
            }
        })
        page.addView(Button(this).apply {
            text = "Back"
            setOnClickListener { finish() }
        })
        setContentView(ScrollView(this).apply { addView(page) })
    }

    private fun testConnection() {
        try {
            store.save(endpoint.text.toString(), model.text.toString(), key.text.toString(), protocol.text.toString())
            key.setText("")
            val config = store.load()
            if (config.apiKey.isBlank()) {
                Toast.makeText(this, "Enter an API key first.", Toast.LENGTH_LONG).show()
                return
            }
            Toast.makeText(this, "Testing provider connection…", Toast.LENGTH_SHORT).show()
            testRequest?.cancel(true)
            testRequest = testExecutor.submit {
                val result = try {
                    OpenAiCompatibleClient().chat(config, "Reply with exactly: OK")
                    "API connection succeeded."
                } catch (e: Exception) {
                    e.message ?: "API connection failed. Check settings."
                }
                Handler(Looper.getMainLooper()).post {
                    if (!isFinishing && !isDestroyed) Toast.makeText(this, result, Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, e.message ?: "Could not test API settings.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        testRequest?.cancel(true)
        testExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun field(hintText: String, value: String): EditText = EditText(this).apply {
        hint = hintText
        setText(value)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}
