package app.lichvannien.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.domain.note.BlockType
import app.lichvannien.domain.note.EditorHistory
import app.lichvannien.domain.note.InlineStyle
import app.lichvannien.domain.note.NoteCodec
import app.lichvannien.domain.note.RichNote
import app.lichvannien.domain.note.SpanShifter
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoteEditViewModel(
    private val noteRepository: DayNoteDataSource,
    private val shareSheet: PlatformShareSheet,
    private val debounceMillis: Long = DEFAULT_DEBOUNCE_MS,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteEditUiState())
    val uiState: StateFlow<NoteEditUiState> = _uiState.asStateFlow()

    private val history = EditorHistory()
    private var autoSaveJob: Job? = null

    fun loadDate(date: IsoDate) {
        autoSaveJob?.cancel()
        history.reset()
        viewModelScope.launch {
            val existing = noteRepository.getNoteByDate(date)
            val rich = if (existing != null) {
                NoteCodec.decode(existing.content, existing.formatJson)
            } else {
                RichNote()
            }
            _uiState.value = NoteEditUiState(
                date = date,
                lunarDate = LunarCalendar.solarToLunar(date),
                note = rich,
                selectionStart = rich.text.length,
                selectionEnd = rich.text.length,
                canUndo = false,
                canRedo = false,
                saveStatus = if (existing != null) NoteSaveStatus.SAVED else NoteSaveStatus.IDLE,
            )
        }
    }

    fun onTextChanged(newText: String, selStart: Int, selEnd: Int) {
        val prev = _uiState.value.note
        if (newText != prev.text) {
            history.recordBeforeChange(prev)
            val shiftedSpans = SpanShifter.shiftSpans(prev.text, newText, prev.spans)
            val updated = prev.copy(text = newText, spans = shiftedSpans)
            _uiState.update {
                it.copy(
                    note = updated,
                    selectionStart = selStart.coerceIn(0, newText.length),
                    selectionEnd = selEnd.coerceIn(0, newText.length),
                    canUndo = history.canUndo,
                    canRedo = history.canRedo,
                    saveStatus = NoteSaveStatus.SAVING,
                )
            }
            scheduleAutoSave()
        } else {
            _uiState.update {
                it.copy(
                    selectionStart = selStart.coerceIn(0, newText.length),
                    selectionEnd = selEnd.coerceIn(0, newText.length),
                )
            }
        }
    }

    fun onToggleInlineStyle(style: InlineStyle) {
        val state = _uiState.value
        val start = minOf(state.selectionStart, state.selectionEnd)
        val end = maxOf(state.selectionStart, state.selectionEnd)
        val effectiveStart = if (end > start) start else 0
        val effectiveEnd = if (end > start) end else state.note.text.length
        if (effectiveEnd <= effectiveStart) return

        history.recordBeforeChange(state.note)
        val nextSpans = SpanShifter.toggleStyle(
            spans = state.note.spans,
            rangeStart = effectiveStart,
            rangeEnd = effectiveEnd,
            style = style,
            textLength = state.note.text.length,
        )
        _uiState.update {
            it.copy(
                note = it.note.copy(spans = nextSpans),
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                saveStatus = NoteSaveStatus.SAVING,
            )
        }
        scheduleAutoSave()
    }

    fun onToggleBlockType(blockType: BlockType) {
        val state = _uiState.value
        val text = state.note.text
        val cursor = state.selectionStart.coerceIn(0, text.length)
        val lineIndex = text.substring(0, cursor).count { it == '\n' }

        history.recordBeforeChange(state.note)
        val nextBlocks = state.note.lineBlocks.toMutableMap()
        if (nextBlocks[lineIndex] == blockType) {
            nextBlocks.remove(lineIndex)
        } else {
            nextBlocks[lineIndex] = blockType
        }

        val nextText = applyLinePrefixIfNeeded(text, lineIndex, blockType)
        val shifted = SpanShifter.shiftSpans(text, nextText, state.note.spans)
        _uiState.update {
            it.copy(
                note = RichNote(text = nextText, spans = shifted, lineBlocks = nextBlocks),
                selectionStart = nextText.length,
                selectionEnd = nextText.length,
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                saveStatus = NoteSaveStatus.SAVING,
            )
        }
        scheduleAutoSave()
    }

    fun onUndo() {
        val prev = history.undo(_uiState.value.note) ?: return
        _uiState.update {
            it.copy(
                note = prev,
                selectionStart = prev.text.length,
                selectionEnd = prev.text.length,
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                saveStatus = NoteSaveStatus.SAVING,
            )
        }
        scheduleAutoSave()
    }

    fun onRedo() {
        val next = history.redo(_uiState.value.note) ?: return
        _uiState.update {
            it.copy(
                note = next,
                selectionStart = next.text.length,
                selectionEnd = next.text.length,
                canUndo = history.canUndo,
                canRedo = history.canRedo,
                saveStatus = NoteSaveStatus.SAVING,
            )
        }
        scheduleAutoSave()
    }

    fun onSharePlainText() {
        val state = _uiState.value
        val content = state.note.text.trim()
        if (content.isEmpty()) return
        val subject = "Ghi chú ngày ${state.date.formatDisplayVi()}"
        shareSheet.shareText(subject = subject, text = "$subject\n\n$content")
    }

    fun saveNow() {
        autoSaveJob?.cancel()
        val state = _uiState.value
        viewModelScope.launch {
            persistNote(state.date, state.note)
        }
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        val snapshotDate = _uiState.value.date
        autoSaveJob = viewModelScope.launch {
            delay(debounceMillis)
            persistNote(snapshotDate, _uiState.value.note)
        }
    }

    private suspend fun persistNote(date: IsoDate, note: RichNote) {
        if (note.text.isBlank()) {
            noteRepository.softDeleteDayNote(date)
            _uiState.update { it.copy(saveStatus = NoteSaveStatus.IDLE) }
        } else {
            val fmtJson = NoteCodec.encodeFormat(note)
            noteRepository.upsertDayNote(date = date, content = note.text, formatJson = fmtJson)
            _uiState.update { it.copy(saveStatus = NoteSaveStatus.SAVED) }
        }
    }

    private fun applyLinePrefixIfNeeded(text: String, lineIndex: Int, blockType: BlockType): String {
        val prefix = when (blockType) {
            BlockType.UL -> "- "
            BlockType.TODO -> "[ ] "
            else -> return text
        }
        val lines = text.split('\n').toMutableList()
        if (lineIndex !in lines.indices) return text
        val current = lines[lineIndex]
        if (!current.startsWith(prefix)) {
            lines[lineIndex] = prefix + current
        }
        return lines.joinToString("\n")
    }

    companion object {
        const val DEFAULT_DEBOUNCE_MS = 500L
    }
}
