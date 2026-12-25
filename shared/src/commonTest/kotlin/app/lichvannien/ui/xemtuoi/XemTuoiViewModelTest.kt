package app.lichvannien.ui.xemtuoi

import app.lichvannien.core.fengshui.CompatibilityContext
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.fengshui.YearBoundaryMode
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.AcquaintanceDataSource
import app.lichvannien.data.events.AcquaintanceModel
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
class XemTuoiViewModelTest {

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
    fun autofillsPersonAFromProfileAndSavesAcquaintance() = runTest {
        val fakeProfile = FakeProfileSource(
            PersonalProfile(
                displayName = "Minh",
                birthDate = IsoDate(1992, 6, 15),
                gender = ProfileGender.MALE,
            ),
        )
        val fakeAcq = FakeAcquaintanceSource()
        val vm = XemTuoiViewModel(fakeProfile, fakeAcq)
        advanceUntilIdle()

        assertEquals("Minh", vm.uiState.value.personA.name)
        assertTrue(vm.uiState.value.hasPersonalProfile)
        assertNotNull(vm.uiState.value.pairResult)

        vm.updatePersonB { it.copy(name = "Lan", yearText = "1996", monthText = "8", dayText = "20") }
        vm.savePersonBToAcquaintances()
        assertEquals(1, vm.uiState.value.savedAcquaintances.size)
        assertEquals("Lan", vm.uiState.value.savedAcquaintances.first().name)

        val savedId = vm.uiState.value.savedAcquaintances.first().id
        vm.deleteAcquaintance(savedId)
        assertTrue(vm.uiState.value.savedAcquaintances.isEmpty())
    }

    @Test
    fun switchesBoundaryModeAndGroupMatrix() = runTest {
        val vm = XemTuoiViewModel(FakeProfileSource(), FakeAcquaintanceSource())
        advanceUntilIdle()

        vm.selectBoundaryMode(YearBoundaryMode.LAP_XUAN)
        assertEquals(YearBoundaryMode.LAP_XUAN, vm.uiState.value.boundaryMode)

        vm.selectMode(CompatibilityContext.GROUP)
        assertEquals(CompatibilityContext.GROUP, vm.uiState.value.mode)
        assertEquals(3, vm.uiState.value.groupMembers.size)
        assertNotNull(vm.uiState.value.groupResult)
        assertEquals(3, vm.uiState.value.groupResult?.pairs?.size)

        vm.updateNewMemberDraft(name = "Hà", year = "1993", month = "4", day = "12", gender = ProfileGender.FEMALE)
        vm.addManualGroupMember()
        assertEquals(4, vm.uiState.value.groupMembers.size)
        assertEquals(6, vm.uiState.value.groupResult?.pairs?.size)
    }

    private class FakeProfileSource(initial: PersonalProfile = PersonalProfile()) : ProfileDataSource {
        private val flow = MutableStateFlow(initial)
        override val profile: Flow<PersonalProfile> = flow
        override suspend fun saveProfile(profile: PersonalProfile) {
            flow.value = profile
        }
        override suspend fun clearProfile() {
            flow.value = PersonalProfile()
        }
    }

    private class FakeAcquaintanceSource : AcquaintanceDataSource {
        private val items = mutableListOf<AcquaintanceModel>()
        override fun listAll(): List<AcquaintanceModel> = items.toList()
        override fun upsert(model: AcquaintanceModel) {
            items.removeAll { it.id == model.id }
            items.add(model)
        }
        override fun softDelete(id: String) {
            items.removeAll { it.id == id }
        }
    }
}
