package app.lichvannien.ui.detail

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.db.UserItemKind
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

private class FakeDetailPrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

private class FakeUserItemsSource : DayUserItemsSource {
    override suspend fun itemCountsForDates(dates: List<IsoDate>, lunarsByJdn: Map<Int, LunarDate>): Map<Int, Int> =
        emptyMap()

    override suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem> = listOf(
        UserDayItem(id = "ev-1", title = "Họp gia đình", kind = UserItemKind.EVENT, subtitle = "Nhà nội"),
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class DayDetailViewModelTest {

    private fun stubReader(): ResourceByteReader = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "holidays.json" -> """[{"id":20,"day":1,"month":1,"isLunar":false,"isHoliday":true,"name":"Tết Dương lịch"}]""".encodeToByteArray()
            "quotes.json" -> """[{"id":1,"text":"Uống nước nhớ nguồn.","author":"Tục ngữ","source":"wikiquote"}]""".encodeToByteArray()
            "nhi_thap_bat_tu.json" -> {
                val items = (0 until 28).joinToString(",") { i ->
                    """{"index":$i,"title":"Sao $i","name":"Sao $i","nickname":"N$i","verdict":"Tốt","body":"Thơ cổ $i"}"""
                }
                "[$items]".encodeToByteArray()
            }
            else -> """{"data":[]}""".encodeToByteArray()
        }
    }

    @Test
    fun steppingRespectsMinAndMaxBoundsAndMalformedIsoFallsBackToToday() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 12, 9)
            val vm = DayDetailViewModel(
                almanac = LunarAlmanac(StaticContentRepository(stubReader())),
                userItemsSource = FakeUserItemsSource(),
                settingsRepository = SettingsRepository(FakeDetailPrefStore()),
                initialDate = IsoDate.MIN_DATE,
                initialToday = today,
            )
            advanceUntilIdle()

            assertFalse(vm.uiState.value.canStepPrevious)
            assertTrue(vm.uiState.value.canStepNext)
            vm.onPreviousDay()
            advanceUntilIdle()
            assertEquals(IsoDate.MIN_DATE, vm.uiState.value.selectedDate)

            vm.openDate(IsoDate.MAX_DATE)
            advanceUntilIdle()
            assertFalse(vm.uiState.value.canStepNext)
            vm.onNextDay()
            advanceUntilIdle()
            assertEquals(IsoDate.MAX_DATE, vm.uiState.value.selectedDate)

            vm.openIsoString("not-a-date")
            advanceUntilIdle()
            assertEquals(today, vm.uiState.value.selectedDate)
            assertTrue(vm.uiState.value.isViewingToday)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun togglesHolidayPinAndShareSummaryWorkEndToEnd() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val date = IsoDate(2026, 1, 1)
            val vm = DayDetailViewModel(
                almanac = LunarAlmanac(StaticContentRepository(stubReader())),
                userItemsSource = FakeUserItemsSource(),
                settingsRepository = SettingsRepository(FakeDetailPrefStore()),
                initialDate = date,
                initialToday = date,
            )
            advanceUntilIdle()

            assertNotNull(vm.uiState.value.almanac)
            assertEquals(1, vm.uiState.value.userItems.size)

            vm.onToggleAllTwelveHours()
            assertTrue(vm.uiState.value.showAllTwelveHours)

            vm.onToggleMansionExpanded()
            assertTrue(vm.uiState.value.isMansionExpanded)

            vm.onToggleAllStarsExpanded()
            assertTrue(vm.uiState.value.isAllStarsExpanded)

            vm.onToggleHolidayPin(20)
            advanceUntilIdle()
            assertTrue(20 in vm.uiState.value.pinnedHolidayIds)

            vm.onToggleHolidayPin(20)
            advanceUntilIdle()
            assertFalse(20 in vm.uiState.value.pinnedHolidayIds)

            val summary = vm.buildShareSummary()
            assertTrue(summary.contains("1/1/2026"))
            assertTrue(summary.contains("Giờ Hoàng Đạo"))
            assertTrue(summary.contains("Hỷ Thần"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
