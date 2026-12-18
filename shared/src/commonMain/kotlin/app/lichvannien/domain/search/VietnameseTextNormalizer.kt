package app.lichvannien.domain.search

/**
 * Accent-insensitive Vietnamese text normalizer and highlight locator for Global Search.
 */
object VietnameseTextNormalizer {

    const val MAX_QUERY_LENGTH = 128

    fun clampQuery(raw: String): String =
        if (raw.length <= MAX_QUERY_LENGTH) raw else raw.take(MAX_QUERY_LENGTH)

    fun normalize(input: String): String {
        val clamped = clampQuery(input)
        if (clamped.isBlank()) return ""
        val sb = StringBuilder(clamped.length)
        var lastWasSpace = true
        for (rawChar in clamped) {
            val lower = rawChar.lowercaseChar()
            if (isCombiningMark(lower)) continue
            val folded = VIETNAMESE_CHAR_MAP[lower] ?: lower
            if (folded.isLetterOrDigit()) {
                sb.append(folded)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                sb.append(' ')
                lastWasSpace = true
            }
        }
        return sb.toString().trim()
    }

    fun tokenize(input: String): List<String> =
        normalize(input).split(' ').filter { it.isNotEmpty() }

    fun matchesAllTokens(haystack: String, queryTokens: List<String>): Boolean {
        if (queryTokens.isEmpty()) return false
        val foldedHaystack = normalize(haystack)
        if (foldedHaystack.isEmpty()) return false
        return queryTokens.all { token -> foldedHaystack.contains(token) }
    }

    /**
     * Escapes SQLite LIKE wildcard characters (`\`, `%`, `_`) for safe query binding.
     */
    fun sanitizeSqlWildcards(input: String): String =
        clampQuery(input)
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")

    /**
     * Finds the first accent-insensitive match range inside [original] for [query]
     * so UI renderers can highlight matched text with high contrast.
     */
    fun findHighlightRange(original: String, query: String): IntRange? {
        val needle = normalize(query)
        if (needle.isEmpty() || original.isEmpty()) return null

        val foldedChars = StringBuilder(original.length)
        val originalIndices = ArrayList<Int>(original.length)
        var lastWasSpace = true

        for (idx in original.indices) {
            val lower = original[idx].lowercaseChar()
            if (isCombiningMark(lower)) continue
            val folded = VIETNAMESE_CHAR_MAP[lower] ?: lower
            if (folded.isLetterOrDigit()) {
                foldedChars.append(folded)
                originalIndices.add(idx)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                foldedChars.append(' ')
                originalIndices.add(idx)
                lastWasSpace = true
            }
        }

        val foldedStr = foldedChars.toString()
        val matchStart = foldedStr.indexOf(needle)
        if (matchStart < 0) return null
        val matchEnd = (matchStart + needle.length - 1).coerceAtMost(originalIndices.lastIndex)
        val origStart = originalIndices[matchStart]
        var origEnd = originalIndices[matchEnd]
        while (origEnd + 1 < original.length && isCombiningMark(original[origEnd + 1])) {
            origEnd += 1
        }
        return origStart..origEnd
    }

    private fun isCombiningMark(ch: Char): Boolean =
        ch.code in 0x0300..0x036F || ch.code in 0x1DC0..0x1DFF

    private val VIETNAMESE_CHAR_MAP: Map<Char, Char> = buildMap {
        "àáạảãâầấậẩẫăằắặẳẵ".forEach { put(it, 'a') }
        "èéẹẻẽêềếệểễ".forEach { put(it, 'e') }
        "ìíịỉĩ".forEach { put(it, 'i') }
        "òóọỏõôồốộổỗơờớợởỡ".forEach { put(it, 'o') }
        "ùúụủũưừứựửữ".forEach { put(it, 'u') }
        "ỳýỵỷỹ".forEach { put(it, 'y') }
        put('đ', 'd')
    }
}
