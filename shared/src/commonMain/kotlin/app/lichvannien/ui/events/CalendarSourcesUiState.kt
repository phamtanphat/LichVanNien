package app.lichvannien.ui.events

import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.domain.ics.SuggestedFeed
import app.lichvannien.domain.ics.SuggestedFeeds
import app.lichvannien.platform.DeviceCalendarInfo

data class CalendarSourcesUiState(
    val hasCalendarPermission: Boolean = false,
    val deviceCalendars: List<DeviceCalendarInfo> = emptyList(),
    val subscribedSources: List<CalendarSourceModel> = emptyList(),
    val suggestedFeeds: List<SuggestedFeed> = SuggestedFeeds.all,
    val newFeedUrl: String = "",
    val newFeedName: String = "",
    val isRefreshing: Boolean = false,
    val statusNotice: String? = null,
    val errorNotice: String? = null,
) {
    val subscribedUrls: Set<String>
        get() = subscribedSources.map { it.url }.toSet()
}
