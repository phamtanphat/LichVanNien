package app.lichvannien.ui.settings

import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.profile.ProfileIdentitySummary

data class PersonalProfileUiState(
    val displayName: String = "",
    val isLunarInput: Boolean = false,
    val dayInput: String = "",
    val monthInput: String = "",
    val yearInput: String = "",
    val isLeapMonthInput: Boolean = false,
    val birthHourChiIndex: Int? = null,
    val gender: ProfileGender = ProfileGender.MALE,
    val resolvedSolarDate: IsoDate? = null,
    val summary: ProfileIdentitySummary? = null,
    val hasSavedProfile: Boolean = false,
    val errorMessage: String? = null,
    val statusNotice: String? = null,
)
