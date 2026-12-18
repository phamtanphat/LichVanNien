package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.ChecklistDataSource
import app.lichvannien.data.events.ChecklistDraftItem
import app.lichvannien.data.events.ChecklistItemModel
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.EventCategoryRepository
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.events.RecurringEditContract
import app.lichvannien.domain.events.RepeatRule
import app.lichvannien.domain.events.SeriesEditScope
import app.lichvannien.platform.PlatformShareSheet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakeViewEventSource(
    private val draft: EventDraft,
) : EventDataSource {
    var pinned: Boolean = draft.pinCountdown
    override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> = emptyList()
    override suspend fun getEventDraft(eventId: String): EventDraft? = draft.takeIf { it.id == eventId }
    override suspend fun toggleCountdownPin(eventId: String): Boolean {
        pinned = !pinned
        return pinned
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
    ) = Unit
}

private class FakeViewChecklistSource : ChecklistDataSource {
    val items = mutableListOf(
        ChecklistItemModel(
            id = "chk-1",
            eventId = "ev-1",
            text = "Mua hoa tươi",
            sortOrder = 0,
            doneFor = null,
            offsetDays = 1,
        ),
    )

    override suspend fun listForEvent(eventId: String): List<ChecklistItemModel> = items.toList()
    override suspend fun replaceForEvent(eventId: String, items: List<ChecklistDraftItem>) = Unit
    override suspend fun toggleDone(itemId: String, occurrenceIso: String) {
        val idx = items.indexOfFirst { it.id == itemId }
        if (idx >= 0) {
            val next = if (items[idx].doneFor == occurrenceIso) null else occurrenceIso
            items[idx] = items[idx].copy(doneFor = next)
        }
    }

    override suspend fun copyChecklist(fromEventId: String, toEventId: String) = Unit
}

private class FakeViewCategorySource : EventCategoryDataSource {
    override suspend fun listCategories(): List<EventCategoryModel> =
        EventCategoryRepository.DEFAULT_CATEGORIES
}

private class FakeViewEditService : RecurringEditContract {
    var deletedScope: SeriesEditScope? = null
    override suspend fun saveNewEvent(draft: EventDraft): String = "id"
    override suspend fun saveEditedEvent(
        existingEventId: String,
        occurrenceDate: IsoDate,
        updated: EventDraft,
        scope: SeriesEditScope,
    ): String = existingEventId

    override suspend fun deleteOccurrence(
        eventId: String,
        occurrenceDate: IsoDate,
        scope: SeriesEditScope,
    ) {
        deletedScope = scope
    }
}

private class FakeShareSheet : PlatformShareSheet {
    var lastSubject: String? = null
    var lastText: String? = null
    override fun shareText(subject: String, text: String) {
        lastSubject = subject
        lastText = text
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class EventViewViewModelTest {

    @Test
    fun checklistDoneFor_isIsolatedAcrossYearlyOccurrences_andShareDeleteWork() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val draft = EventDraft(
                id = "ev-1",
                title = "Giỗ Ông Nội",
                date = IsoDate(2026, 12, 23),
                isLunar = true,
                lunarDay = 15,
                lunarMonth = 11,
                repeatRule = RepeatRule.LUNAR_YEARLY,
                categoryId = "ngay-gio",
            )
            val checklistSource = FakeViewChecklistSource()
            val shareSheet = FakeShareSheet()
            val editService = FakeViewEditService()

            val vm = EventViewViewModel(
                eventRepository = FakeViewEventSource(draft),
                checklistRepository = checklistSource,
                categoryRepository = FakeViewCategorySource(),
                recurringEditService = editService,
                shareSheet = shareSheet,
                todayProvider = { IsoDate(2026, 12, 9) },
            )

            // Load 2026 occurrence and check off item
            vm.loadEvent("ev-1", "2026-12-23")
            advanceUntilIdle()
            assertEquals(0, vm.uiState.value.completedChecklistCount)

            vm.onToggleChecklistItem("chk-1")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.completedChecklistCount)
            assertTrue(vm.uiState.value.checklist.first().isDoneForOccurrence("2026-12-23"))

            // Load 2027 occurrence -> item MUST NOT be marked done for 2027
            vm.loadEvent("ev-1", "2027-12-12")
            advanceUntilIdle()
            assertEquals(0, vm.uiState.value.completedChecklistCount)
            assertFalse(vm.uiState.value.checklist.first().isDoneForOccurrence("2027-12-12"))

            // Share event triggers native sheet with deep link
            vm.onShareEvent()
            assertEquals("Giỗ Ông Nội", shareSheet.lastSubject)
            assertTrue(shareSheet.lastText?.contains("lichvannien://event-share#") == true)

            // Delete THIS_ONLY
            vm.onRequestDelete()
            assertTrue(vm.uiState.value.showDeleteDialog)
            vm.onConfirmDelete(SeriesEditScope.THIS_ONLY)
            advanceUntilIdle()
            assertEquals(SeriesEditScope.THIS_ONLY, editService.deletedScope)
            assertTrue(vm.uiState.value.isDeleted)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
