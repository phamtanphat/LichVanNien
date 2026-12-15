package app.lichvannien.core.lunar

import kotlin.math.PI
import kotlin.math.cos

enum class MoonPhaseType(val labelVi: String) {
    NEW_MOON("Sóc · Trăng mới"),
    WAXING_CRESCENT("Trăng lưỡi liềm đầu tháng"),
    FIRST_QUARTER("Thượng huyền"),
    WAXING_GIBBOUS("Trăng khuyết đầu tháng"),
    FULL_MOON("Vọng · Trăng tròn"),
    WANING_GIBBOUS("Trăng khuyết cuối tháng"),
    LAST_QUARTER("Hạ huyền"),
    WANING_CRESCENT("Trăng tàn cuối tháng"),
}

data class MoonPhaseInfo(
    val phase: MoonPhaseType,
    val cycleProgress: Float,
    val illuminationFraction: Float,
    val isWaxing: Boolean,
)

/**
 * Computes lunar illumination fraction and traditional Vietnamese moon phase labels.
 */
object MoonPhase {
    fun forLunarDate(lunar: LunarDate): MoonPhaseInfo {
        val monthLen = lunar.monthLength.coerceIn(29, 30)
        val day = lunar.day.coerceIn(1, monthLen)
        val progress = ((day - 1).toFloat() / monthLen.toFloat()).coerceIn(0f, 1f)
        val illumination = ((1.0 - cos(2.0 * PI * progress)) / 2.0).toFloat().coerceIn(0f, 1f)
        val isWaxing = progress < 0.5f

        val phase = when (day) {
            1 -> MoonPhaseType.NEW_MOON
            in 2..6 -> MoonPhaseType.WAXING_CRESCENT
            in 7..8 -> MoonPhaseType.FIRST_QUARTER
            in 9..14 -> MoonPhaseType.WAXING_GIBBOUS
            in 15..16 -> MoonPhaseType.FULL_MOON
            in 17..21 -> MoonPhaseType.WANING_GIBBOUS
            in 22..23 -> MoonPhaseType.LAST_QUARTER
            else -> MoonPhaseType.WANING_CRESCENT
        }

        return MoonPhaseInfo(
            phase = phase,
            cycleProgress = progress,
            illuminationFraction = illumination,
            isWaxing = isWaxing,
        )
    }
}
