package app.lichvannien.ui.kienthuc

import app.lichvannien.data.culture.KnowledgeArticle
import app.lichvannien.data.culture.KnowledgeDataSource
import app.lichvannien.data.culture.KnowledgeRepository
import app.lichvannien.data.culture.KnowledgeSection
import app.lichvannien.data.culture.KnowledgeTopic
import app.lichvannien.platform.PlatformShareSheet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class KnowledgeViewModelTest {

    @Test
    fun filtersByTopicAndQueryOpensReaderAdjustsFontAndBookmarks() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val bookmarks = MutableStateFlow<Set<String>>(emptySet())
            val fontStep = MutableStateFlow(KnowledgeRepository.DEFAULT_FONT_STEP)
            val sampleArticles = listOf(
                KnowledgeArticle(
                    id = "a1",
                    topic = "lich-phap",
                    title = "Quy tắc Vô Trung Khí và tháng nhuận",
                    summary = "Vì sao năm 2025 nhuận tháng 6",
                    readingMinutes = 4,
                    sections = listOf(KnowledgeSection("Trung khí", "Giải thích 12 Trung khí")),
                    keyTakeaway = "Tháng nhuận định bởi 12 Trung khí.",
                ),
                KnowledgeArticle(
                    id = "a2",
                    topic = "tiet-khi",
                    title = "Tiết Lập Xuân và ranh giới năm",
                    summary = "Mặt Trời đạt kinh độ 315 độ",
                    readingMinutes = 3,
                    sections = listOf(KnowledgeSection("Lập Xuân", "Mốc đầu mùa xuân")),
                    keyTakeaway = "Lập Xuân mở đầu 24 Tiết khí.",
                ),
                KnowledgeArticle(
                    id = "a3",
                    topic = "phong-tuc",
                    title = "Lễ Ông Công Ông Táo 23 tháng Chạp",
                    summary = "Nếp ấm bếp nhà Việt",
                    readingMinutes = 3,
                    sections = listOf(KnowledgeSection("Táo Quân", "Giữ lửa sum vầy")),
                    keyTakeaway = "Tri ân bếp ấm cuối năm.",
                ),
            )
            val repo = object : KnowledgeDataSource {
                override val bookmarkedIds = bookmarks
                override val fontScaleStep = fontStep
                override suspend fun getAllArticles(): List<KnowledgeArticle> = sampleArticles
                override suspend fun toggleBookmark(id: String) {
                    bookmarks.value = if (id in bookmarks.value) bookmarks.value - id else bookmarks.value + id
                }
                override suspend fun setFontScaleStep(step: Int) {
                    fontStep.value = step.coerceIn(
                        KnowledgeRepository.MIN_FONT_STEP,
                        KnowledgeRepository.MAX_FONT_STEP,
                    )
                }
            }
            var sharedSubject = ""
            var sharedBody = ""
            val shareSheet = object : PlatformShareSheet {
                override fun shareText(subject: String, text: String) {
                    sharedSubject = subject
                    sharedBody = text
                }
            }

            val vm = KnowledgeViewModel(repo, shareSheet)
            advanceUntilIdle()
            assertEquals(3, vm.uiState.value.articles.size)

            vm.onSelectTopic(KnowledgeTopic.TIET_KHI)
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.articles.size)
            assertEquals("a2", vm.uiState.value.articles.first().id)

            vm.onSelectTopic(KnowledgeTopic.ALL)
            vm.onSearchQueryChanged("thang nhuan 2025")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.articles.size)
            assertEquals("a1", vm.uiState.value.articles.first().id)

            vm.onOpenArticle("a1")
            advanceUntilIdle()
            val opened = assertNotNull(vm.uiState.value.selectedArticle)
            assertEquals("a1", opened.id)

            vm.onIncreaseFont()
            vm.onIncreaseFont()
            advanceUntilIdle()
            assertEquals(20f, vm.uiState.value.bodyFontSp)

            vm.onToggleBookmark("a1")
            advanceUntilIdle()
            assertTrue("a1" in vm.uiState.value.bookmarkedIds)

            vm.onShareArticle(opened)
            assertEquals(opened.title, sharedSubject)
            assertTrue(sharedBody.contains("Điểm cốt lõi:"))

            vm.onCloseArticle()
            advanceUntilIdle()
            assertNull(vm.uiState.value.selectedArticle)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
