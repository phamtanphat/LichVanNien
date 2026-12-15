package app.lichvannien.ui.detail

import app.lichvannien.core.lunar.FullDayAlmanac
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.db.UserDayItem

data class DayDetailUiState(
    val selectedDate: IsoDate,
    val todayDate: IsoDate,
    val almanac: FullDayAlmanac? = null,
    val userItems: List<UserDayItem> = emptyList(),
    val pinnedHolidayIds: Set<Int> = emptySet(),
    val showAllTwelveHours: Boolean = false,
    val isMansionExpanded: Boolean = false,
    val isAllStarsExpanded: Boolean = false,
    val isShareDialogOpen: Boolean = false,
) {
    val canStepPrevious: Boolean
        get() = selectedDate > IsoDate.MIN_DATE

    val canStepNext: Boolean
        get() = selectedDate < IsoDate.MAX_DATE

    val isViewingToday: Boolean
        get() = selectedDate == todayDate
}
