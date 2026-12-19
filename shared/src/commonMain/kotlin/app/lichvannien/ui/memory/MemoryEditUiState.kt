package app.lichvannien.ui.memory

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.ai.StoryAnalysis

data class MemoryEditUiState(
    val editingId: String? = null,
    val date: IsoDate = IsoDate.todayInVietnam(),
    val lunarDate: LunarDate? = null,
    val selectedTag: MemoryTag = MemoryTag.KY_UC,
    val content: String = "",
    val suggestions: List<String> = emptyList(),
    val analysis: StoryAnalysis? = null,
    val validationError: String? = null,
    val statusNotice: String? = null,
    val isCompleted: Boolean = false,
) {
    val isEditing: Boolean
        get() = editingId != null
}
