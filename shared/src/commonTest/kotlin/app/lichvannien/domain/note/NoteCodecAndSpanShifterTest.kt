package app.lichvannien.domain.note

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NoteCodecAndSpanShifterTest {

    @Test
    fun roundTripFmtV1_preservesVietnameseTextAndSpans() {
        val text = "Cúng Rằm tháng Chạp\n- Mua hoa tươi"
        val note = RichNote(
            text = text,
            spans = listOf(InlineSpan(start = 0, end = 8, bold = true)),
            lineBlocks = mapOf(0 to BlockType.H1, 1 to BlockType.UL),
        )
        val encoded = NoteCodec.encodeFormat(note)
        assertNotNull(encoded)
        val decoded = NoteCodec.decode(text, encoded)
        assertEquals(BlockType.H1, decoded.lineBlocks[0])
        assertEquals(BlockType.UL, decoded.lineBlocks[1])
        assertEquals(1, decoded.spans.size)
        assertEquals(0, decoded.spans.first().start)
        assertEquals(8, decoded.spans.first().end)
        assertTrue(decoded.spans.first().bold)
    }

    @Test
    fun shiftSpans_handlesUtf16SurrogatePairsSafely() {
        // Surrogate pair emoji has UTF-16 length 2
        val oldText = "Xin chào Việt Nam"
        val spans = listOf(InlineSpan(start = 9, end = 17, bold = true)) // "Việt Nam"
        val prefixInsert = "\uD83C\uDF38 " // 3 UTF-16 chars
        val newText = prefixInsert + oldText
        val shifted = SpanShifter.shiftSpans(oldText, newText, spans)
        assertEquals(1, shifted.size)
        assertEquals(12, shifted.first().start)
        assertEquals(20, shifted.first().end)
        assertEquals("Việt Nam", newText.substring(shifted.first().start, shifted.first().end))
    }

    @Test
    fun corruptedOutOfRangeSpans_areClampedWithoutCrashing() {
        val malformed = """{"v":1,"l":[{"t":"p","s":[{"start":-5,"end":999,"b":true}]}]}"""
        val decoded = NoteCodec.decode("Ngắn", malformed)
        assertEquals(1, decoded.spans.size)
        assertEquals(0, decoded.spans.first().start)
        assertEquals(4, decoded.spans.first().end)
    }
}
