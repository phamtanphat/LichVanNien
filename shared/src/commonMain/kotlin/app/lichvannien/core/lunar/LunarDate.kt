package app.lichvannien.core.lunar

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val monthLength: Int = 30,
) {
    fun formatShortVi(): String {
        val dayStr = if (day <= 10) "Mùng $day" else "$day"
        val leapSuffix = if (isLeap) " Nhuận" else ""
        return "$dayStr tháng $month$leapSuffix"
    }

    fun formatMonthLabelVi(): String {
        val monthName = when (month) {
            1 -> "Tháng Giêng"
            12 -> "Tháng Chạp"
            else -> "Tháng $month"
        }
        val leapSuffix = if (isLeap) " (Nhuận)" else ""
        val lengthSuffix = if (monthLength >= 30) "Đủ" else "Thiếu"
        return "$monthName$leapSuffix · $lengthSuffix"
    }
}
