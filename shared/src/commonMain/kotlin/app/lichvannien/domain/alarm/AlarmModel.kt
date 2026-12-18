package app.lichvannien.domain.alarm

import kotlinx.serialization.Serializable

@Serializable
enum class AlarmRepeatMode {
    SOLAR_WEEKDAYS,
    LUNAR_DAYS,
}

@Serializable
data class AlarmModel(
    val id: String,
    val hour: Int,
    val minute: Int,
    val label: String,
    val isEnabled: Boolean = true,
    val repeatMode: AlarmRepeatMode = AlarmRepeatMode.SOLAR_WEEKDAYS,
    val weekdaysMask: Int = 0,
    val lunarDays: Set<Int> = emptySet(),
    val includeEndOfLunarMonth: Boolean = false,
    val snoozeMinutes: Int = 10,
    val vibrate: Boolean = true,
) {
    fun formattedTime(): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    fun repeatSummaryVi(): String = when (repeatMode) {
        AlarmRepeatMode.LUNAR_DAYS -> {
            val parts = mutableListOf<String>()
            lunarDays.sorted().forEach { day ->
                when (day) {
                    1 -> parts += "Mùng 1"
                    15 -> parts += "Rằm (15)"
                    else -> parts += "Ngày $day Âm"
                }
            }
            if (includeEndOfLunarMonth) {
                parts += "Cuối tháng Âm"
            }
            if (parts.isEmpty()) "Theo ngày Âm lịch" else parts.joinToString(" · ")
        }

        AlarmRepeatMode.SOLAR_WEEKDAYS -> {
            when (weekdaysMask) {
                0 -> "Một lần"
                ALL_WEEKDAYS_MASK -> "Hằng ngày"
                WORKDAYS_MASK -> "Thứ 2 – Thứ 6"
                WEEKEND_MASK -> "Cuối tuần"
                else -> (1..7)
                    .filter { (weekdaysMask and (1 shl (it - 1))) != 0 }
                    .joinToString(", ") { day -> if (day == 7) "CN" else "T${day + 1}" }
            }
        }
    }

    companion object {
        const val MUNG1_RAM_PRESET_ID = "preset_mung1_ram_0600"
        const val ALL_WEEKDAYS_MASK = 0b1111111
        const val WORKDAYS_MASK = 0b0011111
        const val WEEKEND_MASK = 0b1100000

        fun mung1RamPreset(): AlarmModel = AlarmModel(
            id = MUNG1_RAM_PRESET_ID,
            hour = 6,
            minute = 0,
            label = "Thắp hương Mùng 1 & Rằm",
            isEnabled = true,
            repeatMode = AlarmRepeatMode.LUNAR_DAYS,
            lunarDays = setOf(1, 15),
        )
    }
}
