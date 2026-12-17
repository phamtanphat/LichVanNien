package app.lichvannien.ui.week

import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.core.lunar.HoangDaoHours
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.core.lunar.TrucAndTaboo
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.staticdata.HolidayEntry
import app.lichvannien.data.staticdata.StaticContentRepository

data class WeekDayRowModel(
    val slotOffset: Int, // 0 = Monday .. 6 = Sunday
    val shortWeekdayLabel: String,
    val date: IsoDate,
    val lunar: LunarDate,
    val lunarSubscript: String,
    val dayCanChi: String,
    val isHoangDao: Boolean,
    val deityName: String,
    val topGoodHours: List<String>,
    val holidayNames: List<String>,
    val userItemCount: Int,
    val isInSupportedRange: Boolean,
)

data class WeekSummaryModel(
    val weekIndex: Int,
    val weekOfYear: Int,
    val headerTitle: String,
    val rangeSubtitle: String,
    val days: List<WeekDayRowModel>,
)

/**
 * Monday-first 7-day dual-calendar week builder across 1900-01-01..2199-12-31.
 */
object BuildWeekModel {
    val TOTAL_WEEKS: Int = (IsoDate.TOTAL_DAYS + 6) / 7

    private val SHORT_WEEKDAYS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    fun weekIndexForDate(date: IsoDate): Int {
        val clamped = date.coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)
        return ((clamped.jdn - IsoDate.MIN_JDN).coerceAtLeast(0)) / 7
    }

    fun mondayForWeekIndex(weekIndex: Int): IsoDate {
        val safeIdx = weekIndex.coerceIn(0, TOTAL_WEEKS - 1)
        return IsoDate.fromJdn(IsoDate.MIN_JDN + safeIdx * 7)
    }

    suspend fun build(
        weekIndex: Int,
        staticContent: StaticContentRepository,
        userItemsSource: DayUserItemsSource,
    ): WeekSummaryModel {
        val safeIdx = weekIndex.coerceIn(0, TOTAL_WEEKS - 1)
        val mondayJdn = IsoDate.MIN_JDN + safeIdx * 7
        val rawSlots = (0..6).map { offset ->
            val targetJdn = mondayJdn + offset
            val inRange = targetJdn in IsoDate.MIN_JDN..IsoDate.MAX_JDN
            val clampedJdn = targetJdn.coerceIn(IsoDate.MIN_JDN, IsoDate.MAX_JDN)
            val date = IsoDate.fromJdn(clampedJdn)
            val lunar = LunarCalendar.solarToLunar(date)
            Triple(offset, date to lunar, inRange)
        }

        val validDates = rawSlots.filter { it.third }.map { it.second.first }
        val lunarsByJdn = rawSlots.filter { it.third }.associate { it.second.first.jdn to it.second.second }
        val countsByJdn = userItemsSource.itemCountsForDates(validDates, lunarsByJdn)
        val allHolidays = runCatching { staticContent.getHolidays() }.getOrDefault(emptyList())

        val rows = rawSlots.map { (offset, pair, inRange) ->
            val (date, lunar) = pair
            val dayPair = CanChi.dayCanChi(date.jdn)
            val truc = TrucAndTaboo.evaluate(date.jdn, lunar)
            val topHours = HoangDaoHours.goodHoursForDay(dayPair.chiIndex)
                .take(3)
                .map { "${it.chiName} (${it.rangeLabel})" }
            val matchedHolidays = if (inRange) matchHolidays(allHolidays, date, lunar) else emptyList()
            val showMonthInSubscript = lunar.day == 1 || offset == 0
            val leapTag = if (lunar.isLeap) "N" else ""
            val subscript = if (showMonthInSubscript) "${lunar.day}/${lunar.month}$leapTag" else "${lunar.day}"

            WeekDayRowModel(
                slotOffset = offset,
                shortWeekdayLabel = SHORT_WEEKDAYS[offset],
                date = date,
                lunar = lunar,
                lunarSubscript = subscript,
                dayCanChi = dayPair.label,
                isHoangDao = truc.dayQuality == DayQuality.HOANG_DAO,
                deityName = truc.dayDeityName,
                topGoodHours = topHours,
                holidayNames = matchedHolidays,
                userItemCount = if (inRange) (countsByJdn[date.jdn] ?: 0) else 0,
                isInSupportedRange = inRange,
            )
        }

        val firstValid = rows.first { it.isInSupportedRange }.date
        val lastValid = rows.last { it.isInSupportedRange }.date
        val jan1Jdn = IsoDate(firstValid.year, 1, 1).jdn
        val weekOfYear = ((firstValid.jdn - jan1Jdn) / 7) + 1
        val rangeText = "${fmtDayMonth(firstValid)} – ${fmtDayMonth(lastValid)}/${lastValid.year}"

        return WeekSummaryModel(
            weekIndex = safeIdx,
            weekOfYear = weekOfYear,
            headerTitle = "Tuần $weekOfYear, ${firstValid.year}",
            rangeSubtitle = rangeText,
            days = rows,
        )
    }

    private fun fmtDayMonth(d: IsoDate): String =
        "${d.day.toString().padStart(2, '0')}/${d.month.toString().padStart(2, '0')}"

    private fun matchHolidays(
        holidays: List<HolidayEntry>,
        solar: IsoDate,
        lunar: LunarDate,
    ): List<String> = holidays.filter { h ->
        if (h.isLunar) {
            !lunar.isLeap && h.month == lunar.month && (
                (h.day == 0 && lunar.day == lunar.monthLength) ||
                    h.day == lunar.day ||
                    (h.month == 12 && h.day == 30 && lunar.monthLength == 29 && lunar.day == 29)
                )
        } else {
            h.month == solar.month && h.day == solar.day
        }
    }.map { it.name }
}
