package app.lichvannien.ui.memory

import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.ai.StoryAnalysis

data class MemoryListUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val selectedTag: MemoryTag? = null,
    val memories: List<MemoryEntry> = emptyList(),
    val analysis: StoryAnalysis? = null,
    val isOfflineAi: Boolean = true,
    val statusNotice: String? = null,
)
