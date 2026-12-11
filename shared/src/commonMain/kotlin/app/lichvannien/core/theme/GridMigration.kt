package app.lichvannien.core.theme

/**
 * Deterministic v1 (`layout.today.{header,hero,lunar,info,footer}`) -> v2 `12×24` grid migration.
 * Strictly avoids the two 2×2 top-corner forbidden zones `(0..1, 0..1)` and `(10..11, 0..1)`.
 */
object GridMigration {

    private fun defaultRowSpan(type: String): Int = when (type) {
        "day-number" -> 6
        "lunar-day-number" -> 4
        "good-hours" -> 3
        "event-list", "task-list", "quote" -> 2
        else -> 1
    }

    fun migrateV1ToV2(v1: RawTodayV1Layout, maxRows: Int = 24): List<RawComponentBlock> {
        val result = mutableListOf<RawComponentBlock>()
        var cursorRow = 0

        fun addRowBlock(
            raw: RawComponentBlock,
            col: Int,
            colSpan: Int,
            rowSpan: Int,
        ) {
            if (cursorRow >= maxRows) return
            val clampedSpan = rowSpan.coerceAtMost(maxRows - cursorRow).coerceAtLeast(1)
            result += raw.copy(
                col = col,
                row = cursorRow,
                colSpan = colSpan,
                rowSpan = clampedSpan,
            )
            cursorRow += clampedSpan
        }

        // Header sits in top rows: stay inside cols 2..9 for rows 0..1 so 2×2 corner buttons stay unobstructed.
        v1.header.forEach { block ->
            val col = if (cursorRow < 2) 2 else 0
            val span = if (cursorRow < 2) 8 else 12
            addRowBlock(block, col = col, colSpan = span, rowSpan = 1)
        }

        // Ensure hero starts at row >= 2 so it spans full 12 columns cleanly.
        if (cursorRow < 2) cursorRow = 2
        v1.hero.forEach { block ->
            addRowBlock(block, col = 0, colSpan = 12, rowSpan = defaultRowSpan(block.type))
        }

        // Lunar section
        v1.lunar.forEach { block ->
            val span = if (block.type == "lunar-day-number") 3 else 1
            addRowBlock(block, col = 0, colSpan = 12, rowSpan = span)
        }

        // Info + footer sections (cap at maxComponents = 12)
        val tail = v1.info + v1.footer
        for (block in tail) {
            if (result.size >= 12 || cursorRow >= maxRows) break
            // Compact spans slightly if remaining rows are tight so all blocks fit without overlap
            val remainingBlocks = (tail.size - tail.indexOf(block)).coerceAtLeast(1)
            val remainingRows = (maxRows - cursorRow).coerceAtLeast(1)
            val desired = defaultRowSpan(block.type)
            val span = if (remainingRows < remainingBlocks + desired - 1) 1 else desired
            addRowBlock(block, col = 0, colSpan = 12, rowSpan = span)
        }

        return result
    }
}
