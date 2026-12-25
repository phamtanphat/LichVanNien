package app.lichvannien.ui.chonngay

import app.lichvannien.core.fengshui.ScoredDayCandidate
import app.lichvannien.core.fengshui.ViecChonNgay
import app.lichvannien.core.lunar.IsoDate

data class ChonNgayUiState(
    val tasks: List<ViecChonNgay> = emptyList(),
    val selectedTaskId: String = "khai-truong",
    val startDate: IsoDate = IsoDate.todayInVietnam(),
    val windowDays: Int = 60,
    val hideHardTaboos: Boolean = true,
    val filterByOwnerAge: Boolean = false,
    val ownerBirthYearText: String = "",
    val candidates: List<ScoredDayCandidate> = emptyList(),
    val isScanning: Boolean = false,
) {
    val selectedTask: ViecChonNgay?
        get() = tasks.firstOrNull { it.id == selectedTaskId } ?: tasks.firstOrNull()

    val effectiveOwnerBirthYear: Int?
        get() = if (filterByOwnerAge) {
            ownerBirthYearText.trim().toIntOrNull()?.takeIf { it in 1900..2199 }
        } else {
            null
        }
}
