package app.lichvannien.ui.year

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarNewYearDays
import app.lichvannien.core.lunar.LunarYearBannerInfo

data class MiniMonthCell(
    val dayOfMonth: Int?, // null for leading/trailing empty cells
    val isSunday: Boolean = false,
    val isToday: Boolean = false,
    val isTetOrMajorHoliday: Boolean = false,
    val isMung1OrRam: Boolean = false,
)

data class MiniMonthModel(
    val year: Int,
    val month: Int,
    val titleVi: String,
    val lunarHintVi: String,
    val firstDayIso: IsoDate,
    val cells: List<MiniMonthCell>, // 42 Monday-aligned cells
)

data class YearOverviewModel(
    val year: Int,
    val banner: LunarYearBannerInfo,
    val months: List<MiniMonthModel>,
)

/**
 * Lightweight 12-month whole-year builder (< 8ms per year).
 */
object BuildYearGrid {

    private val MAJOR_SOLAR_HOLIDAYS = setOf(
        1 to 1, // Tết Dương lịch
        4 to 30, // Giải phóng miền Nam
        5 to 1, // Quốc tế Lao động
        9 to 2, // Quốc khánh
    )

    fun build(
        year: Int,
        today: IsoDate,
    ): YearOverviewModel {
        val safeYear = year.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR)
        val banner = LunarNewYearDays.forGregorianYear(safeYear)
        val months = (1..12).map { month ->
            buildMiniMonth(
                year = safeYear,
                month = month,
                today = today,
                tetSpan = banner.tetSpanDates,
            )
        }
        return YearOverviewModel(
            year = safeYear,
            banner = banner,
            months = months,
        )
    }

    private fun buildMiniMonth(
        year: Int,
        month: Int,
        today: IsoDate,
        tetSpan: Set<IsoDate>,
    ): MiniMonthModel {
        val firstDay = IsoDate(year, month, 1)
        val daysInMonth = LunarCalendar.daysInSolarMonth(year, month)
        val leadingBlanks = firstDay.dayOfWeek - 1 // Monday = 1 -> 0 blanks
        val firstLunar = LunarCalendar.solarToLunar(firstDay)
        val lastLunar = LunarCalendar.solarToLunar(IsoDate(year, month, daysInMonth))
        val lunarHint = if (firstLunar.month == lastLunar.month && firstLunar.isLeap == lastLunar.isLeap) {
            "Tháng ${firstLunar.month}${if (firstLunar.isLeap) "N" else ""} ÂL"
        } else {
            "T${firstLunar.month}${if (firstLunar.isLeap) "N" else ""}–T${lastLunar.month}${if (lastLunar.isLeap) "N" else ""} ÂL"
        }

        val cells = (0 until 42).map { idx ->
            val dayNum = idx - leadingBlanks + 1
            if (dayNum !in 1..daysInMonth) {
                MiniMonthCell(dayOfMonth = null)
            } else {
                val date = IsoDate(year, month, dayNum)
                val lunar = LunarCalendar.solarToLunar(date)
                val isMajorSolar = (month to dayNum) in MAJOR_SOLAR_HOLIDAYS
                val isHungKings = !lunar.isLeap && lunar.month == 3 && lunar.day == 10
                MiniMonthCell(
                    dayOfMonth = dayNum,
                    isSunday = idx % 7 == 6,
                    isToday = date == today,
                    isTetOrMajorHoliday = date in tetSpan || isMajorSolar || isHungKings,
                    isMung1OrRam = lunar.day == 1 || lunar.day == 15,
                )
            }
        }

        return MiniMonthModel(
            year = year,
            month = month,
            titleVi = "Tháng $month",
            lunarHintVi = lunarHint,
            firstDayIso = firstDay,
            cells = cells,
        )
    }
}
