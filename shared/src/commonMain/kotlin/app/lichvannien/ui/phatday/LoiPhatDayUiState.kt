package app.lichvannien.ui.phatday

import app.lichvannien.data.culture.PhapCuRepository
import app.lichvannien.data.culture.PhapCuVerse
import app.lichvannien.data.culture.UposathaDayInfo

data class PhapCuChapterChip(
    val id: String,
    val labelVi: String,
)

data class LoiPhatDayUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedChapterId: String = PhapCuRepository.CHAPTER_ALL,
    val chapters: List<PhapCuChapterChip> = emptyList(),
    val verseOfDay: PhapCuVerse? = null,
    val uposatha: UposathaDayInfo? = null,
    val verses: List<PhapCuVerse> = emptyList(),
    val favoriteNumbers: Set<Int> = emptySet(),
    val isSpeaking: Boolean = false,
)
