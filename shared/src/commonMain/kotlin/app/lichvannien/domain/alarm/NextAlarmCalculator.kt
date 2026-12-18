package app.lichvannien.domain.alarm

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.db.DayUserItemsRepository

data class NextAlarmTrigger(
    val alarm: AlarmModel,
    val date: IsoDate,
    val triggerEpochMillis: Long,
    val minutesUntil: Long,
)

/**
 * Pure KMP alarm next-trigger calculator supporting both Solar weekday bitmasks
 * and Vietnamese Lunar day-of-month triggers (Mùng 1, Rằm 15, and 29/30 month-end).
 */
object NextAlarmCalculator {

    fun nextTrigger(
        alarm: AlarmModel,
        nowDate: IsoDate,
        nowHour: Int,
        nowMinute: Int,
    ): NextAlarmTrigger? {
        if (!alarm.isEnabled) return null
        val nowMinuteOfDay = nowHour * 60 + nowMinute
        val targetMinuteOfDay = alarm.hour * 60 + alarm.minute
        val startOffset = if (targetMinuteOfDay > nowMinuteOfDay) 0 else 1

        val matchedOffset = (startOffset..MAX_SEARCH_DAYS).firstOrNull { offset ->
            val candidate = nowDate.plusDays(offset)
            matchesDate(alarm, candidate)
        } ?: return null

        val targetDate = nowDate.plusDays(matchedOffset)
        val minutesUntil = (matchedOffset.toLong() * MINUTES_PER_DAY) + (targetMinuteOfDay - nowMinuteOfDay)
        val triggerEpochMillis = DayUserItemsRepository.startOfDayUtcMillis(targetDate) +
            (targetMinuteOfDay.toLong() * MILLIS_PER_MINUTE)

        return NextAlarmTrigger(
            alarm = alarm,
            date = targetDate,
            triggerEpochMillis = triggerEpochMillis,
            minutesUntil = minutesUntil.coerceAtLeast(1L),
        )
    }

    fun earliestTrigger(
        alarms: List<AlarmModel>,
        nowDate: IsoDate,
        nowHour: Int,
        nowMinute: Int,
    ): NextAlarmTrigger? = alarms
        .mapNotNull { nextTrigger(it, nowDate, nowHour, nowMinute) }
        .minByOrNull { it.triggerEpochMillis }

    fun formatCountdownVi(minutesUntil: Long): String {
        val total = minutesUntil.coerceAtLeast(1L)
        val days = total / MINUTES_PER_DAY
        val hours = (total % MINUTES_PER_DAY) / 60L
        val mins = total % 60L
        return when {
            days > 0 && hours > 0 -> "Đổ chuông sau $days ngày $hours giờ"
            days > 0 -> "Đổ chuông sau $days ngày"
            hours > 0 && mins > 0 -> "Đổ chuông sau $hours giờ $mins phút"
            hours > 0 -> "Đổ chuông sau $hours giờ"
            else -> "Đổ chuông sau $mins phút"
        }
    }

    private fun matchesDate(alarm: AlarmModel, date: IsoDate): Boolean =
        when (alarm.repeatMode) {
            AlarmRepeatMode.SOLAR_WEEKDAYS -> {
                if (alarm.weekdaysMask == 0) {
                    true
                } else {
                    val bit = 1 shl (date.dayOfWeek - 1)
                    (alarm.weekdaysMask and bit) != 0
                }
            }

            AlarmRepeatMode.LUNAR_DAYS -> {
                val lunar = LunarCalendar.solarToLunar(date)
                val exactMatch = lunar.day in alarm.lunarDays
                val endOfMonthMatch = alarm.includeEndOfLunarMonth && isLastDayOfLunarMonth(date, lunar.month)
                exactMatch || endOfMonthMatch
            }
        }

    private fun isLastDayOfLunarMonth(date: IsoDate, currentLunarMonth: Int): Boolean {
        val tomorrowLunar = LunarCalendar.solarToLunar(date.plusDays(1))
        return tomorrowLunar.day == 1 && tomorrowLunar.month != currentLunarMonth
    }

    private const val MAX_SEARCH_DAYS = 65
    private const val MINUTES_PER_DAY = 24L * 60L
    private const val MILLIS_PER_MINUTE = 60_000L
}
