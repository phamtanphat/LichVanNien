package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.search.VietnameseTextNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

enum class KnowledgeTopic(val code: String, val labelVi: String) {
    ALL("all", "Tất cả"),
    LICH_PHAP("lich-phap", "Lịch pháp & Thiên văn"),
    TIET_KHI("tiet-khi", "24 Tiết khí"),
    CAN_CHI("can-chi", "Can Chi & Ngũ hành"),
    PHONG_TUC("phong-tuc", "Phong tục Việt"),
    BOOKMARKS("bookmarks", "Đã lưu"),
    ;

    companion object {
        fun labelForCode(code: String): String =
            entries.firstOrNull { it.code == code }?.labelVi ?: code
    }
}

@Serializable
data class KnowledgeSection(
    val heading: String,
    val body: String,
)

@Serializable
data class KnowledgeArticle(
    val id: String,
    val topic: String,
    val title: String,
    val summary: String,
    val readingMinutes: Int,
    val sections: List<KnowledgeSection>,
    val keyTakeaway: String,
) {
    fun toPlainShareText(): String = buildString {
        appendLine(title)
        appendLine(summary)
        appendLine()
        sections.forEach { section ->
            appendLine(section.heading)
            appendLine(section.body)
            appendLine()
        }
        append("Điểm cốt lõi: ")
        append(keyTakeaway)
    }
}

interface KnowledgeDataSource {
    val bookmarkedIds: Flow<Set<String>>
    val fontScaleStep: Flow<Int>
    suspend fun getAllArticles(): List<KnowledgeArticle>
    suspend fun toggleBookmark(id: String)
    suspend fun setFontScaleStep(step: Int)
}

class KnowledgeRepository(
    private val reader: ResourceByteReader,
    private val dataStore: DataStore<Preferences>,
) : KnowledgeDataSource {

    private val mutex = Mutex()
    private var cache: List<KnowledgeArticle>? = null

    override val bookmarkedIds: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[KEY_BOOKMARKED_ARTICLES].orEmpty()
    }

    override val fontScaleStep: Flow<Int> = dataStore.data.map { prefs ->
        (prefs[KEY_READER_FONT_STEP] ?: DEFAULT_FONT_STEP)
            .coerceIn(MIN_FONT_STEP, MAX_FONT_STEP)
    }

    override suspend fun getAllArticles(): List<KnowledgeArticle> = mutex.withLock {
        cache ?: run {
            val raw = reader.readBytes("knowledge_articles_authored.json").decodeToString()
            StaticContentRepository.DefaultJson.decodeFromString<List<KnowledgeArticle>>(raw)
                .also { cache = it }
        }
    }

    override suspend fun toggleBookmark(id: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_BOOKMARKED_ARTICLES].orEmpty().toMutableSet()
            if (!current.add(id)) {
                current.remove(id)
            }
            prefs[KEY_BOOKMARKED_ARTICLES] = current
        }
    }

    override suspend fun setFontScaleStep(step: Int) {
        val clamped = step.coerceIn(MIN_FONT_STEP, MAX_FONT_STEP)
        dataStore.edit { prefs ->
            prefs[KEY_READER_FONT_STEP] = clamped
        }
    }

    companion object {
        const val MIN_FONT_STEP: Int = -1
        const val DEFAULT_FONT_STEP: Int = 0
        const val MAX_FONT_STEP: Int = 2

        private val KEY_BOOKMARKED_ARTICLES = stringSetPreferencesKey("bookmarked_knowledge_ids")
        private val KEY_READER_FONT_STEP = intPreferencesKey("knowledge_reader_font_step")

        fun bodyFontSpForStep(step: Int): Float = when (step.coerceIn(MIN_FONT_STEP, MAX_FONT_STEP)) {
            -1 -> 16f
            0 -> 17f
            1 -> 18.5f
            else -> 20f
        }

        fun filterArticles(
            articles: List<KnowledgeArticle>,
            topic: KnowledgeTopic,
            query: String,
            bookmarkedIds: Set<String>,
        ): List<KnowledgeArticle> {
            val tokens = VietnameseTextNormalizer.tokenize(query)
            return articles.filter { article ->
                val matchesTopic = when (topic) {
                    KnowledgeTopic.ALL -> true
                    KnowledgeTopic.BOOKMARKS -> article.id in bookmarkedIds
                    else -> article.topic == topic.code
                }
                val matchesQuery = tokens.isEmpty() || VietnameseTextNormalizer.matchesAllTokens(
                    buildSearchHaystack(article),
                    tokens,
                )
                matchesTopic && matchesQuery
            }
        }

        private fun buildSearchHaystack(article: KnowledgeArticle): String = buildString {
            append(article.title)
            append(' ')
            append(article.summary)
            append(' ')
            append(article.keyTakeaway)
            article.sections.forEach { section ->
                append(' ')
                append(section.heading)
                append(' ')
                append(section.body)
            }
        }
    }
}
