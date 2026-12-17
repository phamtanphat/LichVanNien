package app.lichvannien.ui.year

import androidx.lifecycle.ViewModel
import app.lichvannien.core.lunar.IsoDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class YearViewModel(
    initialYear: Int = IsoDate.todayInVietnam().year,
    private val initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private val clampedInit = initialYear.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)

    private val _uiState = MutableStateFlow(
        YearUiState(
            selectedYear = clampedInit,
            todayDate = initialToday,
            overview = BuildYearGrid.build(clampedInit, initialToday),
        ),
    )
    val uiState: StateFlow<YearUiState> = _uiState.asStateFlow()

    fun openYear(year: Int) {
        val clamped = year.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
        _uiState.update { current ->
            if (current.selectedYear == clamped) current
            else current.copy(
                selectedYear = clamped,
                overview = BuildYearGrid.build(clamped, initialToday),
            )
        }
    }

    fun onPreviousYear() {
        val current = _uiState.value.selectedYear
        if (current <= IsoDate.MIN_YEAR) return
        openYear(current - 1)
    }

    fun onNextYear() {
        val current = _uiState.value.selectedYear
        if (current >= IsoDate.MAX_YEAR) return
        openYear(current + 1)
    }

    fun onJumpCurrentYear() {
        openYear(initialToday.year)
    }
}
