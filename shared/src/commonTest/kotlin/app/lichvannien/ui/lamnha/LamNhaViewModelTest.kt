package app.lichvannien.ui.lamnha

import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.profile.PersonalProfile
import app.lichvannien.data.profile.ProfileDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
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

@OptIn(ExperimentalCoroutinesApi::class)
class LamNhaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun autofillsBirthYearAndStepsBuildYear() = runTest {
        val profile = PersonalProfile(
            displayName = "Minh",
            birthDate = IsoDate(1990, 5, 10),
            gender = ProfileGender.MALE,
        )
        val vm = LamNhaViewModel(
            profileRepository = FakeProfileSource(profile),
            currentYearProvider = { 2026 },
        )
        advanceUntilIdle()

        assertEquals("1990", vm.uiState.value.birthYearText)
        assertEquals(2026, vm.uiState.value.buildYear)
        assertNotNull(vm.uiState.value.evaluation)
        assertEquals(10, vm.uiState.value.tenYearForecast.size)
        assertTrue(vm.uiState.value.borrowedAges.isNotEmpty())

        vm.stepBuildYear(1)
        assertEquals(2027, vm.uiState.value.buildYear)
        assertEquals(38, vm.uiState.value.evaluation?.tuoiMu)
    }

    private class FakeProfileSource(initial: PersonalProfile) : ProfileDataSource {
        private val flow = MutableStateFlow(initial)
        override val profile: Flow<PersonalProfile> = flow
        override suspend fun saveProfile(profile: PersonalProfile) {
            flow.value = profile
        }
        override suspend fun clearProfile() {
            flow.value = PersonalProfile()
        }
    }
}
