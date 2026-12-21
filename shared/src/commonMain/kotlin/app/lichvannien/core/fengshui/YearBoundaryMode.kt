package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.SolarTermMoment

/**
 * Year-boundary convention for Vietnamese age, Bát Trạch Cung Phi, and Nạp Âm calculations.
 */
enum class YearBoundaryMode(
    val labelVi: String,
    val shortLabelVi: String,
    val descriptionVi: String,
) {
    TET(
        labelVi = "Tết Nguyên Đán",
        shortLabelVi = "Theo Tết",
        descriptionVi = "Mặc định dân gian Việt: tính năm tuổi theo mùng 1 Tết Âm lịch.",
    ),
    LAP_XUAN(
        labelVi = "Tiết Lập Xuân",
        shortLabelVi = "Lập Xuân",
        descriptionVi = "Chuẩn tiết khí mệnh lý: năm mới chuyển vào ngày Lập Xuân (~4/2 Dương lịch).",
    ),
    ;

    /**
     * Resolves the effective lunar/metaphysical birth year for a given solar [birthDate].
     */
    fun resolveBirthYear(birthDate: IsoDate): Int = when (this) {
        TET -> LunarCalendar.solarToLunar(birthDate).year
        LAP_XUAN -> {
            // In Jan/Feb, solar term indices 18 (Đông Chí), 19 (Tiểu Hàn), 20 (Đại Hàn) precede Lập Xuân (21).
            val termIdx = SolarTermMoment.forJdn(birthDate.jdn).index
            if (birthDate.month <= 2 && termIdx in 18..20) {
                birthDate.year - 1
            } else {
                birthDate.year
            }
        }
    }
}
