package app.lichvannien.core.lunar

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Immutable Gregorian calendar date supporting the full 1900..2199 perpetual calendar window (109,573 days).
 */
data class IsoDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<IsoDate> {
    init {
        require(month in 1..12) { "Invalid month: $month" }
        require(day in 1..31) { "Invalid day: $day" }
    }

    val jdn: Int
        get() = LunarMath.jdFromDate(day, month, year)

    /** ISO-8601 day of week: 1 = Monday .. 7 = Sunday. */
    val dayOfWeek: Int
        get() = ((jdn % 7) + 7) % 7 + 1

    val isSunday: Boolean
        get() = dayOfWeek == 7

    fun plusDays(days: Int): IsoDate = LunarMath.jdToDate(jdn + days)

    fun minusDays(days: Int): IsoDate = plusDays(-days)

    fun toPagerIndex(): Int = (jdn - MIN_JDN).coerceIn(0, TOTAL_DAYS - 1)

    fun formatIso(): String =
        "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

    fun formatDisplayVi(): String =
        "${weekdayVi()}, ${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/$year"

    fun weekdayVi(): String = when (dayOfWeek) {
        1 -> "Thứ Hai"
        2 -> "Thứ Ba"
        3 -> "Thứ Tư"
        4 -> "Thứ Năm"
        5 -> "Thứ Sáu"
        6 -> "Thứ Bảy"
        else -> "Chủ Nhật"
    }

    fun weekdayEn(): String = when (dayOfWeek) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        else -> "Sunday"
    }

    override fun compareTo(other: IsoDate): Int = jdn.compareTo(other.jdn)

    companion object {
        const val MIN_YEAR = 1900
        const val MAX_YEAR = 2199
        val MIN_DATE = IsoDate(MIN_YEAR, 1, 1)
        val MAX_DATE = IsoDate(MAX_YEAR, 12, 31)
        val MIN_JDN: Int = LunarMath.jdFromDate(1, 1, MIN_YEAR)
        val MAX_JDN: Int = LunarMath.jdFromDate(31, 12, MAX_YEAR)
        val TOTAL_DAYS: Int = MAX_JDN - MIN_JDN + 1 // 109,573 days

        val VIETNAM_TIME_ZONE: TimeZone = TimeZone.of("Asia/Ho_Chi_Minh")

        fun fromJdn(jdn: Int): IsoDate = LunarMath.jdToDate(jdn)

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> 30
        }

        fun fromPagerIndex(index: Int): IsoDate =
            LunarMath.jdToDate(MIN_JDN + index.coerceIn(0, TOTAL_DAYS - 1))

        fun parseIsoOrNull(raw: String): IsoDate? {
            val parts = raw.trim().split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y == null || m == null || d == null) return null
            if (m !in 1..12 || d !in 1..31) return null
            val normalized = LunarMath.jdToDate(IsoDate(y, m, d).jdn)
            return if (normalized.year == y && normalized.month == m && normalized.day == d) {
                normalized.coerceIn(MIN_DATE, MAX_DATE)
            } else {
                null
            }
        }

        @OptIn(ExperimentalTime::class)
        fun todayInVietnam(): IsoDate {
            val local = Clock.System.now().toLocalDateTime(VIETNAM_TIME_ZONE).date
            return IsoDate(local.year, local.month.number, local.day)
        }
    }
}
