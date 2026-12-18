package app.lichvannien.domain.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar

enum class RepeatRule(val labelVi: String) {
    NONE("Không lặp"),
    DAILY("Hằng ngày"),
    WEEKLY("Hằng tuần"),
    MONTHLY("Hằng tháng"),
    YEARLY("Hằng năm"),
    LUNAR_YEARLY("Hằng năm Âm"),
    ;

    companion object {
        fun fromStored(raw: String?): RepeatRule =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

data class RecurrenceSpec(
    val anchorDate: IsoDate,
    val isLunar: Boolean = false,
    val lunarDay: Int? = null,
    val lunarMonth: Int? = null,
    val lunarLeap: Boolean = false,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val repeatDaysMask: Int? = null,
    val repeatUntilDays: Int? = null,
    val excludedOccurrences: Set<String> = emptySet(),
)

/**
 * Pure KMP occurrence generator implementing Decision D2 for Vietnamese Lunar recurrence:
 * - Lunar day 30 falls back to day 29 in 29-day months.
 * - `LUNAR_YEARLY` with `lunarLeap == false` fires in the non-leap month.
 * - `LUNAR_YEARLY` with `lunarLeap == true` prefers the matching leap month when present,
 *   falling back to the non-leap month in years without that leap month.
 */
object EventOccurrences {

    fun occurrencesInRange(
        spec: RecurrenceSpec,
        fromDate: IsoDate,
        toDate: IsoDate,
    ): List<IsoDate> {
        if (toDate.jdn < fromDate.jdn) return emptyList()
        val endLimitJdn = spec.repeatUntilDays?.let { spec.anchorDate.jdn + it.coerceAtLeast(0) } ?: Int.MAX_VALUE
        val effectiveToJdn = minOf(toDate.jdn, endLimitJdn)
        val effectiveFromJdn = maxOf(fromDate.jdn, spec.anchorDate.jdn)
        if (effectiveToJdn < effectiveFromJdn) return emptyList()

        val rawCandidates = when (spec.repeatRule) {
            RepeatRule.NONE -> singleOccurrence(spec)
            RepeatRule.DAILY -> dailyOccurrences(effectiveFromJdn, effectiveToJdn)
            RepeatRule.WEEKLY -> weeklyOccurrences(spec, effectiveFromJdn, effectiveToJdn)
            RepeatRule.MONTHLY -> monthlyOccurrences(spec, effectiveFromJdn, effectiveToJdn)
            RepeatRule.YEARLY -> solarYearlyOccurrences(spec, fromDate.year - 1, toDate.year + 1)
            RepeatRule.LUNAR_YEARLY -> lunarYearlyOccurrences(spec, fromDate.year - 1, toDate.year + 1)
        }

        return rawCandidates
            .filter { date ->
                date.jdn in effectiveFromJdn..effectiveToJdn &&
                    date.formatIso() !in spec.excludedOccurrences
            }
            .distinctBy { it.jdn }
            .sortedBy { it.jdn }
    }

    fun nextOccurrenceOnOrAfter(
        spec: RecurrenceSpec,
        fromDate: IsoDate,
        horizonDays: Int = 400,
    ): IsoDate? {
        val toDate = IsoDate.fromJdn(
            (fromDate.jdn + horizonDays.coerceAtLeast(1)).coerceAtMost(IsoDate.MAX_JDN),
        )
        return occurrencesInRange(spec, fromDate, toDate).firstOrNull()
    }

    private fun singleOccurrence(spec: RecurrenceSpec): List<IsoDate> {
        if (!spec.isLunar) return listOf(spec.anchorDate)
        val lDay = spec.lunarDay ?: return listOf(spec.anchorDate)
        val lMonth = spec.lunarMonth ?: return listOf(spec.anchorDate)
        val anchorLunarYear = LunarCalendar.solarToLunar(spec.anchorDate).year
        val resolved = resolveLunarDateD2(lDay, lMonth, anchorLunarYear, spec.lunarLeap) ?: spec.anchorDate
        return listOf(resolved)
    }

    private fun dailyOccurrences(fromJdn: Int, toJdn: Int): List<IsoDate> {
        val count = (toJdn - fromJdn + 1).coerceAtMost(MAX_GENERATED_OCCURRENCES)
        return List(count) { offset -> IsoDate.fromJdn(fromJdn + offset) }
    }

    private fun weeklyOccurrences(
        spec: RecurrenceSpec,
        fromJdn: Int,
        toJdn: Int,
    ): List<IsoDate> {
        val mask = spec.repeatDaysMask?.takeIf { it > 0 }
            ?: (1 shl (spec.anchorDate.dayOfWeek - 1))
        val results = mutableListOf<IsoDate>()
        var jdn = fromJdn
        while (jdn <= toJdn && results.size < MAX_GENERATED_OCCURRENCES) {
            val date = IsoDate.fromJdn(jdn)
            val bit = 1 shl (date.dayOfWeek - 1)
            if ((mask and bit) != 0) {
                results += date
            }
            jdn += 1
        }
        return results
    }

    private fun monthlyOccurrences(
        spec: RecurrenceSpec,
        fromJdn: Int,
        toJdn: Int,
    ): List<IsoDate> {
        val start = IsoDate.fromJdn(fromJdn)
        val end = IsoDate.fromJdn(toJdn)
        val startMonthIdx = start.year * 12 + (start.month - 1)
        val endMonthIdx = end.year * 12 + (end.month - 1)
        return (startMonthIdx..endMonthIdx)
            .asSequence()
            .mapNotNull { mIdx ->
                val yr = mIdx / 12
                val mo = (mIdx % 12) + 1
                if (yr !in IsoDate.MIN_YEAR..IsoDate.MAX_YEAR) {
                    null
                } else {
                    val clampedDay = spec.anchorDate.day.coerceAtMost(IsoDate.daysInMonth(yr, mo))
                    IsoDate(yr, mo, clampedDay)
                }
            }
            .take(MAX_GENERATED_OCCURRENCES)
            .toList()
    }

    private fun solarYearlyOccurrences(
        spec: RecurrenceSpec,
        startYear: Int,
        endYear: Int,
    ): List<IsoDate> {
        val minY = startYear.coerceAtLeast(IsoDate.MIN_YEAR)
        val maxY = endYear.coerceAtMost(IsoDate.MAX_YEAR)
        return (minY..maxY).map { yr ->
            val clampedDay = spec.anchorDate.day.coerceAtMost(IsoDate.daysInMonth(yr, spec.anchorDate.month))
            IsoDate(yr, spec.anchorDate.month, clampedDay)
        }
    }

    private fun lunarYearlyOccurrences(
        spec: RecurrenceSpec,
        startYear: Int,
        endYear: Int,
    ): List<IsoDate> {
        val fallbackLunar = LunarCalendar.solarToLunar(spec.anchorDate)
        val lDay = spec.lunarDay ?: fallbackLunar.day
        val lMonth = spec.lunarMonth ?: fallbackLunar.month
        val minY = startYear.coerceAtLeast(IsoDate.MIN_YEAR)
        val maxY = endYear.coerceAtMost(IsoDate.MAX_YEAR)
        return (minY..maxY).mapNotNull { lunarYear ->
            resolveLunarDateD2(
                lunarDay = lDay,
                lunarMonth = lMonth,
                lunarYear = lunarYear,
                preferLeapMonth = spec.lunarLeap,
            )
        }
    }

    internal fun resolveLunarDateD2(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        preferLeapMonth: Boolean,
    ): IsoDate? {
        if (preferLeapMonth) {
            LunarCalendar.lunarToSolar(
                lunarDay = lunarDay,
                lunarMonth = lunarMonth,
                lunarYear = lunarYear,
                isLeap = true,
            )?.let { return it }
        }
        return LunarCalendar.lunarToSolar(
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            lunarYear = lunarYear,
            isLeap = false,
        )
    }

    private const val MAX_GENERATED_OCCURRENCES = 512
}
