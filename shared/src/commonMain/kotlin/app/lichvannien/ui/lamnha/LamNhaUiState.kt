package app.lichvannien.ui.lamnha

import app.lichvannien.core.fengshui.BorrowedAgeOption
import app.lichvannien.core.fengshui.LamNhaEvaluation
import app.lichvannien.core.lunar.IsoDate

data class LamNhaUiState(
    val birthYearText: String = "1992",
    val buildYear: Int = IsoDate.todayInVietnam().year,
    val evaluation: LamNhaEvaluation? = null,
    val tenYearForecast: List<LamNhaEvaluation> = emptyList(),
    val borrowedAges: List<BorrowedAgeOption> = emptyList(),
    val showBorrowedAges: Boolean = false,
)
