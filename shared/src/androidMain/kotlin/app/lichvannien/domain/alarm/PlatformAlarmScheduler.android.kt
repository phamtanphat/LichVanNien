package app.lichvannien.domain.alarm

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
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.lichvannien.core.lunar.IsoDate
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private var alarmAppContext: Context? = null

fun initPlatformAlarmScheduler(context: Context) {
    alarmAppContext = context.applicationContext
    ensureAlarmChannel(context.applicationContext)
}

actual fun createPlatformAlarmScheduler(): PlatformAlarmScheduler = AndroidAlarmScheduler()

private class AndroidAlarmScheduler : PlatformAlarmScheduler {

    override fun canScheduleExactAlarms(): Boolean {
        val ctx = alarmAppContext ?: return true
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    override fun openExactAlarmSettings() {
        val ctx = alarmAppContext ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { ctx.startActivity(intent) }
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun syncAlarms(alarms: List<AlarmModel>) {
        val ctx = alarmAppContext ?: return
        ensureAlarmChannel(ctx)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nowInstant = Clock.System.now()
        val vnNow = nowInstant.toLocalDateTime(TimeZone.of("Asia/Ho_Chi_Minh"))
        val today = IsoDate.todayInVietnam()

        alarms.take(MAX_ALARM_SLOTS).forEachIndexed { idx, alarm ->
            val existing = buildAlarmPendingIntent(
                context = ctx,
                slot = idx,
                label = alarm.label,
                flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (existing != null) {
                am.cancel(existing)
                existing.cancel()
            }
            val next = NextAlarmCalculator.nextTrigger(
                alarm = alarm,
                nowDate = today,
                nowHour = vnNow.hour,
                nowMinute = vnNow.minute,
            )
            if (next != null) {
                val pi = buildAlarmPendingIntent(
                    context = ctx,
                    slot = idx,
                    label = alarm.label,
                    flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                if (pi != null) {
                    if (canScheduleExactAlarms()) {
                        am.setAlarmClock(
                            AlarmManager.AlarmClockInfo(next.triggerEpochMillis, pi),
                            pi,
                        )
                    } else {
                        am.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            next.triggerEpochMillis,
                            pi,
                        )
                    }
                }
            }
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        slot: Int,
        label: String,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, AlarmRingReceiver::class.java).apply {
            action = "$ACTION_ALARM_SLOT$slot"
            putExtra(EXTRA_ALARM_SLOT, slot)
            putExtra(EXTRA_ALARM_LABEL, label)
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE_BASE + slot,
            intent,
            flags,
        )
    }
}

class AlarmRingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureAlarmChannel(context)
        val slot = intent.getIntExtra(EXTRA_ALARM_SLOT, 0)
        val label = intent.getStringExtra(EXTRA_ALARM_LABEL)?.takeIf { it.isNotBlank() } ?: "Báo thức Lịch Vạn Niên"
        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Báo thức Lịch Vạn Niên")
            .setContentText(label)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(ALARM_NOTIF_BASE + slot, notification)
    }
}

private fun ensureAlarmChannel(context: Context) {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel = NotificationChannel(
        ALARM_CHANNEL_ID,
        "Báo thức Âm · Dương",
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = "Chuông báo thức theo thứ Dương lịch và ngày Mùng 1 · Rằm Âm lịch"
    }
    nm.createNotificationChannel(channel)
}

private const val MAX_ALARM_SLOTS = 24
private const val ALARM_CHANNEL_ID = "lvn_alarms"
private const val ACTION_ALARM_SLOT = "app.lichvannien.ALARM_SLOT_"
private const val EXTRA_ALARM_SLOT = "alarm_slot"
private const val EXTRA_ALARM_LABEL = "alarm_label"
private const val ALARM_REQUEST_CODE_BASE = 61_000
private const val ALARM_NOTIF_BASE = 71_000
