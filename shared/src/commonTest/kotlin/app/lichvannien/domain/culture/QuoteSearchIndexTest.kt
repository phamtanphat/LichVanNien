package app.lichvannien.domain.culture

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.QuoteEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class QuoteSearchIndexTest {

    private val sampleQuotes = listOf(
        QuoteEntry(1L, "Proprietary quote", author = "Tục ngữ", source = "app-cu", topic = "cuoc-song"),
        QuoteEntry(2L, "Công cha như núi Thái Sơn", author = null, source = "wikiquote-cadao", topic = "ca-dao"),
        QuoteEntry(3L, "Học không bao giờ cùng", author = "Hồ Chí Minh", source = "hcm-toan-tap", topic = "hoc-tap"),
        QuoteEntry(4L, "Cá không ăn muối cá ươn", author = null, source = "wikiquote", topic = "gia-dinh"),
    )

    @Test
    fun excludesAppCuEntriesStrictlyPerDecisionD7() {
        val index = QuoteSearchIndex(sampleQuotes)
        assertEquals(3, index.cleanQuotes.size)
        assertTrue(index.cleanQuotes.none { it.source == "app-cu" })
    }

    @Test
    fun filtersByTopicFavoritesAndUnaccentedSearch() {
        val index = QuoteSearchIndex(sampleQuotes)
        assertEquals(1, index.query(topicFilter = QuoteTopicFilter.CA_DAO).size)
        assertEquals(1, index.query(topicFilter = QuoteTopicFilter.DAO_LY).size)
        assertEquals(1, index.query(searchText = "nui thai son").size)
        assertEquals(1, index.query(topicFilter = QuoteTopicFilter.FAVORITES, favoriteIds = setOf(4L)).size)
        assertNotNull(index.quoteOfDay(IsoDate(2026, 4, 15)))
    }
}
