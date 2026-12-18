package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem

enum class EventsTabSegment(val labelVi: String) {
    UPCOMING("Sắp tới"),
    TODOS("Việc cần làm"),
    COUNTDOWNS("Đếm ngược"),
}

data class EventsUiState(
    val today: IsoDate = IsoDate(2026, 1, 1),
    val selectedSegment: EventsTabSegment = EventsTabSegment.UPCOMING,
    val upcomingEvents: List<UpcomingEventItem> = emptyList(),
    val countdownEvents: List<UpcomingEventItem> = emptyList(),
    val todos: List<TodoItemModel> = emptyList(),
    val categoriesById: Map<String, EventCategoryModel> = emptyMap(),
    val quickTodoDraft: String = "",
    val hasNotificationPermission: Boolean = true,
    val scheduledReminderCount: Int = 0,
    val statusNotice: String? = null,
) {
    val completedTodoCount: Int
        get() = todos.count { it.isDone }

    val showPermissionBanner: Boolean
        get() = !hasNotificationPermission &&
            (upcomingEvents.any { it.reminderMinutesBefore != null } || todos.any { it.reminderMinutesBefore != null })
}
