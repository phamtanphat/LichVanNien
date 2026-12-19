package app.lichvannien.domain.note

/**
 * UTF-16 code-unit span shifter and coalescer.
 * Safely handles Vietnamese combining marks and UTF-16 surrogate pairs.
 */
object SpanShifter {

    fun shiftSpans(
        oldText: String,
        newText: String,
        spans: List<InlineSpan>,
    ): List<InlineSpan> {
        if (spans.isEmpty() || oldText == newText) return normalize(spans, newText.length)
        if (newText.isEmpty()) return emptyList()

        val oldLen = oldText.length
        val newLen = newText.length
        val minLen = minOf(oldLen, newLen)

        var prefix = 0
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix += 1
        }

        var suffix = 0
        while (
            suffix < (minLen - prefix) &&
            oldText[oldLen - 1 - suffix] == newText[newLen - 1 - suffix]
        ) {
            suffix += 1
        }

        val editStart = prefix
        val oldEditEnd = oldLen - suffix
        val delta = newLen - oldLen

        val shifted = spans.mapNotNull { span ->
            val nextStart = adjustOffset(span.start, editStart, oldEditEnd, delta, isEnd = false)
            val nextEnd = adjustOffset(span.end, editStart, oldEditEnd, delta, isEnd = true)
            val clampedStart = nextStart.coerceIn(0, newLen)
            val clampedEnd = nextEnd.coerceIn(0, newLen)
            if (clampedEnd > clampedStart && span.hasAnyStyle) {
                span.copy(start = clampedStart, end = clampedEnd)
            } else {
                null
            }
        }
        return normalize(shifted, newLen)
    }

    fun toggleStyle(
        spans: List<InlineSpan>,
        rangeStart: Int,
        rangeEnd: Int,
        style: InlineStyle,
        textLength: Int,
    ): List<InlineSpan> {
        val start = rangeStart.coerceIn(0, textLength)
        val end = rangeEnd.coerceIn(0, textLength)
        if (end <= start) return normalize(spans, textLength)

        val normalized = normalize(spans, textLength)
        val alreadyActive = normalized.any { it.start <= start && it.end >= end && hasStyle(it, style) }
        val nextValue = !alreadyActive

        val updated = mutableListOf<InlineSpan>()
        var covered = false
        for (span in normalized) {
            if (span.end <= start || span.start >= end) {
                updated += span
            } else {
                if (span.start < start) {
                    updated += span.copy(end = start)
                }
                val midStart = maxOf(span.start, start)
                val midEnd = minOf(span.end, end)
                val mid = withStyle(span.copy(start = midStart, end = midEnd), style, nextValue)
                if (mid.hasAnyStyle) {
                    updated += mid
                }
                if (span.end > end) {
                    updated += span.copy(start = end)
                }
                covered = true
            }
        }
        if (!covered && nextValue) {
            updated += withStyle(InlineSpan(start = start, end = end), style, true)
        }
        return normalize(updated, textLength)
    }

    fun normalize(spans: List<InlineSpan>, textLength: Int): List<InlineSpan> {
        if (spans.isEmpty() || textLength <= 0) return emptyList()
        val sorted = spans
            .mapNotNull { span ->
                val s = span.start.coerceIn(0, textLength)
                val e = span.end.coerceIn(0, textLength)
                if (e > s && span.hasAnyStyle) span.copy(start = s, end = e) else null
            }
            .sortedWith(compareBy<InlineSpan> { it.start }.thenBy { it.end })

        val merged = mutableListOf<InlineSpan>()
        for (span in sorted) {
            val prev = merged.lastOrNull()
            if (prev != null && prev.sameStylesAs(span) && prev.end >= span.start) {
                merged[merged.lastIndex] = prev.copy(end = maxOf(prev.end, span.end))
            } else {
                merged += span
            }
        }
        return merged
    }

    private fun adjustOffset(
        offset: Int,
        editStart: Int,
        oldEditEnd: Int,
        delta: Int,
        isEnd: Boolean,
    ): Int = when {
        offset < editStart -> offset
        offset > oldEditEnd -> offset + delta
        offset == editStart -> if (isEnd) editStart + delta.coerceAtLeast(0) else editStart
        else -> editStart + delta.coerceAtLeast(0)
    }

    private fun hasStyle(span: InlineSpan, style: InlineStyle): Boolean = when (style) {
        InlineStyle.BOLD -> span.bold
        InlineStyle.ITALIC -> span.italic
        InlineStyle.UNDERLINE -> span.underline
        InlineStyle.STRIKE -> span.strike
        InlineStyle.HIGHLIGHT -> span.highlight
    }

    private fun withStyle(span: InlineSpan, style: InlineStyle, enabled: Boolean): InlineSpan = when (style) {
        InlineStyle.BOLD -> span.copy(bold = enabled)
        InlineStyle.ITALIC -> span.copy(italic = enabled)
        InlineStyle.UNDERLINE -> span.copy(underline = enabled)
        InlineStyle.STRIKE -> span.copy(strike = enabled)
        InlineStyle.HIGHLIGHT -> span.copy(highlight = enabled)
    }
}
