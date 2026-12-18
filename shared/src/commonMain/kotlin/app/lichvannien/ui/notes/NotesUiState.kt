package app.lichvannien.ui.notes

import app.lichvannien.data.notes.DayNoteModel

data class NotesMonthGroup(
    val year: Int,
    val month: Int,
    val headerVi: String,
    val notes: List<DayNoteModel>,
)

data class NotesUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val groups: List<NotesMonthGroup> = emptyList(),
    val totalCount: Int = 0,
    val statusNotice: String? = null,
)
