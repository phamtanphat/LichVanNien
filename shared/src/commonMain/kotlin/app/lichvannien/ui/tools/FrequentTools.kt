package app.lichvannien.ui.tools

import app.lichvannien.data.settings.ToolUsageStat

data class RankedTool(
    val tool: ToolEntry,
    val score: Int,
    val isPinned: Boolean,
    val openCount: Int,
)

object FrequentTools {

    const val PINNED_BONUS = 1000
    const val OPEN_COUNT_WEIGHT = 10
    const val RECENCY_BONUS = 25
    const val RECENCY_WINDOW_DAYS = 7
    const val DEFAULT_LIMIT = 6

    private val DEFAULT_STARTER_IDS = listOf(
        "convert",
        "hours",
        "holidays",
        "week",
        "year",
    )

    fun computeScore(
        isPinned: Boolean,
        stat: ToolUsageStat?,
        todayJdn: Int,
    ): Int {
        val pinnedScore = if (isPinned) PINNED_BONUS else 0
        val count = (stat?.openCount ?: 0).coerceAtLeast(0)
        val countScore = count * OPEN_COUNT_WEIGHT
        val daysAgo = if (stat != null && count > 0) todayJdn - stat.lastOpenedJdn else Int.MAX_VALUE
        val recencyScore = if (count > 0 && daysAgo in 0..RECENCY_WINDOW_DAYS) RECENCY_BONUS else 0
        return pinnedScore + countScore + recencyScore
    }

    fun rankTopTools(
        catalog: List<ToolEntry> = ToolRegistry.allTools,
        pinnedIds: Set<String>,
        usageMap: Map<String, ToolUsageStat>,
        todayJdn: Int,
        limit: Int = DEFAULT_LIMIT,
    ): List<RankedTool> {
        if (limit <= 0 || catalog.isEmpty()) return emptyList()

        val scored = catalog.mapIndexed { index, entry ->
            val pinned = entry.id in pinnedIds
            val stat = usageMap[entry.id]
            val score = computeScore(isPinned = pinned, stat = stat, todayJdn = todayJdn)
            IndexedRanked(
                index = index,
                ranked = RankedTool(
                    tool = entry,
                    score = score,
                    isPinned = pinned,
                    openCount = stat?.openCount ?: 0,
                ),
            )
        }

        val activeScored = scored
            .filter { it.ranked.score > 0 }
            .sortedWith(
                compareByDescending<IndexedRanked> { it.ranked.score }
                    .thenByDescending { it.ranked.tool.isAvailable }
                    .thenBy { it.index },
            )
            .map { it.ranked }

        if (activeScored.size >= limit) {
            return activeScored.take(limit)
        }

        val chosenIds = activeScored.map { it.tool.id }.toSet()
        val byId = catalog.associateBy { it.id }
        val backfill = DEFAULT_STARTER_IDS
            .mapNotNull { byId[it] }
            .filter { it.id !in chosenIds }
            .take(limit - activeScored.size)
            .map { entry ->
                RankedTool(
                    tool = entry,
                    score = 0,
                    isPinned = false,
                    openCount = 0,
                )
            }

        return (activeScored + backfill).take(limit)
    }

    private data class IndexedRanked(
        val index: Int,
        val ranked: RankedTool,
    )
}
