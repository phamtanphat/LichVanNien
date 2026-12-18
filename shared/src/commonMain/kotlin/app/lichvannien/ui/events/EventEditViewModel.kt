package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.events.ChecklistDataSource
import app.lichvannien.data.events.ChecklistDraftItem
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.PlanTemplateDataSource
import app.lichvannien.data.events.PlanTemplateEntry
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.events.RecurringEditContract
import app.lichvannien.domain.events.RepeatRule
import app.lichvannien.domain.events.SeriesEditScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventEditViewModel(
    private val eventRepository: EventDataSource,
    private val recurringEditService: RecurringEditContract,
    private val checklistRepository: ChecklistDataSource,
    private val categoryRepository: EventCategoryDataSource,
    private val templateRepository: PlanTemplateDataSource,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState(todayProvider()))
    val uiState: StateFlow<EventEditUiState> = _uiState.asStateFlow()

    fun loadForSession(eventId: String?, occurrenceIso: String?) {
        viewModelScope.launch {
            val today = todayProvider()
            val categories = categoryRepository.listCategories()
            val templates = templateRepository.getAllTemplates()
            val occDate = occurrenceIso?.let(IsoDate::parseIsoOrNull) ?: today

            if (eventId.isNullOrBlank()) {
                val lunar = LunarCalendar.solarToLunar(occDate)
                _uiState.value = EventEditUiState(
                    editingEventId = null,
                    occurrenceDate = occDate,
                    selectedDate = occDate,
                    lunarDay = lunar.day,
                    lunarMonth = lunar.month,
                    lunarYear = lunar.year,
                    includeLeapMonth = lunar.isLeap,
                    weeklyDaysMask = 1 shl (occDate.dayOfWeek - 1),
                    categories = categories,
                    templates = templates,
                )
            } else {
                val existing = eventRepository.getEventDraft(eventId)
                val checklist = checklistRepository.listForEvent(eventId).map {
                    ChecklistDraftItem(text = it.text, offsetDays = it.offsetDays, prayerId = it.prayerId)
                }
                if (existing != null) {
                    val lunar = LunarCalendar.solarToLunar(existing.date)
                    _uiState.value = EventEditUiState(
                        editingEventId = existing.id,
                        occurrenceDate = occDate,
                        title = existing.title,
                        location = existing.location.orEmpty(),
                        notes = existing.notes.orEmpty(),
                        isLunar = existing.isLunar,
                        selectedDate = existing.date,
                        lunarDay = existing.lunarDay ?: lunar.day,
                        lunarMonth = existing.lunarMonth ?: lunar.month,
                        lunarYear = lunar.year,
                        includeLeapMonth = existing.lunarLeap,
                        repeatRule = existing.repeatRule,
                        weeklyDaysMask = existing.repeatDaysMask ?: (1 shl (existing.date.dayOfWeek - 1)),
                        categoryId = existing.categoryId ?: "gia-dinh",
                        reminderMinutesBefore = existing.reminderMinutesBefore,
                        pinCountdown = existing.pinCountdown,
                        checklistItems = checklist,
                        categories = categories,
                        templates = templates,
                        isRecurringOriginal = existing.repeatRule != RepeatRule.NONE,
                    )
                }
            }
        }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value.take(MAX_TITLE_LEN), validationError = null) }
    }

    fun onLocationChanged(value: String) {
        _uiState.update { it.copy(location = value.take(MAX_LOCATION_LEN)) }
    }

    fun onNotesChanged(value: String) {
        _uiState.update { it.copy(notes = value.take(MAX_NOTES_LEN)) }
    }

    fun onToggleLunarMode(isLunar: Boolean) {
        _uiState.update { state ->
            val lunar = LunarCalendar.solarToLunar(state.resolvedSolarDate)
            val nextRepeat = if (isLunar && state.repeatRule == RepeatRule.YEARLY) {
                RepeatRule.LUNAR_YEARLY
            } else if (!isLunar && state.repeatRule == RepeatRule.LUNAR_YEARLY) {
                RepeatRule.YEARLY
            } else {
                state.repeatRule
            }
            state.copy(
                isLunar = isLunar,
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                lunarYear = lunar.year,
                repeatRule = nextRepeat,
            )
        }
    }

    fun onStepDay(delta: Int) {
        _uiState.update { state ->
            if (state.isLunar) {
                val nextDay = ((state.lunarDay - 1 + delta + 30) % 30) + 1
                state.copy(lunarDay = nextDay)
            } else {
                val next = state.selectedDate.plusDays(delta).coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
                state.copy(selectedDate = next)
            }
        }
    }

    fun onStepMonth(delta: Int) {
        _uiState.update { state ->
            if (state.isLunar) {
                val nextMonth = ((state.lunarMonth - 1 + delta + 12) % 12) + 1
                state.copy(lunarMonth = nextMonth)
            } else {
                val total = (state.selectedDate.year * 12 + (state.selectedDate.month - 1)) + delta
                val yr = (total / 12).coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
                val mo = ((total % 12) + 12) % 12 + 1
                val d = state.selectedDate.day.coerceAtMost(IsoDate.daysInMonth(yr, mo))
                state.copy(selectedDate = IsoDate(yr, mo, d))
            }
        }
    }

    fun onStepYear(delta: Int) {
        _uiState.update { state ->
            if (state.isLunar) {
                state.copy(lunarYear = (state.lunarYear + delta).coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR))
            } else {
                val yr = (state.selectedDate.year + delta).coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
                val d = state.selectedDate.day.coerceAtMost(IsoDate.daysInMonth(yr, state.selectedDate.month))
                state.copy(selectedDate = IsoDate(yr, state.selectedDate.month, d))
            }
        }
    }

    fun onToggleLeapMonth(include: Boolean) {
        _uiState.update { it.copy(includeLeapMonth = include) }
    }

    fun onSelectRepeatRule(rule: RepeatRule) {
        _uiState.update { state ->
            val lunarFlag = if (rule == RepeatRule.LUNAR_YEARLY) true else state.isLunar
            state.copy(repeatRule = rule, isLunar = lunarFlag)
        }
    }

    fun onToggleWeekdayBit(dayOfWeek: Int) {
        val bit = 1 shl (dayOfWeek - 1)
        _uiState.update { state ->
            val toggled = state.weeklyDaysMask xor bit
            val safeMask = if (toggled == 0) bit else toggled
            state.copy(weeklyDaysMask = safeMask)
        }
    }

    fun onSelectCategory(categoryId: String) {
        _uiState.update { it.copy(categoryId = categoryId) }
    }

    fun onSelectReminder(minutesBefore: Int?) {
        _uiState.update { it.copy(reminderMinutesBefore = minutesBefore) }
    }

    fun onTogglePinCountdown(pin: Boolean) {
        _uiState.update { it.copy(pinCountdown = pin) }
    }

    fun onApplyTemplate(template: PlanTemplateEntry) {
        _uiState.update { state ->
            val defaultRepeat = RepeatRule.fromStored(template.event.repeat)
            val useLunar = defaultRepeat == RepeatRule.LUNAR_YEARLY || state.isLunar
            val firstReminder = template.event.reminders.maxOrNull() ?: state.reminderMinutesBefore
            state.copy(
                selectedTemplateSlug = template.slug,
                title = if (state.title.isBlank()) template.nameVi else state.title,
                isLunar = useLunar,
                repeatRule = if (template.event.repeat != null) defaultRepeat else state.repeatRule,
                categoryId = template.event.category ?: state.categoryId,
                reminderMinutesBefore = firstReminder,
                checklistItems = template.tasks.map { task ->
                    ChecklistDraftItem(
                        text = task.textVi,
                        offsetDays = task.daysBefore,
                        prayerId = task.prayer,
                    )
                },
            )
        }
    }

    fun onClearTemplate() {
        _uiState.update { it.copy(selectedTemplateSlug = null, checklistItems = emptyList()) }
    }

    fun onRequestSave() {
        val state = _uiState.value
        if (state.title.trim().isEmpty()) {
            _uiState.update { it.copy(validationError = "Vui lòng nhập tên sự kiện.") }
            return
        }
        if (state.isEditing && state.isRecurringOriginal) {
            _uiState.update { it.copy(showSeriesScopeDialog = true) }
        } else {
            persistWithScope(SeriesEditScope.ALL_IN_SERIES)
        }
    }

    fun onDismissSeriesDialog() {
        _uiState.update { it.copy(showSeriesScopeDialog = false) }
    }

    fun onConfirmSeriesScope(scope: SeriesEditScope) {
        _uiState.update { it.copy(showSeriesScopeDialog = false) }
        persistWithScope(scope)
    }

    fun consumeSavedEvent() {
        _uiState.update { it.copy(savedEventId = null) }
    }

    private fun persistWithScope(scope: SeriesEditScope) {
        val state = _uiState.value
        val draft = EventDraft(
            id = state.editingEventId,
            title = state.title.trim(),
            location = state.location.trim().takeIf { it.isNotEmpty() },
            notes = state.notes.trim().takeIf { it.isNotEmpty() },
            date = state.resolvedSolarDate,
            isAllDay = true,
            isLunar = state.isLunar,
            lunarDay = if (state.isLunar) state.lunarDay else null,
            lunarMonth = if (state.isLunar) state.lunarMonth else null,
            lunarLeap = state.isLunar && state.includeLeapMonth,
            repeatRule = state.repeatRule,
            repeatDaysMask = if (state.repeatRule == RepeatRule.WEEKLY) state.weeklyDaysMask else null,
            reminderMinutesBefore = state.reminderMinutesBefore,
            categoryId = state.categoryId,
            pinCountdown = state.pinCountdown,
            checklistItems = state.checklistItems,
        )
        viewModelScope.launch {
            val savedId = if (state.editingEventId == null) {
                recurringEditService.saveNewEvent(draft)
            } else {
                recurringEditService.saveEditedEvent(
                    existingEventId = state.editingEventId,
                    occurrenceDate = state.occurrenceDate,
                    updated = draft,
                    scope = scope,
                )
            }
            _uiState.update { it.copy(savedEventId = savedId) }
        }
    }

    private fun createInitialState(today: IsoDate): EventEditUiState {
        val lunar = LunarCalendar.solarToLunar(today)
        return EventEditUiState(
            occurrenceDate = today,
            selectedDate = today,
            lunarDay = lunar.day,
            lunarMonth = lunar.month,
            lunarYear = lunar.year,
            includeLeapMonth = lunar.isLeap,
        )
    }

    companion object {
        private const val MAX_TITLE_LEN = 120
        private const val MAX_LOCATION_LEN = 120
        private const val MAX_NOTES_LEN = 500
    }
}
