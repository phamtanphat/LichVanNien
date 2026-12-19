package app.lichvannien.ui.loichuc

import app.lichvannien.data.culture.GreetingEntry
import app.lichvannien.data.culture.GreetingOccasion
import app.lichvannien.data.culture.GreetingTone

data class GreetingsUiState(
    val selectedOccasion: GreetingOccasion = GreetingOccasion.ALL,
    val selectedTone: GreetingTone = GreetingTone.ALL,
    val searchQuery: String = "",
    val greetings: List<GreetingEntry> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val copiedNotice: String? = null,
)
