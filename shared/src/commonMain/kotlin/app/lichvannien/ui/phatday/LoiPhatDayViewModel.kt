package app.lichvannien.ui.phatday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PhapCuDataSource
import app.lichvannien.data.culture.PhapCuRepository
import app.lichvannien.data.culture.PhapCuVerse
import app.lichvannien.platform.PlatformShareSheet
import app.lichvannien.platform.PlatformSpeaker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoiPhatDayViewModel(
    private val repository: PhapCuDataSource,
    private val speaker: PlatformSpeaker,
    private val shareSheet: PlatformShareSheet,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private var allVerses: List<PhapCuVerse> = emptyList()

    private val _uiState = MutableStateFlow(LoiPhatDayUiState())
    val uiState: StateFlow<LoiPhatDayUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            allVerses = runCatching { repository.getAllVerses() }.getOrDefault(emptyList())
            val today = todayProvider()
            val chapters = buildList {
                add(PhapCuChapterChip(PhapCuRepository.CHAPTER_ALL, "Tất cả"))
                allVerses
                    .distinctBy { it.chapterId }
                    .forEach { add(PhapCuChapterChip(it.chapterId, it.chapterVi)) }
                add(PhapCuChapterChip(PhapCuRepository.CHAPTER_FAVORITES, "Yêu thích"))
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    chapters = chapters,
                    verseOfDay = PhapCuRepository.verseOfDay(today.jdn, allVerses),
                    uposatha = PhapCuRepository.checkUposatha(today),
                )
            }
            recompute()
        }
        viewModelScope.launch {
            repository.favoriteNumbers.collect { favs ->
                _uiState.update { it.copy(favoriteNumbers = favs) }
                recompute()
            }
        }
        viewModelScope.launch {
            speaker.state.collect { spState ->
                _uiState.update { it.copy(isSpeaking = spState.isSpeaking) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        recompute()
    }

    fun onSelectChapter(chapterId: String) {
        _uiState.update { it.copy(selectedChapterId = chapterId) }
        recompute()
    }

    fun onToggleFavorite(verseNumber: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(verseNumber)
        }
    }

    fun onToggleSpeakVerse(verse: PhapCuVerse) {
        if (_uiState.value.isSpeaking) {
            speaker.stop()
        } else {
            speaker.speakStanzas(
                stanzas = listOf(verse.verse, verse.reflection),
                speechRate = 0.85f,
            )
        }
    }

    fun onStopSpeech() {
        speaker.stop()
    }

    fun onShareVerse(verse: PhapCuVerse) {
        shareSheet.shareText(
            subject = "Kinh Pháp Cú · Kệ số ${verse.number}",
            text = verse.toShareText(),
        )
    }

    private fun recompute() {
        val state = _uiState.value
        val filtered = PhapCuRepository.filterVerses(
            verses = allVerses,
            chapterId = state.selectedChapterId,
            query = state.searchQuery,
            favoriteNumbers = state.favoriteNumbers,
        )
        _uiState.update { it.copy(verses = filtered) }
    }
}
