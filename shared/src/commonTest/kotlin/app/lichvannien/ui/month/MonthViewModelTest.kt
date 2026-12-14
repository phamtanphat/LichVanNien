package app.lichvannien.ui.month

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.db.UserItemKind
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MonthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class EmptyResourceReader : ResourceByteReader {
        override suspend fun readBytes(relativePath: String): ByteArray = "[]".encodeToByteArray()
    }

    private class FakeUserItemsSource(
        private val itemsByJdn: Map<Int, List<UserDayItem>> = emptyMap(),
    ) : DayUserItemsSource {
        override suspend fun itemCountsForDates(
            dates: List<IsoDate>,
            lunarsByJdn: Map<Int, LunarDate>,
        ): Map<Int, Int> = dates.mapNotNull { d ->
            val count = itemsByJdn[d.jdn]?.size ?: 0
            if (count > 0) d.jdn to count else null
        }.toMap()

        override suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem> =
            itemsByJdn[date.jdn].orEmpty()
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectingAdjacentMonthDateUpdatesVisibleMonthAndPanel() = runTest(testDispatcher) {
        // Arrange
        val today = IsoDate(2026, 12, 9)
        val target = IsoDate(2027, 1, 2)
        val staticRepo = StaticContentRepository(EmptyResourceReader())
        val fakeItems = FakeUserItemsSource(
            mapOf(target.jdn to listOf(UserDayItem("1", "Tất niên", UserItemKind.EVENT))),
        )
        val vm = MonthViewModel(
            almanac = LunarAlmanac(staticRepo),
            staticContent = staticRepo,
            userItemsSource = fakeItems,
            initialToday = today,
        )
        advanceUntilIdle()

        // Act
        vm.onDateSelected(target)
        advanceUntilIdle()

        // Assert
        val state = vm.uiState.value
        assertEquals(target, state.selectedDate)
        assertEquals(YearMonthKey(2027, 1), state.visibleYearMonth)
        assertFalse(state.isViewingToday)
        val panel = state.selectedDayPanel
        assertNotNull(panel)
        assertEquals(1, panel.userItems.size)
        assertEquals("Tất niên", panel.userItems.first().title)
    }

    @Test
    fun jumpToTodayRestoresInitialDateAndMonth() = runTest(testDispatcher) {
        // Arrange
        val today = IsoDate(2026, 12, 9)
        val staticRepo = StaticContentRepository(EmptyResourceReader())
        val vm = MonthViewModel(
            almanac = LunarAlmanac(staticRepo),
            staticContent = staticRepo,
            userItemsSource = FakeUserItemsSource(),
            initialToday = today,
        )
        vm.onDateSelected(IsoDate(2027, 3, 15))
        advanceUntilIdle()

        // Act
        vm.jumpToToday()
        advanceUntilIdle()

        // Assert
        assertEquals(today, vm.uiState.value.selectedDate)
        assertEquals(YearMonthKey(2026, 12), vm.uiState.value.visibleYearMonth)
        assertTrue(vm.uiState.value.isViewingToday)
    }
}
