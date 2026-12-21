package app.lichvannien.domain.ics

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.data.calendar.ImportedOccurrenceModel
import app.lichvannien.platform.HttpFetchResult
import app.lichvannien.platform.IcsHttpFetcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarSyncServiceTest {

    @Test
    fun syncsValidHttpsFeedAndPreservesCacheOnFailure() = runTest {
        val savedSources = mutableListOf<CalendarSourceModel>()
        var savedCount = 0

        val fakeRepo = object : CalendarSourceDataSource {
            override suspend fun listSources(): List<CalendarSourceModel> = savedSources.toList()
            override suspend fun saveSourceWithOccurrences(
                sourceId: String?,
                url: String,
                name: String,
                rawContent: String?,
                events: List<ParsedIcsEvent>,
            ): CalendarSourceModel {
                savedCount = events.size
                val model = CalendarSourceModel(sourceId ?: "src-1", url, name, "Asia/Ho_Chi_Minh", true, 1L, 100L)
                savedSources.removeAll { it.id == model.id }
                savedSources += model
                return model
            }

            override suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) = Unit
            override suspend fun deleteSource(sourceId: String) = Unit
            override suspend fun listEnabledOccurrences(): List<ImportedOccurrenceModel> = emptyList()
            override suspend fun listOccurrencesBySource(sourceId: String): List<ImportedOccurrenceModel> = emptyList()
        }

        val sampleIcs = """
            BEGIN:VCALENDAR
            VERSION:2.0
            X-WR-CALNAME:VN Holidays
            BEGIN:VEVENT
            UID:vn-tet-2026
            DTSTART;VALUE=DATE:20260217
            SUMMARY:Tết Nguyên Đán
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        var shouldFail = false
        val fakeFetcher = object : IcsHttpFetcher {
            override suspend fun fetchHttps(url: String, maxBytes: Int, timeoutMillis: Int): HttpFetchResult =
                if (shouldFail) HttpFetchResult.Failure("Timeout") else HttpFetchResult.Success(sampleIcs)
        }

        val service = CalendarSyncService(fakeRepo, fakeFetcher)
        val ok = service.subscribeAndSync(
            rawUrl = "webcal://calendars.icloud.com/holidays/vn_vi.ics",
            referenceDate = IsoDate(2026, 4, 15),
        )
        assertTrue(ok.isSuccess)
        assertEquals(1, ok.eventCount)
        assertEquals(1, savedCount)
        assertEquals("https://calendars.icloud.com/holidays/vn_vi.ics", ok.source?.url)

        shouldFail = true
        val fail = service.subscribeAndSync(
            rawUrl = "https://calendars.icloud.com/holidays/vn_vi.ics",
            existingSourceId = "src-1",
        )
        assertFalse(fail.isSuccess)
        assertEquals(1, savedSources.size)
        assertEquals(7, SuggestedFeeds.all.size)
    }
}
