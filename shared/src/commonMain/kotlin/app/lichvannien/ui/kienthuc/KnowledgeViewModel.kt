package app.lichvannien.ui.kienthuc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.data.culture.KnowledgeArticle
import app.lichvannien.data.culture.KnowledgeDataSource
import app.lichvannien.data.culture.KnowledgeRepository
import app.lichvannien.data.culture.KnowledgeTopic
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KnowledgeViewModel(
    private val repository: KnowledgeDataSource,
    private val shareSheet: PlatformShareSheet,
) : ViewModel() {

    private var allEntries: List<KnowledgeArticle> = emptyList()

    private val _uiState = MutableStateFlow(KnowledgeUiState())
    val uiState: StateFlow<KnowledgeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            allEntries = runCatching { repository.getAllArticles() }.getOrDefault(emptyList())
            _uiState.update { it.copy(isLoading = false) }
            recompute()
        }
        viewModelScope.launch {
            repository.bookmarkedIds.collect { bookmarks ->
                _uiState.update { it.copy(bookmarkedIds = bookmarks) }
                recompute()
            }
        }
        viewModelScope.launch {
            repository.fontScaleStep.collect { step ->
                _uiState.update { it.copy(fontScaleStep = step) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        recompute()
    }

    fun onSelectTopic(topic: KnowledgeTopic) {
        _uiState.update { it.copy(selectedTopic = topic) }
        recompute()
    }

    fun onOpenArticle(articleId: String) {
        val target = allEntries.firstOrNull { it.id == articleId }
        _uiState.update { it.copy(selectedArticle = target) }
    }

    fun onCloseArticle() {
        _uiState.update { it.copy(selectedArticle = null) }
    }

    fun onToggleBookmark(articleId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
        }
    }

    fun onIncreaseFont() {
        val next = (_uiState.value.fontScaleStep + 1)
            .coerceAtMost(KnowledgeRepository.MAX_FONT_STEP)
        _uiState.update { it.copy(fontScaleStep = next) }
        viewModelScope.launch {
            repository.setFontScaleStep(next)
        }
    }

    fun onDecreaseFont() {
        val prev = (_uiState.value.fontScaleStep - 1)
            .coerceAtLeast(KnowledgeRepository.MIN_FONT_STEP)
        _uiState.update { it.copy(fontScaleStep = prev) }
        viewModelScope.launch {
            repository.setFontScaleStep(prev)
        }
    }

    fun onShareArticle(article: KnowledgeArticle) {
        shareSheet.shareText(
            subject = article.title,
            text = article.toPlainShareText(),
        )
    }

    private fun recompute() {
        val state = _uiState.value
        val filtered = KnowledgeRepository.filterArticles(
            articles = allEntries,
            topic = state.selectedTopic,
            query = state.searchQuery,
            bookmarkedIds = state.bookmarkedIds,
        )
        val refreshedSelected = state.selectedArticle?.let { open ->
            allEntries.firstOrNull { it.id == open.id }
        }
        _uiState.update {
            it.copy(
                articles = filtered,
                selectedArticle = refreshedSelected,
            )
        }
    }
}
