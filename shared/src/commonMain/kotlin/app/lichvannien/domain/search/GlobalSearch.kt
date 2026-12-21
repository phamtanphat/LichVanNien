package app.lichvannien.domain.search

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.ResolvedHolidayItem
import app.lichvannien.core.lunar.YearHolidays
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteModel
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.staticdata.HolidayEntry
import app.lichvannien.ui.tools.ToolEntry
import app.lichvannien.ui.tools.ToolRegistry
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

enum class SearchCategoryFilter(val labelVi: String) {
    ALL("Tất cả"),
    DATES_HOLIDAYS("Ngày & Lễ"),
    EVENTS("Sự kiện"),
    NOTES("Ghi chú"),
    TOOLS("Tiện ích"),
}

data class GlobalSearchResults(
    val query: String = "",
    val dateJump: DateJumpMatch? = null,
    val holidays: List<ResolvedHolidayItem> = emptyList(),
    val events: List<UpcomingEventItem> = emptyList(),
    val todos: List<TodoItemModel> = emptyList(),
    val dailyNotes: List<DayNoteModel> = emptyList(),
    val memories: List<MemoryEntry> = emptyList(),
    val tools: List<ToolEntry> = emptyList(),
) {
    val totalCount: Int
        get() = (if (dateJump != null) 1 else 0) +
            holidays.size +
            events.size +
            todos.size +
            dailyNotes.size +
            memories.size +
            tools.size

    val isEmpty: Boolean
        get() = totalCount == 0
}

/**
 * Parallel multi-source search aggregator across DateJump, 74 Holidays, Events, Todos,
 * Daily Notes, Memories, and App Tools.
 */
class GlobalSearch(
    private val eventRepository: EventDataSource,
    private val todoRepository: TodoDataSource,
    private val dayNoteRepository: DayNoteDataSource,
    private val memoryRepository: MemoryDataSource,
    private val holidayProvider: suspend () -> List<HolidayEntry>,
) {
    suspend fun search(
        rawQuery: String,
        referenceDate: IsoDate = IsoDate.todayInVietnam(),
    ): GlobalSearchResults {
        val clamped = VietnameseTextNormalizer.clampQuery(rawQuery).trim()
        if (clamped.isEmpty()) return GlobalSearchResults()
        val tokens = VietnameseTextNormalizer.tokenize(clamped)
        if (tokens.isEmpty()) return GlobalSearchResults(query = clamped)

        return coroutineScope {
            val dateJumpDeferred = async { DateQueryParser.parse(clamped, referenceDate) }
            val holidaysDeferred = async { searchHolidays(tokens, referenceDate) }
            val eventsDeferred = async { searchEvents(tokens, referenceDate) }
            val todosDeferred = async { searchTodos(tokens, referenceDate) }
            val notesDeferred = async { searchNotes(tokens) }
            val memoriesDeferred = async { searchMemories(tokens) }
            val toolsDeferred = async { ToolRegistry.filter(clamped).take(MAX_RESULTS_PER_GROUP) }

            GlobalSearchResults(
                query = clamped,
                dateJump = dateJumpDeferred.await(),
                holidays = holidaysDeferred.await(),
                events = eventsDeferred.await(),
                todos = todosDeferred.await(),
                dailyNotes = notesDeferred.await(),
                memories = memoriesDeferred.await(),
                tools = toolsDeferred.await(),
            )
        }
    }

    private suspend fun searchHolidays(
        tokens: List<String>,
        referenceDate: IsoDate,
    ): List<ResolvedHolidayItem> {
        val entries = runCatching { holidayProvider() }.getOrDefault(emptyList())
        if (entries.isEmpty()) return emptyList()
        val resolved = YearHolidays.resolveForGregorianYear(
            holidays = entries,
            gregorianYear = referenceDate.year,
            today = referenceDate,
        )
        return resolved.filter { item ->
            val haystack = "${item.holiday.name} ${item.holiday.nameEn.orEmpty()} ${item.solarDate.formatIso()}"
            VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
        }.take(MAX_RESULTS_PER_GROUP)
    }

    private suspend fun searchEvents(
        tokens: List<String>,
        referenceDate: IsoDate,
    ): List<UpcomingEventItem> =
        runCatching { eventRepository.listUpcomingEvents(referenceDate) }
            .getOrDefault(emptyList())
            .filter { item ->
                val haystack = "${item.title} ${item.location.orEmpty()} ${item.notes.orEmpty()}"
                VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
            }
            .take(MAX_RESULTS_PER_GROUP)

    private suspend fun searchTodos(
        tokens: List<String>,
        referenceDate: IsoDate,
    ): List<TodoItemModel> =
        runCatching { todoRepository.listTodos(referenceDate) }
            .getOrDefault(emptyList())
            .filter { item ->
                val haystack = "${item.title} ${item.notes.orEmpty()} ${item.dateKey}"
                VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
            }
            .take(MAX_RESULTS_PER_GROUP)

    private suspend fun searchNotes(tokens: List<String>): List<DayNoteModel> =
        runCatching { dayNoteRepository.listDailyNotes() }
            .getOrDefault(emptyList())
            .filter { note ->
                val haystack = "${note.content} ${note.dateKey}"
                VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
            }
            .take(MAX_RESULTS_PER_GROUP)

    private suspend fun searchMemories(tokens: List<String>): List<MemoryEntry> =
        runCatching { memoryRepository.listMemories() }
            .getOrDefault(emptyList())
            .filter { memory ->
                val haystack = "${memory.content} ${memory.tag.labelVi} ${memory.dateKey}"
                VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
            }
            .take(MAX_RESULTS_PER_GROUP)

    companion object {
        private const val MAX_RESULTS_PER_GROUP = 20
    }
}
