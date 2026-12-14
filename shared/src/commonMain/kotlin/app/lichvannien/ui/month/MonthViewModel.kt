package app.lichvannien.ui.month

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MonthViewModel(
    private val almanac: LunarAlmanac,
    private val staticContent: StaticContentRepository,
    private val userItemsSource: DayUserItemsSource,
    initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private val gridCache = LinkedHashMap<YearMonthKey, MonthGridData>()

    private val _uiState = MutableStateFlow(
        MonthUiState(
            todayDate = initialToday,
            visibleYearMonth = YearMonthKey.fromDate(initialToday),
            selectedDate = initialToday,
        ),
    )
    val uiState: StateFlow<MonthUiState> = _uiState.asStateFlow()

    init {
        loadSelectedDayPanel(initialToday)
    }

    fun onVisibleMonthChanged(yearMonth: YearMonthKey) {
        _uiState.update { state ->
            if (state.visibleYearMonth == yearMonth) state else state.copy(visibleYearMonth = yearMonth)
        }
    }

    fun onDateSelected(date: IsoDate) {
        val targetYm = YearMonthKey.fromDate(date)
        _uiState.update {
            it.copy(
                selectedDate = date,
                visibleYearMonth = targetYm,
            )
        }
        loadSelectedDayPanel(date)
    }

    fun jumpToToday() {
        onDateSelected(_uiState.value.todayDate)
    }

    suspend fun loadMonthGrid(yearMonth: YearMonthKey): MonthGridData {
        gridCache[yearMonth]?.let { return it }
        val holidays = staticContent.getHolidays()
        val dates = BuildMonthGrid.visibleDatesFor(yearMonth)
        val lunarsByJdn = dates.associate { d -> d.jdn to LunarCalendar.solarToLunar(d) }
        val counts = userItemsSource.itemCountsForDates(dates, lunarsByJdn)
        val built = BuildMonthGrid.build(
            yearMonth = yearMonth,
            holidays = holidays,
            userItemCounts = counts,
        )
        if (gridCache.size >= MAX_CACHED_MONTHS) {
            val oldest = gridCache.keys.firstOrNull()
            if (oldest != null) gridCache.remove(oldest)
        }
        gridCache[yearMonth] = built
        return built
    }

    fun showNotice(message: String) {
        _uiState.update { it.copy(statusNotice = message) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    private fun loadSelectedDayPanel(date: IsoDate) {
        viewModelScope.launch {
            val dayAlmanac = almanac.forDate(date)
            val userItems = userItemsSource.itemsForDate(date, dayAlmanac.lunar)
            _uiState.update { current ->
                if (current.selectedDate == date) {
                    current.copy(
                        selectedDayPanel = SelectedDayPanelModel(
                            almanac = dayAlmanac,
                            userItems = userItems,
                        ),
                    )
                } else {
                    current
                }
            }
        }
    }

    companion object {
        private const val MAX_CACHED_MONTHS = 24
    }
}
