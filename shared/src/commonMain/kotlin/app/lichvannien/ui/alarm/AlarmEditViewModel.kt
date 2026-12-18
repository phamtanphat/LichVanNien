package app.lichvannien.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.domain.alarm.AlarmDataSource
import app.lichvannien.domain.alarm.AlarmModel
import app.lichvannien.domain.alarm.AlarmRepeatMode
import app.lichvannien.domain.alarm.NextAlarmCalculator
import app.lichvannien.domain.alarm.PlatformAlarmScheduler
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class AlarmEditViewModel(
    private val alarmRepository: AlarmDataSource,
    private val alarmScheduler: PlatformAlarmScheduler,
    private val nowProvider: () -> Triple<IsoDate, Int, Int> = { currentVnDateTime() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(withPreview(AlarmEditUiState()))
    val uiState: StateFlow<AlarmEditUiState> = _uiState.asStateFlow()

    fun load(alarmId: String?) {
        viewModelScope.launch {
            if (alarmId.isNullOrBlank()) {
                _uiState.value = withPreview(AlarmEditUiState())
            } else {
                val existing = alarmRepository.getAll().firstOrNull { it.id == alarmId }
                if (existing != null) {
                    _uiState.value = withPreview(
                        AlarmEditUiState(
                            editingAlarmId = existing.id,
                            hour = existing.hour,
                            minute = existing.minute,
                            label = existing.label,
                            repeatMode = existing.repeatMode,
                            weekdaysMask = existing.weekdaysMask,
                            lunarDays = existing.lunarDays,
                            includeEndOfLunarMonth = existing.includeEndOfLunarMonth,
                            snoozeMinutes = existing.snoozeMinutes,
                            vibrate = existing.vibrate,
                        ),
                    )
                } else {
                    _uiState.value = withPreview(AlarmEditUiState())
                }
            }
        }
    }

    fun onStepHour(delta: Int) {
        _uiState.update { state ->
            withPreview(state.copy(hour = ((state.hour + delta) % 24 + 24) % 24))
        }
    }

    fun onStepMinute(delta: Int) {
        _uiState.update { state ->
            withPreview(state.copy(minute = ((state.minute + delta) % 60 + 60) % 60))
        }
    }

    fun onLabelChanged(value: String) {
        _uiState.update { it.copy(label = value.take(MAX_LABEL_LEN)) }
    }

    fun onSelectRepeatMode(mode: AlarmRepeatMode) {
        _uiState.update { state ->
            withPreview(state.copy(repeatMode = mode))
        }
    }

    fun onToggleWeekday(dayOfWeek: Int) {
        val bit = 1 shl (dayOfWeek - 1)
        _uiState.update { state ->
            withPreview(state.copy(weekdaysMask = state.weekdaysMask xor bit))
        }
    }

    fun onToggleLunarDay(day: Int) {
        if (day !in 1..30) return
        _uiState.update { state ->
            val next = state.lunarDays.toMutableSet()
            if (!next.add(day)) {
                next.remove(day)
            }
            if (next.isEmpty() && !state.includeEndOfLunarMonth) {
                next.add(day)
            }
            withPreview(state.copy(lunarDays = next))
        }
    }

    fun onToggleEndOfLunarMonth(enabled: Boolean) {
        _uiState.update { state ->
            val nextLunarDays = if (!enabled && state.lunarDays.isEmpty()) setOf(1, 15) else state.lunarDays
            withPreview(state.copy(includeEndOfLunarMonth = enabled, lunarDays = nextLunarDays))
        }
    }

    fun onSelectSnooze(minutes: Int) {
        _uiState.update { it.copy(snoozeMinutes = minutes.coerceIn(1, 60)) }
    }

    fun onToggleVibrate(enabled: Boolean) {
        _uiState.update { it.copy(vibrate = enabled) }
    }

    @OptIn(ExperimentalTime::class)
    fun onSave() {
        val state = _uiState.value
        val id = state.editingAlarmId
            ?: "al_${Clock.System.now().toEpochMilliseconds()}_${Random.nextInt(1000, 9999)}"
        val model = buildModel(id, state)
        viewModelScope.launch {
            val updated = alarmRepository.upsert(model)
            alarmScheduler.syncAlarms(updated)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun onDelete() {
        val id = _uiState.value.editingAlarmId ?: return
        viewModelScope.launch {
            val updated = alarmRepository.delete(id)
            alarmScheduler.syncAlarms(updated)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun consumeCompletion() {
        _uiState.update { it.copy(isSaved = false, isDeleted = false) }
    }

    private fun withPreview(state: AlarmEditUiState): AlarmEditUiState {
        val (today, nowH, nowM) = nowProvider()
        val previewModel = buildModel("preview", state)
        val trigger = NextAlarmCalculator.nextTrigger(previewModel, today, nowH, nowM)
        val previewText = if (trigger != null) {
            val lunar = LunarCalendar.solarToLunar(trigger.date)
            val countdown = NextAlarmCalculator.formatCountdownVi(trigger.minutesUntil)
            "Sẽ kêu vào ${previewModel.formattedTime()} ngày ${trigger.date.formatDisplayVi()} " +
                "(Âm ${lunar.day}/${lunar.month}) · $countdown"
        } else {
            "Chọn ít nhất 1 ngày để đặt lịch chuông"
        }
        return state.copy(nextTriggerPreviewVi = previewText)
    }

    private fun buildModel(id: String, state: AlarmEditUiState): AlarmModel = AlarmModel(
        id = id,
        hour = state.hour,
        minute = state.minute,
        label = state.label.trim().ifBlank {
            if (state.repeatMode == AlarmRepeatMode.LUNAR_DAYS) "Nhắc ngày Âm lịch" else "Báo thức"
        },
        isEnabled = true,
        repeatMode = state.repeatMode,
        weekdaysMask = state.weekdaysMask,
        lunarDays = state.lunarDays,
        includeEndOfLunarMonth = state.includeEndOfLunarMonth,
        snoozeMinutes = state.snoozeMinutes,
        vibrate = state.vibrate,
    )

    companion object {
        private const val MAX_LABEL_LEN = 120

        @OptIn(ExperimentalTime::class)
        private fun currentVnDateTime(): Triple<IsoDate, Int, Int> {
            val ldt = Clock.System.now().toLocalDateTime(TimeZone.of("Asia/Ho_Chi_Minh"))
            return Triple(IsoDate.todayInVietnam(), ldt.hour, ldt.minute)
        }
    }
}
