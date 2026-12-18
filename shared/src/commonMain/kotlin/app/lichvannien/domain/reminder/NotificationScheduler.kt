package app.lichvannien.domain.reminder

interface NotificationScheduler {
    fun hasNotificationPermission(): Boolean
    suspend fun syncScheduledReminders(reminders: List<PlannedReminder>)
}

typealias NotificationSchedulerContract = NotificationScheduler

expect fun createPlatformNotificationScheduler(): NotificationScheduler
