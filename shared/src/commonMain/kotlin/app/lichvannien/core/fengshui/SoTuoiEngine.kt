package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.CanChiPair
import app.lichvannien.core.lunar.FiveElement
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.NapAm
import app.lichvannien.core.lunar.NapAmEntry

enum class CompatibilityContext(val labelVi: String) {
    COUPLE("Đôi lứa"),
    BUSINESS("Làm ăn"),
    GROUP("Nhóm 3–6"),
}

enum class CompatibilityVerdict(
    val labelVi: String,
    val tone: CompatibilityTone,
) {
    GREAT("Tương Sinh Đại Cát", CompatibilityTone.GOOD),
    HARMONIOUS("Hài Hòa Tốt Đẹp", CompatibilityTone.GOOD),
    BALANCED("Trung Bình · Cần Dung Hòa", CompatibilityTone.NEUTRAL),
    NEEDS_CARE("Cần Lưu Ý · Gợi Ý Hóa Giải", CompatibilityTone.CAUTION),
}

enum class CompatibilityTone {
    GOOD,
    NEUTRAL,
    CAUTION,
}

data class CompatibilityPerson(
    val id: String,
    val name: String,
    val birthDate: IsoDate,
    val gender: ProfileGender,
)

data class ResolvedPersonProfile(
    val person: CompatibilityPerson,
    val effectiveYear: Int,
    val yearCanChi: CanChiPair,
    val napAm: NapAmEntry,
    val cungPhi: CungPhi,
)

data class CompatibilityFactor(
    val key: String,
    val titleVi: String,
    val relationLabelVi: String,
    val score: Int,
    val maxScore: Int,
    val tone: CompatibilityTone,
    val explanationVi: String,
)

data class PairCompatibilityResult(
    val personA: ResolvedPersonProfile,
    val personB: ResolvedPersonProfile,
    val totalScore: Int,
    val maxScore: Int = 100,
    val verdict: CompatibilityVerdict,
    val factors: List<CompatibilityFactor>,
    val adviceVi: String,
)

enum class BatTrachRelation(
    val labelVi: String,
    val score: Int,
    val tone: CompatibilityTone,
    val summaryVi: String,
) {
    SINH_KHI("Sinh Khí", 25, CompatibilityTone.GOOD, "Cung Phi tương hợp rất vượng, dễ đồng lòng và nâng đỡ nhau."),
    DIEN_NIEN("Diên Niên", 22, CompatibilityTone.GOOD, "Bền chặt, ổn định lâu dài, thuận hòa trong giao tiếp."),
    THIEN_Y("Thiên Y", 20, CompatibilityTone.GOOD, "Nhân hòa, gặp quý nhân, hỗ trợ tốt về sức khỏe và tinh thần."),
    PHUC_VI("Phục Vị", 16, CompatibilityTone.GOOD, "Bình an, dễ thấu hiểu nhưng cần thêm chủ động đổi mới."),
    HOA_HAI("Họa Hại", 10, CompatibilityTone.NEUTRAL, "Đôi khi dễ bất đồng chuyện nhỏ, nên giữ đối thoại cởi mở."),
    LUC_SAT("Lục Sát", 8, CompatibilityTone.NEUTRAL, "Cần rõ ràng về kỳ vọng và phân chia trách nhiệm để tránh hiểu lầm."),
    NGU_QUY("Ngũ Quỷ", 5, CompatibilityTone.CAUTION, "Khác biệt cách tiếp cận; nên lắng nghe kỹ và tránh quyết định nóng vội."),
    TUYET_MENH("Tuyệt Mệnh", 2, CompatibilityTone.CAUTION, "Hai cung đối nghịch; nên dung hòa bằng tôn trọng ranh giới và không gian riêng."),
}

/**
 * Decision D3 transparent 100-point 5-factor Vietnamese age compatibility engine.
 */
object SoTuoiEngine {

    fun resolveProfile(
        person: CompatibilityPerson,
        boundaryMode: YearBoundaryMode = YearBoundaryMode.TET,
    ): ResolvedPersonProfile {
        val effectiveYear = boundaryMode.resolveBirthYear(person.birthDate)
        val canChi = CanChi.yearCanChi(effectiveYear)
        return ResolvedPersonProfile(
            person = person,
            effectiveYear = effectiveYear,
            yearCanChi = canChi,
            napAm = NapAm.forCanChi(canChi),
            cungPhi = BatTrachCungPhi.calculate(effectiveYear, person.gender),
        )
    }

    fun evaluatePair(
        personA: CompatibilityPerson,
        personB: CompatibilityPerson,
        boundaryMode: YearBoundaryMode = YearBoundaryMode.TET,
        context: CompatibilityContext = CompatibilityContext.COUPLE,
    ): PairCompatibilityResult {
        val a = resolveProfile(personA, boundaryMode)
        val b = resolveProfile(personB, boundaryMode)

        val napAmFactor = scoreNapAm(a.napAm, b.napAm)
        val cungPhiFactor = scoreCungPhi(a.cungPhi, b.cungPhi)
        val diaChiFactor = scoreDiaChi(a.yearCanChi.chiIndex, b.yearCanChi.chiIndex)
        val thienCanFactor = scoreThienCan(a.yearCanChi.canIndex, b.yearCanChi.canIndex)
        val thienMenhFactor = scoreThienMenh(a.cungPhi, b.cungPhi)

        val factors = listOf(napAmFactor, cungPhiFactor, diaChiFactor, thienCanFactor, thienMenhFactor)
        val total = factors.sumOf { it.score }.coerceIn(0, 100)
        val verdict = verdictFor(total)

        return PairCompatibilityResult(
            personA = a,
            personB = b,
            totalScore = total,
            verdict = verdict,
            factors = factors,
            adviceVi = buildAdvice(verdict, context, factors),
        )
    }

    fun verdictFor(score: Int): CompatibilityVerdict = when {
        score >= 80 -> CompatibilityVerdict.GREAT
        score >= 65 -> CompatibilityVerdict.HARMONIOUS
        score >= 50 -> CompatibilityVerdict.BALANCED
        else -> CompatibilityVerdict.NEEDS_CARE
    }

    fun elementGenerates(from: FiveElement, to: FiveElement): Boolean = when (from) {
        FiveElement.KIM -> to == FiveElement.THUY
        FiveElement.THUY -> to == FiveElement.MOC
        FiveElement.MOC -> to == FiveElement.HOA
        FiveElement.HOA -> to == FiveElement.THO
        FiveElement.THO -> to == FiveElement.KIM
    }

    fun elementControls(from: FiveElement, to: FiveElement): Boolean = when (from) {
        FiveElement.KIM -> to == FiveElement.MOC
        FiveElement.MOC -> to == FiveElement.THO
        FiveElement.THO -> to == FiveElement.THUY
        FiveElement.THUY -> to == FiveElement.HOA
        FiveElement.HOA -> to == FiveElement.KIM
    }

    fun batTrachRelation(a: CungPhi, b: CungPhi): BatTrachRelation {
        if (a == b) return BatTrachRelation.PHUC_VI
        val pair = setOf(a, b)
        return when (pair) {
            setOf(CungPhi.KHAM, CungPhi.TON),
            setOf(CungPhi.LY, CungPhi.CHAN),
            setOf(CungPhi.CAN_NW, CungPhi.DOAI),
            setOf(CungPhi.KHON, CungPhi.CAN_NE),
            -> BatTrachRelation.SINH_KHI

            setOf(CungPhi.KHAM, CungPhi.LY),
            setOf(CungPhi.CHAN, CungPhi.TON),
            setOf(CungPhi.CAN_NW, CungPhi.KHON),
            setOf(CungPhi.DOAI, CungPhi.CAN_NE),
            -> BatTrachRelation.DIEN_NIEN

            setOf(CungPhi.KHAM, CungPhi.CHAN),
            setOf(CungPhi.LY, CungPhi.TON),
            setOf(CungPhi.CAN_NW, CungPhi.CAN_NE),
            setOf(CungPhi.KHON, CungPhi.DOAI),
            -> BatTrachRelation.THIEN_Y

            setOf(CungPhi.KHAM, CungPhi.DOAI),
            setOf(CungPhi.LY, CungPhi.CAN_NE),
            setOf(CungPhi.CHAN, CungPhi.KHON),
            setOf(CungPhi.TON, CungPhi.CAN_NW),
            -> BatTrachRelation.HOA_HAI

            setOf(CungPhi.KHAM, CungPhi.CAN_NW),
            setOf(CungPhi.LY, CungPhi.KHON),
            setOf(CungPhi.CHAN, CungPhi.CAN_NE),
            setOf(CungPhi.TON, CungPhi.DOAI),
            -> BatTrachRelation.LUC_SAT

            setOf(CungPhi.KHAM, CungPhi.CAN_NE),
            setOf(CungPhi.LY, CungPhi.DOAI),
            setOf(CungPhi.CHAN, CungPhi.CAN_NW),
            setOf(CungPhi.TON, CungPhi.KHON),
            -> BatTrachRelation.NGU_QUY

            else -> BatTrachRelation.TUYET_MENH
        }
    }

    private fun scoreNapAm(a: NapAmEntry, b: NapAmEntry): CompatibilityFactor {
        val elA = a.element
        val elB = b.element
        return when {
            elementGenerates(elA, elB) || elementGenerates(elB, elA) -> CompatibilityFactor(
                key = "nap_am",
                titleVi = "Ngũ hành Nạp Âm",
                relationLabelVi = "Tương Sinh",
                score = 30,
                maxScore = 30,
                tone = CompatibilityTone.GOOD,
                explanationVi = "${a.nameVi} (${elA.labelVi}) và ${b.nameVi} (${elB.labelVi}) tương sinh, dễ bồi đắp và nâng đỡ nhau.",
            )
            elA == elB -> CompatibilityFactor(
                key = "nap_am",
                titleVi = "Ngũ hành Nạp Âm",
                relationLabelVi = "Bình Hòa",
                score = 20,
                maxScore = 30,
                tone = CompatibilityTone.GOOD,
                explanationVi = "Cùng hành ${elA.labelVi} (${a.nameVi} & ${b.nameVi}), dễ đồng cảm và giữ nhịp ổn định.",
            )
            else -> CompatibilityFactor(
                key = "nap_am",
                titleVi = "Ngũ hành Nạp Âm",
                relationLabelVi = "Tương Khắc",
                score = 6,
                maxScore = 30,
                tone = CompatibilityTone.CAUTION,
                explanationVi = "${elA.labelVi} và ${elB.labelVi} tương khắc nhẹ; nên dùng hành trung gian dung hòa trong không gian chung.",
            )
        }
    }

    private fun scoreCungPhi(a: CungPhi, b: CungPhi): CompatibilityFactor {
        val relation = batTrachRelation(a, b)
        return CompatibilityFactor(
            key = "cung_phi",
            titleVi = "Cung Phi Bát Trạch",
            relationLabelVi = relation.labelVi,
            score = relation.score,
            maxScore = 25,
            tone = relation.tone,
            explanationVi = "Cung ${a.labelVi} và Cung ${b.labelVi} kết thành ${relation.labelVi}. ${relation.summaryVi}",
        )
    }

    private fun scoreDiaChi(chiA: Int, chiB: Int): CompatibilityFactor {
        val nameA = CanChi.CHI[chiA]
        val nameB = CanChi.CHI[chiB]
        val pair = setOf(chiA, chiB)
        return when {
            isTamHop(chiA, chiB) -> CompatibilityFactor(
                key = "dia_chi",
                titleVi = "Địa Chi năm sinh",
                relationLabelVi = "Tam Hợp",
                score = 25,
                maxScore = 25,
                tone = CompatibilityTone.GOOD,
                explanationVi = "$nameA – $nameB thuộc bộ Tam Hợp, dễ chung chí hướng và phối hợp ăn ý.",
            )
            pair in LUC_HOP_PAIRS -> CompatibilityFactor(
                key = "dia_chi",
                titleVi = "Địa Chi năm sinh",
                relationLabelVi = "Lục Hợp",
                score = 23,
                maxScore = 25,
                tone = CompatibilityTone.GOOD,
                explanationVi = "$nameA – $nameB thuộc Lục Hợp, dễ gắn kết và hỗ trợ thầm lặng cho nhau.",
            )
            (chiA - chiB + 12) % 12 == 6 -> CompatibilityFactor(
                key = "dia_chi",
                titleVi = "Địa Chi năm sinh",
                relationLabelVi = "Lục Xung",
                score = 4,
                maxScore = 25,
                tone = CompatibilityTone.CAUTION,
                explanationVi = "$nameA – $nameB thuộc cặp Lục Xung; cần tôn trọng nhịp sống và cách nhìn khác biệt.",
            )
            isTuHanhXung(chiA, chiB) -> CompatibilityFactor(
                key = "dia_chi",
                titleVi = "Địa Chi năm sinh",
                relationLabelVi = "Tứ Hành Xung",
                score = 4,
                maxScore = 25,
                tone = CompatibilityTone.CAUTION,
                explanationVi = "$nameA – $nameB nằm trong nhóm Tứ Hành Xung; nên thống nhất nguyên tắc sớm để giữ hòa khí.",
            )
            pair in LUC_HAI_PAIRS -> CompatibilityFactor(
                key = "dia_chi",
                titleVi = "Địa Chi năm sinh",
                relationLabelVi = "Lục Hại",
                score = 8,
                maxScore = 25,
                tone = CompatibilityTone.NEUTRAL,
                explanationVi = "$nameA – $nameB có nét Lục Hại; nên trao đổi thẳng thắn thay vì giữ trong lòng.",
            )
            else -> CompatibilityFactor(
                key = "dia_chi",
                titleVi = "Địa Chi năm sinh",
                relationLabelVi = "Bình Hòa",
                score = 15,
                maxScore = 25,
                tone = CompatibilityTone.NEUTRAL,
                explanationVi = "$nameA và $nameB bình hòa, không xung khắc, thuận lợi phát triển tự nhiên.",
            )
        }
    }

    private fun scoreThienCan(canA: Int, canB: Int): CompatibilityFactor {
        val nameA = CanChi.CAN[canA]
        val nameB = CanChi.CAN[canB]
        val elA = CAN_ELEMENTS[canA]
        val elB = CAN_ELEMENTS[canB]
        return when {
            (canA - canB + 10) % 10 == 5 -> CompatibilityFactor(
                key = "thien_can",
                titleVi = "Thiên Can",
                relationLabelVi = "Ngũ Hợp",
                score = 10,
                maxScore = 10,
                tone = CompatibilityTone.GOOD,
                explanationVi = "Can $nameA – $nameB thuộc Ngũ Hợp hóa khí, rất thuận lợi về giao tiếp và đồng thuận.",
            )
            elementGenerates(elA, elB) || elementGenerates(elB, elA) -> CompatibilityFactor(
                key = "thien_can",
                titleVi = "Thiên Can",
                relationLabelVi = "Tương Sinh",
                score = 8,
                maxScore = 10,
                tone = CompatibilityTone.GOOD,
                explanationVi = "Can $nameA (${elA.labelVi}) và $nameB (${elB.labelVi}) tương sinh, dễ bổ trợ ý tưởng.",
            )
            elementControls(elA, elB) || elementControls(elB, elA) -> CompatibilityFactor(
                key = "thien_can",
                titleVi = "Thiên Can",
                relationLabelVi = "Tương Khắc",
                score = 2,
                maxScore = 10,
                tone = CompatibilityTone.CAUTION,
                explanationVi = "Can $nameA và $nameB có nét khắc chế; nên nhường nhịn khi bàn việc quan trọng.",
            )
            else -> CompatibilityFactor(
                key = "thien_can",
                titleVi = "Thiên Can",
                relationLabelVi = "Bình Hòa",
                score = 6,
                maxScore = 10,
                tone = CompatibilityTone.NEUTRAL,
                explanationVi = "Can $nameA và $nameB cân bằng, ổn định.",
            )
        }
    }

    private fun scoreThienMenh(a: CungPhi, b: CungPhi): CompatibilityFactor {
        return when {
            a.group == b.group -> CompatibilityFactor(
                key = "thien_menh",
                titleVi = "Cung Mệnh Thiên Mệnh",
                relationLabelVi = "Cùng ${a.group.labelVi}",
                score = 10,
                maxScore = 10,
                tone = CompatibilityTone.GOOD,
                explanationVi = "Cả hai cùng thuộc ${a.group.labelVi}, dễ thống nhất hướng nhà và không gian sinh hoạt.",
            )
            elementGenerates(a.element, b.element) || elementGenerates(b.element, a.element) -> CompatibilityFactor(
                key = "thien_menh",
                titleVi = "Cung Mệnh Thiên Mệnh",
                relationLabelVi = "Khác nhóm · Có tương sinh",
                score = 6,
                maxScore = 10,
                tone = CompatibilityTone.NEUTRAL,
                explanationVi = "Một người ${a.group.labelVi}, một người ${b.group.labelVi} nhưng hành Cung Phi tương sinh nên dễ dung hòa.",
            )
            else -> CompatibilityFactor(
                key = "thien_menh",
                titleVi = "Cung Mệnh Thiên Mệnh",
                relationLabelVi = "Khác nhóm Tứ Mệnh",
                score = 3,
                maxScore = 10,
                tone = CompatibilityTone.CAUTION,
                explanationVi = "Khác nhóm Đông – Tây Tứ Mệnh; có thể hóa giải bằng cách bố trí hướng bếp hoặc bàn làm việc hài hòa.",
            )
        }
    }

    private fun buildAdvice(
        verdict: CompatibilityVerdict,
        context: CompatibilityContext,
        factors: List<CompatibilityFactor>,
    ): String {
        val weakest = factors.minByOrNull { it.score.toFloat() / it.maxScore }
        val contextNote = when (context) {
            CompatibilityContext.COUPLE -> "trong đời sống lứa đôi"
            CompatibilityContext.BUSINESS -> "khi hợp tác kinh doanh"
            CompatibilityContext.GROUP -> "khi phối hợp cùng nhau"
        }
        return when (verdict) {
            CompatibilityVerdict.GREAT ->
                "Tổng thể rất thuận hòa $contextNote. Hai tuổi có nền tảng tương sinh rõ rệt, chỉ cần duy trì sự trân trọng lẫn nhau."
            CompatibilityVerdict.HARMONIOUS ->
                "Mức độ hài hòa tốt $contextNote. Điểm cần lưu ý nhẹ nhất nằm ở ${weakest?.titleVi ?: "giao tiếp"}, dễ dung hòa bằng đối thoại."
            CompatibilityVerdict.BALANCED ->
                "Hai tuổi ở mức cân bằng $contextNote. Nên chủ động dung hòa yếu tố ${weakest?.titleVi ?: "khác biệt"} bằng sự rõ ràng và kiên nhẫn."
            CompatibilityVerdict.NEEDS_CARE ->
                "Có một số điểm khác biệt tự nhiên ở ${weakest?.titleVi ?: "ngũ hành"} $contextNote. Phong thủy chỉ là tham khảo; sự lắng nghe, minh bạch và chọn ngày giờ thuận lợi sẽ giúp hóa giải hiệu quả."
        }
    }

    private fun isTamHop(chiA: Int, chiB: Int): Boolean {
        if (chiA == chiB) return false
        val diff = (chiA - chiB + 12) % 12
        return diff == 4 || diff == 8
    }

    private fun isTuHanhXung(chiA: Int, chiB: Int): Boolean {
        if (chiA == chiB) return false
        return TU_HANH_XUNG_GROUPS.any { group -> chiA in group && chiB in group }
    }

    private val LUC_HOP_PAIRS = setOf(
        setOf(0, 1),   // Tý - Sửu
        setOf(2, 11),  // Dần - Hợi
        setOf(3, 10),  // Mão - Tuất
        setOf(4, 9),   // Thìn - Dậu
        setOf(5, 8),   // Tỵ - Thân
        setOf(6, 7),   // Ngọ - Mùi
    )

    private val LUC_HAI_PAIRS = setOf(
        setOf(0, 7),   // Tý - Mùi
        setOf(1, 6),   // Sửu - Ngọ
        setOf(2, 5),   // Dần - Tỵ
        setOf(3, 4),   // Mão - Thìn
        setOf(8, 11),  // Thân - Hợi
        setOf(9, 10),  // Dậu - Tuất
    )

    private val TU_HANH_XUNG_GROUPS = listOf(
        setOf(0, 6, 3, 9),   // Tý - Ngọ - Mão - Dậu
        setOf(2, 8, 5, 11),  // Dần - Thân - Tỵ - Hợi
        setOf(4, 10, 1, 7),  // Thìn - Tuất - Sửu - Mùi
    )

    private val CAN_ELEMENTS = listOf(
        FiveElement.MOC,  // Giáp
        FiveElement.MOC,  // Ất
        FiveElement.HOA,  // Bính
        FiveElement.HOA,  // Đinh
        FiveElement.THO,  // Mậu
        FiveElement.THO,  // Kỷ
        FiveElement.KIM,  // Canh
        FiveElement.KIM,  // Tân
        FiveElement.THUY, // Nhâm
        FiveElement.THUY, // Quý
    )
}
