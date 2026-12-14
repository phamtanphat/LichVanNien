package app.lichvannien.core.lunar

data class CanChiPair(
    val canIndex: Int, // 0..9
    val chiIndex: Int, // 0..11
) {
    val can: String get() = CanChi.CAN[canIndex]
    val chi: String get() = CanChi.CHI[chiIndex]
    val label: String get() = "$can $chi"
    override fun toString(): String = label
}

data class FourPillars(
    val year: CanChiPair,
    val month: CanChiPair,
    val day: CanChiPair,
    val hourTy: CanChiPair,
)

/**
 * Vietnamese Sexagenary Cycle (Can Chi) calculations for Year, Month, Day, and Hour.
 */
object CanChi {
    val CAN = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

    fun yearCanChi(lunarYear: Int): CanChiPair {
        val can = ((lunarYear + 6) % 10 + 10) % 10
        val chi = ((lunarYear + 8) % 12 + 12) % 12
        return CanChiPair(can, chi)
    }

    fun monthCanChi(lunarYear: Int, lunarMonth: Int): CanChiPair {
        val can = ((lunarYear * 12 + lunarMonth + 3) % 10 + 10) % 10
        val chi = ((lunarMonth + 1) % 12 + 12) % 12
        return CanChiPair(can, chi)
    }

    fun dayCanChi(jdn: Int): CanChiPair {
        val can = ((jdn + 9) % 10 + 10) % 10
        val chi = ((jdn + 1) % 12 + 12) % 12
        return CanChiPair(can, chi)
    }

    /**
     * Hour Can Chi for a given day JDN and hour branch index (0 = Tý 23:00-01:00 .. 11 = Hợi 21:00-23:00).
     */
    fun hourCanChi(jdn: Int, hourChiIndex: Int): CanChiPair {
        val dayCan = dayCanChi(jdn).canIndex
        val tyCan = ((dayCan % 5) * 2) % 10
        val can = (tyCan + hourChiIndex) % 10
        val chi = ((hourChiIndex % 12) + 12) % 12
        return CanChiPair(can, chi)
    }

    fun fourPillars(jdn: Int, lunar: LunarDate): FourPillars = FourPillars(
        year = yearCanChi(lunar.year),
        month = monthCanChi(lunar.year, lunar.month),
        day = dayCanChi(jdn),
        hourTy = hourCanChi(jdn, 0),
    )
}
