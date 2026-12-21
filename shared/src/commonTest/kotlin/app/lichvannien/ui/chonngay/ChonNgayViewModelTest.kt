package app.lichvannien.ui.chonngay

import app.lichvannien.core.fengshui.ChonNgayDataSource
import app.lichvannien.core.fengshui.ChonNgayEngine
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.fengshui.ScoredDayCandidate
import app.lichvannien.core.fengshui.ViecChonNgay
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.profile.PersonalProfile
import app.lichvannien.data.profile.ProfileDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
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

@OptIn(ExperimentalCoroutinesApi::class)
class ChonNgayViewModelTest {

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
    fun loadsTasksAutofillsOwnerYearAndScansWindow() = runTest {
        val fakeProfile = FakeProfileSource(
            PersonalProfile(
                displayName = "An",
                birthDate = IsoDate(1994, 5, 10),
                gender = ProfileGender.MALE,
            ),
        )
        val vm = ChonNgayViewModel(
            useCase = FakeChonNgayUseCase(),
            profileRepository = fakeProfile,
            todayProvider = { IsoDate(2026, 3, 1) },
        )
        advanceUntilIdle()

        assertEquals(2, vm.uiState.value.tasks.size)
        assertEquals("1994", vm.uiState.value.ownerBirthYearText)
        assertTrue(vm.uiState.value.filterByOwnerAge)
        assertTrue(vm.uiState.value.candidates.isNotEmpty())

        vm.selectTask("gia-thu")
        advanceUntilIdle()
        assertEquals("gia-thu", vm.uiState.value.selectedTaskId)

        vm.selectWindowDays(30)
        advanceUntilIdle()
        assertEquals(30, vm.uiState.value.windowDays)

        val beforeAdvance = vm.uiState.value.startDate
        vm.advanceWindow()
        advanceUntilIdle()
        assertEquals(beforeAdvance.jdn + 30, vm.uiState.value.startDate.jdn)
    }

    private class FakeChonNgayUseCase : ChonNgayDataSource {
        private val tasks = listOf(
            ViecChonNgay(id = "khai-truong", viet = "Khai trương"),
            ViecChonNgay(id = "gia-thu", viet = "Cưới hỏi"),
        )

        override suspend fun getTasks(): List<ViecChonNgay> = tasks

        override suspend fun scanAuspiciousDays(
            taskId: String,
            startDate: IsoDate,
            dayCount: Int,
            ownerBirthYear: Int?,
            hideHardTaboos: Boolean,
        ): List<ScoredDayCandidate> {
            val task = tasks.first { it.id == taskId }
            return ChonNgayEngine.scanWindow(
                task = task,
                startDate = startDate,
                dayCount = dayCount,
                goodStarsByMonth = emptyList(),
                badStarsByMonth = emptyList(),
                ownerBirthYear = ownerBirthYear,
                hideHardTaboos = hideHardTaboos,
            )
        }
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
