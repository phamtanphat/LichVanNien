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

data class FullHourSlot(
    val slot: HourSlot,
    val canChi: CanChiPair,
    val lucNham: LucNhamPalace,
)

data class FullDayAlmanac(
    val base: DayAlmanac,
    val yearNapAm: NapAmEntry,
    val monthNapAm: NapAmEntry,
    val dayNapAm: NapAmEntry,
    val hourTyNapAm: NapAmEntry,
    val moonPhase: MoonPhaseInfo,
    val dayLucNham: LucNhamPalace,
    val allHours: List<FullHourSlot>,
    val directionsAndClash: DirectionsAndClashInfo,
    val suitableActivities: List<String>,
    val tabooActivities: List<String>,
    val goodStars: List<String>,
    val badStars: List<String>,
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
            // Index 0 = Hư Nhật Thử (Sunday); satisfies index % 7 == (jdn + 1) % 7.
            val idx = ((jdn + 15) % 28 + 28) % 28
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

    suspend fun fullForDate(solar: IsoDate): FullDayAlmanac {
        val base = forDate(solar)
        val jdn = solar.jdn
        val lunar = base.lunar
        val pillars = base.fourPillars

        val allHours = HoangDaoHours.allHoursForDay(pillars.day.chiIndex).map { slot ->
            FullHourSlot(
                slot = slot,
                canChi = CanChi.hourCanChi(jdn, slot.chiIndex),
                lucNham = LucNham.forHour(lunar.month, lunar.day, slot.chiIndex),
            )
        }

        val advice = DirectionsAndClash.adviceForTruc(base.trucAndTaboo.trucName)
        val monthIdx = (lunar.month - 1).coerceIn(0, 11)
        val goodStars = collectStars(
            monthlyData = staticContent.getGoodStarsByLunarMonth(),
            monthIdx = monthIdx,
            dayCan = pillars.day.canIndex,
            dayChi = pillars.day.chiIndex,
        )
        val badStars = collectStars(
            monthlyData = staticContent.getBadStarsByLunarMonth(),
            monthIdx = monthIdx,
            dayCan = pillars.day.canIndex,
            dayChi = pillars.day.chiIndex,
        )

        return FullDayAlmanac(
            base = base,
            yearNapAm = NapAm.forCanChi(pillars.year),
            monthNapAm = NapAm.forCanChi(pillars.month),
            dayNapAm = NapAm.forCanChi(pillars.day),
            hourTyNapAm = NapAm.forCanChi(pillars.hourTy),
            moonPhase = MoonPhase.forLunarDate(lunar),
            dayLucNham = LucNham.forDay(lunar.month, lunar.day),
            allHours = allHours,
            directionsAndClash = DirectionsAndClash.evaluate(pillars.day),
            suitableActivities = advice.suitable,
            tabooActivities = advice.taboo,
            goodStars = goodStars,
            badStars = badStars,
        )
    }

    private fun collectStars(
        monthlyData: List<app.lichvannien.data.staticdata.MonthlyStarsEntry>,
        monthIdx: Int,
        dayCan: Int,
        dayChi: Int,
    ): List<String> {
        val entry = monthlyData.getOrNull(monthIdx) ?: return emptyList()
        val fromCan = entry.can.getOrNull(dayCan).orEmpty()
        val fromChi = entry.chi.getOrNull(dayChi).orEmpty()
        return (fromCan + fromChi)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }
}
