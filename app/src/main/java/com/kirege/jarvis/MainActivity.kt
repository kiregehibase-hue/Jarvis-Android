package com.kirege.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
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
    private lateinit var messageInput: EditText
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
        messageInput = EditText(this).apply {
            hint = "Type a message or command"
            minLines = 1
            maxLines = 4
            setSingleLine(false)
        }
        val send = Button(this).apply {
            text = "Send"
            setOnClickListener {
                val message = messageInput.text.toString().trim()
                if (message.isBlank()) {
                    status.text = "Type a message or command first."
                } else {
                    messageInput.setText("")
                    respond(message)
                }
            }
        }
        layout.addView(status)
        layout.addView(button)
        layout.addView(messageInput)
        layout.addView(send)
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
                val query = if (command.startsWith("search for ")) command.substringAfter("search for ", "") else command.substringAfter("google ", "")
                if (query.isNotBlank()) openIntent(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))), "Searching the web for $query.") else null
            }
            command == "open wifi" || command == "wifi settings" -> openIntent(Intent(Settings.ACTION_WIFI_SETTINGS), "Opening Wi-Fi settings.")
            command == "open bluetooth" || command == "bluetooth settings" -> openIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Opening Bluetooth settings.")
            command == "open settings" || command == "phone settings" -> openIntent(Intent(Settings.ACTION_SETTINGS), "Opening phone settings.")
            command == "open alarm" || command == "set an alarm" -> openIntent(Intent(AlarmClock.ACTION_SET_ALARM), "Opening the alarm app.")
            command.startsWith("call ") -> {
                val number = command.substringAfter("call ").trim().filter { it.isDigit() || it in "+*#" }
                if (number.count { it.isDigit() } >= 3) {
                    openIntent(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)), "Opening the dialer. Review the number before placing the call.")
                } else null
            }
            command.startsWith("text ") -> {
                val number = command.substringAfter("text ").trim().filter { it.isDigit() || it in "+*#" }
                if (number.count { it.isDigit() } >= 3) {
                    openIntent(Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null)), "Opening the message composer. Jarvis will not send the message.")
                } else null
            }
            command.startsWith("navigate to ") -> {
                val destination = text.replaceFirst(Regex("^navigate to\\s+", RegexOption.IGNORE_CASE), "").trim()
                if (destination.isNotBlank()) {
                    openIntent(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(destination))), "Opening navigation for $destination.")
                } else null
            }
            command == "open camera" -> openIntent(Intent(MediaStore.ACTION_IMAGE_CAPTURE), "Opening the camera.")
            command == "open calendar" -> openIntent(Intent(Intent.ACTION_VIEW, CalendarContract.CONTENT_URI), "Opening the calendar.")
            command == "open contacts" -> openIntent(Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI), "Opening contacts.")
            command.startsWith("set timer ") -> {
                val match = Regex("(\\d+)\\s*(seconds?|minutes?|hours?)").find(command)
                val amount = match?.groupValues?.get(1)?.toLongOrNull()
                val unit = match?.groupValues?.get(2).orEmpty()
                val multiplier = when {
                    unit.startsWith("hour") -> 3600L
                    unit.startsWith("minute") -> 60L
                    else -> 1L
                }
                val seconds = amount?.times(multiplier)
                if (seconds != null && seconds in 1..86400) {
                    openIntent(Intent(AlarmClock.ACTION_SET_TIMER)
                        .putExtra(AlarmClock.EXTRA_LENGTH, seconds.toInt())
                        .putExtra(AlarmClock.EXTRA_SKIP_UI, false), "Opening a timer for $amount $unit.")
                } else null
            }
            command.startsWith("open website ") -> {
                val address = text.replaceFirst(Regex("^open website\\s+", RegexOption.IGNORE_CASE), "").trim()
                val url = if (address.startsWith("http://") || address.startsWith("https://")) address else "https://$address"
                openIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)), "Opening $address.")
            }
            else -> null
        }
        if (actionMessage != null) {
            status.text = actionMessage
            tts?.speak(actionMessage, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
            return
        }
        val localReply = commandRouter.reply(text)
        if (localReply.startsWith("I heard you say:")) {
            askCloud(text)
        } else {
            status.text = localReply
            tts?.speak(localReply, TextToSpeech.QUEUE_FLUSH, null, "jarvis-response")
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
            if ((result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) &&
                ::status.isInitialized
            ) {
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
