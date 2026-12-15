package app.lichvannien.ui.holidays

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.ResolvedHolidayItem

enum class HolidayFilterMode(val labelVi: String) {
    ALL("Tất cả"),
    LUNAR("Âm lịch"),
    SOLAR("Dương lịch"),
    PINNED("Đã ghim"),
}

data class HolidaysUiState(
    val selectedYear: Int,
    val todayDate: IsoDate,
    val filterMode: HolidayFilterMode = HolidayFilterMode.ALL,
    val searchQuery: String = "",
    val allItems: List<ResolvedHolidayItem> = emptyList(),
    val pinnedIds: Set<Int> = emptySet(),
) {
    val canStepPrevYear: Boolean
        get() = selectedYear > IsoDate.MIN_YEAR

    val canStepNextYear: Boolean
        get() = selectedYear < IsoDate.MAX_YEAR

    val isCurrentYear: Boolean
        get() = selectedYear == todayDate.year

    val filteredItems: List<ResolvedHolidayItem>
        get() {
            val q = searchQuery.trim()
            return allItems.filter { item ->
                val matchesFilter = when (filterMode) {
                    HolidayFilterMode.ALL -> true
                    HolidayFilterMode.LUNAR -> item.holiday.isLunar
                    HolidayFilterMode.SOLAR -> !item.holiday.isLunar
                    HolidayFilterMode.PINNED -> item.isPinned
                }
                val matchesQuery = q.isEmpty() ||
                    item.holiday.name.contains(q, ignoreCase = true) ||
                    (item.holiday.nameEn?.contains(q, ignoreCase = true) == true)
                matchesFilter && matchesQuery
            }
        }

    val pinnedSection: List<ResolvedHolidayItem>
        get() = filteredItems.filter { it.isPinned }

    val upcomingSection: List<ResolvedHolidayItem>
        get() = filteredItems.filter { it.daysFromToday >= 0 }

    val pastSection: List<ResolvedHolidayItem>
        get() = filteredItems.filter { it.daysFromToday < 0 }
}
