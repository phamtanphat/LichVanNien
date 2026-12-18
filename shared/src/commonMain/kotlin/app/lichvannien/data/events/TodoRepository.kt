package app.lichvannien.data.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.db.DayUserItemsRepository
import app.lichvannien.db.LichVanNienDb
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class TodoItemModel(
    val id: String,
    val title: String,
    val notes: String?,
    val dateKey: String,
    val dueUtcMillis: Long,
    val reminderMinutesBefore: Int?,
    val isDone: Boolean,
)

interface TodoDataSource {
    suspend fun listTodos(referenceDate: IsoDate): List<TodoItemModel>
    suspend fun addQuickTodo(title: String, date: IsoDate, reminderMinutesBefore: Int? = null): TodoItemModel
    suspend fun toggleTodoDone(todoId: String, referenceDate: IsoDate)
    suspend fun deleteTodo(todoId: String)
}

class TodoRepository(
    private val db: LichVanNienDb,
) : TodoDataSource {

    override suspend fun listTodos(referenceDate: IsoDate): List<TodoItemModel> {
        val fallbackKey = referenceDate.formatIso()
        return db.dayNoteAndTodoQueries.allActiveTodos().executeAsList().map { row ->
            val key = row.all_day_date ?: fallbackKey
            TodoItemModel(
                id = row.id,
                title = row.title,
                notes = row.notes,
                dateKey = key,
                dueUtcMillis = row.due_utc,
                reminderMinutesBefore = row.reminder_min?.toInt(),
                isDone = !row.done_for.isNullOrBlank(),
            )
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun addQuickTodo(
        title: String,
        date: IsoDate,
        reminderMinutesBefore: Int?,
    ): TodoItemModel {
        val cleanTitle = title.trim()
        val now = Clock.System.now().toEpochMilliseconds()
        val id = generateTodoUuid(now)
        val dateKey = date.formatIso()
        val dueUtc = DayUserItemsRepository.startOfDayUtcMillis(date) + DEFAULT_TODO_DUE_OFFSET_MS

        db.dayNoteAndTodoQueries.insertTodo(
            id = id,
            title = cleanTitle,
            notes = null,
            is_all_day = 1L,
            due_utc = dueUtc,
            all_day_date = dateKey,
            is_lunar = 0L,
            lunar_day = null,
            lunar_month = null,
            lunar_leap = 0L,
            repeat_rule = "NONE",
            repeat_days = null,
            repeat_until_days = null,
            reminder_min = reminderMinutesBefore?.toLong(),
            category_id = null,
            done_for = null,
            updated_at = now,
            deleted = 0L,
            excluded_occurrences = null,
        )

        return TodoItemModel(
            id = id,
            title = cleanTitle,
            notes = null,
            dateKey = dateKey,
            dueUtcMillis = dueUtc,
            reminderMinutesBefore = reminderMinutesBefore,
            isDone = false,
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun toggleTodoDone(todoId: String, referenceDate: IsoDate) {
        val existing = db.dayNoteAndTodoQueries.todoById(todoId).executeAsOneOrNull() ?: return
        val now = Clock.System.now().toEpochMilliseconds()
        val targetKey = existing.all_day_date ?: referenceDate.formatIso()
        val nextDoneFor = if (existing.done_for.isNullOrBlank()) targetKey else null
        db.dayNoteAndTodoQueries.updateTodoDoneFor(
            doneFor = nextDoneFor,
            updatedAt = now,
            id = todoId,
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun deleteTodo(todoId: String) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.dayNoteAndTodoQueries.softDeleteTodo(
            updatedAt = now,
            id = todoId,
        )
    }

    private fun generateTodoUuid(nowMillis: Long): String {
        val hi = nowMillis.toString(16).padStart(12, '0').takeLast(12)
        val randA = Random.nextInt(0x1000, 0xFFFF).toString(16)
        val randB = Random.nextInt(0x1000, 0xFFFF).toString(16)
        val randC = Random.nextLong(0x100000000000L, 0xFFFFFFFFFFFFL).toString(16)
        return "${hi.take(8)}-${hi.takeLast(4)}-4${randA.drop(1)}-a${randB.drop(1)}-$randC"
    }

    companion object {
        private const val DEFAULT_TODO_DUE_OFFSET_MS = 8L * 3600_000L
    }
}
