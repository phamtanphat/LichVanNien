package app.lichvannien.data.profile

import app.lichvannien.core.fengshui.BatTrachCungPhi
import app.lichvannien.core.fengshui.CungPhi
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.CanChiPair
import app.lichvannien.core.lunar.FourPillars
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.core.lunar.NapAm
import app.lichvannien.core.lunar.NapAmEntry

data class PersonalProfile(
    val displayName: String = "",
    val birthDate: IsoDate? = null,
    val birthHourChiIndex: Int? = null,
    val gender: ProfileGender = ProfileGender.MALE,
) {
    val isConfigured: Boolean
        get() = birthDate != null

    fun computeIdentitySummary(): ProfileIdentitySummary? {
        val solar = birthDate ?: return null
        val jdn = solar.jdn
        val lunar = LunarCalendar.solarToLunar(solar)
        val pillars = CanChi.fourPillars(jdn, lunar)
        val hourPair = birthHourChiIndex?.let { idx ->
            CanChi.hourCanChi(jdn, idx.coerceIn(0, 11))
        }
        return ProfileIdentitySummary(
            solarDate = solar,
            lunarDate = lunar,
            fourPillars = pillars,
            birthHourCanChi = hourPair,
            yearNapAm = NapAm.forCanChi(pillars.year),
            cungPhi = BatTrachCungPhi.calculate(lunar.year, gender),
        )
    }

    companion object {
        val BIRTH_HOUR_LABELS: List<String> = listOf(
            "Tý (23:00–01:00)",
            "Sửu (01:00–03:00)",
            "Dần (03:00–05:00)",
            "Mão (05:00–07:00)",
            "Thìn (07:00–09:00)",
            "Tỵ (09:00–11:00)",
            "Ngọ (11:00–13:00)",
            "Mùi (13:00–15:00)",
            "Thân (15:00–17:00)",
            "Dậu (17:00–19:00)",
            "Tuất (19:00–21:00)",
            "Hợi (21:00–23:00)",
        )
    }
}

data class ProfileIdentitySummary(
    val solarDate: IsoDate,
    val lunarDate: LunarDate,
    val fourPillars: FourPillars,
    val birthHourCanChi: CanChiPair?,
    val yearNapAm: NapAmEntry,
    val cungPhi: CungPhi,
)
