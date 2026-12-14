package app.lichvannien.ui.month

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BuildMonthGridTest {

    @Test
    fun produces42MondayAlignedCellsWithLunarLabels() {
        // Arrange
        val ym = YearMonthKey(2026, 12)

        // Act
        val grid = BuildMonthGrid.build(ym, holidays = emptyList())

        // Assert
        assertEquals(42, grid.cells.size)
        assertEquals(1, grid.cells.first().date.dayOfWeek) // Monday
        assertEquals(7, grid.cells[6].date.dayOfWeek) // Sunday
        assertTrue(grid.cells.first().lunarLabel.contains('/'))
        val dec9 = grid.cells.first { it.date == IsoDate(2026, 12, 9) }
        assertEquals("1/11", dec9.lunarLabel)
        assertTrue(dec9.isLunarMonthStart)
        assertTrue(grid.lunarRangeSubtitle.contains("Âm lịch"))
    }

    @Test
    fun formatsLeapMonth6In2025WithNSuffix() {
        // Arrange — 2025-07-25 is 1/6 Nhuận Ất Tỵ
        val ym = YearMonthKey(2025, 7)

        // Act
        val grid = BuildMonthGrid.build(ym, holidays = emptyList())

        // Assert
        val leapStart = grid.cells.first { it.date == IsoDate(2025, 7, 25) }
        assertEquals("1/6N", leapStart.lunarLabel)
        assertTrue(leapStart.lunar.isLeap)
        assertTrue(grid.lunarRangeSubtitle.contains("Nhuận"))
    }

    @Test
    fun yearMonthKeyPagerIndexRoundTripsBounds() {
        // Arrange & Act
        val start = YearMonthKey(1900, 1)
        val end = YearMonthKey(2199, 12)

        // Assert
        assertEquals(0, start.toPagerIndex())
        assertEquals(YearMonthKey.TOTAL_MONTHS - 1, end.toPagerIndex())
        assertEquals(start, YearMonthKey.fromPagerIndex(0))
        assertEquals(end, YearMonthKey.fromPagerIndex(YearMonthKey.TOTAL_MONTHS - 1))
    }
}
