package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.EventCategoryRepository
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.reminder.NotificationSchedulerContract
import app.lichvannien.domain.reminder.PlannedReminder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakeEventSource : EventDataSource {
    val items = mutableListOf<UpcomingEventItem>()

    override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> =
        items.sortedBy { it.occurrenceDate.jdn }

    override suspend fun getEventDraft(eventId: String): EventDraft? = null

    override suspend fun toggleCountdownPin(eventId: String): Boolean {
        val idx = items.indexOfFirst { it.id == eventId }
        if (idx < 0) return false
        val next = !items[idx].isCountdownPinned
        items[idx] = items[idx].copy(isCountdownPinned = next)
        return next
    }

    override suspend fun insertQuickEvent(
        id: String,
        title: String,
        date: IsoDate,
        isLunar: Boolean,
        repeatRule: String,
        categoryId: String?,
        reminderMinutesBefore: Int?,
        pinCountdown: Boolean,
    ) {
        items += UpcomingEventItem(
            id = id,
            title = title,
            location = null,
            notes = null,
            occurrenceDate = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            daysRemaining = 5,
            isLunar = isLunar,
            isAllDay = true,
            repeatRule = repeatRule,
            categoryId = categoryId,
            reminderMinutesBefore = reminderMinutesBefore,
            isCountdownPinned = pinCountdown,
            triggerStartUtcMillis = 1_800_050_000_000L,
        )
    }
}

private class FakeTodoSource : TodoDataSource {
    private val items = mutableListOf<TodoItemModel>()
    private var seq = 1

    override suspend fun listTodos(referenceDate: IsoDate): List<TodoItemModel> = items.toList()

    override suspend fun addQuickTodo(
        title: String,
        date: IsoDate,
        reminderMinutesBefore: Int?,
    ): TodoItemModel {
        val model = TodoItemModel(
            id = "td-${seq++}",
            title = title,
            notes = null,
            dateKey = date.formatIso(),
            dueUtcMillis = 1_800_020_000_000L,
            reminderMinutesBefore = reminderMinutesBefore ?: 15,
            isDone = false,
        )
        items += model
        return model
    }

    override suspend fun toggleTodoDone(todoId: String, referenceDate: IsoDate) {
        val idx = items.indexOfFirst { it.id == todoId }
        if (idx >= 0) {
            items[idx] = items[idx].copy(isDone = !items[idx].isDone)
        }
    }

    override suspend fun deleteTodo(todoId: String) {
        items.removeAll { it.id == todoId }
    }
}

private class FakeCategorySource : EventCategoryDataSource {
    override suspend fun listCategories(): List<EventCategoryModel> =
        EventCategoryRepository.DEFAULT_CATEGORIES
}

private class FakeNotificationScheduler(
    private val permissionGranted: Boolean = false,
) : NotificationSchedulerContract {
    var syncedQueue: List<PlannedReminder> = emptyList()
    override fun hasNotificationPermission(): Boolean = permissionGranted
    override suspend fun syncScheduledReminders(reminders: List<PlannedReminder>) {
        syncedQueue = reminders
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class EventsViewModelTest {

    @Test
    fun segmentsQuickTodosCountdownPinsAndReminders_syncLive() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 12, 9)
            val eventSource = FakeEventSource().apply {
                insertQuickEvent(
                    id = "ev-1",
                    title = "Giỗ Ông Nội",
                    date = IsoDate(2026, 12, 23),
                    isLunar = true,
                    repeatRule = "LUNAR_YEARLY",
                    categoryId = "ngay-gio",
                    reminderMinutesBefore = 60,
                    pinCountdown = false,
                )
            }
            val todoSource = FakeTodoSource()
            val scheduler = FakeNotificationScheduler(permissionGranted = false)

            val vm = EventsViewModel(
                eventRepository = eventSource,
                todoRepository = todoSource,
                categoryRepository = FakeCategorySource(),
                notificationScheduler = scheduler,
                todayProvider = { today },
                nowMillisProvider = { 1_800_000_000_000L },
            )
            advanceUntilIdle()

            assertEquals(1, vm.uiState.value.upcomingEvents.size)
            assertTrue(vm.uiState.value.showPermissionBanner)
            assertEquals(1, scheduler.syncedQueue.size)

            // Pin countdown and switch to Countdowns segment
            vm.onToggleCountdown("ev-1")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.countdownEvents.size)
            vm.onSelectSegment(EventsTabSegment.COUNTDOWNS)
            assertEquals(EventsTabSegment.COUNTDOWNS, vm.uiState.value.selectedSegment)

            // Add, complete, and delete inline quick todo
            vm.onQuickTodoDraftChanged("Mua hoa tươi")
            vm.onSubmitQuickTodo()
            advanceUntilIdle()
            assertEquals("", vm.uiState.value.quickTodoDraft)
            assertEquals(1, vm.uiState.value.todos.size)
            assertEquals(2, scheduler.syncedQueue.size)

            val todoId = vm.uiState.value.todos.first().id
            vm.onToggleTodo(todoId)
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.completedTodoCount)
            // Completed todo is removed from pending reminder queue
            assertEquals(1, scheduler.syncedQueue.size)

            vm.onDeleteTodo(todoId)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.todos.isEmpty())

            // Upcoming screen notice shows & clears cleanly
            vm.onRequestUpcomingScreen("Tạo sự kiện")
            assertNotNull(vm.uiState.value.statusNotice)
            vm.onDismissNotice()
            assertNull(vm.uiState.value.statusNotice)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
