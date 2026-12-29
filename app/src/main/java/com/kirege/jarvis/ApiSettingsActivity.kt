package com.kirege.jarvis

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class ApiSettingsActivity : Activity() {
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
            text = "AI PROVIDER SETTINGS\nOpenAI-compatible API"
            textSize = 22f
        })
        page.addView(TextView(this).apply {
            text = "Choose a protocol: openai, anthropic, or gemini. Use the matching HTTPS API base URL and model name from your provider."
            textSize = 14f
        })
        endpoint = field("Base URL", config.baseUrl)
        model = field("Model name", config.model)
        protocol = field("API format: openai / anthropic / gemini", config.protocol)\n        key = field("API key (leave blank to keep the saved key)", "").apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        page.addView(endpoint)
        page.addView(model)
        page.addView(key)
        page.addView(Button(this).apply {
            text = "Save API settings"
            setOnClickListener {
                try {
                    store.save(endpoint.text.toString(), model.text.toString(), key.text.toString(), protocol.text.toString())
                    key.setText("")
                    Toast.makeText(this@ApiSettingsActivity, "API settings saved securely.", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: IllegalArgumentException) {
                    Toast.makeText(this@ApiSettingsActivity, e.message, Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this@ApiSettingsActivity, "Could not save settings securely.", Toast.LENGTH_LONG).show()
                }
            }
        })
        page.addView(Button(this).apply {
            text = "Remove saved API key"
            setOnClickListener {
                store.clearApiKey()
                Toast.makeText(this@ApiSettingsActivity, "Saved API key removed.", Toast.LENGTH_SHORT).show()
            }
        })
        page.addView(Button(this).apply {
            text = "Back"
            setOnClickListener { finish() }
        })
        setContentView(page)
    }

    private fun field(hintText: String, value: String): EditText = EditText(this).apply {
        hint = hintText
        setText(value)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}
