package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.data.calendar.ImportedOccurrenceModel
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.ics.CalendarImportService
import app.lichvannien.domain.ics.ImportTargetMode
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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EventImportViewModelTest {

    @Test
    fun previewsSampleAndCommitsToPersonalOrExternalSource() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val insertedTitles = mutableListOf<String>()
            var savedExternalCount = 0

            val fakeEvents = object : EventDataSource {
                override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> =
                    emptyList()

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
                    insertedTitles += title
                }
            }

            val fakeSources = object : CalendarSourceDataSource {
                override suspend fun listSources(): List<CalendarSourceModel> = emptyList()
                override suspend fun saveSourceWithOccurrences(
                    sourceId: String?,
                    url: String,
                    name: String,
                    rawContent: String?,
                    events: List<ParsedIcsEvent>,
                ): CalendarSourceModel {
                    savedExternalCount = events.size
                    return CalendarSourceModel("s1", url, name, "Asia/Ho_Chi_Minh", true, 1L, 0L)
                }

                override suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) = Unit
                override suspend fun deleteSource(sourceId: String) = Unit
                override suspend fun listEnabledOccurrences(): List<ImportedOccurrenceModel> = emptyList()
                override suspend fun listOccurrencesBySource(sourceId: String): List<ImportedOccurrenceModel> = emptyList()
            }

            val service = CalendarImportService(fakeEvents, fakeSources)
            val vm = EventImportViewModel(service, todayProvider = { IsoDate(2026, 4, 15) })

            vm.onLoadSampleIcs()
            assertEquals(4, vm.uiState.value.parsedEvents.size)
            assertEquals(4, vm.uiState.value.selectedCount)

            var callbackCount = 0
            vm.onCommitImport { callbackCount = it }
            advanceUntilIdle()
            assertEquals(4, callbackCount)
            assertEquals(4, insertedTitles.size)

            vm.onSelectTargetMode(ImportTargetMode.EXTERNAL_SOURCE)
            vm.onCommitImport()
            advanceUntilIdle()
            assertEquals(4, savedExternalCount)
            assertNotNull(vm.uiState.value.statusMessage)
            assertTrue(vm.uiState.value.statusMessage!!.contains("4"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
