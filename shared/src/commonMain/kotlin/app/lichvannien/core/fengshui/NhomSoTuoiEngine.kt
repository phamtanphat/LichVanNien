package app.lichvannien.core.fengshui

import kotlin.math.roundToInt

data class GroupPairCell(
    val indexA: Int,
    val indexB: Int,
    val result: PairCompatibilityResult,
)

data class GroupCompatibilityResult(
    val members: List<ResolvedPersonProfile>,
    val pairs: List<GroupPairCell>,
    val averageScore: Int,
    val verdict: CompatibilityVerdict,
    val strongestPair: GroupPairCell?,
    val bottleneckPair: GroupPairCell?,
    val adviceVi: String,
) {
    fun scoreBetween(indexA: Int, indexB: Int): PairCompatibilityResult? {
        if (indexA == indexB) return null
        val low = minOf(indexA, indexB)
        val high = maxOf(indexA, indexB)
        return pairs.firstOrNull { it.indexA == low && it.indexB == high }?.result
    }
}

/**
 * Multi-person group compatibility evaluator (3..6 members, up to 15 pairs).
 */
object NhomSoTuoiEngine {

    const val MIN_MEMBERS = 3
    const val MAX_MEMBERS = 6

    fun evaluateGroup(
        members: List<CompatibilityPerson>,
        boundaryMode: YearBoundaryMode = YearBoundaryMode.TET,
    ): GroupCompatibilityResult? {
        if (members.size < MIN_MEMBERS) return null
        val capped = members.take(MAX_MEMBERS)
        val resolved = capped.map { SoTuoiEngine.resolveProfile(it, boundaryMode) }
        val pairs = buildList {
            for (i in capped.indices) {
                for (j in i + 1 until capped.size) {
                    val pairResult = SoTuoiEngine.evaluatePair(
                        personA = capped[i],
                        personB = capped[j],
                        boundaryMode = boundaryMode,
                        context = CompatibilityContext.GROUP,
                    )
                    add(GroupPairCell(indexA = i, indexB = j, result = pairResult))
                }
            }
        }
        val avg = if (pairs.isEmpty()) {
            0
        } else {
            pairs.map { it.result.totalScore }.average().roundToInt().coerceIn(0, 100)
        }
        val verdict = SoTuoiEngine.verdictFor(avg)
        val strongest = pairs.maxByOrNull { it.result.totalScore }
        val bottleneck = pairs.minByOrNull { it.result.totalScore }

        val advice = buildString {
            append("Nhóm ${capped.size} người (${pairs.size} cặp đối chiếu) đạt trung bình $avg/100. ")
            if (strongest != null) {
                append(
                    "Cặp ăn ý nhất: ${strongest.result.personA.person.name} & " +
                        "${strongest.result.personB.person.name} (${strongest.result.totalScore}đ). ",
                )
            }
            if (bottleneck != null && bottleneck.result.totalScore < 60) {
                append(
                    "Cần chú ý cầu nối giữa ${bottleneck.result.personA.person.name} & " +
                        "${bottleneck.result.personB.person.name} (${bottleneck.result.totalScore}đ) " +
                        "bằng phân công vai trò rõ ràng.",
                )
            } else {
                append("Các thành viên có nền tảng phối hợp khá đồng đều.")
            }
        }

        return GroupCompatibilityResult(
            members = resolved,
            pairs = pairs,
            averageScore = avg,
            verdict = verdict,
            strongestPair = strongest,
            bottleneckPair = bottleneck,
            adviceVi = advice,
        )
    }
}
