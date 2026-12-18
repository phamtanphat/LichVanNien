package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.domain.reminder.NotificationSchedulerContract
import app.lichvannien.domain.reminder.ReminderPlanner
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventsViewModel(
    private val eventRepository: EventDataSource,
    private val todoRepository: TodoDataSource,
    private val categoryRepository: EventCategoryDataSource,
    private val notificationScheduler: NotificationSchedulerContract,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
    @OptIn(ExperimentalTime::class)
    private val nowMillisProvider: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventsUiState(today = todayProvider()))
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            val today = todayProvider()
            val categories = categoryRepository.listCategories().associateBy { it.id }
            val upcoming = eventRepository.listUpcomingEvents(today)
            val todos = todoRepository.listTodos(today)
            val planned = ReminderPlanner.planTopQueue(
                events = upcoming,
                todos = todos,
                nowEpochMillis = nowMillisProvider(),
            )
            notificationScheduler.syncScheduledReminders(planned)

            _uiState.update { prev ->
                prev.copy(
                    today = today,
                    upcomingEvents = upcoming,
                    countdownEvents = upcoming.filter { it.isCountdownPinned },
                    todos = todos,
                    categoriesById = categories,
                    hasNotificationPermission = notificationScheduler.hasNotificationPermission(),
                    scheduledReminderCount = planned.size,
                )
            }
        }
    }

    fun onSelectSegment(segment: EventsTabSegment) {
        _uiState.update { it.copy(selectedSegment = segment) }
    }

    fun onQuickTodoDraftChanged(draft: String) {
        _uiState.update { it.copy(quickTodoDraft = draft.take(MAX_TODO_TITLE_LEN)) }
    }

    fun onSubmitQuickTodo() {
        val draft = _uiState.value.quickTodoDraft.trim()
        if (draft.isEmpty()) return
        viewModelScope.launch {
            val today = todayProvider()
            todoRepository.addQuickTodo(title = draft, date = today)
            _uiState.update { it.copy(quickTodoDraft = "") }
            refreshAll()
        }
    }

    fun onToggleTodo(todoId: String) {
        viewModelScope.launch {
            todoRepository.toggleTodoDone(todoId = todoId, referenceDate = todayProvider())
            refreshAll()
        }
    }

    fun onDeleteTodo(todoId: String) {
        viewModelScope.launch {
            todoRepository.deleteTodo(todoId)
            refreshAll()
        }
    }

    fun onToggleCountdown(eventId: String) {
        viewModelScope.launch {
            eventRepository.toggleCountdownPin(eventId)
            refreshAll()
        }
    }

    fun onRequestUpcomingScreen(featureLabel: String) {
        _uiState.update {
            it.copy(statusNotice = "Màn hình '$featureLabel' sẽ ra mắt ở phase kế tiếp.")
        }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    companion object {
        private const val MAX_TODO_TITLE_LEN = 140
    }
}
