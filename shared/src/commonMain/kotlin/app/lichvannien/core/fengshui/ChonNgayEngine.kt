package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.CanChiPair
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.core.lunar.HoangDaoHours
import app.lichvannien.core.lunar.HourSlot
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.core.lunar.SolarTermMoment
import app.lichvannien.core.lunar.TrucAndTaboo
import app.lichvannien.data.staticdata.MonthlyStarsEntry

enum class DaySuitability(val labelVi: String) {
    AUSPICIOUS("Đại Cát · Rất hợp"),
    NORMAL("Bình thường"),
    AVOID("Nên tránh"),
}

data class ScoredDayCandidate(
    val solar: IsoDate,
    val lunar: LunarDate,
    val dayCanChi: CanChiPair,
    val trucName: String,
    val dayQuality: DayQuality,
    val dayDeityName: String,
    val score: Int,
    val suitability: DaySuitability,
    val hasHardTaboo: Boolean,
    val clashesOwnerAge: Boolean,
    val positiveReasons: List<String>,
    val negativeReasons: List<String>,
    val topGoodHours: List<HourSlot>,
)

/**
 * Pure multi-criterion Vietnamese auspicious-date scorer evaluating `chon_ngay.json` rules,
 * Hoang Dao / Hac Dao, 12 Truc, Lunar good/bad stars, traditional hard taboos, and owner birth-year clash.
 */
object ChonNgayEngine {

    const val MIN_YEAR = 1900
    const val MAX_YEAR = 2199
    const val MAX_SCAN_DAYS = 180

    private val TRUC_NAMES = listOf(
        "Kiến", "Trừ", "Mãn", "Bình", "Định", "Chấp",
        "Phá", "Nguy", "Thành", "Thu", "Khai", "Bế",
    )

    fun scanWindow(
        task: ViecChonNgay,
        startDate: IsoDate,
        dayCount: Int,
        goodStarsByMonth: List<MonthlyStarsEntry>,
        badStarsByMonth: List<MonthlyStarsEntry>,
        ownerBirthYear: Int? = null,
        hideHardTaboos: Boolean = false,
    ): List<ScoredDayCandidate> {
        val safeStart = clampDate(startDate)
        val count = dayCount.coerceIn(1, MAX_SCAN_DAYS)
        val ownerChi = ownerBirthYear?.let { CanChi.yearCanChi(it).chiIndex }
        val startJdn = safeStart.jdn

        return buildList(count) {
            for (offset in 0 until count) {
                val jdn = startJdn + offset
                val solar = IsoDate.fromJdn(jdn)
                if (solar.year !in MIN_YEAR..MAX_YEAR) break
                val candidate = scoreSingleDay(
                    solar = solar,
                    jdn = jdn,
                    task = task,
                    goodStarsByMonth = goodStarsByMonth,
                    badStarsByMonth = badStarsByMonth,
                    ownerChi = ownerChi,
                )
                if (!hideHardTaboos || !candidate.hasHardTaboo) {
                    add(candidate)
                }
            }
        }.sortedWith(
            compareByDescending<ScoredDayCandidate> { it.score }
                .thenBy { it.solar.jdn },
        )
    }

    fun scoreSingleDay(
        solar: IsoDate,
        jdn: Int,
        task: ViecChonNgay,
        goodStarsByMonth: List<MonthlyStarsEntry>,
        badStarsByMonth: List<MonthlyStarsEntry>,
        ownerChi: Int?,
    ): ScoredDayCandidate {
        val lunar = LunarCalendar.solarToLunar(solar)
        val dayCanChi = CanChi.dayCanChi(jdn)
        val trucInfo = TrucAndTaboo.evaluate(jdn, lunar)
        val solarMonthBranch = SolarTermMoment.solarMonthBranchIndex(jdn)
        val trucIndex = ((dayCanChi.chiIndex - solarMonthBranch) % 12 + 12) % 12

        val monthIdx = (lunar.month - 1).coerceIn(0, 11)
        val goodStars = collectStars(goodStarsByMonth, monthIdx, dayCanChi.canIndex, dayCanChi.chiIndex)
        val badStars = collectStars(badStarsByMonth, monthIdx, dayCanChi.canIndex, dayCanChi.chiIndex)

        var score = 50
        val positives = mutableListOf<String>()
        val negatives = mutableListOf<String>()

        if (trucInfo.dayQuality == DayQuality.HOANG_DAO) {
            score += 12
            positives += "Hoàng Đạo (${trucInfo.dayDeityName})"
        } else {
            score -= 6
            negatives += "Hắc Đạo (${trucInfo.dayDeityName})"
        }

        for (rule in task.nen) {
            if (matchesRule(rule, dayCanChi, trucIndex, goodStars, badStars)) {
                score += positiveWeight(rule.k)
                val label = rule.ten.ifBlank { rule.asStringOrNull().orEmpty() }
                if (label.isNotEmpty()) positives += label
            }
        }

        for (rule in task.kieng) {
            if (matchesRule(rule, dayCanChi, trucIndex, goodStars, badStars)) {
                score -= negativeWeight(rule.k)
                val label = rule.ten.ifBlank { rule.asStringOrNull().orEmpty() }
                if (label.isNotEmpty()) negatives += "Kỵ $label"
            }
        }

        val hasHardTaboo = trucInfo.taboos.isNotEmpty()
        for (taboo in trucInfo.taboos) {
            score -= 15
            negatives += "Phạm $taboo"
        }

        var clashesOwner = false
        if (ownerChi != null) {
            val diff = (dayCanChi.chiIndex - ownerChi + 12) % 12
            when {
                diff == 6 -> {
                    clashesOwner = true
                    score -= 18
                    negatives += "Xung tuổi gia chủ (${CanChi.CHI[ownerChi]})"
                }
                diff == 4 || diff == 8 -> {
                    score += 8
                    positives += "Tam Hợp tuổi gia chủ"
                }
                setOf(dayCanChi.chiIndex, ownerChi) in LUC_HOP_PAIRS -> {
                    score += 6
                    positives += "Lục Hợp tuổi gia chủ"
                }
            }
        }

        val clampedScore = score.coerceIn(0, 100)
        val suitability = when {
            hasHardTaboo || clashesOwner || clampedScore < 48 -> DaySuitability.AVOID
            clampedScore >= 70 -> DaySuitability.AUSPICIOUS
            else -> DaySuitability.NORMAL
        }

        val goodHours = HoangDaoHours.goodHoursForDay(dayCanChi.chiIndex).take(3)

        return ScoredDayCandidate(
            solar = solar,
            lunar = lunar,
            dayCanChi = dayCanChi,
            trucName = TRUC_NAMES.getOrElse(trucIndex) { trucInfo.trucName },
            dayQuality = trucInfo.dayQuality,
            dayDeityName = trucInfo.dayDeityName,
            score = clampedScore,
            suitability = suitability,
            hasHardTaboo = hasHardTaboo,
            clashesOwnerAge = clashesOwner,
            positiveReasons = positives.distinct().take(5),
            negativeReasons = negatives.distinct().take(5),
            topGoodHours = goodHours,
        )
    }

    private fun matchesRule(
        rule: DieuKienNgay,
        dayCanChi: CanChiPair,
        trucIndex: Int,
        goodStars: Set<String>,
        badStars: Set<String>,
    ): Boolean = when (rule.k) {
        "sao_app" -> {
            val star = rule.asStringOrNull().orEmpty()
            star.isNotEmpty() && (star in goodStars || star in badStars)
        }
        "truc" -> rule.asIntOrNull() == trucIndex
        "chi" -> dayCanChi.chiIndex in rule.asIntList()
        "can" -> dayCanChi.canIndex in rule.asIntList()
        "than_sat" -> false // Reserved for extended solar-term than_sat tables
        else -> false
    }

    private fun positiveWeight(kind: String): Int = when (kind) {
        "truc" -> 8
        "sao_app" -> 6
        "chi", "can" -> 5
        else -> 4
    }

    private fun negativeWeight(kind: String): Int = when (kind) {
        "truc" -> 10
        "sao_app" -> 8
        "chi", "can" -> 8
        else -> 6
    }

    private fun collectStars(
        monthlyData: List<MonthlyStarsEntry>,
        monthIdx: Int,
        dayCan: Int,
        dayChi: Int,
    ): Set<String> {
        val entry = monthlyData.getOrNull(monthIdx) ?: return emptySet()
        val result = HashSet<String>()
        entry.can.getOrNull(dayCan)?.forEach { s ->
            val trimmed = s.trim()
            if (trimmed.isNotEmpty()) result.add(trimmed)
        }
        entry.chi.getOrNull(dayChi)?.forEach { s ->
            val trimmed = s.trim()
            if (trimmed.isNotEmpty()) result.add(trimmed)
        }
        return result
    }

    private fun clampDate(date: IsoDate): IsoDate = when {
        date.year < MIN_YEAR -> IsoDate(MIN_YEAR, 1, 1)
        date.year > MAX_YEAR -> IsoDate(MAX_YEAR, 12, 31)
        else -> date
    }

    private val LUC_HOP_PAIRS = setOf(
        setOf(0, 1),
        setOf(2, 11),
        setOf(3, 10),
        setOf(4, 9),
        setOf(5, 8),
        setOf(6, 7),
    )
}
