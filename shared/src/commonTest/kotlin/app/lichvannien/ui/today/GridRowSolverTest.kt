package app.lichvannien.ui.today

import app.lichvannien.core.theme.GridBlock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GridRowSolverTest {

    @Test
    fun solve_emptyBlocks_returnsZeroHeightAndEmptyFrames() {
        // Arrange & Act
        val result = GridRowSolver.solve(
            blocks = emptyList(),
            measuredBlockHeightsPx = emptyList(),
            totalWidthPx = 360,
        )

        // Assert
        assertEquals(0, result.totalHeightPx)
        assertTrue(result.frames.isEmpty())
        assertTrue(result.rowHeightsPx.isEmpty())
    }

    @Test
    fun solve_mismatchedInputSizes_throwsIllegalArgumentException() {
        // Arrange
        val blocks = listOf(GridBlock("month-year", col = 2, row = 0, colSpan = 8, rowSpan = 1))

        // Act & Assert
        assertFailsWith<IllegalArgumentException> {
            GridRowSolver.solve(blocks, measuredBlockHeightsPx = emptyList(), totalWidthPx = 360)
        }
    }

    @Test
    fun solve_enforcesRowMinHeightFloorAndExpandsTallMultiRowBlocksWithoutClipping() {
        // Arrange — simulates large fontScale >= 1.3x where measured heights far exceed rowMinHeightPx
        val blocks = listOf(
            GridBlock("month-year", col = 2, row = 0, colSpan = 8, rowSpan = 1),
            GridBlock("spacer", col = 0, row = 1, colSpan = 12, rowSpan = 1),
            GridBlock("day-number", col = 0, row = 2, colSpan = 12, rowSpan = 3),
        )
        val measured = listOf(52, 4, 215)

        // Act
        val result = GridRowSolver.solve(
            blocks = blocks,
            measuredBlockHeightsPx = measured,
            totalWidthPx = 360,
            cols = 12,
            rowMinHeightPx = 16,
        )

        // Assert
        assertEquals(52, result.rowHeightsPx[0])
        assertEquals(16, result.rowHeightsPx[1], "Short block must respect rowMinHeightPx floor")
        assertEquals(215, result.frames[2].heightPx, "Multi-row block must expand to full measured height (no clipping)")
        assertEquals(52 + 16 + 215, result.totalHeightPx)
        assertEquals(60, result.frames[0].leftPx)
        assertEquals(240, result.frames[0].widthPx)
    }

    @Test
    fun solve_sideBySideLichBlocColumns_alignsSharedRowsWithoutOverlap() {
        // Arrange — mirrors lich-bloc.json: lunar-day-number (0..3, rows 0..3) beside lunar-date (4..11, rows 0..1) + can-chi (4..11, rows 2..3)
        val blocks = listOf(
            GridBlock("lunar-day-number", col = 0, row = 0, colSpan = 4, rowSpan = 4),
            GridBlock("lunar-date", col = 4, row = 0, colSpan = 8, rowSpan = 2),
            GridBlock("can-chi", col = 4, row = 2, colSpan = 8, rowSpan = 2),
        )
        val measured = listOf(120, 44, 56)

        // Act
        val result = GridRowSolver.solve(blocks, measured, totalWidthPx = 360, rowMinHeightPx = 16)

        // Assert
        val leftFrame = result.frames[0]
        val topRight = result.frames[1]
        val bottomRight = result.frames[2]

        assertEquals(0, leftFrame.leftPx)
        assertEquals(120, leftFrame.widthPx)
        assertEquals(120, topRight.leftPx)
        assertEquals(240, topRight.widthPx)
        assertTrue(leftFrame.heightPx >= 120)
        assertTrue(topRight.heightPx >= 44)
        assertTrue(bottomRight.heightPx >= 56)
        assertEquals(topRight.topPx + topRight.heightPx, bottomRight.topPx)
    }

    @Test
    fun clampRotation_snapsArbitraryPositiveNegativeAndOver360Angles() {
        // Arrange & Act & Assert
        assertEquals(0, GridRowSolver.clampRotation(0))
        assertEquals(0, GridRowSolver.clampRotation(10))
        assertEquals(90, GridRowSolver.clampRotation(88))
        assertEquals(180, GridRowSolver.clampRotation(195))
        assertEquals(270, GridRowSolver.clampRotation(-85))
        assertEquals(90, GridRowSolver.clampRotation(450))
        assertEquals(0, GridRowSolver.clampRotation(359))
    }
}
