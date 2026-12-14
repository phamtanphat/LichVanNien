package app.lichvannien.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.DayAlmanac
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodayViewModel(
    private val almanac: LunarAlmanac,
    private val settingsRepository: SettingsRepository,
    initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private val almanacCache = LinkedHashMap<Int, DayAlmanac>()

    private val _uiState = MutableStateFlow(
        TodayUiState(
            todayDate = initialToday,
            selectedDate = initialToday,
        ),
    )
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(activeThemeId = settings.themeId) }
            }
        }
        onDateSelected(initialToday)
    }

    fun onDateSelected(date: IsoDate) {
        _uiState.update { it.copy(selectedDate = date) }
        viewModelScope.launch {
            val data = loadAlmanac(date)
            _uiState.update { current ->
                if (current.selectedDate == date) current.copy(currentAlmanac = data) else current
            }
            // Prefetch adjacent days for smooth HorizontalPager swiping
            launch { loadAlmanac(date.plusDays(1)) }
            launch { loadAlmanac(date.minusDays(1)) }
        }
    }

    suspend fun loadAlmanac(date: IsoDate): DayAlmanac {
        almanacCache[date.jdn]?.let { return it }
        val computed = almanac.forDate(date)
        if (almanacCache.size >= MAX_CACHE_DAYS) {
            val oldestKey = almanacCache.keys.firstOrNull()
            if (oldestKey != null) almanacCache.remove(oldestKey)
        }
        almanacCache[date.jdn] = computed
        return computed
    }

    fun jumpToToday() {
        onDateSelected(_uiState.value.todayDate)
    }

    fun openToolsSheet() {
        _uiState.update { it.copy(isToolsSheetOpen = true) }
    }

    fun dismissToolsSheet() {
        _uiState.update { it.copy(isToolsSheetOpen = false) }
    }

    fun openShareDialog() {
        _uiState.update { it.copy(isShareDialogOpen = true) }
    }

    fun dismissShareDialog() {
        _uiState.update { it.copy(isShareDialogOpen = false) }
    }

    fun selectThemePreset(themeId: String) {
        viewModelScope.launch {
            settingsRepository.setThemeId(themeId)
            _uiState.update { it.copy(isToolsSheetOpen = false) }
        }
    }

    fun showNotice(message: String) {
        _uiState.update { it.copy(statusNotice = message) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    fun buildShareSummary(data: DayAlmanac): String = buildString {
        appendLine("${data.solar.weekdayVi()}, ngày ${data.solar.day}/${data.solar.month}/${data.solar.year}")
        appendLine("Âm lịch: ${data.lunar.formatShortVi()} năm ${data.fourPillars.year.label}")
        appendLine("Ngày ${data.fourPillars.day.label} · Tháng ${data.fourPillars.month.label} · Trực ${data.trucAndTaboo.trucName}")
        appendLine("Tiết khí: ${data.solarTerm.nameVi}")
        val hours = data.goodHours.joinToString(", ") { "${it.chiName} (${it.rangeLabel})" }
        appendLine("Giờ Hoàng Đạo: $hours")
        data.quote?.let { q ->
            appendLine()
            append("“${q.text}”")
            if (!q.author.isNullOrBlank()) append(" — ${q.author}")
        }
    }

    companion object {
        private const val MAX_CACHE_DAYS = 64
    }
}
