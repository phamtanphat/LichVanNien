package app.lichvannien.ui.today

import app.lichvannien.core.lunar.DayAlmanac
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.settings.AppSettings

data class TodayUiState(
    val todayDate: IsoDate,
    val selectedDate: IsoDate,
    val currentAlmanac: DayAlmanac? = null,
    val activeThemeId: String = AppSettings.DEFAULT_THEME_ID,
    val isToolsSheetOpen: Boolean = false,
    val isShareDialogOpen: Boolean = false,
    val statusNotice: String? = null,
) {
    val isViewingToday: Boolean
        get() = selectedDate == todayDate
}
