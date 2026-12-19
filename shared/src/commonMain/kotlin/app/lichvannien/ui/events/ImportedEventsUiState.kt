package app.lichvannien.ui.events

import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.data.calendar.ImportedOccurrenceModel

data class ImportedEventsUiState(
    val sources: List<CalendarSourceModel> = emptyList(),
    val selectedSourceId: String? = null,
    val searchQuery: String = "",
    val occurrences: List<ImportedOccurrenceModel> = emptyList(),
    val selectedOccurrence: ImportedOccurrenceModel? = null,
    val statusNotice: String? = null,
) {
    val sourcesById: Map<String, CalendarSourceModel>
        get() = sources.associateBy { it.id }
}
