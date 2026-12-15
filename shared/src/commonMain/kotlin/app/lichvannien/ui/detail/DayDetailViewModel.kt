package app.lichvannien.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.settings.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DayDetailViewModel(
    private val almanac: LunarAlmanac,
    private val userItemsSource: DayUserItemsSource,
    private val settingsRepository: SettingsRepository,
    initialDate: IsoDate = IsoDate.todayInVietnam(),
    initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private val clampedInitial = initialDate.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)

    private val _uiState = MutableStateFlow(
        DayDetailUiState(
            selectedDate = clampedInitial,
            todayDate = initialToday,
        ),
    )
    val uiState: StateFlow<DayDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(pinnedHolidayIds = settings.pinnedHolidayIds) }
            }
        }
        loadForDate(clampedInitial)
    }

    fun openDate(date: IsoDate) {
        val clamped = date.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        _uiState.update {
            it.copy(
                selectedDate = clamped,
                isMansionExpanded = false,
                isAllStarsExpanded = false,
            )
        }
        loadForDate(clamped)
    }

    fun openIsoString(rawIso: String) {
        val parsed = IsoDate.parseIsoOrNull(rawIso) ?: _uiState.value.todayDate
        openDate(parsed)
    }

    fun onPreviousDay() {
        val current = _uiState.value.selectedDate
        if (current <= IsoDate.MIN_DATE) return
        openDate(current.minusDays(1))
    }

    fun onNextDay() {
        val current = _uiState.value.selectedDate
        if (current >= IsoDate.MAX_DATE) return
        openDate(current.plusDays(1))
    }

    fun onJumpToToday() {
        openDate(_uiState.value.todayDate)
    }

    fun onToggleAllTwelveHours() {
        _uiState.update { it.copy(showAllTwelveHours = !it.showAllTwelveHours) }
    }

    fun onToggleMansionExpanded() {
        _uiState.update { it.copy(isMansionExpanded = !it.isMansionExpanded) }
    }

    fun onToggleAllStarsExpanded() {
        _uiState.update { it.copy(isAllStarsExpanded = !it.isAllStarsExpanded) }
    }

    fun onToggleHolidayPin(holidayId: Int) {
        viewModelScope.launch {
            settingsRepository.toggleHolidayPin(holidayId)
        }
    }

    fun openShareDialog() {
        _uiState.update { it.copy(isShareDialogOpen = true) }
    }

    fun dismissShareDialog() {
        _uiState.update { it.copy(isShareDialogOpen = false) }
    }

    fun buildShareSummary(): String {
        val full = _uiState.value.almanac ?: return "Đang tải thông tin lịch pháp..."
        val base = full.base
        val quality = if (base.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO) "Hoàng Đạo" else "Hắc Đạo"
        val goodHourLabels = base.goodHours.joinToString(", ") { "${it.chiName} (${it.rangeLabel})" }
        return buildString {
            appendLine("${base.solar.weekdayVi()}, ${base.solar.day}/${base.solar.month}/${base.solar.year}")
            appendLine("Âm lịch: ${base.lunar.formatShortVi()} (${base.fourPillars.year.label})")
            appendLine("Ngày ${base.fourPillars.day.label} — ${full.dayNapAm.nameVi} (${full.dayNapAm.element.labelVi})")
            appendLine("Ngày $quality (${base.trucAndTaboo.dayDeityName}) · Trực ${base.trucAndTaboo.trucName}")
            appendLine("Tiết khí: ${base.solarTerm.nameVi} · Lục Nhâm: ${full.dayLucNham.nameVi}")
            appendLine("Hỷ Thần: ${full.directionsAndClash.hyThan} · Tài Thần: ${full.directionsAndClash.taiThan}")
            append("Giờ Hoàng Đạo: $goodHourLabels")
        }
    }

    private fun loadForDate(date: IsoDate) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val full = almanac.fullForDate(date)
            val items = userItemsSource.itemsForDate(date, full.base.lunar)
            _uiState.update { current ->
                if (current.selectedDate != date) current
                else current.copy(almanac = full, userItems = items)
            }
        }
    }
}
