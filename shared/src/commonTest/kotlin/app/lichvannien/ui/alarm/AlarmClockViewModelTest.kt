package app.lichvannien.ui.alarm

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.alarm.AlarmDataSource
import app.lichvannien.domain.alarm.AlarmModel
import app.lichvannien.domain.alarm.PlatformAlarmScheduler
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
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

private class FakeAlarmSource : AlarmDataSource {
    private val state = MutableStateFlow<List<AlarmModel>>(emptyList())
    override val alarms: Flow<List<AlarmModel>> = state

    override suspend fun getAll(): List<AlarmModel> = state.value

    override suspend fun upsert(alarm: AlarmModel): List<AlarmModel> {
        val next = state.value.filterNot { it.id == alarm.id } + alarm
        state.value = next
        return next
    }

    override suspend fun toggleEnabled(alarmId: String): List<AlarmModel> {
        val next = state.value.map { if (it.id == alarmId) it.copy(isEnabled = !it.isEnabled) else it }
        state.value = next
        return next
    }

    override suspend fun delete(alarmId: String): List<AlarmModel> {
        val next = state.value.filterNot { it.id == alarmId }
        state.value = next
        return next
    }

    override suspend fun toggleMung1RamPreset(): List<AlarmModel> {
        val exists = state.value.any { it.id == AlarmModel.MUNG1_RAM_PRESET_ID }
        val next = if (exists) {
            state.value.map {
                if (it.id == AlarmModel.MUNG1_RAM_PRESET_ID) it.copy(isEnabled = !it.isEnabled) else it
            }
        } else {
            state.value + AlarmModel.mung1RamPreset()
        }
        state.value = next
        return next
    }
}

private class FakeAlarmScheduler(
    private val canExact: Boolean = true,
) : PlatformAlarmScheduler {
    var syncedCount = 0
    override fun canScheduleExactAlarms(): Boolean = canExact
    override fun openExactAlarmSettings() = Unit
    override suspend fun syncAlarms(alarms: List<AlarmModel>) {
        syncedCount = alarms.count { it.isEnabled }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AlarmClockViewModelTest {

    @Test
    fun toggleMung1RamPreset_schedulesAlarmAndComputesCountdown() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeAlarmSource()
            val scheduler = FakeAlarmScheduler(canExact = false)
            val vm = AlarmClockViewModel(
                alarmRepository = repo,
                alarmScheduler = scheduler,
                nowProvider = { Triple(IsoDate(2026, 12, 9), 7, 0) },
            )
            advanceUntilIdle()

            assertTrue(vm.uiState.value.alarms.isEmpty())
            assertEquals(false, vm.uiState.value.canScheduleExactAlarms)

            vm.onToggleMung1RamPreset()
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isMung1RamPresetEnabled)
            assertEquals(1, vm.uiState.value.alarms.size)
            assertEquals(1, scheduler.syncedCount)
            assertNotNull(vm.uiState.value.nextCountdownVi)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
