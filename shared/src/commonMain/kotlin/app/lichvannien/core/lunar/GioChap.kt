package app.lichvannien.core.lunar

import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class HourCountdownStatus(
    val activeSlot: FullHourSlot,
    val nextGoodSlot: FullHourSlot,
    val isCurrentlyGood: Boolean,
    val minutesUntilNextGood: Int,
    val crossesMidnight: Boolean,
)

data class GioChapNote(
    val todayTyCanChi: String,
    val nextDayTyCanChi: String,
    val explanationVi: String,
)

/**
 * Computes active 2-hour Can-Chi slot, exact cross-midnight countdown minutes to the next
 * Giờ Hoàng Đạo in Vietnam time (UTC+7), and Giờ Chập (23:00 Tý Đầu / 00:00 Tý Cuối) notes.
 */
object GioChap {

    fun activeChiIndex(hour24: Int): Int {
        val h = ((hour24 % 24) + 24) % 24
        return if (h == 23 || h == 0) 0 else (h + 1) / 2
    }

    fun fullHoursForDate(date: IsoDate): List<FullHourSlot> {
        val jdn = date.jdn
        val lunar = LunarCalendar.solarToLunar(date)
        val dayChi = CanChi.dayCanChi(jdn).chiIndex
        return HoangDaoHours.allHoursForDay(dayChi).map { slot ->
            FullHourSlot(
                slot = slot,
                canChi = CanChi.hourCanChi(jdn, slot.chiIndex),
                lucNham = LucNham.forHour(lunar.month, lunar.day, slot.chiIndex),
            )
        }
    }

    fun evaluateCountdown(
        date: IsoDate,
        hour24: Int,
        minute: Int,
    ): HourCountdownStatus {
        val safeHour = hour24.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        val nowMin = safeHour * 60 + safeMin
        val todayHours = fullHoursForDate(date)
        val activeSlot = todayHours[activeChiIndex(safeHour)]

        if (activeSlot.slot.isHoangDao) {
            return HourCountdownStatus(
                activeSlot = activeSlot,
                nextGoodSlot = activeSlot,
                isCurrentlyGood = true,
                minutesUntilNextGood = 0,
                crossesMidnight = false,
            )
        }

        // Look for an upcoming Hoàng Đạo slot starting later today (including 23:00 Tý if safeHour < 23)
        val upcomingToday = todayHours
            .filter { it.slot.isHoangDao && it.slot.startHour * 60 > nowMin }
            .minByOrNull { it.slot.startHour }

        if (upcomingToday != null) {
            val delta = upcomingToday.slot.startHour * 60 - nowMin
            return HourCountdownStatus(
                activeSlot = activeSlot,
                nextGoodSlot = upcomingToday,
                isCurrentlyGood = false,
                minutesUntilNextGood = delta,
                crossesMidnight = false,
            )
        }

        // Crosses civil midnight: pick the first Hoàng Đạo slot after 01:00 tomorrow (or 00:00 Tý if tomorrow Tý is good)
        val tomorrow = date.plusDays(1).coerceAtMost(IsoDate.MAX_DATE)
        val tomorrowHours = fullHoursForDate(tomorrow)
        val nextDaySlot = tomorrowHours.firstOrNull { it.slot.isHoangDao && it.slot.chiIndex > 0 }
            ?: tomorrowHours.first { it.slot.isHoangDao }
        val deltaMinutes = (24 * 60 - nowMin) + nextDaySlot.slot.startHour * 60
        return HourCountdownStatus(
            activeSlot = activeSlot,
            nextGoodSlot = nextDaySlot,
            isCurrentlyGood = false,
            minutesUntilNextGood = deltaMinutes,
            crossesMidnight = true,
        )
    }

    fun tyBoundaryNote(date: IsoDate): GioChapNote {
        val todayTy = CanChi.hourCanChi(date.jdn, 0).label
        val tomorrow = date.plusDays(1).coerceAtMost(IsoDate.MAX_DATE)
        val nextDayTy = CanChi.hourCanChi(tomorrow.jdn, 0).label
        return GioChapNote(
            todayTyCanChi = todayTy,
            nextDayTyCanChi = nextDayTy,
            explanationVi = "Khung 23:00–01:00 là giờ Tý giao ngày: 23:00–00:00 (Tý Đầu) mang khí ngày kế tiếp ($nextDayTy), " +
                "còn 00:00–01:00 (Tý Cuối) mở đầu ngày Dương lịch hiện tại ($todayTy).",
        )
    }

    @OptIn(ExperimentalTime::class)
    fun currentVietnamHourMinute(): Pair<Int, Int> {
        val ldt = Clock.System.now().toLocalDateTime(IsoDate.VIETNAM_TIME_ZONE)
        return ldt.hour to ldt.minute
    }
}
