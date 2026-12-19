package app.lichvannien.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private var systemCalendarContext: Context? = null

fun initSystemCalendarBridge(context: Context) {
    systemCalendarContext = context.applicationContext
}

private class AndroidSystemCalendarBridge : SystemCalendarBridge {

    override fun hasReadPermission(): Boolean {
        val ctx = systemCalendarContext ?: return false
        return ctx.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
    }

    override suspend fun listDeviceCalendars(): List<DeviceCalendarInfo> = withContext(Dispatchers.IO) {
        val ctx = systemCalendarContext ?: return@withContext emptyList()
        if (!hasReadPermission()) return@withContext emptyList()
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.VISIBLE,
        )
        runCatching {
            val out = mutableListOf<DeviceCalendarInfo>()
            ctx.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                null,
                null,
                "${CalendarContract.Calendars.CALENDAR_DISPLAY_NAME} ASC",
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0).toString()
                    val name = cursor.getString(1).orEmpty().ifBlank { "Lịch thiết bị" }
                    val account = cursor.getString(2).orEmpty()
                    val visible = cursor.getInt(3) != 0
                    out += DeviceCalendarInfo(
                        id = id,
                        displayName = name,
                        accountName = account,
                        isVisible = visible,
                    )
                }
            }
            out
        }.getOrDefault(emptyList())
    }
}

actual fun createSystemCalendarBridge(): SystemCalendarBridge = AndroidSystemCalendarBridge()
