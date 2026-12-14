package app.lichvannien.ui.today

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.ui.nav.DateJumpState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

private class FakePrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private fun fakeStaticReader(includeAuthor: Boolean = true) = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "holidays.json" -> """[{"id":1,"day":1,"month":1,"isLunar":false,"isHoliday":true,"name":"Tết Dương lịch"}]""".encodeToByteArray()
            "quotes.json" -> {
                val authorJson = if (includeAuthor) "\"Tục ngữ\"" else "null"
                """[{"id":1,"text":"Uống nước nhớ nguồn.","author":$authorJson,"source":"wikiquote"}]""".encodeToByteArray()
            }
            "nhi_thap_bat_tu.json" -> "[]".encodeToByteArray()
            else -> """{"data":[]}""".encodeToByteArray()
        }
    }

    @Test
    fun init_loadsInitialTodayAlmanacAndMarksViewingTodayTrue() = runTest {
        // Arrange
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 12, 9)
            val vm = TodayViewModel(
                almanac = LunarAlmanac(StaticContentRepository(fakeStaticReader())),
                settingsRepository = SettingsRepository(FakePrefStore()),
                initialToday = today,
            )

            // Act
            advanceUntilIdle()

            // Assert
            val state = vm.uiState.value
            assertTrue(state.isViewingToday)
            assertEquals(today, state.selectedDate)
            assertNotNull(state.currentAlmanac)
            assertEquals(today, state.currentAlmanac?.solar)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun onDateSelected_rapidSwitches_convergesOnLatestDateAndJumpToTodayRestores() = runTest {
        // Arrange
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val today = IsoDate(2026, 12, 9)
            val vm = TodayViewModel(
                almanac = LunarAlmanac(StaticContentRepository(fakeStaticReader())),
                settingsRepository = SettingsRepository(FakePrefStore()),
                initialToday = today,
            )
            advanceUntilIdle()

            // Act — rapid swipes without awaiting intermediate days
            val target = today.plusDays(5)
            vm.onDateSelected(today.plusDays(1))
            vm.onDateSelected(today.plusDays(3))
            vm.onDateSelected(target)
            advanceUntilIdle()

            // Assert
            assertFalse(vm.uiState.value.isViewingToday)
            assertEquals(target, vm.uiState.value.selectedDate)
            assertEquals(target, vm.uiState.value.currentAlmanac?.solar)

            // Act — jump back to today
            vm.jumpToToday()
            advanceUntilIdle()

            // Assert
            assertTrue(vm.uiState.value.isViewingToday)
            assertEquals(today, vm.uiState.value.selectedDate)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun toolsSheetShareDialogAndNotices_followOpenDismissLifecycle() = runTest {
        // Arrange
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val vm = TodayViewModel(
                almanac = LunarAlmanac(StaticContentRepository(fakeStaticReader())),
                settingsRepository = SettingsRepository(FakePrefStore()),
                initialToday = IsoDate(2026, 12, 9),
            )
            advanceUntilIdle()

            // Act & Assert — Tools Sheet + Theme Preset
            vm.openToolsSheet()
            assertTrue(vm.uiState.value.isToolsSheetOpen)
            vm.selectThemePreset("muc-dem")
            advanceUntilIdle()
            assertEquals("muc-dem", vm.uiState.value.activeThemeId)
            assertFalse(vm.uiState.value.isToolsSheetOpen)

            // Act & Assert — Share Dialog
            vm.openShareDialog()
            assertTrue(vm.uiState.value.isShareDialogOpen)
            vm.dismissShareDialog()
            assertFalse(vm.uiState.value.isShareDialogOpen)

            // Act & Assert — Status Notice
            vm.showNotice("Sắp ra mắt")
            assertEquals("Sắp ra mắt", vm.uiState.value.statusNotice)
            vm.clearNotice()
            assertNull(vm.uiState.value.statusNotice)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun buildShareSummary_formatsAlmanacAndHandlesMissingAuthorCleanly() = runTest {
        // Arrange
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val vm = TodayViewModel(
                almanac = LunarAlmanac(StaticContentRepository(fakeStaticReader(includeAuthor = false))),
                settingsRepository = SettingsRepository(FakePrefStore()),
                initialToday = IsoDate(2026, 12, 9),
            )
            advanceUntilIdle()
            val data = vm.uiState.value.currentAlmanac!!

            // Act
            val summary = vm.buildShareSummary(data)

            // Assert
            assertTrue(summary.contains("9/12/2026"))
            assertTrue(summary.contains("Bính Ngọ"))
            assertTrue(summary.contains("Giờ Hoàng Đạo"))
            assertTrue(summary.contains("Uống nước nhớ nguồn."))
            assertFalse(summary.contains("— null"))
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun dateJumpState_requestAndConsume_clearsOneShotSignal() {
        // Arrange
        val jumpState = DateJumpState()
        val target = IsoDate(2026, 2, 17)

        // Act
        jumpState.requestJump(target)
        val pending = jumpState.pendingDate.value
        jumpState.consume()

        // Assert
        assertEquals(target, pending)
        assertNull(jumpState.pendingDate.value)
    }
}
