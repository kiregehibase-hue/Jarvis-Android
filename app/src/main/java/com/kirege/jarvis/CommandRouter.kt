package com.kirege.jarvis

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Small deterministic, on-device command router. No network calls. */
class CommandRouter(
    private val nowTime: () -> LocalTime = LocalTime::now,
    private val today: () -> LocalDate = LocalDate::now,
    private val locale: Locale = Locale.getDefault()
) {
    fun reply(input: String): String {
        val command = input.trim().lowercase(locale)
        if (command.isBlank()) return "I didn't catch that. Please try again."

        return when {
            command == "hello" || command == "hi" || command.startsWith("hello ") ->
                "Hello. I'm Jarvis, ready to help."
            command == "help" || command == "what can you do" ->
                "I can tell you the time or date, search the web, open phone settings and apps, prepare a call or text in the system app, open navigation, and set an alarm or timer. More skills are being added."
            command == "who are you" || command == "what is your name" ->
                "I'm Jarvis, your on-device Android assistant."
            command.contains("what time") || command == "time" || command.contains("current time") ->
                "It is " + nowTime().format(DateTimeFormatter.ofPattern("h:mm a", locale)) + "."
            command.contains("what date") || command == "date" || command.contains("today's date") ->
                "Today is " + today().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", locale)) + "."
            else -> "I heard you say: $input. I don't know that command yet."
        }
    }
}
