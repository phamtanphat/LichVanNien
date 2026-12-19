package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.data.staticdata.ResourceByteReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private class FakeKnowledgePrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

class KnowledgeRepositoryTest {

    @Test
    fun loadsTwentyPlusAuthoredArticlesAcrossAllFourTopicsAndPersistsPrefs() = runTest {
        val baseDir = File("src/commonMain/composeResources/files")
        val reader = ResourceByteReader { relativePath ->
            File(baseDir, relativePath.trimStart('/')).readBytes()
        }
        val repo = KnowledgeRepository(reader, FakeKnowledgePrefStore())

        val articles = repo.getAllArticles()
        assertTrue(articles.size >= 20, "Expected >= 20 authored articles, got ${articles.size}")
        assertEquals(articles.size, articles.map { it.id }.distinct().size)

        val expectedTopics = KnowledgeTopic.entries
            .filterNot { it == KnowledgeTopic.ALL || it == KnowledgeTopic.BOOKMARKS }
            .map { it.code }
        expectedTopics.forEach { topicCode ->
            assertTrue(
                articles.count { it.topic == topicCode } >= 4,
                "Expected >= 4 articles for topic $topicCode",
            )
        }

        articles.forEach { article ->
            assertTrue(article.title.isNotBlank())
            assertTrue(article.summary.isNotBlank())
            assertTrue(article.readingMinutes >= 2)
            assertTrue(article.sections.size >= 2)
            assertTrue(article.keyTakeaway.isNotBlank())
        }

        val firstId = articles.first().id
        repo.toggleBookmark(firstId)
        assertTrue(firstId in repo.bookmarkedIds.first())

        repo.setFontScaleStep(5)
        assertEquals(KnowledgeRepository.MAX_FONT_STEP, repo.fontScaleStep.first())
    }
}
