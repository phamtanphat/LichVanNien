package app.lichvannien.domain.alarm

import app.lichvannien.core.lunar.IsoDate
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

actual fun createPlatformAlarmScheduler(): PlatformAlarmScheduler = IosAlarmScheduler()

private class IosAlarmScheduler : PlatformAlarmScheduler {
    override fun canScheduleExactAlarms(): Boolean = true

    override fun openExactAlarmSettings() = Unit

    @OptIn(ExperimentalTime::class)
    override suspend fun syncAlarms(alarms: List<AlarmModel>) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val nowInstant = Clock.System.now()
        val vnNow = nowInstant.toLocalDateTime(TimeZone.of("Asia/Ho_Chi_Minh"))
        val today = IsoDate.todayInVietnam()
        val nowMillis = nowInstant.toEpochMilliseconds()

        alarms.take(24).forEachIndexed { idx, alarm ->
            val identifier = "lvn_alarm_$idx"
            center.removePendingNotificationRequestsWithIdentifiers(listOf(identifier))
            val next = NextAlarmCalculator.nextTrigger(
                alarm = alarm,
                nowDate = today,
                nowHour = vnNow.hour,
                nowMinute = vnNow.minute,
            )
            if (next != null) {
                val deltaSeconds = ((next.triggerEpochMillis - nowMillis) / 1000.0).coerceAtLeast(1.0)
                val content = UNMutableNotificationContent().apply {
                    setTitle("Báo thức Lịch Vạn Niên")
                    setBody(alarm.label.ifBlank { alarm.formattedTime() })
                }
                val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                    timeInterval = deltaSeconds,
                    repeats = false,
                )
                val request = UNNotificationRequest.requestWithIdentifier(
                    identifier = identifier,
                    content = content,
                    trigger = trigger,
                )
                center.addNotificationRequest(request, withCompletionHandler = null)
            }
        }
    }
}
