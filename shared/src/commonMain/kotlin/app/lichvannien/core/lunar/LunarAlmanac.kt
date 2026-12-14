package app.lichvannien.core.lunar

import app.lichvannien.data.staticdata.HolidayEntry
import app.lichvannien.data.staticdata.NhiThapBatTuEntry
import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.data.staticdata.StaticContentRepository

data class DayAlmanac(
    val solar: IsoDate,
    val lunar: LunarDate,
    val fourPillars: FourPillars,
    val solarTerm: SolarTermInfo,
    val goodHours: List<HourSlot>,
    val trucAndTaboo: TrucAndTabooInfo,
    val holidays: List<HolidayEntry>,
    val quote: QuoteEntry?,
    val star28: NhiThapBatTuEntry?,
)

/**
 * High-level daily almanac facade combining astronomical computation with bundled static content.
 */
class LunarAlmanac(
    private val staticContent: StaticContentRepository,
) {
    suspend fun forDate(solar: IsoDate): DayAlmanac {
        val jdn = solar.jdn
        val lunar = LunarCalendar.solarToLunar(solar)
        val pillars = CanChi.fourPillars(jdn, lunar)
        val solarTerm = SolarTermMoment.forJdn(jdn)
        val goodHours = HoangDaoHours.goodHoursForDay(pillars.day.chiIndex)
        val trucAndTaboo = TrucAndTaboo.evaluate(jdn, lunar)

        val holidays = staticContent.getHolidays().filter { h ->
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

        val quotes = staticContent.getQuotes()
        val quote = if (quotes.isNotEmpty()) {
            val idx = ((jdn % quotes.size) + quotes.size) % quotes.size
            quotes[idx]
        } else {
            null
        }

        val stars28 = staticContent.getNhiThapBatTu()
        val star28 = if (stars28.size == 28) {
            val idx = ((jdn + 11) % 28 + 28) % 28
            stars28[idx]
        } else {
            null
        }

        return DayAlmanac(
            solar = solar,
            lunar = lunar,
            fourPillars = pillars,
            solarTerm = solarTerm,
            goodHours = goodHours,
            trucAndTaboo = trucAndTaboo,
            holidays = holidays,
            quote = quote,
            star28 = star28,
        )
    }
}
