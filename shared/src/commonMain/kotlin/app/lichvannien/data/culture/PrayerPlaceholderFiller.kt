package app.lichvannien.data.culture

import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar

data class PrayerFillContext(
    val date: IsoDate,
    val householdName: String = "",
    val householdAddress: String = "",
)

object PrayerPlaceholderFiller {

    fun formatLunarRitualSummary(date: IsoDate): String {
        val lunar = LunarCalendar.solarToLunar(date)
        val pillars = CanChi.fourPillars(date.jdn, lunar)
        val dayLabel = formatLunarDay(lunar.day)
        val monthLabel = formatLunarMonth(lunar.month, lunar.isLeap)
        return "Ngày $dayLabel $monthLabel năm ${pillars.year.label} · Ngày ${pillars.day.label}"
    }

    fun fill(rawBody: String, context: PrayerFillContext): String {
        if (rawBody.isBlank()) return rawBody
        val lunar = LunarCalendar.solarToLunar(context.date)
        val pillars = CanChi.fourPillars(context.date.jdn, lunar)
        val dayLabel = formatLunarDay(lunar.day)
        val monthLabel = formatLunarMonth(lunar.month, lunar.isLeap)
        val yearLabel = pillars.year.label
        val prevYearLabel = CanChi.yearCanChi(lunar.year - 1).label
        val fullLunarPhrase = "ngày $dayLabel $monthLabel năm $yearLabel (ngày ${pillars.day.label}, tháng ${pillars.month.label})"

        var text = rawBody
            .replace("{{NgayAmHomNay}}", fullLunarPhrase)
            .replace("{{CanChiNgay}}", pillars.day.label)
            .replace("{{CanChiThang}}", pillars.month.label)
            .replace("{{CanChiNam}}", yearLabel)

        text = text
            .replace("phút giao thừa năm … với năm …", "phút giao thừa năm $prevYearLabel với năm $yearLabel")
            .replace("Hôm nay là ngày … tháng … năm … âm lịch tức ngày … tháng … năm dương lịch",
                "Hôm nay là $fullLunarPhrase âm lịch tức ngày ${context.date.day} tháng ${context.date.month} năm ${context.date.year} dương lịch")
            .replace("Hôm nay, ngày … tháng … năm … nhằm ngày … tháng … năm … (âm lịch)",
                "Hôm nay, ngày ${context.date.day} tháng ${context.date.month} năm ${context.date.year} nhằm $fullLunarPhrase (âm lịch)")
            .replace("Hôm nay là ngày mùng 1, tháng Giêng, năm …", "Hôm nay là ngày mùng 1, tháng Giêng, năm $yearLabel")
            .replace("Hôm nay là ngày Rằm tháng Giêng năm …", "Hôm nay là ngày Rằm tháng Giêng năm $yearLabel")
            .replace("Hôm nay là ngày Rằm tháng 7 năm …", "Hôm nay là ngày Rằm tháng 7 năm $yearLabel")
            .replace("Hôm nay là ngày … tháng Chạp năm …", "Hôm nay là ngày $dayLabel tháng Chạp năm $yearLabel")
            .replace("Hôm nay là ngày mùng 1 tháng … năm …", "Hôm nay là ngày mùng 1 $monthLabel năm $yearLabel")
            .replace("Hôm nay là ngày Rằm, tháng … năm …", "Hôm nay là ngày Rằm, $monthLabel năm $yearLabel")
            .replace("Hôm nay là ngày … tháng … năm …", "Hôm nay là $fullLunarPhrase")
            .replace("Hôm nay, ngày … tháng … năm …", "Hôm nay, $fullLunarPhrase")
            .replace("Hôm nay là ngày … Tháng … Năm …", "Hôm nay là $fullLunarPhrase")

        val cleanName = context.householdName.trim()
        if (cleanName.isNotEmpty()) {
            text = text
                .replace("{{TinChu}}", cleanName)
                .replace("Tín chủ (chúng) con là: …", "Tín chủ (chúng) con là: $cleanName")
                .replace("Tín chủ (chúng) con là …", "Tín chủ (chúng) con là $cleanName")
                .replace("Tín chủ chúng con là: …", "Tín chủ chúng con là: $cleanName")
                .replace("Tín chủ chúng con là …", "Tín chủ chúng con là $cleanName")
                .replace("Tín chủ con là: …", "Tín chủ con là: $cleanName")
                .replace("Tín chủ con là …", "Tín chủ con là $cleanName")
                .replace("Hương chủ (chúng) con tên là: …", "Hương chủ (chúng) con tên là: $cleanName")
        }

        val cleanAddress = context.householdAddress.trim()
        if (cleanAddress.isNotEmpty()) {
            text = text
                .replace("{{DiaChi}}", cleanAddress)
                .replace("Hiện cư ngụ tại: …", "Hiện cư ngụ tại: $cleanAddress")
                .replace("Chúng con ngụ tại: …", "Chúng con ngụ tại: $cleanAddress")
                .replace("Ngụ tại: …", "Ngụ tại: $cleanAddress")
                .replace("Ngụ tại …", "Ngụ tại $cleanAddress")
                .replace("ngụ tại: …", "ngụ tại: $cleanAddress")
                .replace("ngụ tại …", "ngụ tại $cleanAddress")
        }

        return text
    }

    private val FIXED_LUNAR_RITUALS: Map<Pair<Int, Int>, String> = mapOf(
        (12 to 23) to "ong-tao",
        (1 to 1) to "mung-1-tet",
        (1 to 10) to "via-than-tai",
        (1 to 15) to "ram-thang-gieng",
        (3 to 3) to "tet-han-thuc",
        (5 to 5) to "tet-doan-ngo",
        (7 to 15) to "vu-lan",
        (8 to 15) to "trung-thu",
    )

    fun recommendedBuiltinIdForDate(date: IsoDate): String? {
        val lunar = LunarCalendar.solarToLunar(date)
        val nonLeapMatch = if (!lunar.isLeap) {
            FIXED_LUNAR_RITUALS[lunar.month to lunar.day]
                ?: ("giao-thua".takeIf { lunar.month == 12 && lunar.day == lunar.monthLength })
        } else {
            null
        }
        return nonLeapMatch ?: ("gia-tien-ram-mung-1".takeIf { lunar.day == 1 || lunar.day == 15 })
    }

    private fun formatLunarDay(day: Int): String = when {
        day in 1..10 -> "mùng $day"
        day == 15 -> "Rằm (15)"
        else -> day.toString()
    }

    private fun formatLunarMonth(month: Int, isLeap: Boolean): String {
        val base = when (month) {
            1 -> "tháng Giêng"
            12 -> "tháng Chạp"
            else -> "tháng $month"
        }
        return if (isLeap) "$base nhuận" else base
    }
}
