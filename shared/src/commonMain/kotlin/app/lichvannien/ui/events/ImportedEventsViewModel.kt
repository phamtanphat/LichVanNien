package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.ImportedOccurrenceModel
import app.lichvannien.data.events.EventDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class ImportedEventsViewModel(
    private val sourceRepository: CalendarSourceDataSource,
    private val eventRepository: EventDataSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportedEventsUiState())
    val uiState: StateFlow<ImportedEventsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val activeSources = runCatching { sourceRepository.listSources().filter { it.enabled } }
                .getOrDefault(emptyList())
            val state = _uiState.value
            val validSelectedId = state.selectedSourceId?.takeIf { id -> activeSources.any { it.id == id } }
            val items = runCatching {
                sourceRepository.queryImportedOccurrences(
                    sourceId = validSelectedId,
                    query = state.searchQuery,
                )
            }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    sources = activeSources,
                    selectedSourceId = validSelectedId,
                    occurrences = items,
                )
            }
        }
    }

    fun onSelectSource(sourceId: String?) {
        _uiState.update { it.copy(selectedSourceId = sourceId, statusNotice = null) }
        refresh()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refresh()
    }

    fun onInspectOccurrence(occurrence: ImportedOccurrenceModel?) {
        _uiState.update { it.copy(selectedOccurrence = occurrence) }
    }

    @OptIn(ExperimentalTime::class)
    fun onCloneToPersonalEvent(occurrence: ImportedOccurrenceModel) {
        viewModelScope.launch {
            val date = occurrence.startCivilDate?.let(IsoDate::parseIsoOrNull) ?: IsoDate.todayInVietnam()
            val now = Clock.System.now().toEpochMilliseconds()
            val id = "cloned_${now}_${Random.nextInt(1000, 9999)}"
            eventRepository.insertQuickEvent(
                id = id,
                title = occurrence.title,
                date = date,
                isLunar = false,
                repeatRule = "NONE",
                categoryId = "cong-viec",
                reminderMinutesBefore = occurrence.reminderMinutes ?: 60,
                pinCountdown = false,
            )
            _uiState.update {
                it.copy(
                    selectedOccurrence = null,
                    statusNotice = "Đã sao chép \"${occurrence.title}\" vào Sự kiện cá nhân.",
                )
            }
        }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }
}
