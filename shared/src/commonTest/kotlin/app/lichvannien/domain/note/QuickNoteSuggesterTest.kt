package app.lichvannien.domain.note

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.notes.MemoryTag
import kotlin.test.Test
import kotlin.test.assertTrue

class QuickNoteSuggesterTest {

    @Test
    fun suggest_tailorsPromptsToLunarPhaseAndFiltersUsedText() {
        // 2026-12-09 is 1/11 Lunar (Mùng 1)
        val suggestions = QuickNoteSuggester.suggest(
            tag = MemoryTag.BIET_ON,
            date = IsoDate(2026, 12, 9),
            currentText = "",
        )
        assertTrue(suggestions.any { it.contains("Mùng 1") })
        assertTrue(suggestions.any { it.contains("biết ơn") })

        val filtered = QuickNoteSuggester.suggest(
            tag = MemoryTag.BIET_ON,
            date = IsoDate(2026, 12, 9),
            currentText = "Mùng 1 đầu tháng thanh tịnh…",
        )
        assertTrue(filtered.none { it.contains("Mùng 1") })
    }
}
