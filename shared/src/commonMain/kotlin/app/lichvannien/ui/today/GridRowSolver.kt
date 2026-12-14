package app.lichvannien.ui.today

import app.lichvannien.core.theme.GridBlock
import kotlin.math.abs

data class PlacedBlockFrame(
    val block: GridBlock,
    val leftPx: Int,
    val topPx: Int,
    val widthPx: Int,
    val heightPx: Int,
    val rotationDeg: Int,
)

data class GridSolveResult(
    val rowHeightsPx: IntArray,
    val totalHeightPx: Int,
    val frames: List<PlacedBlockFrame>,
)

/**
 * Pure `12×24` dynamic row-growth solver following `slots.v2.json` Row Growth Law:
 * Every occupied row starts at [rowMinHeightPx] and expands to accommodate the tallest
 * measured content spanning it so Vietnamese diacritics and large `fontScale` never clip.
 */
object GridRowSolver {
    private val ALLOWED_ROTATIONS = intArrayOf(0, 90, 180, 270)

    fun clampRotation(deg: Int): Int {
        val norm = ((deg % 360) + 360) % 360
        return ALLOWED_ROTATIONS.minBy { r ->
            val d = abs(norm - r)
            minOf(d, 360 - d)
        }
    }

    fun solve(
        blocks: List<GridBlock>,
        measuredBlockHeightsPx: List<Int>,
        totalWidthPx: Int,
        cols: Int = 12,
        rowMinHeightPx: Int = 16,
    ): GridSolveResult {
        require(blocks.size == measuredBlockHeightsPx.size) {
            "blocks (${blocks.size}) and measuredBlockHeightsPx (${measuredBlockHeightsPx.size}) must match"
        }
        if (blocks.isEmpty()) {
            return GridSolveResult(IntArray(0), 0, emptyList())
        }

        val maxRowExclusive = blocks.maxOf { it.row + it.rowSpan }
        val rowHeights = IntArray(maxRowExclusive) { rowMinHeightPx.coerceAtLeast(1) }

        // First pass: single-row blocks directly push up their row height
        blocks.forEachIndexed { idx, b ->
            val measured = measuredBlockHeightsPx[idx].coerceAtLeast(0)
            if (b.rowSpan == 1 && b.row in rowHeights.indices) {
                if (measured > rowHeights[b.row]) {
                    rowHeights[b.row] = measured
                }
            }
        }

        // Second pass: multi-row blocks expand their spanned rows proportionally if needed
        blocks.forEachIndexed { idx, b ->
            val measured = measuredBlockHeightsPx[idx].coerceAtLeast(0)
            if (b.rowSpan > 1) {
                var currentSpanHeight = 0
                for (r in b.row until (b.row + b.rowSpan).coerceAtMost(maxRowExclusive)) {
                    currentSpanHeight += rowHeights[r]
                }
                if (measured > currentSpanHeight) {
                    val deficit = measured - currentSpanHeight
                    val perRow = deficit / b.rowSpan
                    var remainder = deficit % b.rowSpan
                    for (r in b.row until (b.row + b.rowSpan).coerceAtMost(maxRowExclusive)) {
                        rowHeights[r] += perRow + if (remainder > 0) 1 else 0
                        if (remainder > 0) remainder--
                    }
                }
            }
        }

        // Prefix sums for row Y offsets
        val rowTops = IntArray(maxRowExclusive + 1)
        for (r in 0 until maxRowExclusive) {
            rowTops[r + 1] = rowTops[r] + rowHeights[r]
        }

        val colWidth = totalWidthPx.toFloat() / cols.toFloat()
        val frames = blocks.map { b ->
            val left = (b.col * colWidth).toInt()
            val right = ((b.col + b.colSpan) * colWidth).toInt().coerceAtLeast(left)
            val top = rowTops[b.row]
            val bottom = rowTops[(b.row + b.rowSpan).coerceAtMost(maxRowExclusive)]
            PlacedBlockFrame(
                block = b,
                leftPx = left,
                topPx = top,
                widthPx = (right - left).coerceAtLeast(0),
                heightPx = (bottom - top).coerceAtLeast(0),
                rotationDeg = clampRotation(b.rotationDeg),
            )
        }

        return GridSolveResult(
            rowHeightsPx = rowHeights,
            totalHeightPx = rowTops[maxRowExclusive],
            frames = frames,
        )
    }
}
