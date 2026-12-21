package app.lichvannien.ui.tools

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.settings.SettingsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

private class FakeToolsPrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ToolsViewModelTest {

    @Test
    fun searchPinAndOpenTracking_updateUiStateReactively() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 2, 17)
            val vm = ToolsViewModel(
                settingsRepository = SettingsRepository(FakeToolsPrefStore()),
                todayProvider = { today },
            )
            advanceUntilIdle()

            assertTrue(vm.uiState.value.totalMatchedCount >= 5)
            assertTrue(vm.uiState.value.frequentTools.isNotEmpty())

            // Pinning "week" lifts it to the #1 frequent tool
            vm.onTogglePin("week")
            advanceUntilIdle()
            assertTrue("week" in vm.uiState.value.pinnedToolIds)
            assertEquals("week", vm.uiState.value.frequentTools.first().tool.id)

            // Opening an available tool records usage without showing upcoming notice
            val hoursEntry = ToolRegistry.findById("hours")!!
            vm.onToolOpened(hoursEntry)
            advanceUntilIdle()
            assertNull(vm.uiState.value.upcomingNotice)
            val rankedHours = vm.uiState.value.frequentTools.first { it.tool.id == "hours" }
            assertEquals(1, rankedHours.openCount)

            // Tapping an upcoming tool shows a polite notice and dismisses cleanly
            val upcomingEntry = ToolRegistry.allTools.firstOrNull { !it.isAvailable }
            if (upcomingEntry != null) {
                vm.onToolOpened(upcomingEntry)
                advanceUntilIdle()
                assertNotNull(vm.uiState.value.upcomingNotice)
                vm.onDismissNotice()
                advanceUntilIdle()
                assertNull(vm.uiState.value.upcomingNotice)
            }

            // Diacritic-free search filters groups cleanly
            vm.onSearchQueryChanged("thang nhuan")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.totalMatchedCount)
            assertEquals("year", vm.uiState.value.categoryGroups.first().tools.first().id)
            vm.onClearSearch()
            advanceUntilIdle()
            assertEquals("", vm.uiState.value.searchQuery)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
