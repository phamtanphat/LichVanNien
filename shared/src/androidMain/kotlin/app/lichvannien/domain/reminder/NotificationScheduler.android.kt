package app.lichvannien.domain.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private var notificationAppContext: Context? = null

fun initNotificationScheduler(context: Context) {
    notificationAppContext = context.applicationContext
    ensureReminderChannel(context.applicationContext)
}

actual fun createPlatformNotificationScheduler(): NotificationSchedulerContract =
    AndroidNotificationScheduler()

private class AndroidNotificationScheduler : NotificationSchedulerContract {

    override fun hasNotificationPermission(): Boolean {
        val ctx = notificationAppContext ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        }
    }

    override suspend fun syncScheduledReminders(reminders: List<PlannedReminder>) {
        val ctx = notificationAppContext ?: return
        ensureReminderChannel(ctx)
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        for (slot in 0 until ReminderPlanner.MAX_PENDING_NOTIFICATIONS) {
            val cancelIntent = buildSlotPendingIntent(
                context = ctx,
                slot = slot,
                title = "",
                body = "",
                flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (cancelIntent != null) {
                alarmManager.cancel(cancelIntent)
                cancelIntent.cancel()
            }
        }

        if (!hasNotificationPermission()) return

        reminders.take(ReminderPlanner.MAX_PENDING_NOTIFICATIONS).forEach { item ->
            val pendingIntent = buildSlotPendingIntent(
                context = ctx,
                slot = item.slotIndex,
                title = item.title,
                body = item.body,
                flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pendingIntent != null) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    item.triggerEpochMillis,
                    pendingIntent,
                )
            }
        }
    }

    private fun buildSlotPendingIntent(
        context: Context,
        slot: Int,
        title: String,
        body: String,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = "$ACTION_REMINDER_PREFIX$slot"
            putExtra(EXTRA_SLOT, slot)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + slot,
            intent,
            flags,
        )
    }
}

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureReminderChannel(context)
        val slot = intent.getIntExtra(EXTRA_SLOT, 0)
        val title = intent.getStringExtra(EXTRA_TITLE)?.takeIf { it.isNotBlank() } ?: "Lịch Vạn Niên"
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_BASE + slot, notification)
    }
}

internal fun ensureReminderChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel = NotificationChannel(
        REMINDER_CHANNEL_ID,
        "Nhắc nhở Sự kiện & Việc cần làm",
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
        description = "Thông báo nhắc trước sự kiện Dương/Âm lịch và danh sách việc cần làm"
    }
    manager.createNotificationChannel(channel)
}

private const val REMINDER_CHANNEL_ID = "lvn_reminders"
private const val ACTION_REMINDER_PREFIX = "app.lichvannien.REMINDER_SLOT_"
private const val EXTRA_SLOT = "slot"
private const val EXTRA_TITLE = "title"
private const val EXTRA_BODY = "body"
private const val REQUEST_CODE_BASE = 41_000
private const val NOTIFICATION_ID_BASE = 51_000
