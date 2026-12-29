package com.kirege.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import org.json.JSONObject
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private val commandRouter = CommandRouter()
    private val apiExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var apiRequest: Future<*>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        status = TextView(this).apply {
            text = "Jarvis is ready. Tap the microphone to speak."
            textSize = 20f
        }
        val button = Button(this).apply {
            text = "🎙 Speak"
            setOnClickListener { startListening() }
        }
        val apiSettings = Button(this).apply {
            text = "AI API Settings"
            setOnClickListener { startActivity(Intent(this@MainActivity, ApiSettingsActivity::class.java)) }
        }
        layout.addView(status)
        layout.addView(button)
        layout.addView(apiSettings)
        val agents = Button(this).apply {
            text = "Agents & Tasks"
            setOnClickListener { startActivity(Intent(this@MainActivity, AgentDashboardActivity::class.java)) }
        }
        layout.addView(agents)
        setContentView(layout)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
        }
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Microphone permission is required. Please grant it and try again."
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition is unavailable on this device. Check your speech service."
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { speech ->
            speech.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status.text = "Listening…" }
                override fun onResults(results: Bundle?) {
                    val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (heard.isBlank()) {
                        status.text = "I didn't catch that. Please try again."
                    } else {
                        status.text = "You said: $heard"
                        respond(heard)
                    }
                }
                override fun onError(error: Int) {
                    status.text = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I didn't catch that. Please try again."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech service network error. Check your connection or offline speech settings."
                        else -> "Speech input error ($error). Please try again."
                    }
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            }
            try {
                speech.startListening(intent)
            } catch (_: Exception) {
                status.text = "Could not start speech recognition. Check microphone permission and speech services."
                recognizer?.destroy()
                recognizer = null
            }
        }
    }

    private fun respond(text: String) {
        val command = text.trim().lowercase(Locale.ROOT)
        val actionMessage = when {
            command.startsWith("search for ") || command.startsWith("google ") -> {
                val query = if (command.startsWith("search for ")) text.substringAfter("search for ", "") else text.substringAfter("google ", "")
                if (query.isNotBlank()) openIntent(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))), "Searching the web for $query.") else null
            }
            command == "open wifi" || command == "wifi settings" -> openIntent(Intent(Settings.ACTION_WIFI_SETTINGS), "Opening Wi-Fi settings.")
            command == "open bluetooth" || command == "bluetooth settings" -> openIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Opening Bluetooth settings.")
            command == "open settings" || command == "phone settings" -> openIntent(Intent(Settings.ACTION_SETTINGS), "Opening phone settings.")
            command == "open alarm" || command == "set an alarm" -> openIntent(Intent("android.intent.action.SET_ALARM"), "Opening the alarm app.")
            command.startsWith("open website ") -> {
                val address = text.substringAfter("open website ").trim()
                val url = if (address.startsWith("http://") || address.startsWith("https://")) address else "https://$address"
                openIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)), "Opening $address.")
            }
            else -> null
        }
        if (actionMessage == null) {
            askCloud(text)
        } else {
            status.text = actionMessage
            tts?.speak(actionMessage, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
        }
    }

    private fun askCloud(message: String) {
        val config = try {
            ApiConfigStore(this).load()
        } catch (_: Exception) {
            ApiConfig()
        }
        if (config.apiKey.isBlank()) {
            val answer = commandRouter.reply(message) + " Add a compatible API key in AI API Settings to enable cloud AI."
            status.text = answer
            tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
            return
        }
        status.text = "Thinking with configured AI provider…"
        apiRequest?.cancel(true)
        apiRequest = apiExecutor.submit {
            val answer = try {
                OpenAiCompatibleClient().chat(config, message)
            } catch (e: Exception) {
                when (e) {
                    is IllegalArgumentException -> e.message ?: "Check your API settings."
                    is IllegalStateException -> e.message ?: "The AI provider could not answer."
                    else -> "Could not reach the AI provider. Check your connection and API settings."
                }
            }
            Handler(Looper.getMainLooper()).post {
                if (isFinishing || isDestroyed) return@post
                status.text = answer
                tts?.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
            }
        }
    }

    private fun openIntent(intent: Intent, successMessage: String): String {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            successMessage
        } catch (_: Exception) {
            "I couldn't open that on this device."
        }
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.getDefault())
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                status.text = "Your device's selected text-to-speech language is unavailable."
            }
        }
    }

    override fun onDestroy() {
        apiRequest?.cancel(true)
        apiExecutor.shutdownNow()
        recognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}
