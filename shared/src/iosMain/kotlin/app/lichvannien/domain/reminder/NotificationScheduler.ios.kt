package app.lichvannien.domain.reminder

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

actual fun createPlatformNotificationScheduler(): NotificationSchedulerContract =
    IosNotificationScheduler()

private class IosNotificationScheduler : NotificationSchedulerContract {

    override fun hasNotificationPermission(): Boolean = true

    @OptIn(ExperimentalTime::class)
    override suspend fun syncScheduledReminders(reminders: List<PlannedReminder>) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removeAllPendingNotificationRequests()

        val nowMillis = Clock.System.now().toEpochMilliseconds()
        reminders.take(ReminderPlanner.MAX_PENDING_NOTIFICATIONS).forEach { item ->
            val deltaSeconds = ((item.triggerEpochMillis - nowMillis) / 1000.0).coerceAtLeast(1.0)
            val content = UNMutableNotificationContent().apply {
                setTitle(item.title)
                setBody(item.body)
            }
            val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                timeInterval = deltaSeconds,
                repeats = false,
            )
            val request = UNNotificationRequest.requestWithIdentifier(
                identifier = "lvn_reminder_${item.slotIndex}",
                content = content,
                trigger = trigger,
            )
            center.addNotificationRequest(request, withCompletionHandler = null)
        }
    }
}
