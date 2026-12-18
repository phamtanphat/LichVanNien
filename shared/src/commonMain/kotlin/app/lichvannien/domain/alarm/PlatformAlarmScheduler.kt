package app.lichvannien.domain.alarm

interface PlatformAlarmScheduler {
    fun canScheduleExactAlarms(): Boolean
    fun openExactAlarmSettings()
    suspend fun syncAlarms(alarms: List<AlarmModel>)
}

expect fun createPlatformAlarmScheduler(): PlatformAlarmScheduler
