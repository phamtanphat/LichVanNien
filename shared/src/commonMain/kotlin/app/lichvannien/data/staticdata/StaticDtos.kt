package app.lichvannien.data.staticdata

import kotlinx.serialization.Serializable

@Serializable
data class HolidayEntry(
    val id: Int,
    val day: Int,
    val month: Int,
    val isLunar: Boolean,
    val isHoliday: Boolean = false,
    val name: String,
    val nameEn: String? = null,
    val background: String? = null,
    val pageBackground: String? = null,
)

@Serializable
data class QuoteEntry(
    val id: Long,
    val text: String,
    val author: String? = null,
    val source: String? = null,
    val topic: String? = null,
    val sourceUrl: String? = null,
    val citation: String? = null,
)

@Serializable
data class NhiThapBatTuEntry(
    val index: Int,
    val title: String,
    val name: String,
    val nickname: String,
    val verdict: String,
    val body: String,
)

@Serializable
data class MonthlyStarsEntry(
    val can: List<List<String>> = emptyList(),
    val chi: List<List<String>> = emptyList(),
)

@Serializable
data class StarsDataset(
    val note: String? = null,
    val data: List<MonthlyStarsEntry> = emptyList(),
)

@Serializable
data class LicenseEntry(
    val id: String,
    val version: String = "",
    val name: String,
    val license: String,
    val licenseUrl: String? = null,
    val platform: String = "",
)
