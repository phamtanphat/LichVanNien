package app.lichvannien.ui.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.events.ChecklistItemModel
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.domain.events.RepeatRule

data class EventViewUiState(
    val isLoading: Boolean = true,
    val eventId: String = "",
    val title: String = "",
    val location: String? = null,
    val notes: String? = null,
    val occurrenceDate: IsoDate = IsoDate.todayInVietnam(),
    val lunarDate: LunarDate? = null,
    val daysDelta: Int = 0,
    val isLunar: Boolean = false,
    val lunarDay: Int? = null,
    val lunarMonth: Int? = null,
    val lunarLeap: Boolean = false,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val reminderMinutesBefore: Int? = null,
    val isCountdownPinned: Boolean = false,
    val category: EventCategoryModel? = null,
    val checklist: List<ChecklistItemModel> = emptyList(),
    val showDeleteDialog: Boolean = false,
    val isDeleted: Boolean = false,
    val notFound: Boolean = false,
    val statusMessage: String? = null,
) {
    val occurrenceIso: String
        get() = occurrenceDate.formatIso()

    val isRecurring: Boolean
        get() = repeatRule != RepeatRule.NONE

    val completedChecklistCount: Int
        get() = checklist.count { it.isDoneForOccurrence(occurrenceIso) }
}
