package app.lichvannien.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteModel
import app.lichvannien.ui.tools.ToolRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotesViewModel(
    private val noteRepository: DayNoteDataSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    private var cachedNotes: List<DayNoteModel> = emptyList()

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            cachedNotes = noteRepository.listDailyNotes()
            recompute()
        }
    }

    fun onQueryChanged(value: String) {
        _uiState.update { it.copy(query = value.take(MAX_QUERY_LEN)) }
        recompute()
    }

    fun onDeleteNote(date: IsoDate) {
        viewModelScope.launch {
            noteRepository.softDeleteDayNote(date)
            cachedNotes = noteRepository.listDailyNotes()
            recompute()
        }
    }

    fun onRequestUpcomingEditor() {
        _uiState.update {
            it.copy(statusNotice = "Trình soạn thảo Ghi chú định dạng phong phú sẽ sẵn sàng ở giai đoạn tiếp theo.")
        }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    private fun recompute() {
        val norm = ToolRegistry.foldVietnamese(_uiState.value.query)
        val tokens = norm.split(' ').filter { it.isNotEmpty() }
        val filtered = if (tokens.isEmpty()) {
            cachedNotes
        } else {
            cachedNotes.filter { note ->
                val haystack = ToolRegistry.foldVietnamese(note.content) +
                    " " + note.date.formatDisplayVi()
                tokens.all { haystack.contains(it) }
            }
        }
        val groups = filtered
            .groupBy { it.date.year to it.date.month }
            .entries
            .sortedWith(
                compareByDescending<Map.Entry<Pair<Int, Int>, List<DayNoteModel>>> { it.key.first }
                    .thenByDescending { it.key.second },
            )
            .map { (ym, list) ->
                NotesMonthGroup(
                    year = ym.first,
                    month = ym.second,
                    headerVi = "Tháng ${ym.second}/${ym.first}",
                    notes = list,
                )
            }
        _uiState.update {
            it.copy(
                isLoading = false,
                groups = groups,
                totalCount = filtered.size,
            )
        }
    }

    companion object {
        private const val MAX_QUERY_LEN = 80
    }
}
