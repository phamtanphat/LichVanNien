package app.lichvannien.ui.notes

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteModel
import app.lichvannien.domain.note.InlineStyle
import app.lichvannien.platform.PlatformShareSheet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class StubNoteEditSource : DayNoteDataSource {
    var savedContent: String? = null
    var savedFormat: String? = null

    override suspend fun listDailyNotes(): List<DayNoteModel> = emptyList()
    override suspend fun getNoteByDate(date: IsoDate): DayNoteModel? = null
    override suspend fun upsertDayNote(date: IsoDate, content: String, formatJson: String?): DayNoteModel {
        savedContent = content
        savedFormat = formatJson
        return DayNoteModel("id", date.formatIso(), date, LunarCalendar.solarToLunar(date), content, formatJson, 1L)
    }

    override suspend fun softDeleteDayNote(date: IsoDate) {
        savedContent = null
        savedFormat = null
    }
}

private class StubNoteShareSheet : PlatformShareSheet {
    var lastText: String? = null
    override fun shareText(subject: String, text: String) {
        lastText = text
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NoteEditViewModelTest {

    @Test
    fun editFormatUndoAndDebouncedAutoSave_persistFmtV1() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = StubNoteEditSource()
            val share = StubNoteShareSheet()
            val vm = NoteEditViewModel(repo, share, debounceMillis = 500L)
            vm.loadDate(IsoDate(2026, 12, 9))
            advanceUntilIdle()

            vm.onTextChanged("Ghi chú quan trọng", 0, 7)
            vm.onToggleInlineStyle(InlineStyle.BOLD)
            assertEquals(1, vm.uiState.value.note.spans.size)

            advanceTimeBy(600L)
            advanceUntilIdle()
            assertEquals("Ghi chú quan trọng", repo.savedContent)
            assertNotNull(repo.savedFormat)
            assertEquals(NoteSaveStatus.SAVED, vm.uiState.value.saveStatus)

            vm.onUndo()
            assertTrue(vm.uiState.value.note.spans.isEmpty())
            advanceTimeBy(600L)
            advanceUntilIdle()

            vm.onSharePlainText()
            assertTrue(share.lastText?.contains("Ghi chú quan trọng") == true)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
