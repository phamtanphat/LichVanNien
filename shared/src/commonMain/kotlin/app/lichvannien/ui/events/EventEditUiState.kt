package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.events.ChecklistDraftItem
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.PlanTemplateEntry
import app.lichvannien.domain.events.RepeatRule

data class EventEditUiState(
    val editingEventId: String? = null,
    val occurrenceDate: IsoDate = IsoDate(2026, 1, 1),
    val title: String = "",
    val location: String = "",
    val notes: String = "",
    val isLunar: Boolean = false,
    val selectedDate: IsoDate = IsoDate(2026, 1, 1),
    val lunarDay: Int = 1,
    val lunarMonth: Int = 1,
    val lunarYear: Int = 2026,
    val includeLeapMonth: Boolean = false,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val weeklyDaysMask: Int = 1,
    val categoryId: String = "gia-dinh",
    val reminderMinutesBefore: Int? = 60,
    val pinCountdown: Boolean = false,
    val selectedTemplateSlug: String? = null,
    val checklistItems: List<ChecklistDraftItem> = emptyList(),
    val categories: List<EventCategoryModel> = emptyList(),
    val templates: List<PlanTemplateEntry> = emptyList(),
    val isRecurringOriginal: Boolean = false,
    val showSeriesScopeDialog: Boolean = false,
    val validationError: String? = null,
    val savedEventId: String? = null,
) {
    val isEditing: Boolean get() = editingEventId != null

    val resolvedSolarDate: IsoDate
        get() = if (isLunar) {
            LunarCalendar.lunarToSolar(
                lunarDay = lunarDay,
                lunarMonth = lunarMonth,
                lunarYear = lunarYear,
                isLeap = includeLeapMonth,
            ) ?: LunarCalendar.lunarToSolar(
                lunarDay = lunarDay,
                lunarMonth = lunarMonth,
                lunarYear = lunarYear,
                isLeap = false,
            ) ?: selectedDate
        } else {
            selectedDate
        }
}
