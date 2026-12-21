package app.lichvannien.platform

data class DeviceCalendarInfo(
    val id: String,
    val displayName: String,
    val accountName: String,
    val isVisible: Boolean = true,
)

interface SystemCalendarBridge {
    fun hasReadPermission(): Boolean
    suspend fun listDeviceCalendars(): List<DeviceCalendarInfo>
}

expect fun createSystemCalendarBridge(): SystemCalendarBridge
