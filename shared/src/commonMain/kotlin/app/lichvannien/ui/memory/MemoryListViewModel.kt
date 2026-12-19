package app.lichvannien.ui.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.ai.AiClient
import app.lichvannien.domain.ai.AiResult
import app.lichvannien.ui.tools.ToolRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MemoryListViewModel(
    private val memoryRepository: MemoryDataSource,
    private val aiClient: AiClient,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryListUiState(isOfflineAi = aiClient.isOfflineOnly))
    val uiState: StateFlow<MemoryListUiState> = _uiState.asStateFlow()

    private var cached: List<MemoryEntry> = emptyList()

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            cached = memoryRepository.listMemories()
            recompute()
        }
    }

    fun onQueryChanged(value: String) {
        _uiState.update { it.copy(query = value.take(MAX_QUERY_LEN)) }
        recompute()
    }

    fun onSelectTag(tag: MemoryTag?) {
        _uiState.update { it.copy(selectedTag = tag) }
        recompute()
    }

    fun onDeleteMemory(id: String) {
        viewModelScope.launch {
            memoryRepository.deleteMemory(id)
            cached = memoryRepository.listMemories()
            recompute()
        }
    }

    fun onAnalyzeMemories() {
        val visible = _uiState.value.memories
        viewModelScope.launch {
            when (val result = aiClient.analyzeEntries(visible.map { it.content })) {
                is AiResult.Ok -> _uiState.update { it.copy(analysis = result.value) }
                AiResult.Unavailable -> _uiState.update {
                    it.copy(statusNotice = "Chưa thể phân tích lúc này.")
                }
            }
        }
    }

    fun onRequestUpcomingEditor() {
        _uiState.update {
            it.copy(statusNotice = "Màn hình Ghi nhanh & Gợi ý từ khóa sẽ có ở giai đoạn tiếp theo.")
        }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    private fun recompute() {
        val state = _uiState.value
        val norm = ToolRegistry.foldVietnamese(state.query)
        val tokens = norm.split(' ').filter { it.isNotEmpty() }
        val filtered = cached.filter { entry ->
            val tagOk = state.selectedTag == null || entry.tag == state.selectedTag
            if (!tagOk) {
                false
            } else if (tokens.isEmpty()) {
                true
            } else {
                val hay = ToolRegistry.foldVietnamese(entry.content) + " " +
                    ToolRegistry.foldVietnamese(entry.tag.labelVi)
                tokens.all { hay.contains(it) }
            }
        }
        _uiState.update {
            it.copy(
                isLoading = false,
                memories = filtered,
            )
        }
    }

    companion object {
        private const val MAX_QUERY_LEN = 80
    }
}
