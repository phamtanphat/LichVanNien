package app.lichvannien.ui.chonngay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.fengshui.ChonNgayDataSource
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.profile.ProfileDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChonNgayViewModel(
    private val useCase: ChonNgayDataSource,
    private val profileRepository: ProfileDataSource,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChonNgayUiState(startDate = todayProvider()))
    val uiState: StateFlow<ChonNgayUiState> = _uiState.asStateFlow()

    private var hasSeededOwnerYear = false

    init {
        viewModelScope.launch {
            val tasks = runCatching { useCase.getTasks() }.getOrDefault(emptyList())
            val firstId = tasks.firstOrNull { it.id == "khai-truong" }?.id
                ?: tasks.firstOrNull()?.id
                ?: "khai-truong"
            _uiState.update { it.copy(tasks = tasks, selectedTaskId = firstId) }
            runScan()
        }
        viewModelScope.launch {
            profileRepository.profile.collectLatest { profile ->
                val birthYear = profile.birthDate?.year
                if (birthYear != null && !hasSeededOwnerYear) {
                    hasSeededOwnerYear = true
                    _uiState.update {
                        it.copy(
                            ownerBirthYearText = birthYear.toString(),
                            filterByOwnerAge = true,
                        )
                    }
                    runScan()
                }
            }
        }
    }

    fun selectTask(taskId: String) {
        _uiState.update { it.copy(selectedTaskId = taskId) }
        runScan()
    }

    fun selectWindowDays(days: Int) {
        val safe = days.coerceIn(1, 180)
        _uiState.update { it.copy(windowDays = safe) }
        runScan()
    }

    fun advanceWindow() {
        _uiState.update { state ->
            val nextStart = IsoDate.fromJdn(state.startDate.jdn + state.windowDays)
            state.copy(startDate = nextStart)
        }
        runScan()
    }

    fun resetToToday() {
        _uiState.update { it.copy(startDate = todayProvider()) }
        runScan()
    }

    fun toggleHideHardTaboos(hide: Boolean) {
        _uiState.update { it.copy(hideHardTaboos = hide) }
        runScan()
    }

    fun toggleFilterByOwnerAge(enabled: Boolean) {
        _uiState.update { it.copy(filterByOwnerAge = enabled) }
        runScan()
    }

    fun updateOwnerBirthYear(text: String) {
        val digits = text.filter(Char::isDigit).take(4)
        _uiState.update { it.copy(ownerBirthYearText = digits) }
        if (digits.length == 4 || digits.isEmpty()) {
            runScan()
        }
    }

    private fun runScan() {
        val snapshot = _uiState.value
        if (snapshot.tasks.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val results = runCatching {
                useCase.scanAuspiciousDays(
                    taskId = snapshot.selectedTaskId,
                    startDate = snapshot.startDate,
                    dayCount = snapshot.windowDays,
                    ownerBirthYear = snapshot.effectiveOwnerBirthYear,
                    hideHardTaboos = snapshot.hideHardTaboos,
                )
            }.getOrDefault(emptyList())
            _uiState.update { it.copy(candidates = results, isScanning = false) }
        }
    }
}
