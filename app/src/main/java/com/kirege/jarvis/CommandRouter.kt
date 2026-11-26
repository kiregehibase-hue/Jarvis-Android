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
            command.contains("what time") || command == "time" || command.contains("current time") ->
                "It is " + nowTime().format(DateTimeFormatter.ofPattern("h:mm a", locale)) + "."
            command.contains("what date") || command == "date" || command.contains("today's date") ->
                "Today is " + today().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", locale)) + "."
            else -> "I heard you say: $input. I don't know that command yet."
        }
    }
}
