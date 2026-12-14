package app.lichvannien.core.lunar

enum class DayQuality {
    HOANG_DAO,
    HAC_DAO,
}

data class TrucAndTabooInfo(
    val trucName: String,
    val dayQuality: DayQuality,
    val dayDeityName: String,
    val taboos: List<String>,
)

/**
 * 12 Kiến Trừ (Trực), Ngày Hoàng Đạo/Hắc Đạo, and Vietnamese traditional Taboo Days
 * (Nguyệt Kỵ, Tam Nương, Sát Chủ, Thọ Tử).
 */
object TrucAndTaboo {
    private val TRUC_NAMES = listOf(
        "Kiến", "Trừ", "Mãn", "Bình", "Định", "Chấp",
        "Phá", "Nguy", "Thành", "Thu", "Khai", "Bế",
    )

    private val DEITIES = listOf(
        "Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước",
        "Kim Quỹ", "Thiên Đức", "Bạch Hổ", "Ngọc Đường",
        "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trần",
    )

    private val AUSPICIOUS_DEITY_INDICES = setOf(0, 1, 4, 5, 7, 10)

    // Starting day Chi for Thanh Long by lunarMonth (1..12):
    // Month 1,7 -> Tý(0); 2,8 -> Dần(2); 3,9 -> Thìn(4); 4,10 -> Ngọ(6); 5,11 -> Thân(8); 6,12 -> Tuất(10)
    private val MONTH_THANH_LONG_START = intArrayOf(0, 2, 4, 6, 8, 10)

    private val NGUYET_KY_DAYS = setOf(5, 14, 23)
    private val TAM_NUONG_DAYS = setOf(3, 7, 13, 18, 22, 27)

    // Sát Chủ day Chi index by lunar month 1..12 (traditional Ngọc Hạp Thông Thư table)
    private val SAT_CHU_CHI_BY_MONTH = intArrayOf(
        5, // Tháng 1: Tỵ
        0, // Tháng 2: Tý
        7, // Tháng 3: Mùi
        3, // Tháng 4: Mão
        8, // Tháng 5: Thân
        10, // Tháng 6: Tuất
        11, // Tháng 7: Hợi
        1, // Tháng 8: Sửu
        6, // Tháng 9: Ngọ
        9, // Tháng 10: Dậu
        2, // Tháng 11: Dần
        4, // Tháng 12: Thìn
    )

    // Thọ Tử day Chi index by lunar month 1..12
    private val THO_TU_CHI_BY_MONTH = intArrayOf(
        10, // Tháng 1: Tuất
        4, // Tháng 2: Thìn
        11, // Tháng 3: Hợi
        5, // Tháng 4: Tỵ
        0, // Tháng 5: Tý
        6, // Tháng 6: Ngọ
        1, // Tháng 7: Sửu
        7, // Tháng 8: Mùi
        2, // Tháng 9: Dần
        8, // Tháng 10: Thân
        3, // Tháng 11: Mão
        9, // Tháng 12: Dậu
    )

    fun evaluate(jdn: Int, lunar: LunarDate): TrucAndTabooInfo {
        val dayChi = CanChi.dayCanChi(jdn).chiIndex
        val solarMonthBranch = SolarTermMoment.solarMonthBranchIndex(jdn)
        val trucIndex = ((dayChi - solarMonthBranch) % 12 + 12) % 12

        val startChi = MONTH_THANH_LONG_START[(lunar.month - 1) % 6]
        val deityIdx = ((dayChi - startChi) % 12 + 12) % 12
        val quality = if (deityIdx in AUSPICIOUS_DEITY_INDICES) DayQuality.HOANG_DAO else DayQuality.HAC_DAO

        val taboos = buildList {
            if (lunar.day in NGUYET_KY_DAYS) add("Nguyệt Kỵ")
            if (lunar.day in TAM_NUONG_DAYS) add("Tam Nương")
            if (dayChi == SAT_CHU_CHI_BY_MONTH[lunar.month - 1]) add("Sát Chủ")
            if (dayChi == THO_TU_CHI_BY_MONTH[lunar.month - 1]) add("Thọ Tử")
        }

        return TrucAndTabooInfo(
            trucName = TRUC_NAMES[trucIndex],
            dayQuality = quality,
            dayDeityName = DEITIES[deityIdx],
            taboos = taboos,
        )
    }
}
