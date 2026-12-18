package app.lichvannien.ui.alarm

import app.lichvannien.domain.alarm.AlarmModel
import app.lichvannien.domain.alarm.NextAlarmTrigger

data class AlarmClockUiState(
    val isLoading: Boolean = true,
    val alarms: List<AlarmModel> = emptyList(),
    val nextTrigger: NextAlarmTrigger? = null,
    val nextCountdownVi: String? = null,
    val canScheduleExactAlarms: Boolean = true,
    val isMung1RamPresetEnabled: Boolean = false,
    val statusNotice: String? = null,
)
