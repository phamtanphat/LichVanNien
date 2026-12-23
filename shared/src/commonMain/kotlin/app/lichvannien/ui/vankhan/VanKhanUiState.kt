package app.lichvannien.ui.vankhan

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PrayerItem
import app.lichvannien.data.culture.PrayerPlaceholderFiller
import app.lichvannien.data.culture.PrayerReaderPrefs
import app.lichvannien.data.culture.PrayerRepository

data class PrayerCategoryChip(
    val id: String,
    val labelVi: String,
)

data class VanKhanUiState(
    val isLoading: Boolean = true,
    val today: IsoDate = IsoDate.todayInVietnam(),
    val searchQuery: String = "",
    val selectedCategoryId: String = PrayerRepository.CATEGORY_ALL,
    val categories: List<PrayerCategoryChip> = emptyList(),
    val prayers: List<PrayerItem> = emptyList(),
    val recommendedToday: PrayerItem? = null,
    val selectedPrayer: PrayerItem? = null,
    val selectedPartIndex: Int = 0,
    val prefs: PrayerReaderPrefs = PrayerReaderPrefs(),
    val isHouseholdDialogOpen: Boolean = false,
) {
    val todayRitualSummary: String
        get() = PrayerPlaceholderFiller.formatLunarRitualSummary(today)

    val canDecreaseFont: Boolean
        get() = prefs.fontSizeSp > PrayerRepository.MIN_FONT_SP

    val canIncreaseFont: Boolean
        get() = prefs.fontSizeSp < PrayerRepository.MAX_FONT_SP
}
