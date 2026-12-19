package app.lichvannien.domain.ai

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class OfflineStoryAnalyzerTest {

    @Test
    fun offlineAnalyzer_extractsVietnameseThemesAndMoodLocally() = runTest {
        val analyzer = OfflineHeuristicStoryAnalyzer()
        assertTrue(analyzer.isOfflineOnly)

        val result = analyzer.analyzeEntries(
            listOf(
                "Hôm nay cả gia đình sum họp ăn cơm Rằm rất vui và biết ơn ông bà.",
                "Đêm qua mơ thấy bay qua cánh đồng lúa bình an.",
            ),
        )
        assertTrue(result is AiResult.Ok)
        assertTrue(result.isOffline)
        assertTrue(result.value.detectedThemes.any { it.contains("Gia đình") })
        assertTrue(result.value.detectedThemes.any { it.contains("Giấc mơ") })
    }
}
