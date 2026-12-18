package app.lichvannien.ui.alarm

import app.lichvannien.domain.alarm.AlarmRepeatMode

data class AlarmEditUiState(
    val editingAlarmId: String? = null,
    val hour: Int = 6,
    val minute: Int = 0,
    val label: String = "",
    val repeatMode: AlarmRepeatMode = AlarmRepeatMode.SOLAR_WEEKDAYS,
    val weekdaysMask: Int = 0b0011111,
    val lunarDays: Set<Int> = setOf(1, 15),
    val includeEndOfLunarMonth: Boolean = false,
    val snoozeMinutes: Int = 10,
    val vibrate: Boolean = true,
    val nextTriggerPreviewVi: String = "",
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
) {
    val isEditing: Boolean
        get() = editingAlarmId != null
}
