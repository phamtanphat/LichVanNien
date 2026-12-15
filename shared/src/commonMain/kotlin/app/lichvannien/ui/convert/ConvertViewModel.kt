package app.lichvannien.ui.convert

import androidx.lifecycle.ViewModel
import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.ConvertResult
import app.lichvannien.core.lunar.DateDistance
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.SexagenaryYears
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ConvertViewModel(
    private val initialToday: IsoDate = IsoDate.todayInVietnam(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(buildInitialState(initialToday))
    val uiState: StateFlow<ConvertUiState> = _uiState.asStateFlow()

    fun seedFromDate(date: IsoDate) {
        val clamped = date.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        val yearPair = CanChi.yearCanChi(clamped.year)
        val distanceEnd = clamped.plusDays(30).coerceAtMost(IsoDate.MAX_DATE)
        _uiState.update { current ->
            val next = current.copy(
                direction = ConvertDirection.SOLAR_TO_LUNAR,
                day = clamped.day,
                month = clamped.month,
                year = clamped.year,
                isLeapMonth = false,
                distanceStart = clamped,
                distanceEnd = distanceEnd,
                addBaseDate = clamped,
                selectedCanIndex = yearPair.canIndex,
                selectedChiIndex = yearPair.chiIndex,
                sexagenaryMatch = requireNotNull(
                    SexagenaryYears.yearsForCanChi(yearPair.canIndex, yearPair.chiIndex),
                ),
            )
            recompute(next)
        }
    }

    fun onSelectMode(mode: ConvertMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun onStepDay(delta: Int) {
        _uiState.update { current ->
            val max = if (current.direction == ConvertDirection.SOLAR_TO_LUNAR) 31 else 30
            val nextDay = (current.day + delta).coerceIn(1, max)
            recomputeConversion(current.copy(day = nextDay))
        }
    }

    fun onSetDay(day: Int) {
        _uiState.update { current ->
            recomputeConversion(current.copy(day = day))
        }
    }

    fun onStepMonth(delta: Int) {
        _uiState.update { current ->
            val nextMonth = ((current.month - 1 + delta) % 12 + 12) % 12 + 1
            recomputeConversion(current.copy(month = nextMonth))
        }
    }

    fun onSetMonth(month: Int) {
        _uiState.update { current ->
            recomputeConversion(current.copy(month = month))
        }
    }

    fun onStepYear(delta: Int) {
        _uiState.update { current ->
            val nextYear = (current.year + delta).coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
            recomputeConversion(current.copy(year = nextYear))
        }
    }

    fun onSetYear(year: Int) {
        _uiState.update { current ->
            recomputeConversion(current.copy(year = year))
        }
    }

    fun onToggleLeapMonth(enabled: Boolean) {
        _uiState.update { current ->
            recomputeConversion(current.copy(isLeapMonth = enabled))
        }
    }

    /**
     * Swaps Solar <-> Lunar direction while preserving the exact same physical date (JDN) when valid.
     */
    fun onSwapDirection() {
        _uiState.update { current ->
            val nextDir = if (current.direction == ConvertDirection.SOLAR_TO_LUNAR) {
                ConvertDirection.LUNAR_TO_SOLAR
            } else {
                ConvertDirection.SOLAR_TO_LUNAR
            }
            val ok = current.convertResult as? ConvertResult.Ok
            val updated = if (ok != null) {
                if (nextDir == ConvertDirection.LUNAR_TO_SOLAR) {
                    current.copy(
                        direction = nextDir,
                        day = ok.lunar.day,
                        month = ok.lunar.month,
                        year = ok.lunar.year,
                        isLeapMonth = ok.lunar.isLeap,
                    )
                } else {
                    current.copy(
                        direction = nextDir,
                        day = ok.solar.day,
                        month = ok.solar.month,
                        year = ok.solar.year,
                        isLeapMonth = false,
                    )
                }
            } else {
                current.copy(
                    direction = nextDir,
                    isLeapMonth = if (nextDir == ConvertDirection.SOLAR_TO_LUNAR) false else current.isLeapMonth,
                )
            }
            recomputeConversion(updated)
        }
    }

    fun onFixDisableLeapMonth() {
        _uiState.update { current ->
            recomputeConversion(current.copy(isLeapMonth = false))
        }
    }

    fun onFixSelectYearLeapMonth(month: Int) {
        _uiState.update { current ->
            recomputeConversion(current.copy(month = month, isLeapMonth = true))
        }
    }

    fun onFixClampDay(actualDays: Int) {
        _uiState.update { current ->
            recomputeConversion(current.copy(day = actualDays))
        }
    }

    fun onFixClampYear() {
        _uiState.update { current ->
            val clamped = current.year.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
            recomputeConversion(current.copy(year = clamped))
        }
    }

    fun onResetToToday() {
        seedFromDate(initialToday)
    }

    // --- Date Distance mode ---

    fun onStepDistanceStart(deltaDays: Int) {
        _uiState.update { current ->
            val next = current.distanceStart.plusDays(deltaDays).coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
            recompute(current.copy(distanceStart = next))
        }
    }

    fun onStepDistanceEnd(deltaDays: Int) {
        _uiState.update { current ->
            val next = current.distanceEnd.plusDays(deltaDays).coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
            recompute(current.copy(distanceEnd = next))
        }
    }

    fun onToggleIncludeEndDate(include: Boolean) {
        _uiState.update { current ->
            recompute(current.copy(includeEndDate = include))
        }
    }

    fun onStepAddBaseDate(deltaDays: Int) {
        _uiState.update { current ->
            val next = current.addBaseDate.plusDays(deltaDays).coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
            recompute(current.copy(addBaseDate = next))
        }
    }

    fun onSetAddDeltaDays(deltaDays: Int) {
        _uiState.update { current ->
            recompute(current.copy(addDeltaDays = deltaDays.coerceIn(-36500, 36500)))
        }
    }

    // --- Sexagenary Years mode ---

    fun onSelectCan(canIndex: Int) {
        _uiState.update { current ->
            val c = ((canIndex % 10) + 10) % 10
            val alignedChi = if (current.selectedChiIndex % 2 == c % 2) {
                current.selectedChiIndex
            } else {
                (current.selectedChiIndex + 1) % 12
            }
            current.copy(
                selectedCanIndex = c,
                selectedChiIndex = alignedChi,
                sexagenaryMatch = requireNotNull(SexagenaryYears.yearsForCanChi(c, alignedChi)),
            )
        }
    }

    fun onSelectChi(chiIndex: Int) {
        _uiState.update { current ->
            val z = ((chiIndex % 12) + 12) % 12
            val alignedCan = if (current.selectedCanIndex % 2 == z % 2) {
                current.selectedCanIndex
            } else {
                (current.selectedCanIndex + 1) % 10
            }
            current.copy(
                selectedCanIndex = alignedCan,
                selectedChiIndex = z,
                sexagenaryMatch = requireNotNull(SexagenaryYears.yearsForCanChi(alignedCan, z)),
            )
        }
    }

    private fun buildInitialState(today: IsoDate): ConvertUiState {
        val clamped = today.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        val end = clamped.plusDays(30).coerceAtMost(IsoDate.MAX_DATE)
        val yearPair = CanChi.yearCanChi(clamped.year)
        val initial = ConvertUiState(
            day = clamped.day,
            month = clamped.month,
            year = clamped.year,
            convertResult = LunarCalendar.convertSolarStrict(clamped.day, clamped.month, clamped.year),
            distanceStart = clamped,
            distanceEnd = end,
            deltaResult = DateDistance.between(clamped, end, includeEndDate = false),
            addBaseDate = clamped,
            addDeltaDays = 49,
            addResult = DateDistance.addDays(clamped, 49),
            selectedCanIndex = yearPair.canIndex,
            selectedChiIndex = yearPair.chiIndex,
            sexagenaryMatch = requireNotNull(
                SexagenaryYears.yearsForCanChi(yearPair.canIndex, yearPair.chiIndex),
            ),
        )
        return recompute(initial)
    }

    private fun recompute(state: ConvertUiState): ConvertUiState =
        recomputeConversion(state).copy(
            deltaResult = DateDistance.between(
                start = state.distanceStart,
                end = state.distanceEnd,
                includeEndDate = state.includeEndDate,
            ),
            addResult = DateDistance.addDays(
                base = state.addBaseDate,
                deltaDays = state.addDeltaDays,
            ),
        )

    private fun recomputeConversion(state: ConvertUiState): ConvertUiState {
        val leapHint = if (state.year in IsoDate.MIN_YEAR..IsoDate.MAX_YEAR) {
            LunarCalendar.leapMonthOfYear(state.year)
        } else {
            null
        }
        val result = when (state.direction) {
            ConvertDirection.SOLAR_TO_LUNAR ->
                LunarCalendar.convertSolarStrict(state.day, state.month, state.year)
            ConvertDirection.LUNAR_TO_SOLAR ->
                LunarCalendar.convertLunarStrict(state.day, state.month, state.year, state.isLeapMonth)
        }
        return state.copy(
            yearLeapMonthHint = leapHint,
            convertResult = result,
        )
    }
}
