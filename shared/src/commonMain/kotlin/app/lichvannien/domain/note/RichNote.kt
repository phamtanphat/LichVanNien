package app.lichvannien.domain.note

enum class BlockType(val code: String, val labelVi: String) {
    P("p", "Đoạn"),
    H1("h1", "H1"),
    H2("h2", "H2"),
    UL("ul", "•"),
    OL("ol", "1."),
    TODO("todo", "☑"),
    ;

    companion object {
        fun fromCode(code: String?): BlockType =
            entries.firstOrNull { it.code == code } ?: P
    }
}

enum class InlineStyle {
    BOLD,
    ITALIC,
    UNDERLINE,
    STRIKE,
    HIGHLIGHT,
}

data class InlineSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strike: Boolean = false,
    val highlight: Boolean = false,
) {
    val hasAnyStyle: Boolean
        get() = bold || italic || underline || strike || highlight

    fun sameStylesAs(other: InlineSpan): Boolean =
        bold == other.bold &&
            italic == other.italic &&
            underline == other.underline &&
            strike == other.strike &&
            highlight == other.highlight
}

data class RichNote(
    val text: String = "",
    val spans: List<InlineSpan> = emptyList(),
    val lineBlocks: Map<Int, BlockType> = emptyMap(),
)
