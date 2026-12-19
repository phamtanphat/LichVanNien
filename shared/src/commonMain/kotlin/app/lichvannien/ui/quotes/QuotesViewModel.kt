package app.lichvannien.ui.quotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.domain.culture.QuoteFavoritesDataSource
import app.lichvannien.domain.culture.QuoteSearchIndex
import app.lichvannien.domain.culture.QuoteTopicFilter
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuotesViewModel(
    private val quoteProvider: suspend () -> List<QuoteEntry>,
    private val favoritesRepository: QuoteFavoritesDataSource,
    private val shareSheet: PlatformShareSheet,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private var searchIndex: QuoteSearchIndex = QuoteSearchIndex(emptyList())

    private val _uiState = MutableStateFlow(QuotesUiState())
    val uiState: StateFlow<QuotesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = runCatching { quoteProvider() }.getOrDefault(emptyList())
            searchIndex = QuoteSearchIndex(loaded)
            recompute()
        }
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { favs ->
                _uiState.update { it.copy(favoriteIds = favs) }
                recompute()
            }
        }
    }

    fun onSelectTopic(topic: QuoteTopicFilter) {
        _uiState.update { it.copy(selectedTopic = topic) }
        recompute()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        recompute()
    }

    fun onToggleFavorite(quoteId: Long) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(quoteId)
        }
    }

    fun onOpenCalligraphy(quote: QuoteEntry?) {
        _uiState.update { it.copy(calligraphyPreviewQuote = quote) }
    }

    fun onShareQuote(quote: QuoteEntry) {
        val attribution = quote.author?.takeIf { it.isNotBlank() } ?: "Ca dao · Tục ngữ Việt Nam"
        val text = "“${quote.text}”\n— $attribution"
        shareSheet.shareText(subject = "Danh ngôn & Ca dao Việt", text = text)
    }

    private fun recompute() {
        val state = _uiState.value
        val daily = searchIndex.quoteOfDay(todayProvider())
        val filtered = searchIndex.query(
            searchText = state.searchQuery,
            topicFilter = state.selectedTopic,
            favoriteIds = state.favoriteIds,
        )
        _uiState.update {
            it.copy(
                dailyQuote = daily,
                quotes = filtered,
            )
        }
    }
}
