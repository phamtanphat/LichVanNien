package app.lichvannien.ui.year

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class YearViewModelTest {

    @Test
    fun yearSteppingBoundsAndResetToCurrentYear_workCleanly() {
        val today = IsoDate(2026, 12, 9)
        val vm = YearViewModel(initialYear = 2026, initialToday = today)

        assertTrue(vm.uiState.value.isCurrentYear)
        vm.onPreviousYear()
        assertEquals(2025, vm.uiState.value.selectedYear)
        assertFalse(vm.uiState.value.isCurrentYear)
        assertEquals(6, vm.uiState.value.overview.banner.leapMonth)

        vm.openYear(IsoDate.MIN_YEAR)
        assertFalse(vm.uiState.value.canStepPrevYear)
        vm.onPreviousYear()
        assertEquals(IsoDate.MIN_YEAR, vm.uiState.value.selectedYear)

        vm.openYear(IsoDate.MAX_YEAR)
        assertFalse(vm.uiState.value.canStepNextYear)
        vm.onNextYear()
        assertEquals(IsoDate.MAX_YEAR, vm.uiState.value.selectedYear)

        vm.onJumpCurrentYear()
        assertEquals(2026, vm.uiState.value.selectedYear)
        assertTrue(vm.uiState.value.isCurrentYear)
    }
}
