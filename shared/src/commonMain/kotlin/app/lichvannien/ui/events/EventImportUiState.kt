package app.lichvannien.ui.events

import app.lichvannien.domain.ics.ImportTargetMode
import app.lichvannien.domain.ics.ParsedIcsEvent

enum class EventImportTab(val labelVi: String) {
    PASTE_TEXT("Dán nội dung .ics"),
    URL_FEED("Dán URL"),
    SAMPLE_FILE("Mẫu nhanh"),
}

data class EventImportUiState(
    val selectedTab: EventImportTab = EventImportTab.PASTE_TEXT,
    val rawIcsInput: String = "",
    val feedUrlInput: String = "",
    val sourceName: String = "",
    val targetMode: ImportTargetMode = ImportTargetMode.PERSONAL_EVENTS,
    val parsedEvents: List<ParsedIcsEvent> = emptyList(),
    val selectedKeys: Set<String> = emptySet(),
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val isImporting: Boolean = false,
) {
    val selectedCount: Int
        get() = selectedKeys.size

    val allSelected: Boolean
        get() = parsedEvents.isNotEmpty() && selectedKeys.size == parsedEvents.size

    companion object {
        fun eventKey(event: ParsedIcsEvent): String = "${event.uid}|${event.recurrenceId}|${event.startDate.jdn}"
    }
}
