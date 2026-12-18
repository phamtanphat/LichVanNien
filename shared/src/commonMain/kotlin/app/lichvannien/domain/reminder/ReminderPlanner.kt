package app.lichvannien.domain.reminder

import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem

enum class ReminderSourceKind {
    EVENT,
    TODO,
}

data class PlannedReminder(
    val slotIndex: Int,
    val sourceKind: ReminderSourceKind,
    val sourceId: String,
    val title: String,
    val body: String,
    val triggerEpochMillis: Long,
)

/**
 * Rolling notification queue builder respecting iOS UNUserNotificationCenter's
 * 64-pending notification limit and deduplicating identical triggers.
 */
object ReminderPlanner {

    const val MAX_PENDING_NOTIFICATIONS = 64
    private const val MILLIS_PER_MINUTE = 60_000L

    fun planTopQueue(
        events: List<UpcomingEventItem>,
        todos: List<TodoItemModel>,
        nowEpochMillis: Long,
        maxCount: Int = MAX_PENDING_NOTIFICATIONS,
    ): List<PlannedReminder> {
        if (maxCount <= 0) return emptyList()
        val cap = maxCount.coerceAtMost(MAX_PENDING_NOTIFICATIONS)
        val seenKeys = HashSet<String>()

        val eventCandidates = events.mapNotNull { ev ->
            toEventCandidate(ev, nowEpochMillis, seenKeys)
        }
        val todoCandidates = todos.mapNotNull { todo ->
            toTodoCandidate(todo, nowEpochMillis, seenKeys)
        }

        return (eventCandidates + todoCandidates)
            .sortedWith(
                compareBy<RawCandidate> { it.triggerEpochMillis }
                    .thenBy { it.sourceKind.ordinal }
                    .thenBy { it.sourceId },
            )
            .take(cap)
            .mapIndexed { index, raw ->
                PlannedReminder(
                    slotIndex = index,
                    sourceKind = raw.sourceKind,
                    sourceId = raw.sourceId,
                    title = raw.title,
                    body = raw.body,
                    triggerEpochMillis = raw.triggerEpochMillis,
                )
            }
    }

    private fun toEventCandidate(
        ev: UpcomingEventItem,
        nowEpochMillis: Long,
        seenKeys: MutableSet<String>,
    ): RawCandidate? {
        val offsetMin = ev.reminderMinutesBefore ?: return null
        val trigger = ev.triggerStartUtcMillis - (offsetMin.toLong() * MILLIS_PER_MINUTE)
        if (trigger <= nowEpochMillis || !seenKeys.add("EV:${ev.id}:$trigger")) return null
        val dateText = ev.occurrenceDate.formatDisplayVi()
        val lunarSuffix = if (ev.isLunar) " (${ev.lunarDate.day}/${ev.lunarDate.month} Âm)" else ""
        return RawCandidate(
            sourceKind = ReminderSourceKind.EVENT,
            sourceId = ev.id,
            title = ev.title,
            body = "Sự kiện ngày $dateText$lunarSuffix",
            triggerEpochMillis = trigger,
        )
    }

    private fun toTodoCandidate(
        todo: TodoItemModel,
        nowEpochMillis: Long,
        seenKeys: MutableSet<String>,
    ): RawCandidate? {
        if (todo.isDone) return null
        val offsetMin = todo.reminderMinutesBefore ?: return null
        val trigger = todo.dueUtcMillis - (offsetMin.toLong() * MILLIS_PER_MINUTE)
        if (trigger <= nowEpochMillis || !seenKeys.add("TD:${todo.id}:$trigger")) return null
        return RawCandidate(
            sourceKind = ReminderSourceKind.TODO,
            sourceId = todo.id,
            title = todo.title,
            body = "Việc cần làm · ${todo.dateKey}",
            triggerEpochMillis = trigger,
        )
    }

    private data class RawCandidate(
        val sourceKind: ReminderSourceKind,
        val sourceId: String,
        val title: String,
        val body: String,
        val triggerEpochMillis: Long,
    )
}
