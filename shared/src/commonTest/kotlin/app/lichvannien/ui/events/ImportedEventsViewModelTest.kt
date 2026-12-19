package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.data.calendar.CalendarSourceRepository
import app.lichvannien.data.calendar.ImportedOccurrenceModel
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.ics.ParsedIcsEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ImportedEventsViewModelTest {

    @Test
    fun filtersBySourceSearchAndClonesToPersonalEvents() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val clonedTitles = mutableListOf<String>()
            val fakeEvents = object : EventDataSource {
                override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> = emptyList()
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
                ) {
                    clonedTitles += title
                }
            }

            val items = listOf(
                ImportedOccurrenceModel(
                    sourceId = "s-vn",
                    uid = "u1",
                    recurrenceId = "",
                    title = "Quốc Khánh Việt Nam",
                    location = null,
                    notes = CalendarSourceRepository.sanitizePlainText("<p>Nghỉ lễ <b>02/09</b></p>"),
                    startUtc = 1000L,
                    endUtc = 2000L,
                    isAllDay = true,
                    reminderMinutes = null,
                    startCivilDate = "2026-09-02",
                    endCivilDate = "2026-09-02",
                ),
                ImportedOccurrenceModel(
                    sourceId = "s-jp",
                    uid = "u2",
                    recurrenceId = "",
                    title = "Showa Day",
                    location = "Tokyo",
                    notes = null,
                    startUtc = 500L,
                    endUtc = 800L,
                    isAllDay = true,
                    reminderMinutes = null,
                    startCivilDate = "2026-04-29",
                    endCivilDate = "2026-04-29",
                ),
            )

            val fakeSources = object : CalendarSourceDataSource {
                override suspend fun listSources(): List<CalendarSourceModel> = listOf(
                    CalendarSourceModel("s-vn", "https://vn", "Ngày lễ VN", "Asia/Ho_Chi_Minh", true, 1L, 0L),
                    CalendarSourceModel("s-jp", "https://jp", "Ngày lễ JP", "Asia/Ho_Chi_Minh", true, 1L, 0L),
                )

                override suspend fun saveSourceWithOccurrences(
                    sourceId: String?,
                    url: String,
                    name: String,
                    rawContent: String?,
                    events: List<ParsedIcsEvent>,
                ): CalendarSourceModel = error("unused")

                override suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) = Unit
                override suspend fun deleteSource(sourceId: String) = Unit
                override suspend fun listEnabledOccurrences(): List<ImportedOccurrenceModel> = items
                override suspend fun listOccurrencesBySource(sourceId: String): List<ImportedOccurrenceModel> =
                    items.filter { it.sourceId == sourceId }
            }

            val vm = ImportedEventsViewModel(fakeSources, fakeEvents)
            advanceUntilIdle()
            assertEquals(2, vm.uiState.value.occurrences.size)
            assertEquals("Nghỉ lễ 02/09", vm.uiState.value.occurrences.first().notes)

            vm.onSelectSource("s-vn")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.occurrences.size)

            vm.onSelectSource(null)
            vm.onSearchQueryChanged("quoc khanh")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.occurrences.size)

            vm.onCloneToPersonalEvent(vm.uiState.value.occurrences.first())
            advanceUntilIdle()
            assertEquals(listOf("Quốc Khánh Việt Nam"), clonedTitles)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
