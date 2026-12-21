package app.lichvannien.ui.search

import app.lichvannien.domain.search.GlobalSearchResults
import app.lichvannien.domain.search.SearchCategoryFilter

data class SearchUiState(
    val query: String = "",
    val selectedFilter: SearchCategoryFilter = SearchCategoryFilter.ALL,
    val results: GlobalSearchResults = GlobalSearchResults(),
    val recentQueries: List<String> = emptyList(),
    val isSearching: Boolean = false,
) {
    val showDateJump: Boolean
        get() = results.dateJump != null &&
            (selectedFilter == SearchCategoryFilter.ALL || selectedFilter == SearchCategoryFilter.DATES_HOLIDAYS)

    val showHolidays: Boolean
        get() = results.holidays.isNotEmpty() &&
            (selectedFilter == SearchCategoryFilter.ALL || selectedFilter == SearchCategoryFilter.DATES_HOLIDAYS)

    val showEvents: Boolean
        get() = (results.events.isNotEmpty() || results.todos.isNotEmpty()) &&
            (selectedFilter == SearchCategoryFilter.ALL || selectedFilter == SearchCategoryFilter.EVENTS)

    val showNotes: Boolean
        get() = (results.dailyNotes.isNotEmpty() || results.memories.isNotEmpty()) &&
            (selectedFilter == SearchCategoryFilter.ALL || selectedFilter == SearchCategoryFilter.NOTES)

    val showTools: Boolean
        get() = results.tools.isNotEmpty() &&
            (selectedFilter == SearchCategoryFilter.ALL || selectedFilter == SearchCategoryFilter.TOOLS)

    val hasVisibleResults: Boolean
        get() = showDateJump || showHolidays || showEvents || showNotes || showTools

    companion object {
        val SUGGESTED_QUERIES: List<String> = listOf(
            "15/8 âm",
            "Rằm tháng 7",
            "Tết 2027",
            "Giờ Hoàng Đạo",
        )
    }
}
