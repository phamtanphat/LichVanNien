package app.lichvannien.ui.holidays

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakeHolidaysPrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HolidaysViewModelTest {

    private fun stubReader(): ResourceByteReader = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "holidays.json" -> """
                [
                  {"id":1,"day":1,"month":1,"isLunar":false,"isHoliday":true,"name":"Tết Dương lịch"},
                  {"id":2,"day":1,"month":1,"isLunar":true,"isHoliday":true,"name":"Mồng 1 Tết Nguyên đán"},
                  {"id":3,"day":15,"month":8,"isLunar":true,"isHoliday":false,"name":"Tết Trung Thu"}
                ]
            """.trimIndent().encodeToByteArray()
            else -> "[]".encodeToByteArray()
        }
    }

    @Test
    fun filtersYearSteppingAndPinning_workLive() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 2, 10)
            val vm = HolidaysViewModel(
                staticContent = StaticContentRepository(stubReader()),
                settingsRepository = SettingsRepository(FakeHolidaysPrefStore()),
                initialToday = today,
            )
            advanceUntilIdle()

            assertEquals(3, vm.uiState.value.allItems.size)
            assertEquals(1, vm.uiState.value.pastSection.size) // 1/1/2026
            assertEquals(2, vm.uiState.value.upcomingSection.size) // Tết + Trung Thu

            vm.onSelectFilter(HolidayFilterMode.LUNAR)
            assertEquals(2, vm.uiState.value.filteredItems.size)

            vm.onTogglePin(2)
            advanceUntilIdle()
            vm.onSelectFilter(HolidayFilterMode.PINNED)
            assertEquals(1, vm.uiState.value.filteredItems.size)
            assertEquals(2, vm.uiState.value.filteredItems.first().holiday.id)

            vm.onNextYear()
            assertEquals(2027, vm.uiState.value.selectedYear)
            vm.onJumpCurrentYear()
            assertEquals(2026, vm.uiState.value.selectedYear)

            vm.onSelectFilter(HolidayFilterMode.ALL)
            vm.onSearchQueryChanged("Trung Thu")
            assertEquals(1, vm.uiState.value.filteredItems.size)
            assertTrue(vm.uiState.value.filteredItems.first().holiday.name.contains("Trung Thu"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
