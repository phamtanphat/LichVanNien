package app.lichvannien.domain.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate

data class PastEventRecord(
    val id: String,
    val title: String,
    val location: String?,
    val notes: String?,
    val anchorDate: IsoDate,
    val isLunar: Boolean,
    val lunarDay: Int?,
    val lunarMonth: Int?,
    val lunarLeap: Boolean,
    val repeatRule: RepeatRule,
    val repeatDaysMask: Int?,
    val repeatUntilDays: Int?,
    val excludedOccurrences: Set<String>,
    val categoryId: String?,
)

data class PastEventOccurrence(
    val eventId: String,
    val title: String,
    val occurrenceDate: IsoDate,
    val lunarDate: LunarDate,
    val daysElapsed: Int,
    val yearsElapsed: Int,
    val isLunar: Boolean,
    val categoryId: String?,
    val repeatRule: RepeatRule,
)

data class PastEventsMonthGroup(
    val year: Int,
    val month: Int,
    val headerVi: String,
    val items: List<PastEventOccurrence>,
)

/**
 * Projects reverse-chronological past occurrences over a bounded backward window
 * (`[today - windowMonths, today - 1 day]`). Collapses `DAILY` recurring series to
 * their most recent past occurrence so daily items do not flood the history view.
 */
object PastEventsList {

    fun project(
        records: List<PastEventRecord>,
        today: IsoDate,
        windowMonths: Int = DEFAULT_WINDOW_MONTHS,
    ): List<PastEventOccurrence> {
        if (records.isEmpty()) return emptyList()
        val yesterday = today.plusDays(-1).coerceAtLeast(IsoDate.MIN_DATE)
        if (yesterday.jdn >= today.jdn) return emptyList()
        val windowDays = windowMonths.coerceAtLeast(1) * DAYS_PER_MONTH
        val fromDate = IsoDate.fromJdn((today.jdn - windowDays).coerceAtLeast(IsoDate.MIN_JDN))

        val results = mutableListOf<PastEventOccurrence>()
        for (record in records) {
            val spec = RecurrenceSpec(
                anchorDate = record.anchorDate,
                isLunar = record.isLunar,
                lunarDay = record.lunarDay,
                lunarMonth = record.lunarMonth,
                lunarLeap = record.lunarLeap,
                repeatRule = record.repeatRule,
                repeatDaysMask = record.repeatDaysMask,
                repeatUntilDays = record.repeatUntilDays,
                excludedOccurrences = record.excludedOccurrences,
            )
            val occs = EventOccurrences.occurrencesInRange(
                spec = spec,
                fromDate = fromDate,
                toDate = yesterday,
            )
            val trimmed = if (record.repeatRule == RepeatRule.DAILY) {
                occs.takeLast(1)
            } else {
                occs
            }
            for (date in trimmed) {
                val daysElapsed = (today.jdn - date.jdn).coerceAtLeast(1)
                val yearsElapsed = (date.year - record.anchorDate.year).coerceAtLeast(0)
                results += PastEventOccurrence(
                    eventId = record.id,
                    title = record.title,
                    occurrenceDate = date,
                    lunarDate = LunarCalendar.solarToLunar(date),
                    daysElapsed = daysElapsed,
                    yearsElapsed = yearsElapsed,
                    isLunar = record.isLunar,
                    categoryId = record.categoryId,
                    repeatRule = record.repeatRule,
                )
            }
        }

        return results.sortedWith(
            compareByDescending<PastEventOccurrence> { it.occurrenceDate.jdn }
                .thenBy { it.title },
        )
    }

    fun groupByYearMonth(items: List<PastEventOccurrence>): List<PastEventsMonthGroup> =
        items
            .groupBy { it.occurrenceDate.year to it.occurrenceDate.month }
            .entries
            .sortedWith(
                compareByDescending<Map.Entry<Pair<Int, Int>, List<PastEventOccurrence>>> { it.key.first }
                    .thenByDescending { it.key.second },
            )
            .map { (ym, list) ->
                val (year, month) = ym
                PastEventsMonthGroup(
                    year = year,
                    month = month,
                    headerVi = "Tháng $month/$year",
                    items = list,
                )
            }

    const val DEFAULT_WINDOW_MONTHS = 24
    private const val DAYS_PER_MONTH = 30
}
