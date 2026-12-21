package app.lichvannien.ui.xemtuoi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.fengshui.CompatibilityContext
import app.lichvannien.core.fengshui.CompatibilityPerson
import app.lichvannien.core.fengshui.NhomSoTuoiEngine
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.fengshui.SoTuoiEngine
import app.lichvannien.core.fengshui.YearBoundaryMode
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.AcquaintanceDataSource
import app.lichvannien.data.events.AcquaintanceModel
import app.lichvannien.data.profile.PersonalProfile
import app.lichvannien.data.profile.ProfileDataSource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class XemTuoiViewModel(
    private val profileRepository: ProfileDataSource,
    private val acquaintanceRepository: AcquaintanceDataSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(XemTuoiUiState())
    val uiState: StateFlow<XemTuoiUiState> = _uiState.asStateFlow()

    private var cachedProfile: PersonalProfile? = null
    private var hasAutofilledProfile = false

    init {
        refreshAcquaintances()
        recomputeAll()
        viewModelScope.launch {
            profileRepository.profile.collectLatest { profile ->
                cachedProfile = profile
                _uiState.update { it.copy(hasPersonalProfile = profile.isConfigured) }
                if (profile.isConfigured && !hasAutofilledProfile) {
                    hasAutofilledProfile = true
                    applyProfileToPersonA(profile)
                }
            }
        }
    }

    fun selectMode(mode: CompatibilityContext) {
        _uiState.update { state ->
            val seededGroup = if (mode == CompatibilityContext.GROUP && state.groupMembers.isEmpty()) {
                seedDefaultGroupMembers(state)
            } else {
                state.groupMembers
            }
            state.copy(mode = mode, groupMembers = seededGroup, statusMessage = null)
        }
        recomputeAll()
    }

    fun selectBoundaryMode(mode: YearBoundaryMode) {
        _uiState.update { it.copy(boundaryMode = mode, statusMessage = null) }
        recomputeAll()
    }

    fun autofillFromMyProfile() {
        val profile = cachedProfile
        if (profile == null || !profile.isConfigured) {
            _uiState.update {
                it.copy(statusMessage = "Chưa có Hồ sơ cá nhân. Bạn có thể thiết lập tại mục Cài đặt.")
            }
            return
        }
        applyProfileToPersonA(profile)
        _uiState.update { it.copy(statusMessage = "Đã điền từ Hồ sơ của tôi.") }
    }

    fun updatePersonA(transform: (PersonDraft) -> PersonDraft) {
        _uiState.update { it.copy(personA = transform(it.personA), statusMessage = null) }
        recomputeAll()
    }

    fun updatePersonB(transform: (PersonDraft) -> PersonDraft) {
        _uiState.update { it.copy(personB = transform(it.personB), statusMessage = null) }
        recomputeAll()
    }

    fun pickAcquaintanceForPersonB(item: AcquaintanceModel) {
        val date = IsoDate.parseIsoOrNull(item.birthDate) ?: return
        _uiState.update {
            it.copy(
                personB = PersonDraft.fromIso(
                    id = item.id,
                    name = item.name,
                    date = date,
                    gender = ProfileGender.fromCode(item.gender),
                ),
                statusMessage = "Đã chọn ${item.name}.",
            )
        }
        recomputeAll()
    }

    @OptIn(ExperimentalTime::class)
    fun savePersonBToAcquaintances() {
        val draft = _uiState.value.personB
        val date = draft.toIsoDateOrNull()
        if (date == null) {
            _uiState.update { it.copy(statusMessage = "Ngày sinh Người B chưa hợp lệ.") }
            return
        }
        val cleanName = draft.name.trim().ifEmpty { "Người đối chiếu" }
        val id = if (draft.id.startsWith("acq_")) {
            draft.id
        } else {
            "acq_${Clock.System.now().toEpochMilliseconds()}"
        }
        acquaintanceRepository.upsert(
            AcquaintanceModel(
                id = id,
                name = cleanName,
                birthDate = date.formatIso(),
                gender = draft.gender.code,
            ),
        )
        refreshAcquaintances()
        _uiState.update {
            it.copy(
                personB = it.personB.copy(id = id, name = cleanName),
                statusMessage = "Đã lưu $cleanName vào danh bạ tuổi.",
            )
        }
    }

    fun deleteAcquaintance(id: String) {
        acquaintanceRepository.softDelete(id)
        refreshAcquaintances()
        _uiState.update { it.copy(statusMessage = "Đã xóa khỏi danh bạ tuổi.") }
    }

    fun updateNewMemberDraft(
        name: String? = null,
        year: String? = null,
        month: String? = null,
        day: String? = null,
        gender: ProfileGender? = null,
    ) {
        _uiState.update { state ->
            state.copy(
                newMemberName = name ?: state.newMemberName,
                newMemberYear = year ?: state.newMemberYear,
                newMemberMonth = month ?: state.newMemberMonth,
                newMemberDay = day ?: state.newMemberDay,
                newMemberGender = gender ?: state.newMemberGender,
                statusMessage = null,
            )
        }
    }

    @OptIn(ExperimentalTime::class)
    fun addManualGroupMember() {
        val state = _uiState.value
        if (state.groupMembers.size >= NhomSoTuoiEngine.MAX_MEMBERS) {
            _uiState.update { it.copy(statusMessage = "Nhóm tối đa ${NhomSoTuoiEngine.MAX_MEMBERS} thành viên.") }
            return
        }
        val draft = PersonDraft(
            id = "grp_${Clock.System.now().toEpochMilliseconds()}_${state.groupMembers.size}",
            name = state.newMemberName.trim().ifEmpty { "Thành viên ${state.groupMembers.size + 1}" },
            yearText = state.newMemberYear,
            monthText = state.newMemberMonth,
            dayText = state.newMemberDay,
            gender = state.newMemberGender,
        )
        val person = draft.toCompatibilityPersonOrNull(draft.name)
        if (person == null) {
            _uiState.update { it.copy(statusMessage = "Ngày sinh thành viên mới chưa hợp lệ.") }
            return
        }
        _uiState.update {
            it.copy(
                groupMembers = it.groupMembers + person,
                newMemberName = "",
                statusMessage = "Đã thêm ${person.name} vào nhóm.",
            )
        }
        recomputeAll()
    }

    fun addAcquaintanceToGroup(item: AcquaintanceModel) {
        val state = _uiState.value
        if (state.groupMembers.size >= NhomSoTuoiEngine.MAX_MEMBERS) {
            _uiState.update { it.copy(statusMessage = "Nhóm tối đa ${NhomSoTuoiEngine.MAX_MEMBERS} thành viên.") }
            return
        }
        if (state.groupMembers.any { it.id == item.id }) {
            _uiState.update { it.copy(statusMessage = "${item.name} đã có trong nhóm.") }
            return
        }
        val date = IsoDate.parseIsoOrNull(item.birthDate) ?: return
        val person = CompatibilityPerson(
            id = item.id,
            name = item.name,
            birthDate = date,
            gender = ProfileGender.fromCode(item.gender),
        )
        _uiState.update {
            it.copy(
                groupMembers = it.groupMembers + person,
                statusMessage = "Đã thêm ${item.name} vào nhóm.",
            )
        }
        recomputeAll()
    }

    fun removeGroupMember(id: String) {
        _uiState.update { state ->
            state.copy(
                groupMembers = state.groupMembers.filterNot { it.id == id },
                selectedGroupPairKey = null,
            )
        }
        recomputeAll()
    }

    fun selectGroupPair(indexA: Int, indexB: Int) {
        if (indexA == indexB) return
        val key = "${minOf(indexA, indexB)}-${maxOf(indexA, indexB)}"
        _uiState.update { it.copy(selectedGroupPairKey = key) }
    }

    private fun applyProfileToPersonA(profile: PersonalProfile) {
        val date = profile.birthDate ?: return
        _uiState.update {
            it.copy(
                personA = PersonDraft.fromIso(
                    id = "self",
                    name = profile.displayName.ifBlank { "Bản thân" },
                    date = date,
                    gender = profile.gender,
                ),
            )
        }
        recomputeAll()
    }

    private fun seedDefaultGroupMembers(state: XemTuoiUiState): List<CompatibilityPerson> {
        val list = mutableListOf<CompatibilityPerson>()
        state.personA.toCompatibilityPersonOrNull("Người 1")?.let(list::add)
        state.personB.toCompatibilityPersonOrNull("Người 2")?.let(list::add)
        list.add(
            CompatibilityPerson(
                id = "seed_3",
                name = "Thành viên 3",
                birthDate = IsoDate(1994, 10, 12),
                gender = ProfileGender.MALE,
            ),
        )
        return list
    }

    private fun refreshAcquaintances() {
        val items = runCatching { acquaintanceRepository.listAll() }.getOrDefault(emptyList())
        _uiState.update { it.copy(savedAcquaintances = items) }
    }

    private fun recomputeAll() {
        _uiState.update { state ->
            val a = state.personA.toCompatibilityPersonOrNull("Người A")
            val b = state.personB.toCompatibilityPersonOrNull("Người B")
            val pair = if (a != null && b != null) {
                SoTuoiEngine.evaluatePair(
                    personA = a,
                    personB = b,
                    boundaryMode = state.boundaryMode,
                    context = state.mode,
                )
            } else {
                null
            }
            val group = if (state.groupMembers.size >= NhomSoTuoiEngine.MIN_MEMBERS) {
                NhomSoTuoiEngine.evaluateGroup(state.groupMembers, state.boundaryMode)
            } else {
                null
            }
            state.copy(pairResult = pair, groupResult = group)
        }
    }
}
