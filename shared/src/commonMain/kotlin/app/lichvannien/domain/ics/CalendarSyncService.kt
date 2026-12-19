package app.lichvannien.domain.ics

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.platform.HttpFetchResult
import app.lichvannien.platform.IcsHttpFetcher

data class FeedSyncOutcome(
    val source: CalendarSourceModel? = null,
    val eventCount: Int = 0,
    val errorMessage: String? = null,
) {
    val isSuccess: Boolean
        get() = errorMessage == null && source != null
}

/**
 * Downloads and refreshes subscribed HTTPS/webcal `.ics` feeds with 2 MiB & 200k-step caps.
 * On network/parse failure, existing cached occurrences in SQLite are preserved untouched.
 */
class CalendarSyncService(
    private val sourceRepository: CalendarSourceDataSource,
    private val httpFetcher: IcsHttpFetcher,
) {
    suspend fun subscribeAndSync(
        rawUrl: String,
        displayName: String? = null,
        existingSourceId: String? = null,
        referenceDate: IsoDate = IsoDate.todayInVietnam(),
    ): FeedSyncOutcome {
        val (normalizedUrl, urlError) = IcsParser.validateAndNormalizeFeedUrl(rawUrl)
        if (urlError != null || normalizedUrl == null) {
            return FeedSyncOutcome(errorMessage = urlError?.messageVi ?: "Đường dẫn lịch không hợp lệ.")
        }

        val fetched = httpFetcher.fetchHttps(
            url = normalizedUrl,
            maxBytes = IcsParser.MAX_PAYLOAD_BYTES,
            timeoutMillis = DEFAULT_TIMEOUT_MS,
        )

        return when (fetched) {
            is HttpFetchResult.PayloadTooLarge ->
                FeedSyncOutcome(errorMessage = ImportError.PayloadTooLarge.messageVi)

            is HttpFetchResult.Failure ->
                FeedSyncOutcome(errorMessage = "Không cập nhật được nguồn (${fetched.reason}). Dữ liệu đã có được giữ nguyên.")

            is HttpFetchResult.Success -> {
                val parsed = IcsParser.parse(fetched.body, referenceDate)
                if (parsed.error != null) {
                    FeedSyncOutcome(errorMessage = parsed.error.messageVi)
                } else {
                    val resolvedName = displayName?.takeIf { it.isNotBlank() }
                        ?: parsed.calendarName
                        ?: normalizedUrl.substringAfterLast('/').removeSuffix(".ics").ifBlank { "Lịch đăng ký" }
                    val saved = sourceRepository.saveSourceWithOccurrences(
                        sourceId = existingSourceId,
                        url = normalizedUrl,
                        name = resolvedName,
                        rawContent = fetched.body,
                        events = parsed.events,
                    )
                    FeedSyncOutcome(source = saved, eventCount = parsed.events.size)
                }
            }
        }
    }

    suspend fun refreshAll(referenceDate: IsoDate = IsoDate.todayInVietnam()): List<FeedSyncOutcome> {
        val sources = sourceRepository.listSources().filter { it.enabled && it.url.startsWith("https://") }
        return sources.map { src ->
            subscribeAndSync(
                rawUrl = src.url,
                displayName = src.name,
                existingSourceId = src.id,
                referenceDate = referenceDate,
            )
        }
    }

    companion object {
        private const val DEFAULT_TIMEOUT_MS = 15_000
    }
}
