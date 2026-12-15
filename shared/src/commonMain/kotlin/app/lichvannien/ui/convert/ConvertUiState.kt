package app.lichvannien.ui.convert

import app.lichvannien.core.lunar.ConvertResult
import app.lichvannien.core.lunar.DateAddResult
import app.lichvannien.core.lunar.DateDeltaResult
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.SexagenaryMatch

enum class ConvertMode(val labelVi: String) {
    SOLAR_LUNAR("Âm ↔ Dương"),
    DATE_DISTANCE("Khoảng cách"),
    SEXAGENARY_YEARS("Đồng Can Chi"),
}

enum class ConvertDirection {
    SOLAR_TO_LUNAR,
    LUNAR_TO_SOLAR,
}

data class ConvertUiState(
    val mode: ConvertMode = ConvertMode.SOLAR_LUNAR,
    val direction: ConvertDirection = ConvertDirection.SOLAR_TO_LUNAR,
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean = false,
    val yearLeapMonthHint: Int? = null,
    val convertResult: ConvertResult,
    // Date Distance mode
    val distanceStart: IsoDate,
    val distanceEnd: IsoDate,
    val includeEndDate: Boolean = false,
    val deltaResult: DateDeltaResult,
    val addBaseDate: IsoDate,
    val addDeltaDays: Int = 49,
    val addResult: DateAddResult,
    // Sexagenary Years mode
    val selectedCanIndex: Int,
    val selectedChiIndex: Int,
    val sexagenaryMatch: SexagenaryMatch,
)
