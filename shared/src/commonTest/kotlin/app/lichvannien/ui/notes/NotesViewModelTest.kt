package app.lichvannien.ui.notes

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakeDayNoteSource : DayNoteDataSource {
    private val map = linkedMapOf<String, DayNoteModel>()

    override suspend fun listDailyNotes(): List<DayNoteModel> =
        map.values.sortedByDescending { it.date.jdn }

    override suspend fun getNoteByDate(date: IsoDate): DayNoteModel? = map[date.formatIso()]

    override suspend fun upsertDayNote(date: IsoDate, content: String, formatJson: String?): DayNoteModel {
        val model = DayNoteModel(
            id = "n-${date.formatIso()}",
            dateKey = date.formatIso(),
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            content = content,
            formatJson = formatJson,
            updatedAt = 1_800_000_000_000L,
        )
        map[date.formatIso()] = model
        return model
    }

    override suspend fun softDeleteDayNote(date: IsoDate) {
        map.remove(date.formatIso())
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    @Test
    fun groupsSearchAndDelete_workCorrectly() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val source = FakeDayNoteSource().apply {
                upsertDayNote(IsoDate(2026, 12, 9), "Chuẩn bị lễ cúng Rằm tháng Chạp")
                upsertDayNote(IsoDate(2026, 11, 20), "Họp dự án mới với nhóm")
            }
            val vm = NotesViewModel(source)
            vm.refresh()
            advanceUntilIdle()

            assertEquals(2, vm.uiState.value.totalCount)
            assertEquals(2, vm.uiState.value.groups.size)

            vm.onQueryChanged("cung ram")
            assertEquals(1, vm.uiState.value.totalCount)

            vm.onQueryChanged("")
            vm.onDeleteNote(IsoDate(2026, 11, 20))
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.totalCount)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
