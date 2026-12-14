package app.lichvannien.ui.month

import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.core.lunar.TrucAndTaboo
import app.lichvannien.data.staticdata.HolidayEntry

data class YearMonthKey(
    val year: Int,
    val month: Int,
) : Comparable<YearMonthKey> {
    init {
        require(year in MIN_YEAR..MAX_YEAR) { "Year out of range: $year" }
        require(month in 1..12) { "Month out of range: $month" }
    }

    fun toPagerIndex(): Int = (year - MIN_YEAR) * MONTHS_PER_YEAR + (month - 1)

    fun plusMonths(delta: Int): YearMonthKey =
        fromPagerIndex((toPagerIndex() + delta).coerceIn(0, TOTAL_MONTHS - 1))

    fun minusMonths(delta: Int): YearMonthKey = plusMonths(-delta)

    override fun compareTo(other: YearMonthKey): Int =
        compareValuesBy(this, other, YearMonthKey::year, YearMonthKey::month)

    companion object {
        const val MIN_YEAR: Int = 1900
        const val MAX_YEAR: Int = 2199
        private const val MONTHS_PER_YEAR: Int = 12
        const val TOTAL_MONTHS: Int = (MAX_YEAR - MIN_YEAR + 1) * MONTHS_PER_YEAR

        fun fromDate(date: IsoDate): YearMonthKey = YearMonthKey(date.year, date.month)

        fun fromPagerIndex(index: Int): YearMonthKey {
            val clamped = index.coerceIn(0, TOTAL_MONTHS - 1)
            val year = MIN_YEAR + clamped / MONTHS_PER_YEAR
            val month = (clamped % MONTHS_PER_YEAR) + 1
            return YearMonthKey(year, month)
        }
    }
}

data class MonthCellModel(
    val date: IsoDate,
    val lunar: LunarDate,
    val inCurrentMonth: Boolean,
    val isSunday: Boolean,
    val isHoangDao: Boolean,
    val lunarLabel: String,
    val isLunarMonthStart: Boolean,
    val isFullMoon: Boolean,
    val hasHoliday: Boolean,
    val userItemCount: Int,
) {
    val hasMarker: Boolean
        get() = hasHoliday || userItemCount > 0
}

data class MonthGridData(
    val yearMonth: YearMonthKey,
    val cells: List<MonthCellModel>,
    val lunarRangeSubtitle: String,
)

/**
 * Pure Monday-first 7×6 (42-cell) dual Solar–Lunar month grid builder.
 * Computes all 42 cells for any month in `1900-01..2199-12` in `< 5ms`.
 */
object BuildMonthGrid {
    const val GRID_CELL_COUNT: Int = 42
    private const val FULL_MOON_DAY: Int = 15

    fun visibleDatesFor(yearMonth: YearMonthKey): List<IsoDate> {
        val firstOfMonth = IsoDate(yearMonth.year, yearMonth.month, 1)
        val leadingDays = firstOfMonth.dayOfWeek - 1 // Monday = 1 -> 0 leading days
        val gridStart = firstOfMonth.minusDays(leadingDays)
        return List(GRID_CELL_COUNT) { idx -> gridStart.plusDays(idx) }
    }

    fun build(
        yearMonth: YearMonthKey,
        holidays: List<HolidayEntry>,
        userItemCounts: Map<Int, Int> = emptyMap(),
    ): MonthGridData {
        val dates = visibleDatesFor(yearMonth)
        val cells = dates.mapIndexed { index, date ->
            val lunar = LunarCalendar.solarToLunar(date)
            val truc = TrucAndTaboo.evaluate(date.jdn, lunar)
            val inCurrentMonth = date.year == yearMonth.year && date.month == yearMonth.month
            val showMonthSuffix = index == 0 || lunar.day == 1
            val lunarLabel = if (showMonthSuffix) {
                val leapSuffix = if (lunar.isLeap) "N" else ""
                "${lunar.day}/${lunar.month}$leapSuffix"
            } else {
                lunar.day.toString()
            }
            val hasHoliday = holidays.any { h -> matchesHoliday(h, date, lunar) }
            MonthCellModel(
                date = date,
                lunar = lunar,
                inCurrentMonth = inCurrentMonth,
                isSunday = date.isSunday,
                isHoangDao = truc.dayQuality == DayQuality.HOANG_DAO,
                lunarLabel = lunarLabel,
                isLunarMonthStart = lunar.day == 1,
                isFullMoon = lunar.day == FULL_MOON_DAY,
                hasHoliday = hasHoliday,
                userItemCount = userItemCounts[date.jdn] ?: 0,
            )
        }

        val subtitle = buildLunarSubtitle(cells)
        return MonthGridData(
            yearMonth = yearMonth,
            cells = cells,
            lunarRangeSubtitle = subtitle,
        )
    }

    private fun buildLunarSubtitle(cells: List<MonthCellModel>): String {
        val inMonth = cells.filter { it.inCurrentMonth }
        val first = inMonth.firstOrNull()?.lunar ?: return ""
        val last = inMonth.lastOrNull()?.lunar ?: first
        val yearLabel = CanChi.yearCanChi(last.year).label

        fun monthTag(l: LunarDate): String =
            if (l.isLeap) "${l.month} Nhuận" else "${l.month}"

        return if (first.month == last.month && first.isLeap == last.isLeap) {
            "Tháng ${monthTag(first)} Âm lịch ($yearLabel)"
        } else {
            "Tháng ${monthTag(first)} – ${monthTag(last)} Âm lịch ($yearLabel)"
        }
    }

    private fun matchesHoliday(h: HolidayEntry, solar: IsoDate, lunar: LunarDate): Boolean =
        if (h.isLunar) {
            !lunar.isLeap && h.month == lunar.month && (
                (h.day == 0 && lunar.day == lunar.monthLength) ||
                    h.day == lunar.day ||
                    (h.month == 12 && h.day == 30 && lunar.monthLength == 29 && lunar.day == 29)
                )
        } else {
            h.month == solar.month && h.day == solar.day
        }
}
