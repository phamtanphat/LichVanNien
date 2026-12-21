package app.lichvannien.ui.xemtuoi

import app.lichvannien.core.fengshui.CompatibilityContext
import app.lichvannien.core.fengshui.CompatibilityPerson
import app.lichvannien.core.fengshui.GroupCompatibilityResult
import app.lichvannien.core.fengshui.PairCompatibilityResult
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.fengshui.YearBoundaryMode
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.AcquaintanceModel

data class PersonDraft(
    val id: String,
    val name: String,
    val yearText: String,
    val monthText: String,
    val dayText: String,
    val gender: ProfileGender,
) {
    fun toIsoDateOrNull(): IsoDate? {
        val y = yearText.trim().toIntOrNull() ?: return null
        val m = monthText.trim().toIntOrNull() ?: return null
        val d = dayText.trim().toIntOrNull() ?: return null
        if (y !in 1900..2100 || m !in 1..12 || d !in 1..31) return null
        val iso = buildString {
            append(y.toString().padStart(4, '0'))
            append('-')
            append(m.toString().padStart(2, '0'))
            append('-')
            append(d.toString().padStart(2, '0'))
        }
        return IsoDate.parseIsoOrNull(iso)
    }

    fun toCompatibilityPersonOrNull(fallbackName: String): CompatibilityPerson? {
        val date = toIsoDateOrNull() ?: return null
        return CompatibilityPerson(
            id = id,
            name = name.trim().ifEmpty { fallbackName },
            birthDate = date,
            gender = gender,
        )
    }

    companion object {
        fun fromIso(
            id: String,
            name: String,
            date: IsoDate,
            gender: ProfileGender,
        ): PersonDraft = PersonDraft(
            id = id,
            name = name,
            yearText = date.year.toString(),
            monthText = date.month.toString(),
            dayText = date.day.toString(),
            gender = gender,
        )
    }
}

data class XemTuoiUiState(
    val mode: CompatibilityContext = CompatibilityContext.COUPLE,
    val boundaryMode: YearBoundaryMode = YearBoundaryMode.TET,
    val personA: PersonDraft = PersonDraft.fromIso(
        id = "person_a",
        name = "Bản thân",
        date = IsoDate(1992, 6, 15),
        gender = ProfileGender.MALE,
    ),
    val personB: PersonDraft = PersonDraft.fromIso(
        id = "person_b",
        name = "Người đối chiếu",
        date = IsoDate(1996, 8, 20),
        gender = ProfileGender.FEMALE,
    ),
    val hasPersonalProfile: Boolean = false,
    val savedAcquaintances: List<AcquaintanceModel> = emptyList(),
    val pairResult: PairCompatibilityResult? = null,
    val groupMembers: List<CompatibilityPerson> = emptyList(),
    val groupResult: GroupCompatibilityResult? = null,
    val newMemberName: String = "",
    val newMemberYear: String = "1995",
    val newMemberMonth: String = "5",
    val newMemberDay: String = "10",
    val newMemberGender: ProfileGender = ProfileGender.MALE,
    val selectedGroupPairKey: String? = null,
    val statusMessage: String? = null,
)
