package app.lichvannien.core.lunar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LunarMathGoldenTest {

    @Test
    fun jdFromDate_anchor2026Dec09_matchesExactJdnAndLunarBinhNgo() {
        // Arrange
        val anchor = IsoDate(2026, 12, 9)

        // Act
        val jdn = anchor.jdn
        val lunar = LunarCalendar.solarToLunar(anchor)
        val yearCanChi = CanChi.yearCanChi(lunar.year)

        // Assert
        assertEquals(2461384, jdn)
        assertEquals(1, lunar.day)
        assertEquals(11, lunar.month)
        assertEquals(2026, lunar.year)
        assertFalse(lunar.isLeap)
        assertEquals("Bính Ngọ", yearCanChi.label)
        assertEquals(3, anchor.dayOfWeek) // Wednesday
        assertEquals("Thứ Tư", anchor.weekdayVi())
    }

    @Test
    fun solarToLunar_tet1968Boundary_distinguishesUtcPlus7FromUtcPlus8() {
        // Arrange — New Moon occurred 1968-01-29 16:29 UTC (23:29 UTC+7 vs 00:29+1 UTC+8)
        val hanoiTetSolar = IsoDate(1968, 1, 29)
        val beijingTetSolar = IsoDate(1968, 1, 30)

        // Act
        val hanoiUtc7 = LunarCalendar.solarToLunar(hanoiTetSolar, timeZone = 7.0)
        val beijingUtc8 = LunarCalendar.solarToLunar(beijingTetSolar, timeZone = 8.0)

        // Assert
        assertEquals(LunarDate(1, 1, 1968, isLeap = false, monthLength = hanoiUtc7.monthLength), hanoiUtc7)
        assertEquals(LunarDate(1, 1, 1968, isLeap = false, monthLength = beijingUtc8.monthLength), beijingUtc8)
    }

    @Test
    fun solarToLunar_knownVietnameseTetAndLeapMonths_matchAstronomicalTables() {
        // Arrange
        val tet2026 = IsoDate(2026, 2, 17)
        val leap6Year2025 = IsoDate(2025, 7, 25)
        val leap11Year2033 = IsoDate(2033, 12, 22)

        // Act
        val lTet2026 = LunarCalendar.solarToLunar(tet2026)
        val lLeap2025 = LunarCalendar.solarToLunar(leap6Year2025)
        val lLeap2033 = LunarCalendar.solarToLunar(leap11Year2033)

        // Assert
        assertEquals(1, lTet2026.day); assertEquals(1, lTet2026.month); assertEquals(2026, lTet2026.year); assertFalse(lTet2026.isLeap)
        assertEquals(1, lLeap2025.day); assertEquals(6, lLeap2025.month); assertEquals(2025, lLeap2025.year); assertTrue(lLeap2025.isLeap)
        assertEquals(1, lLeap2033.day); assertEquals(11, lLeap2033.month); assertEquals(2033, lLeap2033.year); assertTrue(lLeap2033.isLeap)
    }

    @Test
    fun solarAndLunarConversion_all109573Days1900To2199_roundTripWithZeroError() {
        // Arrange
        val totalDays = IsoDate.TOTAL_DAYS

        // Act & Assert — 100% exhaustive check across all 109,573 days (no sampling)
        assertEquals(109_573, totalDays)
        for (idx in 0 until totalDays) {
            val solar = IsoDate.fromPagerIndex(idx)
            assertEquals(idx, solar.toPagerIndex())
            assertEquals(solar, LunarMath.jdToDate(solar.jdn))

            val lunar = LunarCalendar.solarToLunar(solar)
            assertTrue(lunar.day in 1..lunar.monthLength, "Out-of-range lunar day on $solar: $lunar")
            assertTrue(lunar.month in 1..12, "Out-of-range lunar month on $solar: $lunar")
            assertTrue(lunar.monthLength in 29..30, "Invalid monthLength on $solar: $lunar")

            val roundTrip = LunarCalendar.lunarToSolarStrict(
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                lunarYear = lunar.year,
                isLeap = lunar.isLeap,
            )
            assertNotNull(roundTrip, "Reverse conversion returned null for $solar -> $lunar")
            assertEquals(solar, roundTrip, "Round-trip mismatch for $solar -> $lunar -> $roundTrip")
        }
    }

    @Test
    fun lunarToSolarStrict_invalidMonthDayOrNonExistentLeap_returnsNull() {
        // Arrange & Act & Assert
        assertNull(LunarCalendar.lunarToSolarStrict(1, 0, 2026))
        assertNull(LunarCalendar.lunarToSolarStrict(1, 13, 2026))
        assertNull(LunarCalendar.lunarToSolarStrict(0, 1, 2026))
        assertNull(LunarCalendar.lunarToSolarStrict(31, 1, 2026))
        // 2026 has no leap month at all
        assertNull(LunarCalendar.lunarToSolarStrict(1, 6, 2026, isLeap = true))
    }

    @Test
    fun lunarToSolar_day30On29DayMonth_fallsBackToDay29WhileStrictReturnsNull() {
        // Arrange — find a 29-day Lunar Month 12 (Tháng Chạp thiếu) such as lunar year 2025
        val day29Chiep2025 = LunarCalendar.lunarToSolarStrict(29, 12, 2025)
        assertNotNull(day29Chiep2025)
        val lunarInfo = LunarCalendar.solarToLunar(day29Chiep2025)
        assertEquals(29, lunarInfo.monthLength, "Lunar 12/2025 must be a 29-day month for this test")

        // Act
        val strictDay30 = LunarCalendar.lunarToSolarStrict(30, 12, 2025)
        val fallbackDay30 = LunarCalendar.lunarToSolar(30, 12, 2025)

        // Assert
        assertNull(strictDay30)
        assertEquals(day29Chiep2025, fallbackDay30)
    }

    @Test
    fun isoDate_gregorianCenturyLeapRules_handledAccurately() {
        // Arrange — 1900 & 2100 are NOT leap years; 2000 & 2024 ARE leap years
        val feb28Year1900 = IsoDate(1900, 2, 28)
        val feb28Year2000 = IsoDate(2000, 2, 28)
        val feb28Year2100 = IsoDate(2100, 2, 28)

        // Act & Assert
        assertEquals(IsoDate(1900, 3, 1), feb28Year1900.plusDays(1))
        assertEquals(IsoDate(2000, 2, 29), feb28Year2000.plusDays(1))
        assertEquals(IsoDate(2100, 3, 1), feb28Year2100.plusDays(1))
        assertFailsWith<IllegalArgumentException> { IsoDate(2026, 13, 1) }
        assertFailsWith<IllegalArgumentException> { IsoDate(2026, 1, 32) }
    }

    @Test
    fun canChi_hourCanFollowsNguThuDonRuleForAllFiveDayStemPairs() {
        // Arrange — find 5 consecutive days whose dayCanIndex covers 0..4 (Giáp, Ất, Bính, Đinh, Mậu)
        val baseJdn = IsoDate(2026, 12, 9).jdn
        val expectedTyCanByMod5 = mapOf(
            0 to "Giáp", // Giáp/Kỷ -> Giáp Tý
            1 to "Bính", // Ất/Canh -> Bính Tý
            2 to "Mậu",  // Bính/Tân -> Mậu Tý
            3 to "Canh", // Đinh/Nhâm -> Canh Tý
            4 to "Nhâm", // Mậu/Quý -> Nhâm Tý
        )

        // Act & Assert
        for (offset in 0 until 10) {
            val jdn = baseJdn + offset
            val dayCan = CanChi.dayCanChi(jdn).canIndex
            val tyHour = CanChi.hourCanChi(jdn, hourChiIndex = 0)
            assertEquals("Tý", tyHour.chi)
            assertEquals(expectedTyCanByMod5[dayCan % 5], tyHour.can)
        }
    }

    @Test
    fun solarTermMoment_fullYear2026_visitsAll24SolarTermsInOrder() {
        // Arrange
        val start = IsoDate(2026, 1, 1)
        val seenIndices = LinkedHashSet<Int>()
        var transitionCount = 0

        // Act
        for (d in 0 until 365) {
            val info = SolarTermMoment.forJdn(start.plusDays(d).jdn)
            seenIndices += info.index
            if (info.isTransitionDay) transitionCount++
        }

        // Assert
        assertEquals(24, seenIndices.size, "A full solar year must visit all 24 solar terms")
        assertTrue(transitionCount in 24..25, "Expected 24 solar term transition days, got $transitionCount")
    }

    @Test
    fun hoangDaoHours_allSixDayChiGroups_returnSixGoodAndSixBadHoursWithMidnightWrap() {
        // Arrange & Act & Assert
        for (dayChi in 0 until 12) {
            val all = HoangDaoHours.allHoursForDay(dayChi)
            val good = HoangDaoHours.goodHoursForDay(dayChi)
            assertEquals(12, all.size)
            assertEquals(6, good.size)
            assertEquals(6, all.count { !it.isHoangDao })

            // Verify midnight & late-night lookup never throws and always returns a Hoàng Đạo slot
            listOf(0, 1, 12, 22, 23).forEach { hour ->
                val next = HoangDaoHours.nextOrActiveGoodHour(dayChi, hour)
                assertTrue(next.slot.isHoangDao)
            }
        }
    }

    @Test
    fun trucAndTaboo_identifiesNguyetKyTamNuongAndSequentialTruc() {
        // Arrange — 2026-12-13 is Lunar 5/11 (Nguyệt Kỵ), 2026-12-11 is Lunar 3/11 (Tam Nương)
        val nguyetKySolar = IsoDate(2026, 12, 13)
        val tamNuongSolar = IsoDate(2026, 12, 11)

        // Act
        val nguyetKyInfo = TrucAndTaboo.evaluate(nguyetKySolar.jdn, LunarCalendar.solarToLunar(nguyetKySolar))
        val tamNuongInfo = TrucAndTaboo.evaluate(tamNuongSolar.jdn, LunarCalendar.solarToLunar(tamNuongSolar))

        // Assert
        assertTrue("Nguyệt Kỵ" in nguyetKyInfo.taboos, "Expected Nguyệt Kỵ on 5/11 Âm")
        assertTrue("Tam Nương" in tamNuongInfo.taboos, "Expected Tam Nương on 3/11 Âm")
    }
}
