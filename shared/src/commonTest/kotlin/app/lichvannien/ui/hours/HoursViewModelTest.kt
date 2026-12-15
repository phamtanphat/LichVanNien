package app.lichvannien.ui.hours

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HoursViewModelTest {

    @Test
    fun filterSteppingAndLiveCountdown_behaveConsistently() {
        val today = IsoDate(2026, 12, 9)
        val vm = HoursViewModel(
            initialDate = today,
            initialToday = today,
            currentHourMinuteProvider = { 10 to 15 },
        )

        val initState = vm.uiState.value
        assertEquals(12, initState.visibleHours.size)
        assertTrue(initState.isViewingToday)
        assertEquals(5, initState.activeChiIndex) // 10:15 -> giờ Tỵ (09-11)
        assertNotNull(initState.countdown)

        vm.onToggleHoangDaoOnly(true)
        assertEquals(6, vm.uiState.value.visibleHours.size)
        assertTrue(vm.uiState.value.visibleHours.all { it.slot.isHoangDao })

        vm.onNextDay()
        assertEquals(today.plusDays(1), vm.uiState.value.selectedDate)
        assertFalse(vm.uiState.value.isViewingToday)
        assertNull(vm.uiState.value.countdown)
        assertNull(vm.uiState.value.activeChiIndex)

        vm.onJumpToToday()
        assertEquals(today, vm.uiState.value.selectedDate)
        assertTrue(vm.uiState.value.isViewingToday)
        assertNotNull(vm.uiState.value.countdown)
    }
}
