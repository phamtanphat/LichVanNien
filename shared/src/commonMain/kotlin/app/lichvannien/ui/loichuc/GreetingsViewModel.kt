package app.lichvannien.ui.loichuc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.data.culture.GreetingEntry
import app.lichvannien.data.culture.GreetingOccasion
import app.lichvannien.data.culture.GreetingTone
import app.lichvannien.data.culture.GreetingsDataSource
import app.lichvannien.data.culture.GreetingsRepository
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GreetingsViewModel(
    private val repository: GreetingsDataSource,
    private val shareSheet: PlatformShareSheet,
) : ViewModel() {

    private var allEntries: List<GreetingEntry> = emptyList()

    private val _uiState = MutableStateFlow(GreetingsUiState())
    val uiState: StateFlow<GreetingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            allEntries = runCatching { repository.getAllGreetings() }.getOrDefault(emptyList())
            recompute()
        }
        viewModelScope.launch {
            repository.favoriteIds.collect { favs ->
                _uiState.update { it.copy(favoriteIds = favs) }
                recompute()
            }
        }
    }

    fun onSelectOccasion(occasion: GreetingOccasion) {
        _uiState.update { it.copy(selectedOccasion = occasion, copiedNotice = null) }
        recompute()
    }

    fun onSelectTone(tone: GreetingTone) {
        _uiState.update { it.copy(selectedTone = tone, copiedNotice = null) }
        recompute()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, copiedNotice = null) }
        recompute()
    }

    fun onToggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun onNotifyCopied() {
        _uiState.update { it.copy(copiedNotice = "Đã sao chép lời chúc vào bộ nhớ tạm.") }
    }

    fun onShareGreeting(entry: GreetingEntry) {
        shareSheet.shareText(
            subject = "Lời chúc ${entry.recipientVi}",
            text = entry.text,
        )
    }

    private fun recompute() {
        val state = _uiState.value
        val filtered = GreetingsRepository.filterGreetings(
            entries = allEntries,
            occasion = state.selectedOccasion,
            tone = state.selectedTone,
            query = state.searchQuery,
            favoriteIds = state.favoriteIds,
        )
        _uiState.update { it.copy(greetings = filtered) }
    }
}
