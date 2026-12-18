package app.lichvannien.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.search.GlobalSearch
import app.lichvannien.domain.search.GlobalSearchResults
import app.lichvannien.domain.search.SearchCategoryFilter
import app.lichvannien.domain.search.VietnameseTextNormalizer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val globalSearch: GlobalSearch,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
    private val debounceMs: Long = DEFAULT_DEBOUNCE_MS,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            queryFlow
                .debounce(debounceMs)
                .flatMapLatest { query ->
                    flow {
                        val trimmed = query.trim()
                        if (trimmed.isEmpty()) {
                            emit(GlobalSearchResults())
                        } else {
                            _uiState.update { it.copy(isSearching = true) }
                            val result = globalSearch.search(trimmed, todayProvider())
                            emit(result)
                        }
                    }
                }
                .collect { results ->
                    _uiState.update {
                        it.copy(
                            results = results,
                            isSearching = false,
                        )
                    }
                }
        }
    }

    fun onQueryChanged(raw: String) {
        val clamped = VietnameseTextNormalizer.clampQuery(raw)
        _uiState.update {
            it.copy(
                query = clamped,
                isSearching = clamped.isNotBlank(),
            )
        }
        queryFlow.value = clamped
    }

    fun onClearQuery() {
        onQueryChanged("")
    }

    fun onSelectFilter(filter: SearchCategoryFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onSubmitQuery(query: String = _uiState.value.query) {
        val clean = VietnameseTextNormalizer.clampQuery(query).trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val updatedRecent = (listOf(clean) + state.recentQueries.filterNot { it.equals(clean, ignoreCase = true) })
                .take(MAX_RECENT_QUERIES)
            state.copy(recentQueries = updatedRecent)
        }
        if (clean != _uiState.value.query) {
            onQueryChanged(clean)
        }
    }

    companion object {
        const val DEFAULT_DEBOUNCE_MS = 150L
        private const val MAX_RECENT_QUERIES = 6
    }
}
