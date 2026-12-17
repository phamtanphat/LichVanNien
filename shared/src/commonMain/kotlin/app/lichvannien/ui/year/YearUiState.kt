package app.lichvannien.ui.year

import app.lichvannien.core.lunar.IsoDate

data class YearUiState(
    val selectedYear: Int,
    val todayDate: IsoDate,
    val overview: YearOverviewModel,
) {
    val canStepPrevYear: Boolean
        get() = selectedYear > IsoDate.MIN_YEAR

    val canStepNextYear: Boolean
        get() = selectedYear < IsoDate.MAX_YEAR

    val isCurrentYear: Boolean
        get() = selectedYear == todayDate.year
}
