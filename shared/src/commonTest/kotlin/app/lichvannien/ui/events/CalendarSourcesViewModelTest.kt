package app.lichvannien.ui.events

import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.data.calendar.ImportedOccurrenceModel
import app.lichvannien.domain.ics.CalendarSyncService
import app.lichvannien.domain.ics.ParsedIcsEvent
import app.lichvannien.domain.ics.SuggestedFeeds
import app.lichvannien.platform.DeviceCalendarInfo
import app.lichvannien.platform.HttpFetchResult
import app.lichvannien.platform.IcsHttpFetcher
import app.lichvannien.platform.SystemCalendarBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarSourcesViewModelTest {

    @Test
    fun worksWithoutCalendarPermissionAndTogglesSuggestedFeed() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val sources = mutableListOf<CalendarSourceModel>()
            val repo = object : CalendarSourceDataSource {
                override suspend fun listSources(): List<CalendarSourceModel> = sources.toList()
                override suspend fun saveSourceWithOccurrences(
                    sourceId: String?,
                    url: String,
                    name: String,
                    rawContent: String?,
                    events: List<ParsedIcsEvent>,
                ): CalendarSourceModel {
                    val item = CalendarSourceModel(sourceId ?: "s-${sources.size + 1}", url, name, "Asia/Ho_Chi_Minh", true, 1L, 0L)
                    sources += item
                    return item
                }

                override suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) = Unit
                override suspend fun deleteSource(sourceId: String) {
                    sources.removeAll { it.id == sourceId }
                }

                override suspend fun listEnabledOccurrences(): List<ImportedOccurrenceModel> = emptyList()
                override suspend fun listOccurrencesBySource(sourceId: String): List<ImportedOccurrenceModel> = emptyList()
            }

            val fetcher = object : IcsHttpFetcher {
                override suspend fun fetchHttps(url: String, maxBytes: Int, timeoutMillis: Int): HttpFetchResult =
                    HttpFetchResult.Success(
                        "BEGIN:VCALENDAR\nVERSION:2.0\nBEGIN:VEVENT\nUID:u1\nDTSTART;VALUE=DATE:20260902\nSUMMARY:Quốc Khánh\nEND:VEVENT\nEND:VCALENDAR",
                    )
            }

            val bridge = object : SystemCalendarBridge {
                override fun hasReadPermission(): Boolean = false
                override suspend fun listDeviceCalendars(): List<DeviceCalendarInfo> = emptyList()
            }

            val vm = CalendarSourcesViewModel(repo, CalendarSyncService(repo, fetcher), bridge)
            advanceUntilIdle()
            assertFalse(vm.uiState.value.hasCalendarPermission)
            assertEquals(7, vm.uiState.value.suggestedFeeds.size)

            val vnFeed = SuggestedFeeds.all.first()
            vm.onToggleSuggestedFeed(vnFeed)
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.subscribedSources.size)
            assertTrue(vnFeed.url in vm.uiState.value.subscribedUrls)

            vm.onToggleSuggestedFeed(vnFeed)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.subscribedSources.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }
}
