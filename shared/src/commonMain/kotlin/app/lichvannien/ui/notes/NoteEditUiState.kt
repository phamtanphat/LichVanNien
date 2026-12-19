package app.lichvannien.ui.notes

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.domain.note.RichNote

enum class NoteSaveStatus(val labelVi: String) {
    SAVED("Đã lưu"),
    SAVING("Đang lưu…"),
    IDLE("Ghi chú mới"),
}

data class NoteEditUiState(
    val date: IsoDate = IsoDate.todayInVietnam(),
    val lunarDate: LunarDate? = null,
    val note: RichNote = RichNote(),
    val selectionStart: Int = 0,
    val selectionEnd: Int = 0,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val saveStatus: NoteSaveStatus = NoteSaveStatus.IDLE,
)
