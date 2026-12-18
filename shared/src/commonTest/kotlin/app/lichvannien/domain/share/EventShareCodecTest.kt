package app.lichvannien.domain.share

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EventShareCodecTest {

    @Test
    fun roundTripEncodeAndDecode_preservesFields() {
        val original = EventSharePayload(
            title = "Giỗ Ông Nội",
            dateIso = "2026-12-23",
            isLunar = true,
            lunarDay = 15,
            lunarMonth = 11,
            lunarLeap = false,
            repeatRule = "LUNAR_YEARLY",
            location = "Nhà thờ họ",
            notes = "Chuẩn bị hoa quả và mâm cơm",
        )
        val url = EventShareCodec.encodeToUrl(original)
        assertTrue(url.startsWith(EventShareCodec.URL_PREFIX))

        val decoded = EventShareCodec.decodeFromUrl(url)
        assertNotNull(decoded)
        assertEquals(original.title, decoded.title)
        assertEquals(original.dateIso, decoded.dateIso)
        assertEquals(original.isLunar, decoded.isLunar)
        assertEquals(original.lunarDay, decoded.lunarDay)
        assertEquals(original.lunarMonth, decoded.lunarMonth)
        assertEquals(original.location, decoded.location)
    }

    @Test
    fun oversizedAndMalformedPayloads_areRejectedSafely() {
        val hugeFragment = "A".repeat(6000)
        assertNull(EventShareCodec.decodeFromUrl("${EventShareCodec.URL_PREFIX}$hugeFragment"))
        assertNull(EventShareCodec.decodeFromUrl("https://example.com/not-valid"))
        assertNull(EventShareCodec.decodeFromUrl("${EventShareCodec.URL_PREFIX}!!!invalid!!!"))
    }

    @Test
    fun controlCharacters_areSanitized() {
        val dirty = EventSharePayload(
            title = "Lễ\u0000 Tết\u0007",
            dateIso = "2027-02-06",
            notes = "Ghi chú\u000B sạch",
        )
        val url = EventShareCodec.encodeToUrl(dirty)
        val decoded = EventShareCodec.decodeFromUrl(url)
        assertNotNull(decoded)
        assertEquals("Lễ Tết", decoded.title)
        assertEquals("Ghi chú sạch", decoded.notes)
    }
}
