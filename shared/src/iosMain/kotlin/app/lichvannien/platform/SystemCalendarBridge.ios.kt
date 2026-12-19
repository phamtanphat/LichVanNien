package app.lichvannien.platform

/**
 * Read-only iOS EventKit calendar bridge placeholder keeping iosArm64 compilation clean
 * without requiring Info.plist NSCalendarsUsageDescription until permission flow is triggered.
 */
private class IosSystemCalendarBridge : SystemCalendarBridge {
    override fun hasReadPermission(): Boolean = false
    override suspend fun listDeviceCalendars(): List<DeviceCalendarInfo> = emptyList()
}

actual fun createSystemCalendarBridge(): SystemCalendarBridge = IosSystemCalendarBridge()
