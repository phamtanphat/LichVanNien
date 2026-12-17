package app.lichvannien.ui.tools

import app.lichvannien.data.settings.ToolUsageStat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FrequentToolsTest {

    @Test
    fun computeScore_followsDeterministicFormula() {
        val todayJdn = 2_461_000
        // Pinned + 3 opens 2 days ago => 1000 + 30 + 25 = 1055
        val recentPinned = FrequentTools.computeScore(
            isPinned = true,
            stat = ToolUsageStat(openCount = 3, lastOpenedJdn = todayJdn - 2),
            todayJdn = todayJdn,
        )
        assertEquals(1055, recentPinned)

        // Unpinned + 4 opens 7 days ago => 0 + 40 + 25 = 65
        val edgeRecent = FrequentTools.computeScore(
            isPinned = false,
            stat = ToolUsageStat(openCount = 4, lastOpenedJdn = todayJdn - 7),
            todayJdn = todayJdn,
        )
        assertEquals(65, edgeRecent)

        // Unpinned + 4 opens 8 days ago => 0 + 40 + 0 = 40
        val stale = FrequentTools.computeScore(
            isPinned = false,
            stat = ToolUsageStat(openCount = 4, lastOpenedJdn = todayJdn - 8),
            todayJdn = todayJdn,
        )
        assertEquals(40, stale)
    }

    @Test
    fun rankTopTools_prioritizesPinnedAndUsedThenBackfillsStarters() {
        val todayJdn = 2_461_000
        val ranked = FrequentTools.rankTopTools(
            pinnedIds = setOf("year"),
            usageMap = mapOf(
                "week" to ToolUsageStat(openCount = 5, lastOpenedJdn = todayJdn - 1),
            ),
            todayJdn = todayJdn,
            limit = 5,
        )

        assertEquals(5, ranked.size)
        assertEquals("year", ranked[0].tool.id)
        assertEquals(1000, ranked[0].score)
        assertEquals("week", ranked[1].tool.id)
        assertEquals(75, ranked[1].score)
        // Remaining 3 backfilled from starter shipped tools
        assertEquals(listOf("convert", "hours", "holidays"), ranked.drop(2).map { it.tool.id })
    }

    @Test
    fun diacriticInsensitiveSearch_matchesUnaccentedVietnameseQueries() {
        val convertMatches = ToolRegistry.filter("doi ngay")
        assertTrue(convertMatches.any { it.id == "convert" })

        val hoursMatches = ToolRegistry.filter("gio hoang dao")
        assertTrue(hoursMatches.any { it.id == "hours" })

        val vanKhanMatches = ToolRegistry.filter("van khan")
        assertTrue(vanKhanMatches.any { it.id == "van-khan" })

        val loBanMatches = ToolRegistry.filter("Đổi ngày")
        assertTrue(loBanMatches.any { it.id == "convert" })
    }
}
