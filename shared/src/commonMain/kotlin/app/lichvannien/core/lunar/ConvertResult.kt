package app.lichvannien.core.lunar

/**
 * Strict conversion outcome for Solar ↔ Lunar conversion.
 * Never silently rolls over invalid dates (e.g. day 30 on a 29-day month or nonexistent leap month).
 */
sealed interface ConvertResult {
    data class Ok(
        val solar: IsoDate,
        val lunar: LunarDate,
        val jdn: Int,
        val monthLength: Int,
    ) : ConvertResult

    data object Invalid : ConvertResult

    data class OutOfRange(
        val minYear: Int = IsoDate.MIN_YEAR,
        val maxYear: Int = IsoDate.MAX_YEAR,
    ) : ConvertResult

    data class NoSuchLeapMonth(
        val yearLeapMonthNum: Int?,
    ) : ConvertResult

    data class DayTooLarge(
        val actualDays: Int,
    ) : ConvertResult
}
