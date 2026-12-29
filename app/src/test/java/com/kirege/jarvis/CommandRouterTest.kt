package com.kirege.jarvis

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

class CommandRouterTest {
    private val router = CommandRouter(
        nowTime = { LocalTime.of(14, 5) },
        today = { LocalDate.of(2026, 11, 26) },
        locale = Locale.US
    )

    @Test fun greetingIsRecognized() {
        assertEquals("Hello. I'm Jarvis, ready to help.", router.reply("Hi"))
    }

    @Test fun timeCommandUsesProvidedClock() {
        assertEquals("It is 2:05 PM.", router.reply("What time is it?"))
    }

    @Test fun dateCommandUsesProvidedDate() {
        assertEquals("Today is Thursday, November 26, 2026.", router.reply("what date is it"))
    }

    @Test fun helpCommandListsAvailableLocalSkills() {
        assertEquals(
            "I can tell you the time or date, search the web, open phone settings and apps, prepare a call or text in the system app, open navigation, and set an alarm or timer. More skills are being added.",
            router.reply("help")
        )
    }

    @Test fun assistantIdentityIsExplainedLocally() {
        assertEquals("I'm Jarvis, your on-device Android assistant.", router.reply("who are you"))
    }

    @Test fun blankInputGetsRecoveryPrompt() {
        assertEquals("I didn't catch that. Please try again.", router.reply("  "))
    }

    @Test fun unknownCommandIsNotPretendedToBeExecuted() {
        assertEquals("I heard you say: open settings. I don't know that command yet.", router.reply("open settings"))
    }
}
