package app.lichvannien.core.lunar

data class LunarYearBannerInfo(
    val gregorianYear: Int,
    val canChi: CanChiPair,
    val napAm: NapAmEntry,
    val leapMonth: Int?,
    val tetDate: IsoDate?,
    val tetSpanDates: Set<IsoDate>,
)

/**
 * Resolves Lunar New Year (Mùng 1..Mùng 3 Tết Nguyên Đán), Can-Chi, Nạp Âm, and leap-month summary
 * for any Gregorian year in 1900..2199.
 */
object LunarNewYearDays {
    fun forGregorianYear(year: Int): LunarYearBannerInfo {
        val safeYear = year.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
        val canChi = CanChi.yearCanChi(safeYear)
        val napAm = NapAm.forCanChi(canChi)
        val leapMonth = LunarCalendar.leapMonthOfYear(safeYear)
        val tetDay1 = LunarCalendar.lunarToSolarStrict(
            lunarDay = 1,
            lunarMonth = 1,
            lunarYear = safeYear,
            isLeap = false,
        )?.takeIf { it.year == safeYear && it in IsoDate.MIN_DATE..IsoDate.MAX_DATE }

        val tetSpan = if (tetDay1 != null) {
            (0..2).mapNotNull { offset ->
                val targetJdn = tetDay1.jdn + offset
                if (targetJdn in IsoDate.MIN_JDN..IsoDate.MAX_JDN) IsoDate.fromJdn(targetJdn) else null
            }.toSet()
        } else {
            emptySet()
        }

        return LunarYearBannerInfo(
            gregorianYear = safeYear,
            canChi = canChi,
            napAm = napAm,
            leapMonth = leapMonth,
            tetDate = tetDay1,
            tetSpanDates = tetSpan,
        )
    }
}
