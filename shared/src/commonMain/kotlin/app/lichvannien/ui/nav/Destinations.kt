package app.lichvannien.ui.nav

import kotlinx.serialization.Serializable

enum class TopDestination(
    val route: String,
    val labelVi: String,
) {
    Today("today", "Hôm nay"),
    Month("month", "Tháng"),
    Events("events", "Sự kiện"),
    Settings("settings", "Cài đặt"),
}

@Serializable
data class DayDetailDestination(val jdn: Int)

@Serializable
data object ConvertDestination

@Serializable
data object HolidaysDestination

@Serializable
data class HoursDestination(val initialIso: String? = null)

@Serializable
data class WeekDestination(val initialIso: String? = null)

@Serializable
data class YearDestination(val initialYear: Int? = null)

@Serializable
data object ToolsDestination

@Serializable
data class EventEditDestination(
    val eventId: String? = null,
    val occurrenceIso: String? = null,
)

@Serializable
data class EventViewDestination(
    val eventId: String,
    val occurrenceIso: String? = null,
)

@Serializable
data object PastEventsDestination

@Serializable
data object AlarmClockDestination

@Serializable
data class AlarmEditDestination(val alarmId: String? = null)

@Serializable
data object NotesDestination

@Serializable
data class NoteEditDestination(val isoDate: String)

@Serializable
data object MemoryListDestination

@Serializable
data class MemoryEditDestination(val memoryId: String? = null)

@Serializable
data object SearchDestination

@Serializable
data object EventImportDestination

@Serializable
data object CalendarSourcesDestination

@Serializable
data object ImportedEventsDestination

@Serializable
data object QuotesDestination

@Serializable
data object LoiChucDestination

@Serializable
data object KienThucDestination

@Serializable
data class VanKhanDestination(val prayerId: String? = null)

@Serializable
data class VanKhanEditDestination(
    val prayerId: String? = null,
    val templateBuiltinId: String? = null,
)

@Serializable
data object VanTeDestination

@Serializable
data object LoiPhatDayDestination

@Serializable
data class SettingsSectionDestination(val section: String)

@Serializable
data object XemTuoiDestination

@Serializable
data object ChonNgayDestination

@Serializable
data object LamNhaDestination
