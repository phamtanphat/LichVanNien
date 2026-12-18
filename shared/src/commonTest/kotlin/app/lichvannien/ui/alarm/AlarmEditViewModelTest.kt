package app.lichvannien.ui.alarm

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.alarm.AlarmDataSource
import app.lichvannien.domain.alarm.AlarmModel
import app.lichvannien.domain.alarm.AlarmRepeatMode
import app.lichvannien.domain.alarm.PlatformAlarmScheduler
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class StubEditAlarmSource : AlarmDataSource {
    private val state = MutableStateFlow<List<AlarmModel>>(emptyList())
    override val alarms: Flow<List<AlarmModel>> = state
    override suspend fun getAll(): List<AlarmModel> = state.value
    override suspend fun upsert(alarm: AlarmModel): List<AlarmModel> {
        val next = state.value.filterNot { it.id == alarm.id } + alarm
        state.value = next
        return next
    }

    override suspend fun toggleEnabled(alarmId: String): List<AlarmModel> = state.value
    override suspend fun delete(alarmId: String): List<AlarmModel> {
        val next = state.value.filterNot { it.id == alarmId }
        state.value = next
        return next
    }

    override suspend fun toggleMung1RamPreset(): List<AlarmModel> = state.value
}

private class StubEditAlarmScheduler : PlatformAlarmScheduler {
    var syncCalls = 0
    override fun canScheduleExactAlarms(): Boolean = true
    override fun openExactAlarmSettings() = Unit
    override suspend fun syncAlarms(alarms: List<AlarmModel>) {
        syncCalls += 1
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AlarmEditViewModelTest {

    @Test
    fun createEditAndDeleteLunarAlarm_updatesPreviewAndSchedules() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = StubEditAlarmSource()
            val scheduler = StubEditAlarmScheduler()
            val vm = AlarmEditViewModel(
                alarmRepository = repo,
                alarmScheduler = scheduler,
                nowProvider = { Triple(IsoDate(2026, 12, 9), 7, 0) },
            )
            vm.load(null)
            advanceUntilIdle()

            vm.onStepHour(-1) // 05:00
            vm.onStepMinute(30) // 05:30
            vm.onSelectRepeatMode(AlarmRepeatMode.LUNAR_DAYS)
            vm.onToggleEndOfLunarMonth(true)
            vm.onLabelChanged("Thắp hương Mùng 1 & Rằm")
            assertTrue(vm.uiState.value.nextTriggerPreviewVi.contains("05:30"))

            vm.onSave()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isSaved)
            assertEquals(1, repo.getAll().size)
            assertEquals(1, scheduler.syncCalls)

            val savedId = repo.getAll().first().id
            vm.consumeCompletion()
            vm.load(savedId)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isEditing)

            vm.onDelete()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isDeleted)
            assertTrue(repo.getAll().isEmpty())
            assertEquals(2, scheduler.syncCalls)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
