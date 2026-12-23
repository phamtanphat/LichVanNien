package app.lichvannien.ui.vankhan

import app.lichvannien.data.culture.PrayerRepository

data class PrayerPlaceholderChip(
    val token: String,
    val labelVi: String,
)

data class PrayerEditUiState(
    val isLoading: Boolean = false,
    val editingPrayerId: String? = null,
    val templateBuiltinId: String? = null,
    val title: String = "",
    val occasion: String = "",
    val body: String = "",
    val isPreviewMode: Boolean = false,
    val previewBody: String = "",
    val showDeleteDialog: Boolean = false,
    val errorMessage: String? = null,
    val isCompleted: Boolean = false,
) {
    val isExistingCustom: Boolean
        get() = !editingPrayerId.isNullOrBlank()

    val charCount: Int
        get() = body.length

    val maxChars: Int
        get() = PrayerRepository.MAX_PRAYER_BODY_CHARS

    companion object {
        val QUICK_OCCASIONS: List<String> = listOf(
            "Gia tiên",
            "Mùng 1 & Rằm",
            "Ngày giỗ",
            "Tết Nguyên Đán",
            "Tân gia · Nhập trạch",
            "Khai trương",
        )

        val PLACEHOLDER_CHIPS: List<PrayerPlaceholderChip> = listOf(
            PrayerPlaceholderChip("{{NgayAmHomNay}}", "Ngày Âm hôm nay"),
            PrayerPlaceholderChip("{{CanChiNgay}}", "Can Chi ngày"),
            PrayerPlaceholderChip("{{TinChu}}", "Tên tín chủ"),
            PrayerPlaceholderChip("{{DiaChi}}", "Địa chỉ"),
        )
    }
}
