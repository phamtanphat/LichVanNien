package app.lichvannien.core.lunar

import kotlin.math.abs

data class DateDeltaResult(
    val start: IsoDate,
    val end: IsoDate,
    val signedDays: Int,
    val totalDays: Int,
    val weeks: Int,
    val remainderDays: Int,
    val includeEndDate: Boolean,
)

data class DateAddResult(
    val base: IsoDate,
    val deltaDays: Int,
    val target: IsoDate?,
    val targetLunar: LunarDate?,
)

/**
 * Date distance and memorial day addition (+49 days Thất tuần, +100 days Bách nhật, etc.).
 */
object DateDistance {
    fun between(
        start: IsoDate,
        end: IsoDate,
        includeEndDate: Boolean = false,
    ): DateDeltaResult {
        val rawSigned = end.jdn - start.jdn
        val absDiff = abs(rawSigned)
        val total = if (includeEndDate) absDiff + 1 else absDiff
        val signed = when {
            !includeEndDate -> rawSigned
            rawSigned >= 0 -> rawSigned + 1
            else -> rawSigned - 1
        }
        return DateDeltaResult(
            start = start,
            end = end,
            signedDays = signed,
            totalDays = total,
            weeks = total / 7,
            remainderDays = total % 7,
            includeEndDate = includeEndDate,
        )
    }

    fun addDays(base: IsoDate, deltaDays: Int): DateAddResult {
        val targetJdn = base.jdn + deltaDays
        if (targetJdn !in IsoDate.MIN_JDN..IsoDate.MAX_JDN) {
            return DateAddResult(
                base = base,
                deltaDays = deltaDays,
                target = null,
                targetLunar = null,
            )
        }
        val target = IsoDate.fromJdn(targetJdn)
        val lunar = LunarCalendar.solarToLunar(target)
        return DateAddResult(
            base = base,
            deltaDays = deltaDays,
            target = target,
            targetLunar = lunar,
        )
    }
}
