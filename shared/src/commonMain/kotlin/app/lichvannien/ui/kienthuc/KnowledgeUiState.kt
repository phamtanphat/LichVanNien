package app.lichvannien.ui.kienthuc

import app.lichvannien.data.culture.KnowledgeArticle
import app.lichvannien.data.culture.KnowledgeRepository
import app.lichvannien.data.culture.KnowledgeTopic

data class KnowledgeUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedTopic: KnowledgeTopic = KnowledgeTopic.ALL,
    val articles: List<KnowledgeArticle> = emptyList(),
    val selectedArticle: KnowledgeArticle? = null,
    val bookmarkedIds: Set<String> = emptySet(),
    val fontScaleStep: Int = KnowledgeRepository.DEFAULT_FONT_STEP,
) {
    val bodyFontSp: Float
        get() = KnowledgeRepository.bodyFontSpForStep(fontScaleStep)

    val canDecreaseFont: Boolean
        get() = fontScaleStep > KnowledgeRepository.MIN_FONT_STEP

    val canIncreaseFont: Boolean
        get() = fontScaleStep < KnowledgeRepository.MAX_FONT_STEP
}
