package app.lichvannien.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.profile.PersonalProfile
import app.lichvannien.data.profile.ProfileDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PersonalProfileViewModel(
    private val repository: ProfileDataSource,
) : ViewModel() {

    private var hydratedFromStore = false

    private val _uiState = MutableStateFlow(PersonalProfileUiState())
    val uiState: StateFlow<PersonalProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.profile.collect { stored ->
                if (!hydratedFromStore) {
                    hydratedFromStore = true
                    val date = stored.birthDate
                    _uiState.value = PersonalProfileUiState(
                        displayName = stored.displayName,
                        isLunarInput = false,
                        dayInput = date?.day?.toString().orEmpty(),
                        monthInput = date?.month?.toString().orEmpty(),
                        yearInput = date?.year?.toString().orEmpty(),
                        birthHourChiIndex = stored.birthHourChiIndex,
                        gender = stored.gender,
                        resolvedSolarDate = date,
                        summary = stored.computeIdentitySummary(),
                        hasSavedProfile = stored.isConfigured,
                    )
                } else {
                    _uiState.update { it.copy(hasSavedProfile = stored.isConfigured) }
                }
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(displayName = name.take(80), statusNotice = null) }
    }

    fun onToggleCalendarMode(lunarMode: Boolean) {
        val state = _uiState.value
        if (state.isLunarInput == lunarMode) return
        val currentSolar = state.resolvedSolarDate
        if (currentSolar != null) {
            if (lunarMode) {
                val lunar = LunarCalendar.solarToLunar(currentSolar)
                _uiState.update {
                    it.copy(
                        isLunarInput = true,
                        dayInput = lunar.day.toString(),
                        monthInput = lunar.month.toString(),
                        yearInput = lunar.year.toString(),
                        isLeapMonthInput = lunar.isLeap,
                        errorMessage = null,
                        statusNotice = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLunarInput = false,
                        dayInput = currentSolar.day.toString(),
                        monthInput = currentSolar.month.toString(),
                        yearInput = currentSolar.year.toString(),
                        isLeapMonthInput = false,
                        errorMessage = null,
                        statusNotice = null,
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    isLunarInput = lunarMode,
                    isLeapMonthInput = false,
                    errorMessage = null,
                    statusNotice = null,
                )
            }
        }
        recomputeLiveSummary()
    }

    fun onDayChanged(raw: String) {
        _uiState.update { it.copy(dayInput = raw.filter(Char::isDigit).take(2), statusNotice = null) }
        recomputeLiveSummary()
    }

    fun onMonthChanged(raw: String) {
        _uiState.update { it.copy(monthInput = raw.filter(Char::isDigit).take(2), statusNotice = null) }
        recomputeLiveSummary()
    }

    fun onYearChanged(raw: String) {
        _uiState.update { it.copy(yearInput = raw.filter(Char::isDigit).take(4), statusNotice = null) }
        recomputeLiveSummary()
    }

    fun onToggleLeapMonth(isLeap: Boolean) {
        _uiState.update { it.copy(isLeapMonthInput = isLeap, statusNotice = null) }
        recomputeLiveSummary()
    }

    fun onSelectBirthHour(chiIndex: Int?) {
        _uiState.update { it.copy(birthHourChiIndex = chiIndex, statusNotice = null) }
        recomputeLiveSummary()
    }

    fun onSelectGender(gender: ProfileGender) {
        _uiState.update { it.copy(gender = gender, statusNotice = null) }
        recomputeLiveSummary()
    }

    fun onSaveProfile() {
        recomputeLiveSummary()
        val state = _uiState.value
        val solar = state.resolvedSolarDate
        if (solar == null) {
            _uiState.update {
                it.copy(errorMessage = "Vui lòng nhập ngày tháng năm sinh hợp lệ (1900–2199).")
            }
            return
        }
        val model = PersonalProfile(
            displayName = state.displayName.trim(),
            birthDate = solar,
            birthHourChiIndex = state.birthHourChiIndex,
            gender = state.gender,
        )
        viewModelScope.launch {
            repository.saveProfile(model)
            _uiState.update {
                it.copy(
                    hasSavedProfile = true,
                    errorMessage = null,
                    statusNotice = "Đã lưu hồ sơ ngày sinh trên thiết bị.",
                )
            }
        }
    }

    fun onClearProfile() {
        viewModelScope.launch {
            repository.clearProfile()
            _uiState.value = PersonalProfileUiState(
                statusNotice = "Đã xóa hồ sơ ngày sinh khỏi thiết bị.",
            )
        }
    }

    private fun recomputeLiveSummary() {
        val state = _uiState.value
        val d = state.dayInput.toIntOrNull()
        val m = state.monthInput.toIntOrNull()
        val y = state.yearInput.toIntOrNull()
        val hasCompleteDate = d != null && m != null && y != null
        if (!hasCompleteDate || y !in 1900..2199) {
            _uiState.update { it.copy(resolvedSolarDate = null, summary = null, errorMessage = null) }
            return
        }
        val solar = if (state.isLunarInput) {
            LunarCalendar.lunarToSolarStrict(
                lunarDay = d,
                lunarMonth = m,
                lunarYear = y,
                isLeap = state.isLeapMonthInput,
            )
        } else {
            val iso = "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
            IsoDate.parseIsoOrNull(iso)
        }
        if (solar == null) {
            _uiState.update {
                it.copy(
                    resolvedSolarDate = null,
                    summary = null,
                    errorMessage = "Ngày tháng chưa hợp lệ cho năm $y.",
                )
            }
            return
        }
        val draft = PersonalProfile(
            displayName = state.displayName,
            birthDate = solar,
            birthHourChiIndex = state.birthHourChiIndex,
            gender = state.gender,
        )
        _uiState.update {
            it.copy(
                resolvedSolarDate = solar,
                summary = draft.computeIdentitySummary(),
                errorMessage = null,
            )
        }
    }
}
