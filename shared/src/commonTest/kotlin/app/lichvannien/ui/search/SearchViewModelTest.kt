package app.lichvannien.ui.search

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteModel
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.search.GlobalSearch
import app.lichvannien.domain.search.SearchCategoryFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private fun emptySearch(): GlobalSearch {
        val emptyEvents = object : EventDataSource {
            override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> = emptyList()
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
        val emptyTodos = object : TodoDataSource {
            override suspend fun listTodos(referenceDate: IsoDate): List<TodoItemModel> = emptyList()
            override suspend fun addQuickTodo(title: String, date: IsoDate, reminderMinutesBefore: Int?): TodoItemModel =
                error("unused")

            override suspend fun toggleTodoDone(todoId: String, referenceDate: IsoDate) = Unit
            override suspend fun deleteTodo(todoId: String) = Unit
        }
        val emptyNotes = object : DayNoteDataSource {
            override suspend fun listDailyNotes(): List<DayNoteModel> = emptyList()
            override suspend fun getNoteByDate(date: IsoDate): DayNoteModel? = null
            override suspend fun upsertDayNote(date: IsoDate, content: String, formatJson: String?): DayNoteModel =
                error("unused")

            override suspend fun softDeleteDayNote(date: IsoDate) = Unit
        }
        val emptyMemories = object : MemoryDataSource {
            override suspend fun listMemories(): List<MemoryEntry> = emptyList()
            override suspend fun getMemoryById(id: String): MemoryEntry? = null
            override suspend fun saveMemory(id: String?, date: IsoDate, tag: MemoryTag, content: String): MemoryEntry =
                error("unused")

            override suspend fun deleteMemory(id: String) = Unit
        }
        return GlobalSearch(
            eventRepository = emptyEvents,
            todoRepository = emptyTodos,
            dayNoteRepository = emptyNotes,
            memoryRepository = emptyMemories,
            holidayProvider = { emptyList() },
        )
    }

    @Test
    fun debouncesQueryFiltersResultsAndTracksRecentQueries() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val vm = SearchViewModel(
                globalSearch = emptySearch(),
                todayProvider = { IsoDate(2026, 4, 15) },
                debounceMs = 150L,
            )

            vm.onQueryChanged("15/8 âm")
            advanceTimeBy(200L)
            advanceUntilIdle()

            val state = vm.uiState.value
            assertNotNull(state.results.dateJump)
            assertTrue(state.showDateJump)
            assertFalse(state.isSearching)

            vm.onSelectFilter(SearchCategoryFilter.TOOLS)
            assertFalse(vm.uiState.value.showDateJump)

            vm.onSubmitQuery("15/8 âm")
            assertEquals(listOf("15/8 âm"), vm.uiState.value.recentQueries)

            vm.onClearQuery()
            advanceTimeBy(200L)
            advanceUntilIdle()
            assertEquals("", vm.uiState.value.query)
            assertTrue(vm.uiState.value.results.isEmpty)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
