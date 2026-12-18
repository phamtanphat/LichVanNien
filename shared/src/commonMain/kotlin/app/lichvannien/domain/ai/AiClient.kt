package app.lichvannien.domain.ai

import app.lichvannien.ui.tools.ToolRegistry

sealed interface AiResult<out T> {
    data class Ok<T>(val value: T, val isOffline: Boolean = true) : AiResult<T>
    data object Unavailable : AiResult<Nothing>
}

data class StoryAnalysis(
    val detectedThemes: List<String>,
    val moodLabelVi: String,
    val topKeywords: List<String>,
    val reflectionVi: String,
)

/**
 * Offline-first AI analysis contract (Decision D6).
 * Default implementation runs 100% locally with zero network requests.
 */
interface AiClient {
    val isOfflineOnly: Boolean
    suspend fun analyzeEntries(entries: List<String>): AiResult<StoryAnalysis>
}

class OfflineHeuristicStoryAnalyzer : AiClient {

    override val isOfflineOnly: Boolean = true

    override suspend fun analyzeEntries(entries: List<String>): AiResult<StoryAnalysis> {
        val combined = entries.joinToString("\n").trim()
        if (combined.isEmpty()) {
            return AiResult.Ok(
                StoryAnalysis(
                    detectedThemes = emptyList(),
                    moodLabelVi = "Chưa có dữ liệu",
                    topKeywords = emptyList(),
                    reflectionVi = "Hãy ghi lại vài dòng cảm xúc hoặc giấc mơ để tổng hợp chủ đề nổi bật.",
                ),
            )
        }

        val folded = ToolRegistry.foldVietnamese(combined)
        val themes = THEME_KEYWORDS.entries
            .filter { (_, keywords) -> keywords.any { folded.contains(it) } }
            .map { it.key }
            .ifEmpty { listOf("Đời sống thường ngày") }

        val posHits = POSITIVE_WORDS.count { folded.contains(it) }
        val calmHits = CALM_WORDS.count { folded.contains(it) }
        val worryHits = WORRY_WORDS.count { folded.contains(it) }

        val mood = when {
            posHits >= worryHits && posHits > 0 -> "Tích cực · Biết ơn"
            calmHits > 0 && worryHits == 0 -> "An nhiên · Chiêm nghiệm"
            worryHits > posHits -> "Cần lắng lại & nghỉ ngơi"
            else -> "Nhẹ nhàng · Cân bằng"
        }

        val topWords = folded
            .split(' ')
            .filter { it.length >= 3 && it !in STOP_WORDS }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(5)
            .map { it.key }

        val summary = "Phân tích ngoại tuyến từ ${entries.size} ghi chép: nổi bật chủ đề ${themes.joinToString(", ")}."
        return AiResult.Ok(
            StoryAnalysis(
                detectedThemes = themes,
                moodLabelVi = mood,
                topKeywords = topWords,
                reflectionVi = summary,
            ),
            isOffline = true,
        )
    }

    companion object {
        private val THEME_KEYWORDS: Map<String, List<String>> = mapOf(
            "Gia đình & Người thân" to listOf("gia dinh", "bo me", "ong ba", "cha me", "gio", "sum hop", "con cai"),
            "Giấc mơ & Tiềm thức" to listOf("giac mo", "mo thay", "chiem bao", "ngu", "bay", "nuoc"),
            "Công việc & Kế hoạch" to listOf("cong viec", "du an", "hop", "muc tieu", "ke hoach", "tai chinh"),
            "Tâm linh & Lễ Tết" to listOf("ram", "mung 1", "chua", "thap huong", "tet", "le", "cau an"),
            "Sức khỏe & Bình an" to listOf("suc khoe", "chay bo", "thien", "nghi ngoi", "binh an"),
        )

        private val POSITIVE_WORDS = listOf("vui", "biet on", "hanh phuc", "may man", "thanh cong", "tot dep", "am ap")
        private val CALM_WORDS = listOf("binh an", "thanh tinh", "nhe nhang", "thien", "yen binh", "chiem nghiem")
        private val WORRY_WORDS = listOf("lo lang", "met", "cang thang", "buon", "ap luc", "kho khan")
        private val STOP_WORDS = setOf(
            "nhung", "trong", "cung", "khong", "duoc", "nguoi", "ngay", "thang", "hom", "nay", "mot", "cac", "cho", "voi", "cua",
        )
    }
}
