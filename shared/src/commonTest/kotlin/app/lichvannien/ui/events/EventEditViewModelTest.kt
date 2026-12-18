package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.ChecklistDataSource
import app.lichvannien.data.events.ChecklistDraftItem
import app.lichvannien.data.events.ChecklistItemModel
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.EventCategoryRepository
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.PlanTemplateDataSource
import app.lichvannien.data.events.PlanTemplateEntry
import app.lichvannien.data.events.PlanTemplateEventDefaults
import app.lichvannien.data.events.PlanTemplateTask
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.events.RecurringEditContract
import app.lichvannien.domain.events.RepeatRule
import app.lichvannien.domain.events.SeriesEditScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class StubEventDataSource(
    private val existing: EventDraft? = null,
) : EventDataSource {
    override suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int): List<UpcomingEventItem> = emptyList()
    override suspend fun getEventDraft(eventId: String): EventDraft? = existing?.takeIf { it.id == eventId }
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

private class StubRecurringEditService : RecurringEditContract {
    var lastSavedDraft: EventDraft? = null
    var lastScope: SeriesEditScope? = null

    override suspend fun saveNewEvent(draft: EventDraft): String {
        lastSavedDraft = draft
        return "ev-new-1"
    }

    override suspend fun saveEditedEvent(
        existingEventId: String,
        occurrenceDate: IsoDate,
        updated: EventDraft,
        scope: SeriesEditScope,
    ): String {
        lastSavedDraft = updated
        lastScope = scope
        return existingEventId
    }

    override suspend fun deleteOccurrence(
        eventId: String,
        occurrenceDate: IsoDate,
        scope: SeriesEditScope,
    ) = Unit
}

private class StubChecklistSource : ChecklistDataSource {
    override suspend fun listForEvent(eventId: String): List<ChecklistItemModel> = emptyList()
    override suspend fun replaceForEvent(eventId: String, items: List<ChecklistDraftItem>) = Unit
    override suspend fun toggleDone(itemId: String, occurrenceIso: String) = Unit
    override suspend fun copyChecklist(fromEventId: String, toEventId: String) = Unit
}

private class StubCategorySource : EventCategoryDataSource {
    override suspend fun listCategories(): List<EventCategoryModel> =
        EventCategoryRepository.DEFAULT_CATEGORIES
}

private class StubTemplateSource : PlanTemplateDataSource {
    override suspend fun getAllTemplates(): List<PlanTemplateEntry> = listOf(
        PlanTemplateEntry(
            slug = "gio-to",
            nameVi = "Chuẩn bị cúng Giỗ",
            event = PlanTemplateEventDefaults(
                repeat = "LUNAR_YEARLY",
                category = "ngay-gio",
                reminders = listOf(1440, 60),
            ),
            tasks = listOf(
                PlanTemplateTask(textVi = "Mua hoa quả", daysBefore = 1),
                PlanTemplateTask(textVi = "Chuẩn bị văn khấn", daysBefore = 0, prayer = "gio"),
            ),
        ),
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class EventEditViewModelTest {

    @Test
    fun applyTemplateAndSaveNewLunarEvent_persistsChecklistAndRecurrence() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val editService = StubRecurringEditService()
            val vm = EventEditViewModel(
                eventRepository = StubEventDataSource(),
                recurringEditService = editService,
                checklistRepository = StubChecklistSource(),
                categoryRepository = StubCategorySource(),
                templateRepository = StubTemplateSource(),
                todayProvider = { IsoDate(2026, 12, 9) },
            )
            vm.loadForSession(eventId = null, occurrenceIso = "2026-12-09")
            advanceUntilIdle()

            // Blank title blocks save
            vm.onRequestSave()
            assertNotNull(vm.uiState.value.validationError)

            // Apply template fills title, lunar recurrence, and checklist
            val template = vm.uiState.value.templates.first()
            vm.onApplyTemplate(template)
            assertEquals("Chuẩn bị cúng Giỗ", vm.uiState.value.title)
            assertTrue(vm.uiState.value.isLunar)
            assertEquals(RepeatRule.LUNAR_YEARLY, vm.uiState.value.repeatRule)
            assertEquals(2, vm.uiState.value.checklistItems.size)

            vm.onRequestSave()
            advanceUntilIdle()
            assertEquals("ev-new-1", vm.uiState.value.savedEventId)
            assertEquals(RepeatRule.LUNAR_YEARLY, editService.lastSavedDraft?.repeatRule)
            assertEquals(2, editService.lastSavedDraft?.checklistItems?.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun editingRecurringEvent_promptsSeriesScopeDialog() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val existing = EventDraft(
                id = "ev-rec-1",
                title = "Giỗ Ông Nội",
                date = IsoDate(2026, 12, 23),
                isLunar = true,
                lunarDay = 15,
                lunarMonth = 11,
                repeatRule = RepeatRule.LUNAR_YEARLY,
            )
            val editService = StubRecurringEditService()
            val vm = EventEditViewModel(
                eventRepository = StubEventDataSource(existing),
                recurringEditService = editService,
                checklistRepository = StubChecklistSource(),
                categoryRepository = StubCategorySource(),
                templateRepository = StubTemplateSource(),
                todayProvider = { IsoDate(2026, 12, 9) },
            )
            vm.loadForSession(eventId = "ev-rec-1", occurrenceIso = "2026-12-23")
            advanceUntilIdle()

            vm.onTitleChanged("Giỗ Ông Nội (cập nhật)")
            vm.onRequestSave()
            assertTrue(vm.uiState.value.showSeriesScopeDialog)

            vm.onConfirmSeriesScope(SeriesEditScope.THIS_ONLY)
            advanceUntilIdle()
            assertEquals(SeriesEditScope.THIS_ONLY, editService.lastScope)
            assertEquals("ev-rec-1", vm.uiState.value.savedEventId)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
