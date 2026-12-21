package app.lichvannien.domain.search

import app.lichvannien.core.lunar.ConvertResult
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate

data class DateJumpMatch(
    val solarDate: IsoDate,
    val lunarDate: LunarDate,
    val matchedExpression: String,
    val isLunarQuery: Boolean,
    val labelVi: String,
)

/**
 * Smart Vietnamese date expression parser supporting Solar & Lunar queries:
 * - ISO: `2026-12-09`
 * - Solar: `29/02/2024`, `30/4`, `01-05-2026`
 * - Lunar: `15/8 âm`, `15/8 am`, `mùng 1 tháng 6 nhuận 2025`, `rằm tháng 7`, `tết 2027`
 * - Relative: `hôm nay`, `ngày mai`, `hôm qua`
 */
object DateQueryParser {

    private val ISO_REGEX = Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})$""")
    private val SLASH_DATE_REGEX = Regex("""^(\d{1,2})[/-](\d{1,2})(?:[/-](\d{4}))?(?:\s+(.*))?$""")
    private val RAM_REGEX = Regex("""^ram\s+thang\s+(\d{1,2})(?:\s+(nhuan))?(?:\s+(\d{4}))?$""")
    private val MUNG_REGEX = Regex("""^mung\s+(\d{1,2})\s+thang\s+(\d{1,2})(?:\s+(nhuan))?(?:\s+(\d{4}))?$""")
    private val TET_REGEX = Regex("""^tet(?:\s+nguyen\s+dan)?(?:\s+(\d{4}))?$""")

    fun parse(
        rawQuery: String,
        referenceDate: IsoDate = IsoDate.todayInVietnam(),
    ): DateJumpMatch? {
        val trimmed = VietnameseTextNormalizer.clampQuery(rawQuery).trim()
        if (trimmed.isEmpty()) return null

        parseIso(trimmed)?.let { return it }
        parseSlashOrDash(trimmed, referenceDate)?.let { return it }

        val normalized = VietnameseTextNormalizer.normalize(trimmed)
        return parseRelative(normalized, trimmed, referenceDate)
            ?: parseTet(normalized, trimmed, referenceDate)
            ?: parseRam(normalized, trimmed, referenceDate)
            ?: parseMung(normalized, trimmed, referenceDate)
    }

    private fun parseIso(trimmed: String): DateJumpMatch? {
        val match = ISO_REGEX.matchEntire(trimmed) ?: return null
        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null
        return resolveSolar(day, month, year, trimmed)
    }

    private fun parseSlashOrDash(trimmed: String, referenceDate: IsoDate): DateJumpMatch? {
        val match = SLASH_DATE_REGEX.matchEntire(trimmed) ?: return null
        val day = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val explicitYear = match.groupValues[3].toIntOrNull()
        val trailing = VietnameseTextNormalizer.normalize(match.groupValues[4])

        val trailingTokens = if (trailing.isEmpty()) emptyList() else trailing.split(' ')
        val isLunar = trailingTokens.any { it == "am" || it == "al" || it == "nhuan" }
        val isLeap = trailingTokens.any { it == "nhuan" }
        val trailingYear = trailingTokens.firstOrNull { it.length == 4 && it.all(Char::isDigit) }?.toIntOrNull()
        val year = explicitYear ?: trailingYear ?: referenceDate.year

        // Reject unrecognized trailing words (e.g., "30/4 du lich")
        val allowedTokens = setOf("am", "al", "lich", "duong", "dl", "nhuan")
        val hasUnknownWords = trailingTokens.any { token ->
            token !in allowedTokens && !(token.length == 4 && token.all(Char::isDigit))
        }
        if (hasUnknownWords) return null

        return if (isLunar) {
            resolveLunar(day, month, year, isLeap, trimmed)
        } else {
            resolveSolar(day, month, year, trimmed)
        }
    }

    private fun parseRelative(
        normalized: String,
        original: String,
        referenceDate: IsoDate,
    ): DateJumpMatch? {
        val target = when (normalized) {
            "hom nay" -> referenceDate
            "ngay mai" -> referenceDate.plusDays(1)
            "hom qua" -> referenceDate.plusDays(-1)
            else -> return null
        }
        val lunar = LunarCalendar.solarToLunar(target)
        return DateJumpMatch(
            solarDate = target,
            lunarDate = lunar,
            matchedExpression = original,
            isLunarQuery = false,
            labelVi = "${formatSolar(target)} · Âm ${formatLunar(lunar)}",
        )
    }

    private fun parseTet(
        normalized: String,
        original: String,
        referenceDate: IsoDate,
    ): DateJumpMatch? {
        val match = TET_REGEX.matchEntire(normalized) ?: return null
        val explicitYear = match.groupValues[1].toIntOrNull()
        val year = explicitYear ?: run {
            val thisYearTet = LunarCalendar.lunarToSolarStrict(1, 1, referenceDate.year)
            if (thisYearTet != null && thisYearTet.jdn >= referenceDate.jdn) {
                referenceDate.year
            } else {
                referenceDate.year + 1
            }
        }
        return resolveLunar(day = 1, month = 1, year = year, isLeap = false, expr = original)
    }

    private fun parseRam(
        normalized: String,
        original: String,
        referenceDate: IsoDate,
    ): DateJumpMatch? {
        val match = RAM_REGEX.matchEntire(normalized) ?: return null
        val month = match.groupValues[1].toIntOrNull() ?: return null
        val isLeap = match.groupValues[2].isNotEmpty()
        val year = match.groupValues[3].toIntOrNull() ?: referenceDate.year
        return resolveLunar(day = 15, month = month, year = year, isLeap = isLeap, expr = original)
    }

    private fun parseMung(
        normalized: String,
        original: String,
        referenceDate: IsoDate,
    ): DateJumpMatch? {
        val match = MUNG_REGEX.matchEntire(normalized) ?: return null
        val day = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val isLeap = match.groupValues[3].isNotEmpty()
        val year = match.groupValues[4].toIntOrNull() ?: referenceDate.year
        return resolveLunar(day = day, month = month, year = year, isLeap = isLeap, expr = original)
    }

    private fun resolveSolar(day: Int, month: Int, year: Int, expr: String): DateJumpMatch? {
        val result = LunarCalendar.convertSolarStrict(day = day, month = month, year = year)
        val ok = result as? ConvertResult.Ok ?: return null
        return DateJumpMatch(
            solarDate = ok.solar,
            lunarDate = ok.lunar,
            matchedExpression = expr,
            isLunarQuery = false,
            labelVi = "${formatSolar(ok.solar)} · Âm ${formatLunar(ok.lunar)}",
        )
    }

    private fun resolveLunar(
        day: Int,
        month: Int,
        year: Int,
        isLeap: Boolean,
        expr: String,
    ): DateJumpMatch? {
        val result = LunarCalendar.convertLunarStrict(
            day = day,
            month = month,
            year = year,
            isLeap = isLeap,
        )
        val ok = result as? ConvertResult.Ok ?: return null
        return DateJumpMatch(
            solarDate = ok.solar,
            lunarDate = ok.lunar,
            matchedExpression = expr,
            isLunarQuery = true,
            labelVi = "Âm ${formatLunar(ok.lunar)} → Dương ${formatSolar(ok.solar)}",
        )
    }

    private fun formatSolar(date: IsoDate): String =
        "${date.day.toString().padStart(2, '0')}/${date.month.toString().padStart(2, '0')}/${date.year}"

    private fun formatLunar(lunar: LunarDate): String {
        val leapSuffix = if (lunar.isLeap) " nhuận" else ""
        return "${lunar.day.toString().padStart(2, '0')}/${lunar.month.toString().padStart(2, '0')}$leapSuffix/${lunar.year}"
    }
}
