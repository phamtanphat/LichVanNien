package app.lichvannien.ui.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.ai.AiClient
import app.lichvannien.domain.ai.AiResult
import app.lichvannien.domain.note.QuickNoteSuggester
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MemoryEditViewModel(
    private val memoryRepository: MemoryDataSource,
    private val aiClient: AiClient,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryEditUiState())
    val uiState: StateFlow<MemoryEditUiState> = _uiState.asStateFlow()

    fun load(memoryId: String?) {
        viewModelScope.launch {
            val today = todayProvider()
            val existing = memoryId?.takeIf { it.isNotBlank() }?.let { memoryRepository.getMemoryById(it) }
            val date = existing?.date ?: today
            val tag = existing?.tag ?: MemoryTag.KY_UC
            val content = existing?.content.orEmpty()
            _uiState.value = MemoryEditUiState(
                editingId = existing?.id,
                date = date,
                lunarDate = LunarCalendar.solarToLunar(date),
                selectedTag = tag,
                content = content,
                suggestions = QuickNoteSuggester.suggest(tag, date, content),
            )
        }
    }

    fun onSelectTag(tag: MemoryTag) {
        _uiState.update { state ->
            state.copy(
                selectedTag = tag,
                suggestions = QuickNoteSuggester.suggest(tag, state.date, state.content),
            )
        }
    }

    fun onContentChanged(value: String) {
        val clipped = value.take(MAX_CONTENT_LEN)
        _uiState.update { state ->
            state.copy(
                content = clipped,
                validationError = null,
                suggestions = QuickNoteSuggester.suggest(state.selectedTag, state.date, clipped),
            )
        }
    }

    fun onAppendPrompt(prompt: String) {
        val current = _uiState.value.content
        val next = if (current.isBlank()) prompt else "$current\n$prompt"
        onContentChanged(next)
    }

    fun onVoiceDictationResult(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return
        val current = _uiState.value.content
        val next = if (current.isBlank()) clean else "$current $clean"
        onContentChanged(next)
    }

    fun onVoiceDictationUnavailable() {
        _uiState.update {
            it.copy(statusNotice = "Thiết bị này chưa cài dịch vụ nhận dạng giọng nói.")
        }
    }

    fun onAnalyzeCurrent() {
        val text = _uiState.value.content.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            when (val res = aiClient.analyzeEntries(listOf(text))) {
                is AiResult.Ok -> _uiState.update { it.copy(analysis = res.value) }
                AiResult.Unavailable -> Unit
            }
        }
    }

    fun onSave() {
        val state = _uiState.value
        if (state.content.trim().isEmpty()) {
            _uiState.update { it.copy(validationError = "Hãy viết vài dòng trước khi lưu.") }
            return
        }
        viewModelScope.launch {
            memoryRepository.saveMemory(
                id = state.editingId,
                date = state.date,
                tag = state.selectedTag,
                content = state.content.trim(),
            )
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    fun onDelete() {
        val id = _uiState.value.editingId ?: return
        viewModelScope.launch {
            memoryRepository.deleteMemory(id)
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    fun consumeCompletion() {
        _uiState.update { it.copy(isCompleted = false) }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    companion object {
        private const val MAX_CONTENT_LEN = 4000
    }
}
