package app.lichvannien.ui.hours

import app.lichvannien.core.lunar.FullHourSlot
import app.lichvannien.core.lunar.GioChapNote
import app.lichvannien.core.lunar.HourCountdownStatus
import app.lichvannien.core.lunar.IsoDate

data class HoursUiState(
    val selectedDate: IsoDate,
    val todayDate: IsoDate,
    val dayCanChiLabel: String,
    val lunarLabel: String,
    val hyThan: String,
    val taiThan: String,
    val allHours: List<FullHourSlot>,
    val showHoangDaoOnly: Boolean = false,
    val activeChiIndex: Int? = null,
    val countdown: HourCountdownStatus? = null,
    val gioChapNote: GioChapNote,
) {
    val visibleHours: List<FullHourSlot>
        get() = if (showHoangDaoOnly) allHours.filter { it.slot.isHoangDao } else allHours

    val canStepPrevious: Boolean
        get() = selectedDate > IsoDate.MIN_DATE

    val canStepNext: Boolean
        get() = selectedDate < IsoDate.MAX_DATE

    val isViewingToday: Boolean
        get() = selectedDate == todayDate
}
