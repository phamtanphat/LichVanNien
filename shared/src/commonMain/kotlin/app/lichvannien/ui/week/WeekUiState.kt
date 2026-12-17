package app.lichvannien.ui.week

import app.lichvannien.core.lunar.IsoDate

data class WeekUiState(
    val visibleWeekIndex: Int,
    val selectedDate: IsoDate,
    val todayDate: IsoDate,
    val activeSummary: WeekSummaryModel? = null,
) {
    val canStepPrevWeek: Boolean
        get() = visibleWeekIndex > 0

    val canStepNextWeek: Boolean
        get() = visibleWeekIndex < BuildWeekModel.TOTAL_WEEKS - 1

    val isViewingTodayWeek: Boolean
        get() = visibleWeekIndex == BuildWeekModel.weekIndexForDate(todayDate)
}
