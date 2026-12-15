package app.lichvannien.core.lunar

import kotlin.math.floor

/**
 * Bidirectional Vietnamese Lunar ↔ Solar calendar conversion (UTC+7, 1900..2199).
 */
object LunarCalendar {

    fun solarToLunar(
        date: IsoDate,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): LunarDate = solarToLunar(date.day, date.month, date.year, timeZone)

    fun solarToLunar(
        dd: Int,
        mm: Int,
        yy: Int,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): LunarDate {
        val dayNumber = LunarMath.jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthIndex = k + 1
        var monthStart = LunarMath.getNewMoonDay(monthIndex, timeZone)
        while (monthStart > dayNumber) {
            monthIndex -= 1
            monthStart = LunarMath.getNewMoonDay(monthIndex, timeZone)
        }
        var nextMonthStart = LunarMath.getNewMoonDay(monthIndex + 1, timeZone)
        while (nextMonthStart <= dayNumber) {
            monthIndex += 1
            monthStart = nextMonthStart
            nextMonthStart = LunarMath.getNewMoonDay(monthIndex + 1, timeZone)
        }
        val monthLength = nextMonthStart - monthStart

        var a11 = LunarMath.getLunarMonth11(yy, timeZone)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = LunarMath.getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = LunarMath.getLunarMonth11(yy + 1, timeZone)
        }

        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = LunarMath.getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        if (lunarMonth >= 11 && diff < 4) {
            return LunarDate(
                day = lunarDay,
                month = lunarMonth,
                year = lunarYear - 1,
                isLeap = lunarLeap,
                monthLength = monthLength,
            )
        }
        return LunarDate(
            day = lunarDay,
            month = lunarMonth,
            year = lunarYear,
            isLeap = lunarLeap,
            monthLength = monthLength,
        )
    }

    /**
     * Converts a Vietnamese Lunar date to its corresponding Solar [IsoDate].
     * Returns null if the requested leap month or day 30 does not exist in that lunar year.
     */
    fun lunarToSolarStrict(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        isLeap: Boolean = false,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): IsoDate? {
        if (lunarMonth !in 1..12 || lunarDay !in 1..30) return null
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = LunarMath.getLunarMonth11(lunarYear - 1, timeZone)
            b11 = LunarMath.getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = LunarMath.getLunarMonth11(lunarYear, timeZone)
            b11 = LunarMath.getLunarMonth11(lunarYear + 1, timeZone)
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = LunarMath.getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (isLeap && lunarMonth != leapMonth) {
                return null
            } else if (isLeap || off >= leapOff) {
                off += 1
            }
        } else if (isLeap) {
            return null
        }

        val monthStart = LunarMath.getNewMoonDay(k + off, timeZone)
        val nextMonthStart = LunarMath.getNewMoonDay(k + off + 1, timeZone)
        val monthLength = nextMonthStart - monthStart
        if (lunarDay > monthLength) return null

        val candidate = LunarMath.jdToDate(monthStart + lunarDay - 1)
        val verify = solarToLunar(candidate, timeZone)
        return candidate.takeIf { verify.matches(lunarDay, lunarMonth, lunarYear, isLeap) }
    }

    private fun LunarDate.matches(
        expectedDay: Int,
        expectedMonth: Int,
        expectedYear: Int,
        expectedLeap: Boolean,
    ): Boolean = day == expectedDay && month == expectedMonth && year == expectedYear && isLeap == expectedLeap

    /**
     * Convenience converter that falls back day 30 -> day 29 on 29-day months (e.g., Giao Thừa in tháng Chạp thiếu).
     */
    fun lunarToSolar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        isLeap: Boolean = false,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): IsoDate? {
        lunarToSolarStrict(lunarDay, lunarMonth, lunarYear, isLeap, timeZone)?.let { return it }
        if (lunarDay == 30) {
            return lunarToSolarStrict(29, lunarMonth, lunarYear, isLeap, timeZone)
        }
        return null
    }

    /**
     * Returns the leap month number (1..12) of [lunarYear], or null if [lunarYear] has no leap month.
     */
    fun leapMonthOfYear(
        lunarYear: Int,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): Int? {
        val prevA11 = LunarMath.getLunarMonth11(lunarYear - 1, timeZone)
        val currA11 = LunarMath.getLunarMonth11(lunarYear, timeZone)
        if (currA11 - prevA11 > 365) {
            val leapOff = LunarMath.getLeapMonthOffset(prevA11, timeZone)
            val month = ((leapOff - 2) % 12 + 12) % 12
            val normalized = if (month == 0) 12 else month
            if (normalized in 1..10) return normalized
        }
        val nextA11 = LunarMath.getLunarMonth11(lunarYear + 1, timeZone)
        if (nextA11 - currA11 > 365) {
            val leapOff = LunarMath.getLeapMonthOffset(currA11, timeZone)
            val month = ((leapOff - 2) % 12 + 12) % 12
            val normalized = if (month == 0) 12 else month
            if (normalized in 11..12) return normalized
        }
        return null
    }

    /**
     * Strict Solar -> Lunar conversion returning detailed validation errors instead of rolling over.
     */
    fun convertSolarStrict(
        day: Int,
        month: Int,
        year: Int,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): ConvertResult {
        if (year !in IsoDate.MIN_YEAR..IsoDate.MAX_YEAR) return ConvertResult.OutOfRange()
        if (month !in 1..12 || day < 1) return ConvertResult.Invalid
        val maxDay = daysInSolarMonth(year, month)
        if (day > maxDay) return ConvertResult.DayTooLarge(actualDays = maxDay)
        val solar = IsoDate(year, month, day)
        val lunar = solarToLunar(solar, timeZone)
        return ConvertResult.Ok(
            solar = solar,
            lunar = lunar,
            jdn = solar.jdn,
            monthLength = maxDay,
        )
    }

    /**
     * Strict Lunar -> Solar conversion returning detailed validation errors instead of rolling over.
     */
    fun convertLunarStrict(
        day: Int,
        month: Int,
        year: Int,
        isLeap: Boolean = false,
        timeZone: Double = LunarMath.VIETNAM_TZ_HOURS,
    ): ConvertResult {
        if (year !in IsoDate.MIN_YEAR..IsoDate.MAX_YEAR) return ConvertResult.OutOfRange()
        if (month !in 1..12 || day < 1) return ConvertResult.Invalid
        val yearLeap = leapMonthOfYear(year, timeZone)
        if (isLeap && yearLeap != month) {
            return ConvertResult.NoSuchLeapMonth(yearLeapMonthNum = yearLeap)
        }
        val firstDaySolar = lunarToSolarStrict(1, month, year, isLeap, timeZone)
            ?: return ConvertResult.Invalid
        val actualDays = solarToLunar(firstDaySolar, timeZone).monthLength
        val targetJdn = firstDaySolar.jdn + (day - 1)
        return when {
            day > actualDays -> ConvertResult.DayTooLarge(actualDays = actualDays)
            targetJdn !in IsoDate.MIN_JDN..IsoDate.MAX_JDN -> ConvertResult.OutOfRange()
            else -> {
                val solar = IsoDate.fromJdn(targetJdn)
                ConvertResult.Ok(
                    solar = solar,
                    lunar = solarToLunar(solar, timeZone),
                    jdn = solar.jdn,
                    monthLength = actualDays,
                )
            }
        }
    }

    fun daysInSolarMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
        else -> 0
    }
}
