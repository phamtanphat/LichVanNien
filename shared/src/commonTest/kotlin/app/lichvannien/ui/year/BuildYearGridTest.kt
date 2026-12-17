package app.lichvannien.ui.year

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BuildYearGridTest {

    @Test
    fun build_resolves2025LeapMonth6TetAnd2026BinhNgoTet() {
        val today = IsoDate(2026, 12, 9)

        val y2025 = BuildYearGrid.build(2025, today)
        assertEquals(12, y2025.months.size)
        assertEquals("Ất Tỵ", y2025.banner.canChi.label)
        assertEquals("Phú Đăng Hỏa", y2025.banner.napAm.nameVi)
        assertEquals(6, y2025.banner.leapMonth)
        assertEquals(IsoDate(2025, 1, 29), y2025.banner.tetDate)

        val y2026 = BuildYearGrid.build(2026, today)
        assertEquals("Bính Ngọ", y2026.banner.canChi.label)
        assertNull(y2026.banner.leapMonth)
        assertEquals(IsoDate(2026, 2, 17), y2026.banner.tetDate)

        // Today cell is highlighted in December 2026
        val dec2026 = y2026.months[11]
        assertTrue(dec2026.cells.any { it.dayOfMonth == 9 && it.isToday })
        // Feb 17 is marked as Tết in February 2026
        val feb2026 = y2026.months[1]
        assertTrue(feb2026.cells.any { it.dayOfMonth == 17 && it.isTetOrMajorHoliday })
    }
}
