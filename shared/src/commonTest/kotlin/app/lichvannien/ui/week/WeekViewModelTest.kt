package app.lichvannien.ui.week

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class EmptyWeekItems : DayUserItemsSource {
    override suspend fun itemCountsForDates(dates: List<IsoDate>, lunarsByJdn: Map<Int, LunarDate>): Map<Int, Int> =
        emptyMap()

    override suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem> = emptyList()
}

@OptIn(ExperimentalCoroutinesApi::class)
class WeekViewModelTest {

    private val reader = ResourceByteReader { "[]".encodeToByteArray() }

    @Test
    fun steppingAndJumpToday_syncWeekIndexAndSelectedDate() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 12, 9) // Wednesday -> week Monday is 2026-12-07
            val vm = WeekViewModel(
                staticContent = StaticContentRepository(reader),
                userItemsSource = EmptyWeekItems(),
                initialDate = today,
                initialToday = today,
            )
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isViewingTodayWeek)
            assertNotNull(vm.uiState.value.activeSummary)

            vm.onNextWeek()
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isViewingTodayWeek)
            assertEquals(IsoDate(2026, 12, 14), vm.uiState.value.selectedDate) // Next Monday

            vm.onJumpToToday()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isViewingTodayWeek)
            assertEquals(today, vm.uiState.value.selectedDate)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
