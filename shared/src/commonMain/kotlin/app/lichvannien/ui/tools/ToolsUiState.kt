package app.lichvannien.ui.tools

data class ToolCategoryGroup(
    val category: ToolCategory,
    val tools: List<ToolEntry>,
)

data class ToolsUiState(
    val searchQuery: String = "",
    val frequentTools: List<RankedTool> = emptyList(),
    val categoryGroups: List<ToolCategoryGroup> = emptyList(),
    val pinnedToolIds: Set<String> = emptySet(),
    val totalMatchedCount: Int = 0,
    val upcomingNotice: String? = null,
)
