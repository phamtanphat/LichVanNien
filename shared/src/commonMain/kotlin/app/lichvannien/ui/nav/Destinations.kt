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
