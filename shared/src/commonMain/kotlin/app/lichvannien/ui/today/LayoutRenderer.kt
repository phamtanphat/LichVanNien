package app.lichvannien.ui.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import app.lichvannien.core.lunar.DayAlmanac
import app.lichvannien.core.theme.GridBlock
import app.lichvannien.ui.layout.LocalAutoLayout

/**
 * Renders a `12×24` theme layout using [GridRowSolver] so every row grows dynamically
 * with measured content height derived from [LocalAutoLayout.gridRowMinHeight].
 */
@Composable
fun LayoutRenderer(
    blocks: List<GridBlock>,
    almanac: DayAlmanac,
    onBlockClick: (GridBlock) -> Unit,
    modifier: Modifier = Modifier,
    cols: Int = 12,
    rowMinHeight: Dp = LocalAutoLayout.current.gridRowMinHeight,
) {
    val density = LocalDensity.current
    val rowMinHeightPx = with(density) { rowMinHeight.roundToPx() }

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            blocks.forEach { block ->
                Box(
                    modifier = Modifier.clickable { onBlockClick(block) },
                ) {
                    DaySlotComponent(
                        block = block,
                        almanac = almanac,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val totalWidth = constraints.maxWidth
        val colWidth = totalWidth.toFloat() / cols.toFloat()

        // Measure each block at its exact column-span width with unbounded height so text never clips
        val placeables = measurables.mapIndexed { index, measurable ->
            val b = blocks[index]
            val left = (b.col * colWidth).toInt()
            val right = ((b.col + b.colSpan) * colWidth).toInt().coerceAtLeast(left)
            val blockWidth = (right - left).coerceAtLeast(0)
            measurable.measure(
                Constraints(
                    minWidth = blockWidth,
                    maxWidth = blockWidth,
                    minHeight = 0,
                    maxHeight = Constraints.Infinity,
                ),
            )
        }

        val solved = GridRowSolver.solve(
            blocks = blocks,
            measuredBlockHeightsPx = placeables.map { it.height },
            totalWidthPx = totalWidth,
            cols = cols,
            rowMinHeightPx = rowMinHeightPx,
        )

        layout(totalWidth, solved.totalHeightPx) {
            placeables.forEachIndexed { index, placeable ->
                val frame = solved.frames[index]
                placeable.placeRelative(frame.leftPx, frame.topPx)
            }
        }
    }
}
