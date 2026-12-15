package app.lichvannien.core.lunar

import app.lichvannien.data.staticdata.HolidayEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class YearHolidaysTest {

    private val sampleHolidays = listOf(
        HolidayEntry(id = 1, day = 1, month = 1, isLunar = false, isHoliday = true, name = "Tết Dương lịch"),
        HolidayEntry(id = 2, day = 1, month = 1, isLunar = true, isHoliday = true, name = "Mồng 1 Tết Nguyên đán"),
        HolidayEntry(id = 3, day = 0, month = 12, isLunar = true, isHoliday = false, name = "Giao thừa"),
        HolidayEntry(id = 4, day = 30, month = 4, isLunar = false, isHoliday = true, name = "Ngày Giải phóng miền Nam"),
    )

    @Test
    fun resolveForGregorianYear_handlesTetAnd29DayGiaoThuaIn2026() {
        val today = IsoDate(2026, 2, 10)
        val resolved = YearHolidays.resolveForGregorianYear(
            holidays = sampleHolidays,
            gregorianYear = 2026,
            today = today,
            pinnedIds = setOf(2),
        )

        val tet = resolved.first { it.holiday.id == 2 }
        assertEquals(IsoDate(2026, 2, 17), tet.solarDate)
        assertEquals(7, tet.daysFromToday)
        assertTrue(tet.isPinned)

        // Giao thừa of lunar year 2025 (29-day tháng Chạp thiếu) falls on 2026-02-16
        val giaoThua = resolved.first { it.holiday.id == 3 }
        assertEquals(IsoDate(2026, 2, 16), giaoThua.solarDate)
        assertEquals(29, giaoThua.lunarDate.day)
        assertTrue(giaoThua.isShortGiaoThuaAdjusted)

        // Sorted chronologically by solar JDN
        assertEquals(resolved.map { it.solarDate.jdn }.sorted(), resolved.map { it.solarDate.jdn })
    }
}
