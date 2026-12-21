package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.ics.CalendarImportService
import app.lichvannien.domain.ics.IcsParser
import app.lichvannien.domain.ics.ImportTargetMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventImportViewModel(
    private val importService: CalendarImportService,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventImportUiState())
    val uiState: StateFlow<EventImportUiState> = _uiState.asStateFlow()

    fun onSelectTab(tab: EventImportTab) {
        _uiState.update { it.copy(selectedTab = tab, errorMessage = null, statusMessage = null) }
    }

    fun onRawIcsChanged(text: String) {
        _uiState.update { it.copy(rawIcsInput = text, errorMessage = null, statusMessage = null) }
    }

    fun onFeedUrlChanged(url: String) {
        _uiState.update { it.copy(feedUrlInput = url, errorMessage = null, statusMessage = null) }
    }

    fun onSourceNameChanged(name: String) {
        _uiState.update { it.copy(sourceName = name) }
    }

    fun onSelectTargetMode(mode: ImportTargetMode) {
        _uiState.update { it.copy(targetMode = mode) }
    }

    fun onLoadSampleIcs() {
        onRawIcsChanged(SAMPLE_ICS)
        onParseRawInput()
    }

    fun onValidateFeedUrl() {
        val (normalized, error) = IcsParser.validateAndNormalizeFeedUrl(_uiState.value.feedUrlInput)
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error.messageVi) }
        } else if (normalized != null) {
            _uiState.update {
                it.copy(
                    feedUrlInput = normalized,
                    errorMessage = null,
                    statusMessage = "Đường dẫn hợp lệ ($normalized). Bạn có thể dán nội dung .ics hoặc lưu làm nguồn lịch ngoài ở mục Nguồn lịch.",
                )
            }
        }
    }

    fun onParseRawInput(existingUids: Set<String> = emptySet()) {
        val content = _uiState.value.rawIcsInput
        val result = importService.previewIcsText(
            rawContent = content,
            referenceDate = todayProvider(),
            existingUids = existingUids,
        )
        if (result.error != null) {
            _uiState.update {
                it.copy(
                    parsedEvents = emptyList(),
                    selectedKeys = emptySet(),
                    errorMessage = result.error.messageVi,
                    statusMessage = null,
                )
            }
            return
        }
        val keys = result.events
            .filterNot { it.isDuplicateUid }
            .map(EventImportUiState::eventKey)
            .toSet()
        _uiState.update { state ->
            state.copy(
                sourceName = state.sourceName.ifBlank { result.calendarName.orEmpty() },
                parsedEvents = result.events,
                selectedKeys = keys,
                errorMessage = if (result.events.isEmpty()) "Không tìm thấy sự kiện VEVENT nào trong nội dung." else null,
                statusMessage = null,
            )
        }
    }

    fun onToggleEventSelection(key: String) {
        _uiState.update { state ->
            val next = if (key in state.selectedKeys) state.selectedKeys - key else state.selectedKeys + key
            state.copy(selectedKeys = next)
        }
    }

    fun onToggleSelectAll() {
        _uiState.update { state ->
            val next = if (state.allSelected) {
                emptySet()
            } else {
                state.parsedEvents.map(EventImportUiState::eventKey).toSet()
            }
            state.copy(selectedKeys = next)
        }
    }

    fun onCommitImport(onSuccess: (Int) -> Unit = {}) {
        val state = _uiState.value
        val chosen = state.parsedEvents.filter { EventImportUiState.eventKey(it) in state.selectedKeys }
        if (chosen.isEmpty() || state.isImporting) return

        _uiState.update { it.copy(isImporting = true, errorMessage = null) }
        viewModelScope.launch {
            val summary = runCatching {
                importService.commitImport(
                    events = chosen,
                    targetMode = state.targetMode,
                    sourceName = state.sourceName.ifBlank { "Lịch .ics đã nhập" },
                    rawContent = state.rawIcsInput.takeIf { it.isNotBlank() },
                )
            }.getOrNull()

            if (summary != null) {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        statusMessage = "Đã nhập thành công ${summary.importedCount} sự kiện.",
                    )
                }
                onSuccess(summary.importedCount)
            } else {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        errorMessage = "Không thể lưu sự kiện. Vui lòng thử lại.",
                    )
                }
            }
        }
    }

    companion object {
        private val SAMPLE_ICS = """
            BEGIN:VCALENDAR
            VERSION:2.0
            X-WR-CALNAME:Lịch Công Việc Mẫu
            BEGIN:VEVENT
            UID:sample-hop-giao-ban-01
            DTSTART;VALUE=DATE:20260501
            SUMMARY:Họp giao ban đầu tháng
            LOCATION:Văn phòng Quận 1
            RRULE:FREQ=MONTHLY;COUNT=3
            END:VEVENT
            BEGIN:VEVENT
            UID:sample-sinh-nhat-team-02
            DTSTART;TZID=Asia/Ho_Chi_Minh:20260515T090000
            DTEND;TZID=Asia/Ho_Chi_Minh:20260515T103000
            SUMMARY:Tổng kết dự án Quý 2
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()
    }
}
