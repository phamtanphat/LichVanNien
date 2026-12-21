package app.lichvannien.ui.quotes

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.domain.culture.QuoteFavoritesDataSource
import app.lichvannien.domain.culture.QuoteTopicFilter
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class QuotesViewModelTest {

    @Test
    fun loadsCleanQuotesTogglesFavoritesAndSharesCalligraphy() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val favFlow = MutableStateFlow<Set<Long>>(emptySet())
            val fakeFavs = object : QuoteFavoritesDataSource {
                override val favoriteIds = favFlow
                override suspend fun toggleFavorite(quoteId: Long) {
                    favFlow.value = if (quoteId in favFlow.value) favFlow.value - quoteId else favFlow.value + quoteId
                }
            }
            var sharedText = ""
            val fakeShare = object : PlatformShareSheet {
                override fun shareText(subject: String, text: String) {
                    sharedText = text
                }
            }

            val quotes = listOf(
                QuoteEntry(10L, "Should be stripped", source = "app-cu", topic = "cuoc-song"),
                QuoteEntry(11L, "Ai ơi bưng bát cơm đầy", source = "wikiquote-cadao", topic = "ca-dao"),
                QuoteEntry(12L, "Cổ nhân đọc sách không cẩu thả", author = "Lê Quý Đôn", source = "wikiquote", topic = "hoc-tap"),
            )

            val vm = QuotesViewModel(
                quoteProvider = { quotes },
                favoritesRepository = fakeFavs,
                shareSheet = fakeShare,
                todayProvider = { IsoDate(2026, 4, 15) },
            )
            advanceUntilIdle()
            assertEquals(2, vm.uiState.value.quotes.size)
            assertNotNull(vm.uiState.value.dailyQuote)

            vm.onToggleFavorite(12L)
            advanceUntilIdle()
            vm.onSelectTopic(QuoteTopicFilter.FAVORITES)
            assertEquals(1, vm.uiState.value.quotes.size)

            val picked = vm.uiState.value.quotes.first()
            vm.onOpenCalligraphy(picked)
            assertEquals(picked, vm.uiState.value.calligraphyPreviewQuote)

            vm.onShareQuote(picked)
            assertTrue(sharedText.contains("Lê Quý Đôn"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
