package app.lichvannien.domain.search

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteModel
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.data.staticdata.HolidayEntry
import app.lichvannien.domain.events.EventDraft
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GlobalSearchTest {

    private val refDate = IsoDate(2026, 4, 15)

    private fun buildSearch(): GlobalSearch {
        val fakeEvents = object : EventDataSource {
            override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> =
                listOf(
                    UpcomingEventItem(
                        id = "ev-1",
                        title = "Giỗ tổ Hùng Vương gia đình",
                        location = "Phú Thọ",
                        notes = "Chuẩn bị lễ vật",
                        occurrenceDate = IsoDate(2026, 4, 26),
                        lunarDate = LunarCalendar.solarToLunar(IsoDate(2026, 4, 26)),
                        daysRemaining = 11,
                        isLunar = true,
                        isAllDay = true,
                        repeatRule = "YEARLY",
                        categoryId = "gia-dinh",
                        reminderMinutesBefore = 60,
                        isCountdownPinned = false,
                        triggerStartUtcMillis = 0L,
                    ),
                )

            override suspend fun getEventDraft(eventId: String): EventDraft? = null
            override suspend fun toggleCountdownPin(eventId: String): Boolean = false
            override suspend fun insertQuickEvent(
                id: String,
                title: String,
                date: IsoDate,
                isLunar: Boolean,
                repeatRule: String,
                categoryId: String?,
                reminderMinutesBefore: Int?,
                pinCountdown: Boolean,
            ) = Unit
        }

        val fakeTodos = object : TodoDataSource {
            override suspend fun listTodos(referenceDate: IsoDate): List<TodoItemModel> = listOf(
                TodoItemModel(
                    id = "td-1",
                    title = "Mua hoa cúng Rằm",
                    notes = null,
                    dateKey = "2026-04-15",
                    dueUtcMillis = 0L,
                    reminderMinutesBefore = null,
                    isDone = false,
                ),
            )

            override suspend fun addQuickTodo(title: String, date: IsoDate, reminderMinutesBefore: Int?): TodoItemModel =
                error("unused")

            override suspend fun toggleTodoDone(todoId: String, referenceDate: IsoDate) = Unit
            override suspend fun deleteTodo(todoId: String) = Unit
        }

        val fakeNotes = object : DayNoteDataSource {
            override suspend fun listDailyNotes(): List<DayNoteModel> = listOf(
                DayNoteModel(
                    id = "n-1",
                    dateKey = "2026-04-15",
                    date = refDate,
                    lunarDate = LunarCalendar.solarToLunar(refDate),
                    content = "Ghi chú chuẩn bị lễ Trung Thu cho bé",
                    formatJson = null,
                    updatedAt = 100L,
                ),
            )

            override suspend fun getNoteByDate(date: IsoDate): DayNoteModel? = null
            override suspend fun upsertDayNote(date: IsoDate, content: String, formatJson: String?): DayNoteModel =
                error("unused")

            override suspend fun softDeleteDayNote(date: IsoDate) = Unit
        }

        val fakeMemories = object : MemoryDataSource {
            override suspend fun listMemories(): List<MemoryEntry> = listOf(
                MemoryEntry(
                    id = "m-1",
                    dateKey = "memory:2026-04-15:ky-uc:m-1",
                    date = refDate,
                    lunarDate = LunarCalendar.solarToLunar(refDate),
                    tag = MemoryTag.KY_UC,
                    content = "Đêm Trung Thu rước đèn cùng cả nhà",
                    updatedAt = 200L,
                ),
            )

            override suspend fun getMemoryById(id: String): MemoryEntry? = null
            override suspend fun saveMemory(id: String?, date: IsoDate, tag: MemoryTag, content: String): MemoryEntry =
                error("unused")

            override suspend fun deleteMemory(id: String) = Unit
        }

        val holidays = listOf(
            HolidayEntry(
                id = 1,
                day = 15,
                month = 8,
                isLunar = true,
                isHoliday = false,
                name = "Tết Trung Thu",
                nameEn = "Mid-Autumn Festival",
            ),
        )

        return GlobalSearch(
            eventRepository = fakeEvents,
            todoRepository = fakeTodos,
            dayNoteRepository = fakeNotes,
            memoryRepository = fakeMemories,
            holidayProvider = { holidays },
        )
    }

    @Test
    fun searchesAccentedAndUnaccentedAcrossAllSources() = runTest {
        val search = buildSearch()

        val result = search.search("trung thu", refDate)
        assertEquals(1, result.holidays.size)
        assertEquals(1, result.dailyNotes.size)
        assertEquals(1, result.memories.size)
        assertTrue(result.tools.any { it.id == "holidays" })
    }

    @Test
    fun searchesDateExpressionAndEvents() = runTest {
        val search = buildSearch()

        val dateResult = search.search("15/8 am", refDate)
        assertNotNull(dateResult.dateJump)
        assertEquals(IsoDate(2026, 9, 25), dateResult.dateJump?.solarDate)

        val eventResult = search.search("gio to hung vuong", refDate)
        assertEquals(1, eventResult.events.size)

        val todoResult = search.search("mua hoa cung ram", refDate)
        assertEquals(1, todoResult.todos.size)
    }
}
