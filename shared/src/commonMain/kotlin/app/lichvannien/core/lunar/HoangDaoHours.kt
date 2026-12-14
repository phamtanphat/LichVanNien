package app.lichvannien.core.lunar

data class HourSlot(
    val chiIndex: Int, // 0=Tý .. 11=Hợi
    val chiName: String,
    val startHour: Int, // 23, 1, 3, ..., 21
    val endHour: Int, // 1, 3, 5, ..., 23
    val deityName: String,
    val isHoangDao: Boolean,
) {
    val rangeLabel: String
        get() = "${startHour}h–${endHour}h"
}

data class NextGoodHour(
    val slot: HourSlot,
    val isActiveNow: Boolean,
)

/**
 * 12-Deity Thanh Long rule for Giờ Hoàng Đạo (6 auspicious 2-hour windows per day).
 */
object HoangDaoHours {
    private val DEITIES = listOf(
        "Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước",
        "Kim Quỹ", "Thiên Đức", "Bạch Hổ", "Ngọc Đường",
        "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trần",
    )

    // Auspicious deity indices in the 12-Deity cycle: Thanh Long(0), Minh Đường(1), Kim Quỹ(4), Thiên Đức(5), Ngọc Đường(7), Tư Mệnh(10)
    private val AUSPICIOUS_DEITY_INDICES = setOf(0, 1, 4, 5, 7, 10)

    // Starting Chi index for Thanh Long based on (dayChiIndex % 6):
    // Tý/Ngọ -> Thân(8); Sửu/Mùi -> Tuất(10); Dần/Thân -> Tý(0); Mão/Dậu -> Dần(2); Thìn/Tuất -> Thìn(4); Tỵ/Hợi -> Ngọ(6)
    private val THANH_LONG_START_CHI = intArrayOf(8, 10, 0, 2, 4, 6)

    fun allHoursForDay(dayChiIndex: Int): List<HourSlot> {
        val startChi = THANH_LONG_START_CHI[((dayChiIndex % 6) + 6) % 6]
        return (0 until 12).map { chi ->
            val deityIdx = ((chi - startChi) % 12 + 12) % 12
            val startHour = if (chi == 0) 23 else chi * 2 - 1
            val endHour = if (chi == 0) 1 else chi * 2 + 1
            HourSlot(
                chiIndex = chi,
                chiName = CanChi.CHI[chi],
                startHour = startHour,
                endHour = endHour,
                deityName = DEITIES[deityIdx],
                isHoangDao = deityIdx in AUSPICIOUS_DEITY_INDICES,
            )
        }
    }

    fun goodHoursForDay(dayChiIndex: Int): List<HourSlot> =
        allHoursForDay(dayChiIndex).filter { it.isHoangDao }

    fun nextOrActiveGoodHour(dayChiIndex: Int, currentHour24: Int): NextGoodHour {
        val good = goodHoursForDay(dayChiIndex)
        val currentChi = if (currentHour24 == 23 || currentHour24 == 0) 0 else (currentHour24 + 1) / 2
        good.firstOrNull { it.chiIndex == currentChi }?.let {
            return NextGoodHour(slot = it, isActiveNow = true)
        }
        val upcoming = good.firstOrNull { it.chiIndex > currentChi } ?: good.first()
        return NextGoodHour(slot = upcoming, isActiveNow = false)
    }
}
