package app.lichvannien.domain.alarm

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NextAlarmCalculatorTest {

    @Test
    fun solarWeekdayAlarm_selectsNextMatchingWeekday() {
        // 2026-12-09 is Wednesday (dayOfWeek = 3)
        val today = IsoDate(2026, 12, 9)
        // Mon (bit 0) + Fri (bit 4) = 0b0010001
        val alarm = AlarmModel(
            id = "al-1",
            hour = 6,
            minute = 30,
            label = "Chạy bộ",
            isEnabled = true,
            repeatMode = AlarmRepeatMode.SOLAR_WEEKDAYS,
            weekdaysMask = 0b0010001,
        )
        val trigger = NextAlarmCalculator.nextTrigger(alarm, today, nowHour = 7, nowMinute = 0)
        assertNotNull(trigger)
        assertEquals(IsoDate(2026, 12, 11), trigger.date) // Friday
    }

    @Test
    fun lunarMung1RamAlarm_resolvesNextLunarFirstOrFifteenth() {
        val today = IsoDate(2026, 12, 9) // 1/11 Lunar
        val preset = AlarmModel.mung1RamPreset()
        val trigger = NextAlarmCalculator.nextTrigger(preset, today, nowHour = 7, nowMinute = 0)
        assertNotNull(trigger)
        val lunar = LunarCalendar.solarToLunar(trigger.date)
        assertTrue(lunar.day == 1 || lunar.day == 15)
        assertTrue(trigger.date.jdn > today.jdn)
    }

    @Test
    fun lunarEndOfMonthAlarm_matchesDay29InShortMonth() {
        // 2026-02-10 is 23/12 Lunar 2025 (month 12 of 2025 has 29 days, ends 2026-02-16)
        val alarm = AlarmModel(
            id = "al-eom",
            hour = 18,
            minute = 0,
            label = "Cúng tất niên / cuối tháng",
            isEnabled = true,
            repeatMode = AlarmRepeatMode.LUNAR_DAYS,
            lunarDays = emptySet(),
            includeEndOfLunarMonth = true,
        )
        val trigger = NextAlarmCalculator.nextTrigger(alarm, IsoDate(2026, 2, 10), nowHour = 8, nowMinute = 0)
        assertNotNull(trigger)
        val lunar = LunarCalendar.solarToLunar(trigger.date)
        assertEquals(12, lunar.month)
        assertTrue(lunar.day == 29 || lunar.day == 30)
    }
}
