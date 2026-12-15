package app.lichvannien.core.lunar

import app.lichvannien.data.staticdata.HolidayEntry

data class ResolvedHolidayItem(
    val holiday: HolidayEntry,
    val solarDate: IsoDate,
    val lunarDate: LunarDate,
    val daysFromToday: Int,
    val isPinned: Boolean,
    val isShortGiaoThuaAdjusted: Boolean = false,
) {
    val stableKey: String
        get() = "${holiday.id}:${solarDate.formatIso()}"
}

/**
 * Resolves all bundled Vietnamese Solar & Lunar holidays for a target Gregorian year (1900..2199),
 * including cross-year lunar dates and 29-day Giao Thừa (tháng Chạp thiếu) adjustments.
 */
object YearHolidays {
    fun resolveForGregorianYear(
        holidays: List<HolidayEntry>,
        gregorianYear: Int,
        today: IsoDate,
        pinnedIds: Set<Int> = emptySet(),
    ): List<ResolvedHolidayItem> {
        val safeYear = gregorianYear.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
        val resolved = mutableListOf<ResolvedHolidayItem>()

        for (holiday in holidays) {
            if (!holiday.isLunar) {
                resolveSolar(holiday, safeYear)?.let { solar ->
                    resolved += buildItem(
                        holiday = holiday,
                        solar = solar,
                        today = today,
                        isPinned = holiday.id in pinnedIds,
                        adjusted = false,
                    )
                }
            } else {
                for (lunarYear in (safeYear - 1)..(safeYear + 1)) {
                    val match = resolveLunar(holiday, lunarYear) ?: continue
                    if (match.first.year == safeYear && match.first in IsoDate.MIN_DATE..IsoDate.MAX_DATE) {
                        resolved += buildItem(
                            holiday = holiday,
                            solar = match.first,
                            today = today,
                            isPinned = holiday.id in pinnedIds,
                            adjusted = match.second,
                        )
                    }
                }
            }
        }

        return resolved
            .distinctBy { it.stableKey }
            .sortedWith(compareBy<ResolvedHolidayItem> { it.solarDate.jdn }.thenBy { it.holiday.id })
    }

    private fun resolveSolar(holiday: HolidayEntry, year: Int): IsoDate? {
        if (holiday.month !in 1..12) return null
        val maxDay = LunarCalendar.daysInSolarMonth(year, holiday.month)
        if (holiday.day !in 1..maxDay) return null
        return IsoDate(year, holiday.month, holiday.day)
    }

    private fun resolveLunar(holiday: HolidayEntry, lunarYear: Int): Pair<IsoDate, Boolean>? {
        if (holiday.month !in 1..12) return null
        val isLastDayOfMonth = holiday.day == 0 || (holiday.month == 12 && holiday.day == 30)
        return if (isLastDayOfMonth) {
            val firstDay = LunarCalendar.lunarToSolarStrict(
                lunarDay = 1,
                lunarMonth = holiday.month,
                lunarYear = lunarYear,
                isLeap = false,
            ) ?: return null
            val monthLength = LunarCalendar.solarToLunar(firstDay).monthLength
            val targetDay = if (holiday.day == 0) monthLength else minOf(holiday.day, monthLength)
            val solar = firstDay.plusDays(targetDay - 1)
            solar to (monthLength == 29)
        } else {
            val solar = LunarCalendar.lunarToSolarStrict(
                lunarDay = holiday.day,
                lunarMonth = holiday.month,
                lunarYear = lunarYear,
                isLeap = false,
            ) ?: return null
            solar to false
        }
    }

    private fun buildItem(
        holiday: HolidayEntry,
        solar: IsoDate,
        today: IsoDate,
        isPinned: Boolean,
        adjusted: Boolean,
    ): ResolvedHolidayItem = ResolvedHolidayItem(
        holiday = holiday,
        solarDate = solar,
        lunarDate = LunarCalendar.solarToLunar(solar),
        daysFromToday = solar.jdn - today.jdn,
        isPinned = isPinned,
        isShortGiaoThuaAdjusted = adjusted,
    )
}
