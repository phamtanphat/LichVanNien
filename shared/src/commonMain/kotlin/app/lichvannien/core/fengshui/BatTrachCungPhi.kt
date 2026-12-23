package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.FiveElement

enum class ProfileGender(val code: String, val labelVi: String) {
    MALE("MALE", "Nam"),
    FEMALE("FEMALE", "Nữ"),
    ;

    companion object {
        fun fromCode(code: String?): ProfileGender =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MALE
    }
}

enum class CungPhiGroup(val labelVi: String) {
    DONG_TU_MENH("Đông Tứ Mệnh"),
    TAY_TU_MENH("Tây Tứ Mệnh"),
}

enum class CungPhi(
    val guaNumber: Int,
    val labelVi: String,
    val element: FiveElement,
    val group: CungPhiGroup,
) {
    KHAM(1, "Khảm", FiveElement.THUY, CungPhiGroup.DONG_TU_MENH),
    KHON(2, "Khôn", FiveElement.THO, CungPhiGroup.TAY_TU_MENH),
    CHAN(3, "Chấn", FiveElement.MOC, CungPhiGroup.DONG_TU_MENH),
    TON(4, "Tốn", FiveElement.MOC, CungPhiGroup.DONG_TU_MENH),
    CAN_NW(6, "Càn", FiveElement.KIM, CungPhiGroup.TAY_TU_MENH),
    DOAI(7, "Đoài", FiveElement.KIM, CungPhiGroup.TAY_TU_MENH),
    CAN_NE(8, "Cấn", FiveElement.THO, CungPhiGroup.TAY_TU_MENH),
    LY(9, "Ly", FiveElement.HOA, CungPhiGroup.DONG_TU_MENH),
}

/**
 * Classical Vietnamese Bát Trạch Minh Cảnh Cung Phi calculator (1900..2199).
 * Uses 4-digit year digital root so 19xx, 20xx, and 21xx follow one continuous formula,
 * mapping Trung Cung (5) -> Khôn for Male and Cấn for Female.
 */
object BatTrachCungPhi {

    fun calculate(lunarBirthYear: Int, gender: ProfileGender): CungPhi {
        val digitalRoot = digitalRootOfYear(lunarBirthYear)
        val rawNumber = when (gender) {
            ProfileGender.MALE -> {
                val r = (11 - digitalRoot) % 9
                if (r <= 0) r + 9 else r
            }
            ProfileGender.FEMALE -> {
                val r = (4 + digitalRoot) % 9
                if (r == 0) 9 else r
            }
        }
        val resolvedNumber = when {
            rawNumber == 5 && gender == ProfileGender.MALE -> 2
            rawNumber == 5 && gender == ProfileGender.FEMALE -> 8
            else -> rawNumber
        }
        return CungPhi.entries.first { it.guaNumber == resolvedNumber }
    }

    private fun digitalRootOfYear(year: Int): Int {
        val positive = kotlin.math.abs(year)
        val mod = positive % 9
        return if (mod == 0) 9 else mod
    }
}
