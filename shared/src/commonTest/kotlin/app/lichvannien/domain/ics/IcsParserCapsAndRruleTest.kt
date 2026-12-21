package app.lichvannien.domain.ics

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IcsParserCapsAndRruleTest {

    private val refDate = IsoDate(2026, 4, 15)

    @Test
    fun unfoldsFoldedLinesAndResolvesTimezone() {
        val ics = "BEGIN:VCALENDAR\r\n" +
            "VERSION:2.0\r\n" +
            "X-WR-CALNAME:Lich\\, Gia Dinh\r\n" +
            "BEGIN:VEVENT\r\n" +
            "UID:uid-folded-1\r\n" +
            "DTSTART;TZID=Asia/Ho_Chi_Minh:20260501T083000\r\n" +
            "DTEND;TZID=Asia/Ho_Chi_Minh:20260501T093000\r\n" +
            "SUMMARY:Hop Mat\r\n" +
            " Dau Nam\r\n" +
            "END:VEVENT\r\n" +
            "END:VCALENDAR"

        val result = IcsParser.parse(ics, refDate)
        assertNull(result.error)
        assertEquals("Lich, Gia Dinh", result.calendarName)
        assertEquals(1, result.events.size)
        assertEquals("Hop MatDau Nam", result.events.first().title)
        assertEquals(IsoDate(2026, 5, 1), result.events.first().startDate)
    }

    @Test
    fun rejectsPayloadsOverTwoMiB() {
        val oversized = "A".repeat(IcsParser.MAX_PAYLOAD_BYTES + 16)
        val result = IcsParser.parse(oversized, refDate)
        assertIs<ImportError.PayloadTooLarge>(result.error)
    }

    @Test
    fun rejectsUnboundedSecondlyRruleBomb() {
        val bomb = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:bomb-1
            DTSTART:20260501T000000Z
            SUMMARY:Calendar Bomb
            RRULE:FREQ=SECONDLY
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val result = IcsParser.parse(bomb, refDate)
        assertIs<ImportError.StepLimitExceeded>(result.error)
    }

    @Test
    fun blocksPrivateNetworkSsrfAndNormalizesWebcal() {
        val (okUrl, okErr) = IcsParser.validateAndNormalizeFeedUrl("webcal://calendars.icloud.com/holidays/vn_vi.ics")
        assertNull(okErr)
        assertEquals("https://calendars.icloud.com/holidays/vn_vi.ics", okUrl)

        val (_, loopbackErr) = IcsParser.validateAndNormalizeFeedUrl("https://127.0.0.1/secret.ics")
        assertNotNull(loopbackErr)

        val (_, lanErr) = IcsParser.validateAndNormalizeFeedUrl("https://192.168.1.10/feed.ics")
        assertNotNull(lanErr)

        val (_, httpErr) = IcsParser.validateAndNormalizeFeedUrl("http://example.com/feed.ics")
        assertNotNull(httpErr)
    }

    @Test
    fun flagsDuplicateUidAndExpandsBoundedRrule() {
        val ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:dup-uid-1
            DTSTART;VALUE=DATE:20260501
            SUMMARY:Hop Dinh Ky
            RRULE:FREQ=MONTHLY;COUNT=3
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val result = IcsParser.parse(ics, refDate, existingUids = setOf("dup-uid-1"))
        assertNull(result.error)
        assertEquals(3, result.events.size)
        assertTrue(result.events.all { it.isDuplicateUid })
    }
}
