package app.lichvannien.ui.month

import app.lichvannien.core.lunar.DayAlmanac
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.db.UserDayItem

data class SelectedDayPanelModel(
    val almanac: DayAlmanac,
    val userItems: List<UserDayItem>,
)

data class MonthUiState(
    val todayDate: IsoDate,
    val visibleYearMonth: YearMonthKey,
    val selectedDate: IsoDate,
    val selectedDayPanel: SelectedDayPanelModel? = null,
    val statusNotice: String? = null,
) {
    val isViewingToday: Boolean
        get() = selectedDate == todayDate && visibleYearMonth == YearMonthKey.fromDate(todayDate)
}
