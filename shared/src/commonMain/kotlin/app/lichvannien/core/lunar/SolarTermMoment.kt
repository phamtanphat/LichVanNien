package app.lichvannien.core.lunar

data class SolarTermInfo(
    val index: Int, // 0..23 starting at Xuân Phân (0°)
    val nameVi: String,
    val nameEn: String,
    val isTransitionDay: Boolean,
)

/**
 * 24 Vietnamese Solar Terms (Tiết Khí) keyed by apparent ecliptic longitude (15° sectors starting at 0° = Xuân Phân).
 */
object SolarTermMoment {
    private val TERMS_VI = listOf(
        "Xuân Phân", "Thanh Minh", "Cốc Vũ", "Lập Hạ", "Tiểu Mãn", "Mang Chủng",
        "Hạ Chí", "Tiểu Thử", "Đại Thử", "Lập Thu", "Xử Thử", "Bạch Lộ",
        "Thu Phân", "Hàn Lộ", "Sương Giáng", "Lập Đông", "Tiểu Tuyết", "Đại Tuyết",
        "Đông Chí", "Tiểu Hàn", "Đại Hàn", "Lập Xuân", "Vũ Thủy", "Kinh Trập",
    )

    private val TERMS_EN = listOf(
        "Spring Equinox", "Pure Brightness", "Grain Rain", "Start of Summer", "Grain Buds", "Grain in Ear",
        "Summer Solstice", "Minor Heat", "Major Heat", "Start of Autumn", "End of Heat", "White Dew",
        "Autumn Equinox", "Cold Dew", "Frost's Descent", "Start of Winter", "Minor Snow", "Major Snow",
        "Winter Solstice", "Minor Cold", "Major Cold", "Start of Spring", "Rain Water", "Awakening of Insects",
    )

    fun forJdn(jdn: Int, timeZone: Double = LunarMath.VIETNAM_TZ_HOURS): SolarTermInfo {
        val currentIdx = LunarMath.getSolarTermIndex(jdn, timeZone)
        val prevIdx = LunarMath.getSolarTermIndex(jdn - 1, timeZone)
        return SolarTermInfo(
            index = currentIdx,
            nameVi = TERMS_VI[currentIdx],
            nameEn = TERMS_EN[currentIdx],
            isTransitionDay = currentIdx != prevIdx,
        )
    }

    /**
     * Solar-term month branch index (0=Tý .. 11=Hợi) used for 12 Kiến Trừ (Trực).
     * Lập Xuân (21) -> Dần (2), Kinh Trập (23) -> Mão (3), ..., Tiểu Hàn (19) -> Sửu (1).
     */
    fun solarMonthBranchIndex(jdn: Int, timeZone: Double = LunarMath.VIETNAM_TZ_HOURS): Int {
        val idx = LunarMath.getSolarTermIndex(jdn, timeZone)
        // Shift so Lập Xuân (21) = 0 -> Dần (2)
        val monthsFromLapXuan = ((idx - 21 + 24) % 24) / 2
        return (monthsFromLapXuan + 2) % 12
    }
}
