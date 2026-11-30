package ir.pinbom.app

import ir.pinbom.app.data.chat.ChatMessage
import ir.pinbom.app.ui.components.CHAT_BODY_LIMIT
import ir.pinbom.app.ui.components.ChatEmojiPalette
import ir.pinbom.app.ui.components.ChatEnterAction
import ir.pinbom.app.ui.components.chatEnterAction
import ir.pinbom.app.ui.screens.ChatTimelineRow
import ir.pinbom.app.ui.screens.chatClockOf
import ir.pinbom.app.ui.screens.chatDayKey
import ir.pinbom.app.ui.screens.chatDaysBetween
import ir.pinbom.app.ui.screens.chatTimeline
import ir.pinbom.app.ui.screens.chatWaveform
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * The chat timeline and its formatting rules, with no device involved.
 *
 * The bug class this guards: chat timestamps arrive as ISO-8601 with an offset
 * (and older servers send a bare "HH:mm"), so a naive `substring` puts a
 * message sent at 09:05 UTC into the wrong day for a reader in Tehran or
 * Berlin — and the day pill then repeats mid-conversation.
 */
class ChatTimelineTest {

    private val tehran = TimeZone.getTimeZone("Asia/Tehran")
    private lateinit var originalZone: TimeZone

    /* The timeline reads the device zone; pin it so the assertions are about
     * the code, not about where CI happens to run. */
    @Before
    fun pinZone() {
        originalZone = TimeZone.getDefault()
        TimeZone.setDefault(tehran)
    }

    @After
    fun restoreZone() {
        TimeZone.setDefault(originalZone)
    }

    private fun message(id: String, at: String, body: String = "hi") = ChatMessage(
        id = id,
        conversation_id = "c1",
        sender_id = 1,
        body = body,
        created_at = at,
    )

    @Test
    fun `the day pill follows the local calendar day`() {
        // 21:00 UTC is already the next day in Tehran (UTC+3:30).
        val messages = listOf(
            message("1", "2026-11-30T20:00:00Z"),
            message("2", "2026-11-30T21:00:00Z"),
        )
        val rows = chatTimeline(messages)

        val days = rows.filterIsInstance<ChatTimelineRow.Day>().map { it.dayKey }
        assertEquals(listOf("2026-11-30", "2026-12-01"), days)
        assertEquals(listOf("day:2026-11-30", "msg:1", "day:2026-12-01", "msg:2"), rows.map { it.key })
    }

    @Test
    fun `an offset timestamp keeps its own instant`() {
        assertEquals("2026-11-30", chatDayKey("2026-11-30T10:04:00+03:30", tehran))
        // 2026-11-30T23:30+03:30 is 20:00 UTC — still the 30th.
        assertEquals("2026-11-30", chatDayKey("2026-11-30T23:30:00+03:30", tehran))
        // A `Z` suffix must not be trimmed into a naive local time.
        assertEquals("2026-12-01", chatDayKey("2026-12-01T00:10:00Z", tehran))
    }

    @Test
    fun `an unparseable timestamp adds no day pill and no fake clock`() {
        val rows = chatTimeline(listOf(message("x", "not a date")))
        assertTrue(rows.filterIsInstance<ChatTimelineRow.Day>().isEmpty())
        assertEquals("", chatDayKey("garbage"))
    }

    @Test
    fun `the clock is the local hh mm and legacy values still read`() {
        assertEquals("13:34", chatClockOf("2026-11-30T10:04:00Z", tehran))
        assertEquals("09:05", chatClockOf("09:05", tehran))
        /* No offset means UTC (what the server writes): 09:05Z is 12:35 in Tehran. */
        assertEquals("12:35", chatClockOf("2026-11-30 09:05", tehran))
        /* Go's RFC3339Nano and Instant.toString() carry more than three fraction digits. */
        assertEquals("13:34", chatClockOf("2026-11-30T10:04:00.123456789Z", tehran))
        assertEquals("13:34", chatClockOf("2026-11-30T13:34:00.123456+03:30", tehran))
        assertEquals("", chatClockOf("", tehran))
    }

    @Test
    fun `day distance counts calendar days, not hours`() {
        assertEquals(0, chatDaysBetween("2026-11-30", "2026-11-30"))
        assertEquals(1, chatDaysBetween("2026-11-29", "2026-11-30"))
        assertEquals(31, chatDaysBetween("2026-10-30", "2026-11-30"))
        assertEquals(null, chatDaysBetween("", "2026-11-30"))
        assertEquals(null, chatDaysBetween("30-11-2026", "2026-11-30"))
    }

    @Test
    fun `the voice waveform is stable, in range and the right length`() {
        val a = chatWaveform("media/voice/1.m4a")
        val b = chatWaveform("media/voice/1.m4a")
        val other = chatWaveform("media/voice/2.m4a")
        assertEquals(26, a.size)
        assertEquals(a, b)
        assertNotEquals(a, other)
        assertTrue(a.all { it in 0.25f..1.0f })
    }

    @Test
    fun `enter sends on a hardware keyboard only with text and no shift`() {
        assertEquals(ChatEnterAction.Send, chatEnterAction(shiftPressed = false, hasText = true))
        assertEquals(ChatEnterAction.NewLine, chatEnterAction(shiftPressed = false, hasText = false))
        assertEquals(ChatEnterAction.NewLine, chatEnterAction(shiftPressed = true, hasText = true))
    }

    @Test
    fun `the emoji palette never exceeds the message limit and is not empty`() {
        assertTrue(ChatEmojiPalette.categories.isNotEmpty())
        assertTrue(ChatEmojiPalette.categories.all { it.emojis.isNotEmpty() })
        val atLimit = "a".repeat(CHAT_BODY_LIMIT)
        assertEquals(CHAT_BODY_LIMIT, ChatEmojiPalette.append(atLimit, "❤️").length)
        assertEquals("hi😀", ChatEmojiPalette.append("hi", "😀"))
        assertTrue(ChatEmojiPalette.quick.all { it.isNotBlank() })
        // Every quick reaction should also exist in the panel it opens.
        val panel = ChatEmojiPalette.categories.flatMap { it.emojis }.toSet()
        assertTrue(ChatEmojiPalette.quick.all { it in panel })
    }
}
