package app.lichvannien.ui.events

import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.domain.events.PastEventsList
import app.lichvannien.domain.events.PastEventsMonthGroup

data class PastEventsUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val selectedCategoryId: String? = null,
    val windowMonths: Int = PastEventsList.DEFAULT_WINDOW_MONTHS,
    val categories: List<EventCategoryModel> = emptyList(),
    val groups: List<PastEventsMonthGroup> = emptyList(),
    val totalCount: Int = 0,
) {
    val categoriesById: Map<String, EventCategoryModel>
        get() = categories.associateBy { it.id }
}
