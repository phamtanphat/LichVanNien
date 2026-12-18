package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.events.ChecklistDataSource
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.domain.events.RecurringEditContract
import app.lichvannien.domain.events.SeriesEditScope
import app.lichvannien.domain.share.EventShareCodec
import app.lichvannien.domain.share.EventSharePayload
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventViewViewModel(
    private val eventRepository: EventDataSource,
    private val checklistRepository: ChecklistDataSource,
    private val categoryRepository: EventCategoryDataSource,
    private val recurringEditService: RecurringEditContract,
    private val shareSheet: PlatformShareSheet,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventViewUiState())
    val uiState: StateFlow<EventViewUiState> = _uiState.asStateFlow()

    fun loadEvent(eventId: String, occurrenceIso: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, notFound = false, isDeleted = false) }
            val draft = eventRepository.getEventDraft(eventId)
            if (draft == null) {
                _uiState.value = EventViewUiState(
                    isLoading = false,
                    eventId = eventId,
                    notFound = true,
                )
                return@launch
            }
            val today = todayProvider()
            val occDate = occurrenceIso?.let(IsoDate::parseIsoOrNull) ?: draft.date
            val categories = categoryRepository.listCategories().associateBy { it.id }
            val checklist = checklistRepository.listForEvent(eventId)
            val lunar = LunarCalendar.solarToLunar(occDate)

            _uiState.value = EventViewUiState(
                isLoading = false,
                eventId = eventId,
                title = draft.title,
                location = draft.location,
                notes = draft.notes,
                occurrenceDate = occDate,
                lunarDate = lunar,
                daysDelta = occDate.jdn - today.jdn,
                isLunar = draft.isLunar,
                lunarDay = draft.lunarDay ?: lunar.day,
                lunarMonth = draft.lunarMonth ?: lunar.month,
                lunarLeap = draft.lunarLeap,
                repeatRule = draft.repeatRule,
                reminderMinutesBefore = draft.reminderMinutesBefore,
                isCountdownPinned = draft.pinCountdown,
                category = draft.categoryId?.let(categories::get),
                checklist = checklist,
            )
        }
    }

    fun onToggleChecklistItem(itemId: String) {
        val currentState = _uiState.value
        val occIso = currentState.occurrenceIso
        _uiState.update { state ->
            state.copy(
                checklist = state.checklist.map { item ->
                    if (item.id == itemId) {
                        val nextDone = if (item.doneFor == occIso) null else occIso
                        item.copy(doneFor = nextDone)
                    } else {
                        item
                    }
                },
            )
        }
        viewModelScope.launch {
            checklistRepository.toggleDone(itemId, occIso)
        }
    }

    fun onToggleCountdownPin() {
        val id = _uiState.value.eventId
        if (id.isBlank()) return
        viewModelScope.launch {
            val nextPinned = eventRepository.toggleCountdownPin(id)
            _uiState.update { it.copy(isCountdownPinned = nextPinned) }
        }
    }

    fun onShareEvent() {
        val state = _uiState.value
        if (state.title.isBlank()) return
        val payload = EventSharePayload(
            title = state.title,
            dateIso = state.occurrenceIso,
            isLunar = state.isLunar,
            lunarDay = state.lunarDay,
            lunarMonth = state.lunarMonth,
            lunarLeap = state.lunarLeap,
            repeatRule = state.repeatRule.name,
            location = state.location,
            notes = state.notes,
        )
        val summary = EventShareCodec.formatHumanSummary(payload)
        shareSheet.shareText(subject = state.title, text = summary)
        _uiState.update { it.copy(statusMessage = "Đã mở bảng chia sẻ sự kiện.") }
    }

    fun onRequestDelete() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun onDismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun onConfirmDelete(scope: SeriesEditScope) {
        val state = _uiState.value
        _uiState.update { it.copy(showDeleteDialog = false) }
        viewModelScope.launch {
            recurringEditService.deleteOccurrence(
                eventId = state.eventId,
                occurrenceDate = state.occurrenceDate,
                scope = scope,
            )
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun onDismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
