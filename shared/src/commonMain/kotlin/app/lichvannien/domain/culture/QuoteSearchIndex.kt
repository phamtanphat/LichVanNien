package app.lichvannien.domain.culture

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.search.VietnameseTextNormalizer

enum class QuoteTopicFilter(val labelVi: String) {
    ALL("Tất cả"),
    CA_DAO("Ca dao · Tục ngữ"),
    GIA_DINH("Gia đình"),
    DAO_LY("Đạo lý · Học tập"),
    CUOC_SONG("Cuộc sống"),
    FAVORITES("Yêu thích"),
}

/**
 * In-memory accent-insensitive search and topic filter over public-domain Vietnamese quotes.
 * Strictly strips any entry whose `source == "app-cu"` (Decision D7).
 */
class QuoteSearchIndex(rawQuotes: List<QuoteEntry>) {

    private data class IndexedQuote(
        val entry: QuoteEntry,
        val normalizedHaystack: String,
    )

    val cleanQuotes: List<QuoteEntry> = rawQuotes.filterNot {
        it.source.equals(StaticContentRepository.EXCLUDED_SOURCE, ignoreCase = true)
    }

    private val indexed: List<IndexedQuote> = cleanQuotes.map { q ->
        IndexedQuote(
            entry = q,
            normalizedHaystack = VietnameseTextNormalizer.normalize(
                "${q.text} ${q.author.orEmpty()} ${q.topic.orEmpty()}",
            ),
        )
    }

    fun quoteOfDay(date: IsoDate): QuoteEntry? {
        if (cleanQuotes.isEmpty()) return null
        val index = ((date.jdn % cleanQuotes.size) + cleanQuotes.size) % cleanQuotes.size
        return cleanQuotes[index]
    }

    fun query(
        searchText: String = "",
        topicFilter: QuoteTopicFilter = QuoteTopicFilter.ALL,
        favoriteIds: Set<Long> = emptySet(),
    ): List<QuoteEntry> {
        val tokens = VietnameseTextNormalizer.tokenize(searchText)
        return indexed
            .asSequence()
            .filter { item -> matchesTopic(item.entry, topicFilter, favoriteIds) }
            .filter { item -> tokens.isEmpty() || tokens.all { item.normalizedHaystack.contains(it) } }
            .map { it.entry }
            .toList()
    }

    private fun matchesTopic(
        entry: QuoteEntry,
        filter: QuoteTopicFilter,
        favoriteIds: Set<Long>,
    ): Boolean {
        val topic = entry.topic?.lowercase().orEmpty()
        return when (filter) {
            QuoteTopicFilter.ALL -> true
            QuoteTopicFilter.FAVORITES -> entry.id in favoriteIds
            QuoteTopicFilter.CA_DAO -> topic == "ca-dao" || entry.source == "wikiquote-cadao"
            QuoteTopicFilter.GIA_DINH -> topic in setOf("gia-dinh", "tinh-yeu", "tinh-ban", "que-huong")
            QuoteTopicFilter.DAO_LY -> topic in setOf("dao-duc", "hoc-tap", "thanh-cong", "lao-dong")
            QuoteTopicFilter.CUOC_SONG -> topic in setOf("cuoc-song", "thoi-gian", "suc-khoe", "tien-bac")
        }
    }
}
