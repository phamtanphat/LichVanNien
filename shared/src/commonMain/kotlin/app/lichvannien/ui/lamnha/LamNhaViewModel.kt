package app.lichvannien.ui.lamnha

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.fengshui.LamNhaEngine
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.profile.ProfileDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LamNhaViewModel(
    private val profileRepository: ProfileDataSource,
    private val currentYearProvider: () -> Int = { IsoDate.todayInVietnam().year },
) : ViewModel() {

    private val _uiState = MutableStateFlow(LamNhaUiState(buildYear = currentYearProvider()))
    val uiState: StateFlow<LamNhaUiState> = _uiState.asStateFlow()

    private var hasSeededBirthYear = false

    init {
        recompute()
        viewModelScope.launch {
            profileRepository.profile.collectLatest { profile ->
                val year = profile.birthDate?.year
                if (year != null && !hasSeededBirthYear) {
                    hasSeededBirthYear = true
                    _uiState.update { it.copy(birthYearText = year.toString()) }
                    recompute()
                }
            }
        }
    }

    fun updateBirthYear(text: String) {
        val digits = text.filter(Char::isDigit).take(4)
        _uiState.update { it.copy(birthYearText = digits) }
        if (digits.length == 4) {
            recompute()
        }
    }

    fun stepBuildYear(delta: Int) {
        _uiState.update { state ->
            val next = (state.buildYear + delta).coerceIn(LamNhaEngine.MIN_YEAR, LamNhaEngine.MAX_YEAR)
            state.copy(buildYear = next)
        }
        recompute()
    }

    fun selectBuildYear(year: Int) {
        _uiState.update {
            it.copy(buildYear = year.coerceIn(LamNhaEngine.MIN_YEAR, LamNhaEngine.MAX_YEAR))
        }
        recompute()
    }

    fun toggleBorrowedAges() {
        _uiState.update { it.copy(showBorrowedAges = !it.showBorrowedAges) }
    }

    private fun recompute() {
        _uiState.update { state ->
            val birth = state.birthYearText.trim().toIntOrNull()
                ?.takeIf { it in LamNhaEngine.MIN_YEAR..LamNhaEngine.MAX_YEAR }
                ?: return@update state.copy(evaluation = null, tenYearForecast = emptyList())
            val eval = LamNhaEngine.evaluate(birth, state.buildYear)
            val forecast = LamNhaEngine.forecastNextYears(birth, currentYearProvider(), span = 10)
            val borrowed = LamNhaEngine.recommendBorrowedAges(state.buildYear)
            state.copy(
                evaluation = eval,
                tenYearForecast = forecast,
                borrowedAges = borrowed,
            )
        }
    }
}
