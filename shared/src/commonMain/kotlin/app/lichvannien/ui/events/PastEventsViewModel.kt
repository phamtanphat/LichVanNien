package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.domain.events.PastEventOccurrence
import app.lichvannien.domain.events.PastEventRecord
import app.lichvannien.domain.events.PastEventsList
import app.lichvannien.ui.tools.ToolRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PastEventsViewModel(
    private val eventRepository: EventDataSource,
    private val categoryRepository: EventCategoryDataSource,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(PastEventsUiState())
    val uiState: StateFlow<PastEventsUiState> = _uiState.asStateFlow()

    private var cachedRecords: List<PastEventRecord> = emptyList()

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val categories = categoryRepository.listCategories()
            cachedRecords = eventRepository.listActiveEventRecords()
            recompute(categories = categories)
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query.take(MAX_QUERY_LEN)) }
        recompute()
    }

    fun onSelectCategory(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        recompute()
    }

    fun onLoadMoreYear() {
        _uiState.update { it.copy(windowMonths = (it.windowMonths + 12).coerceAtMost(MAX_WINDOW_MONTHS)) }
        recompute()
    }

    private fun recompute(categories: List<app.lichvannien.data.events.EventCategoryModel>? = null) {
        val state = _uiState.value
        val allProjected = PastEventsList.project(
            records = cachedRecords,
            today = todayProvider(),
            windowMonths = state.windowMonths,
        )
        val filtered = filterOccurrences(
            items = allProjected,
            query = state.query,
            categoryId = state.selectedCategoryId,
        )
        val groups = PastEventsList.groupByYearMonth(filtered)
        _uiState.update { current ->
            current.copy(
                isLoading = false,
                categories = categories ?: current.categories,
                groups = groups,
                totalCount = filtered.size,
            )
        }
    }

    private fun filterOccurrences(
        items: List<PastEventOccurrence>,
        query: String,
        categoryId: String?,
    ): List<PastEventOccurrence> {
        val normQuery = ToolRegistry.foldVietnamese(query)
        val tokens = normQuery.split(' ').filter { it.isNotEmpty() }
        return items.filter { item ->
            val catOk = categoryId == null || item.categoryId == categoryId
            if (!catOk) {
                false
            } else if (tokens.isEmpty()) {
                true
            } else {
                val haystack = ToolRegistry.foldVietnamese(item.title) +
                    " " + item.occurrenceDate.formatDisplayVi()
                tokens.all { haystack.contains(it) }
            }
        }
    }

    companion object {
        private const val MAX_QUERY_LEN = 80
        private const val MAX_WINDOW_MONTHS = 120
    }
}
