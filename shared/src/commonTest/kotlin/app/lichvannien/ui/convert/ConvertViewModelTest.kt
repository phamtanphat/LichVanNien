package app.lichvannien.ui.convert

import app.lichvannien.core.lunar.ConvertResult
import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ConvertViewModelTest {

    @Test
    fun swapDirection_preservesExactSameJdnBetweenSolarAndLunar() {
        val today = IsoDate(2026, 2, 17) // Mùng 1 Tết Bính Ngọ (1/1/2026 ÂL)
        val vm = ConvertViewModel(initialToday = today)

        val initialOk = assertIs<ConvertResult.Ok>(vm.uiState.value.convertResult)
        assertEquals(today, initialOk.solar)
        assertEquals(1, initialOk.lunar.day)
        assertEquals(1, initialOk.lunar.month)

        // Swap to Lunar -> Solar: fields should become 1/1/2026 ÂL and still resolve to 2026-02-17
        vm.onSwapDirection()
        val afterSwap = vm.uiState.value
        assertEquals(ConvertDirection.LUNAR_TO_SOLAR, afterSwap.direction)
        assertEquals(1, afterSwap.day)
        assertEquals(1, afterSwap.month)
        assertEquals(2026, afterSwap.year)
        val swappedOk = assertIs<ConvertResult.Ok>(afterSwap.convertResult)
        assertEquals(initialOk.jdn, swappedOk.jdn)
        assertEquals(today, swappedOk.solar)
    }

    @Test
    fun oneTapFixes_resolveDayTooLargeNoSuchLeapMonthAndOutOfRange() {
        val vm = ConvertViewModel(initialToday = IsoDate(2025, 12, 1))
        vm.onSwapDirection() // now Lunar -> Solar

        // Trigger DayTooLarge on tháng Chạp 2025 (29 days)
        vm.onSetYear(2025)
        vm.onSetMonth(12)
        vm.onSetDay(30)
        val dayErr = assertIs<ConvertResult.DayTooLarge>(vm.uiState.value.convertResult)
        assertEquals(29, dayErr.actualDays)
        vm.onFixClampDay(dayErr.actualDays)
        assertIs<ConvertResult.Ok>(vm.uiState.value.convertResult)
        assertEquals(29, vm.uiState.value.day)

        // Trigger NoSuchLeapMonth on 2025 month 4 leap -> 1-tap fix to month 6 leap or disable
        vm.onSetMonth(4)
        vm.onToggleLeapMonth(true)
        val leapErr = assertIs<ConvertResult.NoSuchLeapMonth>(vm.uiState.value.convertResult)
        assertEquals(6, leapErr.yearLeapMonthNum)
        vm.onFixSelectYearLeapMonth(6)
        assertIs<ConvertResult.Ok>(vm.uiState.value.convertResult)
        assertTrue(vm.uiState.value.isLeapMonth)
        assertEquals(6, vm.uiState.value.month)

        vm.onFixDisableLeapMonth()
        assertFalse(vm.uiState.value.isLeapMonth)

        // Trigger OutOfRange -> 1-tap clamp year
        vm.onSetYear(2250)
        assertIs<ConvertResult.OutOfRange>(vm.uiState.value.convertResult)
        vm.onFixClampYear()
        assertEquals(IsoDate.MAX_YEAR, vm.uiState.value.year)
        assertIs<ConvertResult.Ok>(vm.uiState.value.convertResult)
    }

    @Test
    fun dateDistanceAndSexagenaryModes_updateLive() {
        val vm = ConvertViewModel(initialToday = IsoDate(2026, 2, 17))
        vm.onSelectMode(ConvertMode.DATE_DISTANCE)
        vm.onToggleIncludeEndDate(true)
        assertEquals(31, vm.uiState.value.deltaResult.totalDays)

        vm.onSetAddDeltaDays(100)
        assertEquals(IsoDate(2026, 5, 28), vm.uiState.value.addResult.target)

        vm.onSelectMode(ConvertMode.SEXAGENARY_YEARS)
        vm.onSelectCan(0) // Giáp (even) -> aligns chi parity automatically
        assertEquals(0, vm.uiState.value.selectedCanIndex % 2)
        assertEquals(0, vm.uiState.value.selectedChiIndex % 2)
        assertTrue(vm.uiState.value.sexagenaryMatch.years.isNotEmpty())
    }
}
