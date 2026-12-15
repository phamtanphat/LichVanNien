package app.lichvannien.ui.hours

import androidx.lifecycle.ViewModel
import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.DirectionsAndClash
import app.lichvannien.core.lunar.GioChap
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HoursViewModel(
    initialDate: IsoDate = IsoDate.todayInVietnam(),
    private val initialToday: IsoDate = IsoDate.todayInVietnam(),
    private val currentHourMinuteProvider: () -> Pair<Int, Int> = GioChap::currentVietnamHourMinute,
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildState(initialDate, showHoangDaoOnly = false))
    val uiState: StateFlow<HoursUiState> = _uiState.asStateFlow()

    fun openDate(date: IsoDate) {
        val clamped = date.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        _uiState.update { current ->
            buildState(clamped, showHoangDaoOnly = current.showHoangDaoOnly)
        }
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
        openDate(initialToday)
    }

    fun onToggleHoangDaoOnly(onlyGood: Boolean) {
        _uiState.update { it.copy(showHoangDaoOnly = onlyGood) }
    }

    private fun buildState(date: IsoDate, showHoangDaoOnly: Boolean): HoursUiState {
        val clamped = date.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        val lunar = LunarCalendar.solarToLunar(clamped)
        val dayCanChi = CanChi.dayCanChi(clamped.jdn)
        val dir = DirectionsAndClash.evaluate(dayCanChi)
        val allHours = GioChap.fullHoursForDate(clamped)
        val isToday = clamped == initialToday
        val (h, m) = currentHourMinuteProvider()
        val countdown = if (isToday) GioChap.evaluateCountdown(clamped, h, m) else null

        return HoursUiState(
            selectedDate = clamped,
            todayDate = initialToday,
            dayCanChiLabel = "Ngày ${dayCanChi.label}",
            lunarLabel = "${lunar.formatShortVi()} (${CanChi.yearCanChi(lunar.year).label})",
            hyThan = dir.hyThan,
            taiThan = dir.taiThan,
            allHours = allHours,
            showHoangDaoOnly = showHoangDaoOnly,
            activeChiIndex = if (isToday) GioChap.activeChiIndex(h) else null,
            countdown = countdown,
            gioChapNote = GioChap.tyBoundaryNote(clamped),
        )
    }
}
