package app.lichvannien.integration

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.lunar.ConvertResult
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.nav.DateJumpState
import app.lichvannien.ui.settings.SettingsViewModel
import app.lichvannien.ui.today.TodayViewModel
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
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

private class InMemoryPrefs : DataStore<Preferences> {
    private val state = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = state
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(state.value)
        state.value = next
        return next
    }
}

private class EmptyItemsSource : DayUserItemsSource {
    override suspend fun itemCountsForDates(dates: List<IsoDate>, lunarsByJdn: Map<Int, LunarDate>): Map<Int, Int> =
        emptyMap()

    override suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem> = emptyList()
}

@OptIn(ExperimentalCoroutinesApi::class)
class P0NavigationAndJourneyTest {

    private fun resourcesDir(): File {
        val direct = File("src/commonMain/composeResources/files")
        if (direct.exists()) return direct
        return File("shared/src/commonMain/composeResources/files")
    }

    private fun fileReader(): ResourceByteReader {
        val base = resourcesDir()
        return ResourceByteReader { path ->
            File(base, path.trimStart('/')).readBytes()
        }
    }

    @Test
    fun allFiveP0ViewModels_interoperateAcrossTodayMonthDetailConvertAndSettings() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val reader = fileReader()
            val staticContent = StaticContentRepository(reader)
            val themeRepo = ThemeRepository(reader)
            val settingsRepo = SettingsRepository(InMemoryPrefs())
            val almanac = LunarAlmanac(staticContent)
            val userItems = EmptyItemsSource()
            val jumpState = DateJumpState()
            val today = IsoDate(2026, 2, 17)

            val todayVm = TodayViewModel(almanac, settingsRepo, initialToday = today)
            val monthVm = MonthViewModel(almanac, staticContent, userItems, initialToday = today)
            val detailVm = DayDetailViewModel(almanac, userItems, settingsRepo, initialDate = today, initialToday = today)
            val convertVm = ConvertViewModel(initialToday = today)
            val settingsVm = SettingsViewModel(settingsRepo, themeRepo, staticContent)
            advanceUntilIdle()

            // Journey 1: Today -> DayDetail -> nextDay consistency
            assertEquals(today, todayVm.uiState.value.selectedDate)
            detailVm.onNextDay()
            advanceUntilIdle()
            assertEquals(today.plusDays(1), detailVm.uiState.value.selectedDate)
            assertNotNull(detailVm.uiState.value.almanac)

            // Journey 2: Convert -> DateJumpState -> Month handoff
            convertVm.onSwapDirection() // Lunar -> Solar
            convertVm.onSetYear(2025)
            convertVm.onSetMonth(6)
            convertVm.onSetDay(1)
            convertVm.onToggleLeapMonth(true)
            val ok = assertIs<ConvertResult.Ok>(convertVm.uiState.value.convertResult)
            jumpState.requestJump(ok.solar)
            val target = requireNotNull(jumpState.pendingDate.value)
            monthVm.onDateSelected(target)
            jumpState.consume()
            advanceUntilIdle()
            assertEquals(IsoDate(2025, 7, 25), monthVm.uiState.value.selectedDate)

            // Journey 3: Settings loads all 49 builtin themes & switches active theme live
            assertTrue(settingsVm.uiState.value.allThemes.size >= 49)
            assertEquals(3, settingsVm.uiState.value.signatureThemes.size)
            settingsVm.onSelectTheme("lich-bloc")
            advanceUntilIdle()
            assertEquals("lich-bloc", todayVm.uiState.value.activeThemeId)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
