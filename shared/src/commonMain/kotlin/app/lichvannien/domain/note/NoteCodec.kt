package app.lichvannien.domain.note

import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

@Serializable
private data class FmtV1Document(
    val v: Int = 1,
    val l: List<FmtV1Line> = emptyList(),
)

@Serializable
private data class FmtV1Line(
    val t: String = "p",
    val c: Boolean = false,
    val s: List<FmtV1Span> = emptyList(),
)

@Serializable
private data class FmtV1Span(
    val start: Int = 0,
    val end: Int = 0,
    val b: Boolean = false,
    val i: Boolean = false,
    val u: Boolean = false,
    @SerialName("st")
    val strike: Boolean = false,
    val h: Boolean = false,
)

/**
 * Serializer/deserializer for `day_note.format` (`fmt` v1 contract).
 * Clamps all decoded UTF-16 span offsets to `[0, content.length]` so corrupted
 * payloads can never throw `IndexOutOfBoundsException`.
 */
object NoteCodec {

    fun decode(content: String, formatJson: String?): RichNote {
        if (formatJson.isNullOrBlank()) return RichNote(text = content)
        val doc = runCatching {
            StaticContentRepository.DefaultJson.decodeFromString<FmtV1Document>(formatJson)
        }.getOrNull() ?: return RichNote(text = content)

        val lines = content.split('\n')
        val lineStarts = IntArray(lines.size)
        var cursor = 0
        for (idx in lines.indices) {
            lineStarts[idx] = cursor
            cursor += lines[idx].length + 1
        }

        val blocks = mutableMapOf<Int, BlockType>()
        val spans = mutableListOf<InlineSpan>()
        val len = content.length

        doc.l.forEachIndexed { lineIdx, lineFmt ->
            if (lineIdx < lines.size) {
                val blockType = BlockType.fromCode(lineFmt.t)
                if (blockType != BlockType.P) {
                    blocks[lineIdx] = blockType
                }
                val baseOffset = lineStarts[lineIdx]
                val lineEndOffset = (baseOffset + lines[lineIdx].length).coerceAtMost(len)
                lineFmt.s.forEach { rawSpan ->
                    val s = (baseOffset + rawSpan.start).coerceIn(0, lineEndOffset)
                    val e = (baseOffset + rawSpan.end).coerceIn(0, lineEndOffset)
                    if (e > s) {
                        val candidate = InlineSpan(
                            start = s,
                            end = e,
                            bold = rawSpan.b,
                            italic = rawSpan.i,
                            underline = rawSpan.u,
                            strike = rawSpan.strike,
                            highlight = rawSpan.h,
                        )
                        if (candidate.hasAnyStyle) {
                            spans += candidate
                        }
                    }
                }
            }
        }

        return RichNote(
            text = content,
            spans = SpanShifter.normalize(spans, len),
            lineBlocks = blocks,
        )
    }

    fun encodeFormat(note: RichNote): String? {
        if (note.spans.isEmpty() && note.lineBlocks.isEmpty()) return null
        val lines = note.text.split('\n')
        var cursor = 0
        val fmtLines = lines.mapIndexed { lineIdx, lineText ->
            val lineStart = cursor
            val lineEnd = lineStart + lineText.length
            cursor = lineEnd + 1

            val block = note.lineBlocks[lineIdx] ?: BlockType.P
            val lineSpans = note.spans.mapNotNull { span ->
                val clippedStart = maxOf(span.start, lineStart)
                val clippedEnd = minOf(span.end, lineEnd)
                if (clippedEnd > clippedStart && span.hasAnyStyle) {
                    FmtV1Span(
                        start = clippedStart - lineStart,
                        end = clippedEnd - lineStart,
                        b = span.bold,
                        i = span.italic,
                        u = span.underline,
                        strike = span.strike,
                        h = span.highlight,
                    )
                } else {
                    null
                }
            }
            FmtV1Line(
                t = block.code,
                c = block == BlockType.TODO && lineText.startsWith("[x] "),
                s = lineSpans,
            )
        }

        return StaticContentRepository.DefaultJson.encodeToString(
            FmtV1Document(v = 1, l = fmtLines),
        )
    }
}
