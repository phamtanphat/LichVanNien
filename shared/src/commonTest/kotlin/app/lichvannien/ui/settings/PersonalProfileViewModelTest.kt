package app.lichvannien.ui.settings

import app.lichvannien.core.fengshui.CungPhi
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.profile.PersonalProfile
import app.lichvannien.data.profile.ProfileDataSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PersonalProfileViewModelTest {

    @Test
    fun computesLiveIdentitySummarySavesWithoutBirthHourAndClears() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val flow = MutableStateFlow(PersonalProfile())
            val repo = object : ProfileDataSource {
                override val profile = flow
                override suspend fun saveProfile(profile: PersonalProfile) {
                    flow.value = profile
                }
                override suspend fun clearProfile() {
                    flow.value = PersonalProfile()
                }
            }

            val vm = PersonalProfileViewModel(repo)
            advanceUntilIdle()

            vm.onNameChanged("Phạm Minh")
            vm.onSelectGender(ProfileGender.MALE)
            vm.onDayChanged("15")
            vm.onMonthChanged("8")
            vm.onYearChanged("1994")

            val summary = assertNotNull(vm.uiState.value.summary)
            assertEquals("Giáp Tuất", summary.fourPillars.year.label)
            assertEquals("Sơn Đầu Hỏa", summary.yearNapAm.nameVi)
            assertEquals(CungPhi.CAN_NW, summary.cungPhi)
            assertNull(summary.birthHourCanChi)

            // Save works cleanly with "Không rõ giờ sinh" (birthHourChiIndex == null)
            vm.onSaveProfile()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.hasSavedProfile)
            assertEquals(IsoDate(1994, 8, 15), flow.value.birthDate)

            // Toggle to Lunar mode converts date inputs accurately
            vm.onToggleCalendarMode(true)
            assertTrue(vm.uiState.value.isLunarInput)
            assertEquals(IsoDate(1994, 8, 15), vm.uiState.value.resolvedSolarDate)

            // Clear profile removes stored data
            vm.onClearProfile()
            advanceUntilIdle()
            assertFalse(flow.value.isConfigured)
            assertNull(vm.uiState.value.summary)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
