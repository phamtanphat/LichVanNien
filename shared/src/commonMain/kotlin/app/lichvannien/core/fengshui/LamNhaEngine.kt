package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.CanChiPair
import app.lichvannien.core.lunar.NapAm
import app.lichvannien.core.lunar.NapAmEntry

enum class KimLauKind(
    val labelVi: String,
    val isBad: Boolean,
    val descriptionVi: String,
) {
    NONE("Không phạm Kim Lâu", false, "Tuổi mụ không rơi vào 4 cung Kim Lâu, thuận lợi đứng tên xây dựng."),
    THAN("Phạm Kim Lâu Thân", true, "Dư 1: bất lợi cho bản thân gia chủ, nên mượn tuổi hoặc đợi năm khác."),
    THE("Phạm Kim Lâu Thê", true, "Dư 3: bất lợi cho vợ/chồng gia chủ, nên cân nhắc mượn tuổi."),
    TU("Phạm Kim Lâu Tử", true, "Dư 6: bất lợi cho con cái, nên mượn tuổi làm lễ động thổ."),
    LUC_SUC("Phạm Kim Lâu Lục Súc", true, "Dư 8: bất lợi cho kinh tế và vật nuôi, nên hóa giải hoặc mượn tuổi."),
}

enum class HoangOcPalace(
    val labelVi: String,
    val isBad: Boolean,
    val descriptionVi: String,
) {
    NHAT_CAT("Nhất Cát (Tốt)", false, "Làm nhà năm này có chốn an cư tốt, mọi việc hanh thông."),
    NHI_NGHI("Nhì Nghi (Tốt)", false, "Nhà cửa hưng vượng, giàu có và yên ổn."),
    TAM_DIA_SAT("Tam Địa Sát (Xấu)", true, "Phạm cung xấu dễ ảnh hưởng sức khỏe gia chủ, nên tránh hoặc mượn tuổi."),
    TU_TAN_TAI("Tứ Tấn Tài (Tốt)", false, "Phúc lộc tới nhà, thuận lợi công danh và tài vận."),
    NGU_THO_TU("Ngũ Thọ Tử (Xấu)", true, "Cung xấu nặng trong Hoang Ốc, tránh tự đứng tên khởi công."),
    LUC_HOANG_OC("Lục Hoang Ốc (Xấu)", true, "Khó thành đạt và dễ trục trặc khi xây dựng, nên mượn tuổi."),
    UNDER_TEN("Chưa tính (< 10 tuổi)", false, "Tuổi mụ dưới 10 chưa áp dụng vòng lục cung Hoang Ốc."),
}

data class TamTaiCheck(
    val isBad: Boolean,
    val labelVi: String,
    val tabooYearsVi: String,
    val descriptionVi: String,
)

data class LamNhaEvaluation(
    val birthYear: Int,
    val birthCanChi: CanChiPair,
    val birthNapAm: NapAmEntry,
    val buildYear: Int,
    val buildCanChi: CanChiPair,
    val tuoiMu: Int,
    val tamTai: TamTaiCheck,
    val kimLau: KimLauKind,
    val hoangOc: HoangOcPalace,
    val isAllClear: Boolean,
    val summaryVi: String,
)

data class BorrowedAgeOption(
    val birthYear: Int,
    val canChi: CanChiPair,
    val tuoiMu: Int,
    val hoangOc: HoangOcPalace,
)

/**
 * Classical Vietnamese house-building age evaluator (Tam Tai, Kim Lâu, Hoang Ốc) by Lunar Tuổi Mụ.
 */
object LamNhaEngine {

    const val MIN_YEAR = 1900
    const val MAX_YEAR = 2199

    fun evaluate(birthYear: Int, buildYear: Int): LamNhaEvaluation {
        val safeBirth = birthYear.coerceIn(MIN_YEAR, MAX_YEAR)
        val safeBuild = buildYear.coerceIn(safeBirth, MAX_YEAR)
        val tuoiMu = (safeBuild - safeBirth + 1).coerceAtLeast(1)
        val birthCanChi = CanChi.yearCanChi(safeBirth)
        val buildCanChi = CanChi.yearCanChi(safeBuild)

        val tamTai = checkTamTai(birthCanChi.chiIndex, buildCanChi.chiIndex)
        val kimLau = checkKimLau(tuoiMu)
        val hoangOc = checkHoangOc(tuoiMu)
        val isAllClear = !tamTai.isBad && !kimLau.isBad && !hoangOc.isBad

        val summary = if (isAllClear) {
            "Năm $safeBuild (${buildCanChi.label}) không phạm Tam Tai, Kim Lâu hay Hoang Ốc — rất thuận lợi để khởi công."
        } else {
            val issues = buildList {
                if (tamTai.isBad) add("Tam Tai")
                if (kimLau.isBad) add(kimLau.labelVi.removePrefix("Phạm "))
                if (hoangOc.isBad) add("Hoang Ốc (${hoangOc.labelVi.substringBefore(" (")})")
            }.joinToString(", ")
            "Năm $safeBuild (${buildCanChi.label}) phạm $issues. Nên chọn năm đẹp khác hoặc mượn tuổi hợp để động thổ."
        }

        return LamNhaEvaluation(
            birthYear = safeBirth,
            birthCanChi = birthCanChi,
            birthNapAm = NapAm.forCanChi(birthCanChi),
            buildYear = safeBuild,
            buildCanChi = buildCanChi,
            tuoiMu = tuoiMu,
            tamTai = tamTai,
            kimLau = kimLau,
            hoangOc = hoangOc,
            isAllClear = isAllClear,
            summaryVi = summary,
        )
    }

    fun checkTamTai(birthChiIndex: Int, buildChiIndex: Int): TamTaiCheck {
        val triad = TAM_TAI_BY_BIRTH_CHI[birthChiIndex % 12] ?: listOf(2, 3, 4)
        val isBad = (buildChiIndex % 12) in triad
        val yearsLabel = triad.joinToString(" – ") { CanChi.CHI[it] }
        return if (isBad) {
            TamTaiCheck(
                isBad = true,
                labelVi = "Phạm Tam Tai (${CanChi.CHI[buildChiIndex % 12]})",
                tabooYearsVi = yearsLabel,
                descriptionVi = "Tuổi ${CanChi.CHI[birthChiIndex % 12]} gặp hạn Tam Tai vào các năm $yearsLabel.",
            )
        } else {
            TamTaiCheck(
                isBad = false,
                labelVi = "Không phạm Tam Tai",
                tabooYearsVi = yearsLabel,
                descriptionVi = "Năm ${CanChi.CHI[buildChiIndex % 12]} nằm ngoài chu kỳ Tam Tai ($yearsLabel).",
            )
        }
    }

    fun checkKimLau(tuoiMu: Int): KimLauKind = when (tuoiMu % 9) {
        1 -> KimLauKind.THAN
        3 -> KimLauKind.THE
        6 -> KimLauKind.TU
        8 -> KimLauKind.LUC_SUC
        else -> KimLauKind.NONE
    }

    fun checkHoangOc(tuoiMu: Int): HoangOcPalace {
        if (tuoiMu < 10) return HoangOcPalace.UNDER_TEN
        val tens = tuoiMu / 10
        val units = tuoiMu % 10
        val index = ((tens + units - 1) % 6 + 6) % 6
        return HOANG_OC_CYCLE[index]
    }

    fun forecastNextYears(
        birthYear: Int,
        fromYear: Int,
        span: Int = 10,
    ): List<LamNhaEvaluation> {
        val safeBirth = birthYear.coerceIn(MIN_YEAR, MAX_YEAR)
        val start = fromYear.coerceIn(safeBirth, MAX_YEAR)
        val count = span.coerceIn(1, 20)
        return (0 until count)
            .map { start + it }
            .filter { it <= MAX_YEAR }
            .map { evaluate(safeBirth, it) }
    }

    fun recommendBorrowedAges(
        buildYear: Int,
        minBirthYear: Int = 1960,
        maxBirthYear: Int = 2008,
    ): List<BorrowedAgeOption> {
        val safeBuild = buildYear.coerceIn(MIN_YEAR, MAX_YEAR)
        val start = minBirthYear.coerceIn(MIN_YEAR, safeBuild - 18)
        val end = maxBirthYear.coerceIn(start, safeBuild - 18)
        return (end downTo start).mapNotNull { candidateYear ->
            val eval = evaluate(candidateYear, safeBuild)
            if (eval.isAllClear) {
                BorrowedAgeOption(
                    birthYear = candidateYear,
                    canChi = eval.birthCanChi,
                    tuoiMu = eval.tuoiMu,
                    hoangOc = eval.hoangOc,
                )
            } else {
                null
            }
        }
    }

    private val HOANG_OC_CYCLE = listOf(
        HoangOcPalace.NHAT_CAT,
        HoangOcPalace.NHI_NGHI,
        HoangOcPalace.TAM_DIA_SAT,
        HoangOcPalace.TU_TAN_TAI,
        HoangOcPalace.NGU_THO_TU,
        HoangOcPalace.LUC_HOANG_OC,
    )

    private val TAM_TAI_BY_BIRTH_CHI: Map<Int, List<Int>> = mapOf(
        8 to listOf(2, 3, 4),   // Thân -> Dần, Mão, Thìn
        0 to listOf(2, 3, 4),   // Tý -> Dần, Mão, Thìn
        4 to listOf(2, 3, 4),   // Thìn -> Dần, Mão, Thìn
        2 to listOf(8, 9, 10),  // Dần -> Thân, Dậu, Tuất
        6 to listOf(8, 9, 10),  // Ngọ -> Thân, Dậu, Tuất
        10 to listOf(8, 9, 10), // Tuất -> Thân, Dậu, Tuất
        5 to listOf(11, 0, 1),  // Tỵ -> Hợi, Tý, Sửu
        9 to listOf(11, 0, 1),  // Dậu -> Hợi, Tý, Sửu
        1 to listOf(11, 0, 1),  // Sửu -> Hợi, Tý, Sửu
        11 to listOf(5, 6, 7),  // Hợi -> Tỵ, Ngọ, Mùi
        3 to listOf(5, 6, 7),   // Mão -> Tỵ, Ngọ, Mùi
        7 to listOf(5, 6, 7),   // Mùi -> Tỵ, Ngọ, Mùi
    )
}
