package app.lichvannien.ui.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeekViewModel(
    private val staticContent: StaticContentRepository,
    private val userItemsSource: DayUserItemsSource,
    initialDate: IsoDate = IsoDate.todayInVietnam(),
    private val initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private val clampedInit = initialDate.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)

    private val _uiState = MutableStateFlow(
        WeekUiState(
            visibleWeekIndex = BuildWeekModel.weekIndexForDate(clampedInit),
            selectedDate = clampedInit,
            todayDate = initialToday,
        ),
    )
    val uiState: StateFlow<WeekUiState> = _uiState.asStateFlow()

    init {
        refreshSummary(_uiState.value.visibleWeekIndex)
    }

    suspend fun loadWeekSummary(weekIndex: Int): WeekSummaryModel =
        BuildWeekModel.build(
            weekIndex = weekIndex,
            staticContent = staticContent,
            userItemsSource = userItemsSource,
        )

    fun openDate(date: IsoDate) {
        val clamped = date.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        val idx = BuildWeekModel.weekIndexForDate(clamped)
        _uiState.update {
            it.copy(
                visibleWeekIndex = idx,
                selectedDate = clamped,
            )
        }
        refreshSummary(idx)
    }

    fun onVisibleWeekChanged(weekIndex: Int) {
        val safeIdx = weekIndex.coerceIn(0, BuildWeekModel.TOTAL_WEEKS - 1)
        val currentSelected = _uiState.value.selectedDate
        val nextSelected = if (BuildWeekModel.weekIndexForDate(currentSelected) == safeIdx) {
            currentSelected
        } else {
            BuildWeekModel.mondayForWeekIndex(safeIdx)
        }
        _uiState.update {
            it.copy(
                visibleWeekIndex = safeIdx,
                selectedDate = nextSelected,
            )
        }
        refreshSummary(safeIdx)
    }

    fun onSelectDate(date: IsoDate) {
        openDate(date)
    }

    fun onPreviousWeek() {
        val prev = (_uiState.value.visibleWeekIndex - 1).coerceAtLeast(0)
        onVisibleWeekChanged(prev)
    }

    fun onNextWeek() {
        val next = (_uiState.value.visibleWeekIndex + 1).coerceAtMost(BuildWeekModel.TOTAL_WEEKS - 1)
        onVisibleWeekChanged(next)
    }

    fun onJumpToToday() {
        openDate(initialToday)
    }

    private fun refreshSummary(weekIndex: Int) {
        viewModelScope.launch {
            val summary = loadWeekSummary(weekIndex)
            _uiState.update { current ->
                if (current.visibleWeekIndex != weekIndex) current
                else current.copy(activeSummary = summary)
            }
        }
    }
}
