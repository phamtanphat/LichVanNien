package app.lichvannien.core.lunar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ConvertResultValidationTest {

    @Test
    fun leapMonthOfYear_detects2025Month6And2026None() {
        assertEquals(6, LunarCalendar.leapMonthOfYear(2025))
        assertNull(LunarCalendar.leapMonthOfYear(2026))
        assertEquals(2, LunarCalendar.leapMonthOfYear(2023))
    }

    @Test
    fun convertSolarStrict_flagsDayTooLargeAndOutOfRangeWithoutRollingOver() {
        val feb29NonLeap = LunarCalendar.convertSolarStrict(day = 29, month = 2, year = 2026)
        assertIs<ConvertResult.DayTooLarge>(feb29NonLeap)
        assertEquals(28, feb29NonLeap.actualDays)

        val feb29Leap = LunarCalendar.convertSolarStrict(day = 29, month = 2, year = 2024)
        assertIs<ConvertResult.Ok>(feb29Leap)
        assertEquals(IsoDate(2024, 2, 29), feb29Leap.solar)

        val outOfRange = LunarCalendar.convertSolarStrict(day = 1, month = 1, year = 1899)
        assertIs<ConvertResult.OutOfRange>(outOfRange)
    }

    @Test
    fun convertLunarStrict_flagsNoSuchLeapMonthAndDayTooLargeOn29DayMonth() {
        // 2026 has no leap month
        val noLeap = LunarCalendar.convertLunarStrict(day = 1, month = 6, year = 2026, isLeap = true)
        assertIs<ConvertResult.NoSuchLeapMonth>(noLeap)
        assertNull(noLeap.yearLeapMonthNum)

        // 2025 has leap month 6, NOT leap month 4
        val wrongLeap = LunarCalendar.convertLunarStrict(day = 1, month = 4, year = 2025, isLeap = true)
        assertIs<ConvertResult.NoSuchLeapMonth>(wrongLeap)
        assertEquals(6, wrongLeap.yearLeapMonthNum)

        // 2025 tháng Chạp (12/2025) is a 29-day month -> day 30 returns DayTooLarge(29)
        val day30OnShortMonth = LunarCalendar.convertLunarStrict(day = 30, month = 12, year = 2025, isLeap = false)
        assertIs<ConvertResult.DayTooLarge>(day30OnShortMonth)
        assertEquals(29, day30OnShortMonth.actualDays)

        // Valid leap date: 1/6 Nhuận 2025 -> 2025-07-25
        val validLeap = LunarCalendar.convertLunarStrict(day = 1, month = 6, year = 2025, isLeap = true)
        assertIs<ConvertResult.Ok>(validLeap)
        assertEquals(IsoDate(2025, 7, 25), validLeap.solar)
    }
}
