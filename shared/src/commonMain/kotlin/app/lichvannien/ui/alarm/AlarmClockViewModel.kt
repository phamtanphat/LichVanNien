package app.lichvannien.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.alarm.AlarmDataSource
import app.lichvannien.domain.alarm.AlarmModel
import app.lichvannien.domain.alarm.NextAlarmCalculator
import app.lichvannien.domain.alarm.PlatformAlarmScheduler
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class AlarmClockViewModel(
    private val alarmRepository: AlarmDataSource,
    private val alarmScheduler: PlatformAlarmScheduler,
    private val nowProvider: () -> Triple<IsoDate, Int, Int> = { currentVnDateTime() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlarmClockUiState())
    val uiState: StateFlow<AlarmClockUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            alarmRepository.alarms.collect { list ->
                updateStateWith(list)
            }
        }
    }

    fun refreshPermission() {
        _uiState.update { it.copy(canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms()) }
    }

    fun onToggleAlarm(alarmId: String) {
        viewModelScope.launch {
            val updated = alarmRepository.toggleEnabled(alarmId)
            alarmScheduler.syncAlarms(updated)
            updateStateWith(updated)
        }
    }

    fun onToggleMung1RamPreset() {
        viewModelScope.launch {
            val updated = alarmRepository.toggleMung1RamPreset()
            alarmScheduler.syncAlarms(updated)
            updateStateWith(updated)
        }
    }

    fun onDeleteAlarm(alarmId: String) {
        viewModelScope.launch {
            val updated = alarmRepository.delete(alarmId)
            alarmScheduler.syncAlarms(updated)
            updateStateWith(updated)
        }
    }

    fun onRequestExactAlarmPermission() {
        alarmScheduler.openExactAlarmSettings()
    }

    fun onRequestUpcomingEditor() {
        _uiState.update {
            it.copy(statusNotice = "Màn hình Tạo & Sửa báo thức tùy chỉnh sẽ có ở phiên bản tiếp theo.")
        }
    }

    fun onDismissNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    private fun updateStateWith(list: List<AlarmModel>) {
        val (today, hour, minute) = nowProvider()
        val earliest = NextAlarmCalculator.earliestTrigger(list, today, hour, minute)
        val presetEnabled = list.any { it.id == AlarmModel.MUNG1_RAM_PRESET_ID && it.isEnabled }
        _uiState.update {
            it.copy(
                isLoading = false,
                alarms = list,
                nextTrigger = earliest,
                nextCountdownVi = earliest?.let { t -> NextAlarmCalculator.formatCountdownVi(t.minutesUntil) },
                canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
                isMung1RamPresetEnabled = presetEnabled,
            )
        }
    }

    companion object {
        @OptIn(ExperimentalTime::class)
        private fun currentVnDateTime(): Triple<IsoDate, Int, Int> {
            val ldt = Clock.System.now().toLocalDateTime(TimeZone.of("Asia/Ho_Chi_Minh"))
            return Triple(IsoDate.todayInVietnam(), ldt.hour, ldt.minute)
        }
    }
}
