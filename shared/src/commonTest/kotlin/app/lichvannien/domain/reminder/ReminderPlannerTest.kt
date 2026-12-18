package app.lichvannien.domain.reminder

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReminderPlannerTest {

    @Test
    fun planTopQueue_capsAt64SortedByEarliestTriggerAndSkipsPastOrCompleted() {
        val now = 1_800_000_000_000L
        val baseDate = IsoDate(2026, 12, 23)
        val lunar = LunarCalendar.solarToLunar(baseDate)

        // 80 future events (unordered) + 1 past event
        val events = (1..80).reversed().map { idx ->
            UpcomingEventItem(
                id = "ev-$idx",
                title = "Event $idx",
                location = null,
                notes = null,
                occurrenceDate = baseDate,
                lunarDate = lunar,
                daysRemaining = 5,
                isLunar = idx % 2 == 0,
                isAllDay = false,
                repeatRule = "NONE",
                categoryId = "gia-dinh",
                reminderMinutesBefore = 30,
                isCountdownPinned = false,
                triggerStartUtcMillis = now + (idx * 3_600_000L),
            )
        } + UpcomingEventItem(
            id = "ev-past",
            title = "Past Event",
            location = null,
            notes = null,
            occurrenceDate = baseDate,
            lunarDate = lunar,
            daysRemaining = 0,
            isLunar = false,
            isAllDay = false,
            repeatRule = "NONE",
            categoryId = null,
            reminderMinutesBefore = 60,
            isCountdownPinned = false,
            triggerStartUtcMillis = now + 600_000L, // minus 60m => in the past!
        )

        val todos = listOf(
            TodoItemModel(
                id = "td-done",
                title = "Already Done",
                notes = null,
                dateKey = "2026-12-23",
                dueUtcMillis = now + 7_200_000L,
                reminderMinutesBefore = 15,
                isDone = true,
            ),
            TodoItemModel(
                id = "td-soon",
                title = "Active Todo",
                notes = null,
                dateKey = "2026-12-23",
                dueUtcMillis = now + 900_000L,
                reminderMinutesBefore = 5,
                isDone = false,
            ),
        )

        val queue = ReminderPlanner.planTopQueue(
            events = events,
            todos = todos,
            nowEpochMillis = now,
        )

        assertEquals(ReminderPlanner.MAX_PENDING_NOTIFICATIONS, queue.size)
        assertEquals("td-soon", queue.first().sourceId)
        assertEquals(0, queue.first().slotIndex)
        assertEquals(63, queue.last().slotIndex)
        assertTrue(queue.none { it.sourceId == "ev-past" || it.sourceId == "td-done" })

        for (i in 1 until queue.size) {
            assertTrue(
                queue[i - 1].triggerEpochMillis <= queue[i].triggerEpochMillis,
                "Queue must be sorted ascending by triggerEpochMillis",
            )
        }
    }
}
