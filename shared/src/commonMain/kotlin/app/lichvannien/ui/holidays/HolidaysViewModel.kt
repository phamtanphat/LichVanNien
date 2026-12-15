package app.lichvannien.ui.holidays

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.YearHolidays
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.HolidayEntry
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HolidaysViewModel(
    private val staticContent: StaticContentRepository,
    private val settingsRepository: SettingsRepository,
    private val initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private var rawHolidays: List<HolidayEntry> = emptyList()

    private val _uiState = MutableStateFlow(
        HolidaysUiState(
            selectedYear = initialToday.year,
            todayDate = initialToday,
        ),
    )
    val uiState: StateFlow<HolidaysUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            rawHolidays = runCatching { staticContent.getHolidays() }.getOrDefault(emptyList())
            recomputeForCurrentState()
        }
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(pinnedIds = settings.pinnedHolidayIds) }
                recomputeForCurrentState()
            }
        }
    }

    fun onPreviousYear() {
        val current = _uiState.value.selectedYear
        if (current <= IsoDate.MIN_YEAR) return
        onSelectYear(current - 1)
    }

    fun onNextYear() {
        val current = _uiState.value.selectedYear
        if (current >= IsoDate.MAX_YEAR) return
        onSelectYear(current + 1)
    }

    fun onSelectYear(year: Int) {
        val clamped = year.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
        _uiState.update { it.copy(selectedYear = clamped) }
        recomputeForCurrentState()
    }

    fun onJumpCurrentYear() {
        onSelectYear(initialToday.year)
    }

    fun onSelectFilter(mode: HolidayFilterMode) {
        _uiState.update { it.copy(filterMode = mode) }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onTogglePin(holidayId: Int) {
        viewModelScope.launch {
            settingsRepository.toggleHolidayPin(holidayId)
        }
    }

    private fun recomputeForCurrentState() {
        val state = _uiState.value
        val items = YearHolidays.resolveForGregorianYear(
            holidays = rawHolidays,
            gregorianYear = state.selectedYear,
            today = state.todayDate,
            pinnedIds = state.pinnedIds,
        )
        _uiState.update { it.copy(allItems = items) }
    }
}
