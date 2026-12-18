package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.EventCategoryRepository
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.events.PastEventRecord
import app.lichvannien.domain.events.RepeatRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakePastEventSource(
    private val records: List<PastEventRecord>,
) : EventDataSource {
    override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> = emptyList()
    override suspend fun listActiveEventRecords(): List<PastEventRecord> = records
    override suspend fun getEventDraft(eventId: String): EventDraft? = null
    override suspend fun toggleCountdownPin(eventId: String): Boolean = false
    override suspend fun insertQuickEvent(
        id: String,
        title: String,
        date: IsoDate,
        isLunar: Boolean,
        repeatRule: String,
        categoryId: String?,
        reminderMinutesBefore: Int?,
        pinCountdown: Boolean,
    ) = Unit
}

private class FakePastCategorySource : EventCategoryDataSource {
    override suspend fun listCategories(): List<EventCategoryModel> =
        EventCategoryRepository.DEFAULT_CATEGORIES
}

@OptIn(ExperimentalCoroutinesApi::class)
class PastEventsViewModelTest {

    @Test
    fun searchCategoryFilterAndPagination_updateGroups() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 12, 9)
            val records = listOf(
                PastEventRecord(
                    id = "ev-1",
                    title = "Giỗ Ông Nội",
                    location = null,
                    notes = null,
                    anchorDate = IsoDate(2026, 11, 10),
                    isLunar = false,
                    lunarDay = null,
                    lunarMonth = null,
                    lunarLeap = false,
                    repeatRule = RepeatRule.NONE,
                    repeatDaysMask = null,
                    repeatUntilDays = null,
                    excludedOccurrences = emptySet(),
                    categoryId = "ngay-gio",
                ),
                PastEventRecord(
                    id = "ev-old",
                    title = "Kỷ niệm 2024",
                    location = null,
                    notes = null,
                    anchorDate = IsoDate(2024, 5, 1),
                    isLunar = false,
                    lunarDay = null,
                    lunarMonth = null,
                    lunarLeap = false,
                    repeatRule = RepeatRule.NONE,
                    repeatDaysMask = null,
                    repeatUntilDays = null,
                    excludedOccurrences = emptySet(),
                    categoryId = "gia-dinh",
                ),
            )

            val vm = PastEventsViewModel(
                eventRepository = FakePastEventSource(records),
                categoryRepository = FakePastCategorySource(),
                todayProvider = { today },
            )
            vm.refresh()
            advanceUntilIdle()

            // Within 24 months: only ev-1
            assertEquals(1, vm.uiState.value.totalCount)

            // Expand window +12 months -> includes 2024-05-01
            vm.onLoadMoreYear()
            assertEquals(36, vm.uiState.value.windowMonths)
            assertEquals(2, vm.uiState.value.totalCount)

            // Filter by category
            vm.onSelectCategory("ngay-gio")
            assertEquals(1, vm.uiState.value.totalCount)

            // Search unaccented Vietnamese
            vm.onSelectCategory(null)
            vm.onQueryChanged("ky niem")
            assertEquals(1, vm.uiState.value.totalCount)
            assertEquals("ev-old", vm.uiState.value.groups.first().items.first().eventId)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
