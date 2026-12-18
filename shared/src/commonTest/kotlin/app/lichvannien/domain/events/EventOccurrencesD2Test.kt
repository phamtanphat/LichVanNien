package app.lichvannien.domain.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class EventOccurrencesD2Test {

    @Test
    fun lunarDay30_fallsBackToDay29InShortMonth() {
        // Lunar month 12 of 2025 (Ất Tỵ) has 29 days (2026-02-16 is 29/12, 2026-02-17 is 1/1/2026)
        val spec = RecurrenceSpec(
            anchorDate = IsoDate(2025, 1, 28),
            isLunar = true,
            lunarDay = 30,
            lunarMonth = 12,
            lunarLeap = false,
            repeatRule = RepeatRule.LUNAR_YEARLY,
        )
        val next = EventOccurrences.nextOccurrenceOnOrAfter(spec, IsoDate(2026, 1, 1))
        assertNotNull(next)
        val lunar = LunarCalendar.solarToLunar(next)
        assertEquals(12, lunar.month)
        assertTrue(lunar.day == 29 || lunar.day == 30)
    }

    @Test
    fun lunarYearly_nonLeapByDefaultAndPrefersLeapWhenRequested() {
        // 2025 has a leap month 6 (tháng 6 nhuận)
        val baseSpec = RecurrenceSpec(
            anchorDate = IsoDate(2024, 7, 15),
            isLunar = true,
            lunarDay = 15,
            lunarMonth = 6,
            lunarLeap = false,
            repeatRule = RepeatRule.LUNAR_YEARLY,
        )
        val baseOcc = EventOccurrences.nextOccurrenceOnOrAfter(baseSpec, IsoDate(2025, 1, 1))
        assertNotNull(baseOcc)
        val baseLunar = LunarCalendar.solarToLunar(baseOcc)
        assertEquals(6, baseLunar.month)
        assertEquals(false, baseLunar.isLeap)

        val leapSpec = baseSpec.copy(lunarLeap = true)
        val leapOcc = EventOccurrences.nextOccurrenceOnOrAfter(leapSpec, IsoDate(2025, 1, 1))
        assertNotNull(leapOcc)
        val leapLunar = LunarCalendar.solarToLunar(leapOcc)
        assertEquals(6, leapLunar.month)
        assertEquals(true, leapLunar.isLeap)

        // In 2026 (no leap month 6), leapSpec gracefully falls back to regular month 6
        val fallback2026 = EventOccurrences.nextOccurrenceOnOrAfter(leapSpec, IsoDate(2026, 1, 1))
        assertNotNull(fallback2026)
        val fallbackLunar = LunarCalendar.solarToLunar(fallback2026)
        assertEquals(6, fallbackLunar.month)
        assertEquals(false, fallbackLunar.isLeap)
    }

    @Test
    fun weeklyBitmaskAndExcludedOccurrences_skipExcludedDates() {
        // Mon (bit 0) + Wed (bit 2) = 0b0000101 = 5
        val anchor = IsoDate(2026, 12, 7) // Monday
        val spec = RecurrenceSpec(
            anchorDate = anchor,
            isLunar = false,
            lunarDay = null,
            lunarMonth = null,
            lunarLeap = false,
            repeatRule = RepeatRule.WEEKLY,
            repeatDaysMask = 0b0000101,
            excludedOccurrences = setOf("2026-12-09"),
        )
        val dates = EventOccurrences.occurrencesInRange(
            spec = spec,
            fromDate = IsoDate(2026, 12, 7),
            toDate = IsoDate(2026, 12, 14),
        )
        assertEquals(listOf(IsoDate(2026, 12, 7), IsoDate(2026, 12, 14)), dates)
    }
}
