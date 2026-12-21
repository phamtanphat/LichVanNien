package app.lichvannien.ui.quotes

import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.domain.culture.QuoteTopicFilter

data class QuotesUiState(
    val dailyQuote: QuoteEntry? = null,
    val selectedTopic: QuoteTopicFilter = QuoteTopicFilter.ALL,
    val searchQuery: String = "",
    val quotes: List<QuoteEntry> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val calligraphyPreviewQuote: QuoteEntry? = null,
)
