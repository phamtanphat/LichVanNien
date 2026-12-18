package app.lichvannien.domain.ics

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.db.DayUserItemsRepository
import kotlin.time.ExperimentalTime
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant

sealed interface ImportError {
    val messageVi: String

    data object PayloadTooLarge : ImportError {
        override val messageVi: String = "Tệp lịch vượt quá giới hạn 2 MiB."
    }

    data object InvalidFormat : ImportError {
        override val messageVi: String = "Tệp không đúng chuẩn iCalendar (VCALENDAR / VERSION:2.0)."
    }

    data object StepLimitExceeded : ImportError {
        override val messageVi: String = "Quy tắc lặp vượt quá giới hạn 200.000 bước tính."
    }

    data class UnsafeUrl(override val messageVi: String) : ImportError
}

data class ParsedIcsEvent(
    val uid: String,
    val recurrenceId: String = "",
    val title: String,
    val location: String? = null,
    val notes: String? = null,
    val startDate: IsoDate,
    val endDate: IsoDate,
    val startUtcMillis: Long,
    val endUtcMillis: Long,
    val isAllDay: Boolean,
    val rruleSummaryVi: String? = null,
    val reminderMinutesBefore: Int? = null,
    val isDuplicateUid: Boolean = false,
)

data class IcsParseResult(
    val calendarName: String? = null,
    val events: List<ParsedIcsEvent> = emptyList(),
    val error: ImportError? = null,
)

/**
 * Pure Kotlin Multiplatform RFC 5545 iCalendar (.ics) parser with strict DoS guardrails
 * (Decision D5: 2 MiB byte cap, 200,000 RRULE step cap, SSRF URL validator).
 */
object IcsParser {

    const val MAX_PAYLOAD_BYTES = 2 * 1024 * 1024 // 2 MiB
    const val MAX_RRULE_STEPS = 200_000
    const val MAX_OCCURRENCES = 2_000

    private val BLOCKED_HOST_PREFIXES = listOf(
        "127.",
        "10.",
        "192.168.",
        "169.254.",
        "0.",
        "172.16.", "172.17.", "172.18.", "172.19.",
        "172.20.", "172.21.", "172.22.", "172.23.",
        "172.24.", "172.25.", "172.26.", "172.27.",
        "172.28.", "172.29.", "172.30.", "172.31.",
    )

    fun validateAndNormalizeFeedUrl(rawUrl: String): Pair<String?, ImportError?> {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return null to ImportError.UnsafeUrl("Vui lòng nhập đường dẫn lịch https:// hoặc webcal://.")
        }
        val normalized = when {
            trimmed.startsWith("webcal://", ignoreCase = true) -> "https://" + trimmed.substring(9)
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> return null to ImportError.UnsafeUrl("Chỉ hỗ trợ nguồn lịch bảo mật https:// hoặc webcal://.")
        }
        val host = normalized
            .substringAfter("://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore(':')
            .lowercase()
        val isBlockedHost = host.isEmpty() ||
            host == "localhost" ||
            host == "[::1]" ||
            host == "::1" ||
            host.endsWith(".local") ||
            BLOCKED_HOST_PREFIXES.any { host.startsWith(it) }
        return if (isBlockedHost) {
            null to ImportError.UnsafeUrl("Địa chỉ mạng nội bộ không được phép truy cập.")
        } else {
            normalized to null
        }
    }

    fun parse(
        rawContent: String,
        referenceDate: IsoDate = IsoDate.todayInVietnam(),
        existingUids: Set<String> = emptySet(),
    ): IcsParseResult {
        if (rawContent.encodeToByteArray().size > MAX_PAYLOAD_BYTES) {
            return IcsParseResult(error = ImportError.PayloadTooLarge)
        }
        val lines = unfoldLines(rawContent)
        val hasVCalendar = lines.any { it.equals("BEGIN:VCALENDAR", ignoreCase = true) }
        if (!hasVCalendar) {
            return IcsParseResult(error = ImportError.InvalidFormat)
        }

        val calendarName = extractCalendarName(lines)
        val rawEventBlocks = extractVEventBlocks(lines)
        val seenUids = existingUids.toMutableSet()
        val results = mutableListOf<ParsedIcsEvent>()
        var totalSteps = 0

        val windowStart = IsoDate((referenceDate.year - 2).coerceAtLeast(IsoDate.MIN_YEAR), 1, 1)
        val windowEnd = IsoDate((referenceDate.year + 5).coerceAtMost(IsoDate.MAX_YEAR), 12, 31)

        for (block in rawEventBlocks) {
            if (results.size >= MAX_OCCURRENCES) break
            val parsed = parseSingleEventBlock(block, seenUids)
            if (parsed != null) {
                val rrule = block.firstOrNull { it.startsWith("RRULE:", ignoreCase = true) }
                    ?.substringAfter(':')
                    ?.trim()

                if (rrule.isNullOrEmpty()) {
                    results += parsed
                    seenUids += parsed.uid
                } else {
                    val expanded = expandRrule(
                        base = parsed,
                        rrule = rrule,
                        windowStart = windowStart,
                        windowEnd = windowEnd,
                        remainingSteps = MAX_RRULE_STEPS - totalSteps,
                    )
                    if (expanded.stepLimitExceeded) {
                        return IcsParseResult(calendarName = calendarName, error = ImportError.StepLimitExceeded)
                    }
                    totalSteps += expanded.stepsUsed
                    results += expanded.events
                    seenUids += parsed.uid
                }
            }
        }

        return IcsParseResult(
            calendarName = calendarName,
            events = results.take(MAX_OCCURRENCES),
        )
    }

    /**
     * Unfolds RFC 5545 folded lines (CRLF/LF followed by a single space or horizontal tab).
     */
    fun unfoldLines(raw: String): List<String> {
        val normalized = raw.replace("\r\n", "\n").replace('\r', '\n')
        val out = mutableListOf<String>()
        for (line in normalized.split('\n')) {
            if ((line.startsWith(' ') || line.startsWith('\t')) && out.isNotEmpty()) {
                out[out.lastIndex] = out.last() + line.drop(1)
            } else if (line.isNotEmpty()) {
                out += line
            }
        }
        return out
    }

    private fun extractCalendarName(lines: List<String>): String? =
        lines.firstOrNull { it.startsWith("X-WR-CALNAME:", ignoreCase = true) }
            ?.substringAfter(':')
            ?.let(::unescapeIcsText)
            ?.takeIf { it.isNotBlank() }

    private fun extractVEventBlocks(lines: List<String>): List<List<String>> {
        val blocks = mutableListOf<List<String>>()
        var current: MutableList<String>? = null
        var inAlarm = false
        for (line in lines) {
            when {
                line.equals("BEGIN:VEVENT", ignoreCase = true) -> {
                    current = mutableListOf()
                    inAlarm = false
                }
                line.equals("END:VEVENT", ignoreCase = true) -> {
                    current?.let { blocks += it }
                    current = null
                    inAlarm = false
                }
                line.equals("BEGIN:VALARM", ignoreCase = true) -> {
                    inAlarm = true
                }
                line.equals("END:VALARM", ignoreCase = true) -> {
                    inAlarm = false
                }
                current != null -> {
                    if (!inAlarm || line.startsWith("TRIGGER", ignoreCase = true)) {
                        current += line
                    }
                }
            }
        }
        return blocks
    }

    private fun parseSingleEventBlock(
        block: List<String>,
        seenUids: Set<String>,
    ): ParsedIcsEvent? {
        val status = propertyValue(block, "STATUS")
        if (status.equals("CANCELLED", ignoreCase = true)) return null

        val uid = propertyValue(block, "UID")?.trim().orEmpty()
        val dtStartLine = block.firstOrNull { it.startsWith("DTSTART", ignoreCase = true) } ?: return null
        if (uid.isEmpty()) return null

        val startParsed = parseDateTimeProperty(dtStartLine) ?: return null
        val dtEndLine = block.firstOrNull { it.startsWith("DTEND", ignoreCase = true) }
        val endParsed = dtEndLine?.let(::parseDateTimeProperty) ?: startParsed

        val title = propertyValue(block, "SUMMARY")?.let(::unescapeIcsText)?.takeIf { it.isNotBlank() }
            ?: "Sự kiện không tiêu đề"
        val location = propertyValue(block, "LOCATION")?.let(::unescapeIcsText)?.takeIf { it.isNotBlank() }
        val notes = propertyValue(block, "DESCRIPTION")?.let(::unescapeIcsText)?.takeIf { it.isNotBlank() }
        val recurrenceId = propertyValue(block, "RECURRENCE-ID").orEmpty()
        val rruleRaw = propertyValue(block, "RRULE")
        val reminderMinutes = parseTriggerMinutes(propertyValue(block, "TRIGGER"))

        return ParsedIcsEvent(
            uid = uid,
            recurrenceId = recurrenceId,
            title = title,
            location = location,
            notes = notes,
            startDate = startParsed.date,
            endDate = if (endParsed.date.jdn >= startParsed.date.jdn) endParsed.date else startParsed.date,
            startUtcMillis = startParsed.utcMillis,
            endUtcMillis = endParsed.utcMillis.coerceAtLeast(startParsed.utcMillis),
            isAllDay = startParsed.isAllDay,
            rruleSummaryVi = rruleRaw?.let(::summarizeRruleVi),
            reminderMinutesBefore = reminderMinutes,
            isDuplicateUid = uid in seenUids,
        )
    }

    private data class ParsedDateTime(
        val date: IsoDate,
        val utcMillis: Long,
        val isAllDay: Boolean,
    )

    @OptIn(ExperimentalTime::class)
    private fun parseDateTimeProperty(line: String): ParsedDateTime? {
        val header = line.substringBefore(':')
        val value = line.substringAfter(':', "").trim()
        if (value.isEmpty()) return null

        val isDateOnly = header.contains("VALUE=DATE", ignoreCase = true) || value.length == 8
        return if (isDateOnly) {
            parseDateOnly(value)
        } else {
            parseDateTimeWithZone(header, value)
        }
    }

    private fun parseDateOnly(value: String): ParsedDateTime? {
        if (value.length < 8) return null
        val iso = parseIsoPrefix(value) ?: return null
        return ParsedDateTime(
            date = iso,
            utcMillis = DayUserItemsRepository.startOfDayUtcMillis(iso),
            isAllDay = true,
        )
    }

    @OptIn(ExperimentalTime::class)
    private fun parseDateTimeWithZone(header: String, value: String): ParsedDateTime? {
        val clean = value.removeSuffix("Z").removeSuffix("z")
        if (clean.length < 15 || clean[8] != 'T') return null
        val iso = parseIsoPrefix(clean) ?: return null
        val hour = clean.substring(9, 11).toIntOrNull()
        val minute = clean.substring(11, 13).toIntOrNull()
        val second = clean.substring(13, 15).toIntOrNull()
        if (hour == null || minute == null || second == null) return null

        val tzid = header
            .split(';')
            .firstOrNull { it.startsWith("TZID=", ignoreCase = true) }
            ?.substringAfter('=')
        val zone = if (value.endsWith("Z", ignoreCase = true)) {
            IanaTimezoneTable.resolve("UTC")
        } else {
            IanaTimezoneTable.resolve(tzid)
        }
        val instant = runCatching {
            LocalDateTime(iso.year, iso.month, iso.day, hour, minute, second).toInstant(zone)
        }.getOrNull() ?: return null

        return ParsedDateTime(
            date = iso,
            utcMillis = instant.toEpochMilliseconds(),
            isAllDay = false,
        )
    }

    private fun parseIsoPrefix(digits: String): IsoDate? {
        val year = digits.substring(0, 4).toIntOrNull()
        val month = digits.substring(4, 6).toIntOrNull()
        val day = digits.substring(6, 8).toIntOrNull()
        val valid = year != null && month != null && day != null &&
            year in IsoDate.MIN_YEAR..IsoDate.MAX_YEAR &&
            month in 1..12 &&
            day in 1..31
        return if (valid) IsoDate(year, month, day) else null
    }

    private data class RruleExpansion(
        val events: List<ParsedIcsEvent>,
        val stepsUsed: Int,
        val stepLimitExceeded: Boolean,
    )

    private fun expandRrule(
        base: ParsedIcsEvent,
        rrule: String,
        windowStart: IsoDate,
        windowEnd: IsoDate,
        remainingSteps: Int,
    ): RruleExpansion {
        val parts = rrule.split(';').associate { token ->
            val key = token.substringBefore('=').uppercase()
            val v = token.substringAfter('=', "").uppercase()
            key to v
        }
        val freq = parts["FREQ"] ?: return RruleExpansion(listOf(base), 1, false)
        val interval = (parts["INTERVAL"]?.toIntOrNull() ?: 1).coerceAtLeast(1)
        val countLimit = parts["COUNT"]?.toIntOrNull()?.coerceAtLeast(1)

        // Reject absurdly fine-grained bombs like FREQ=SECONDLY / MINUTELY when unbounded
        if (freq == "SECONDLY" || freq == "MINUTELY") {
            val requiredSteps = countLimit ?: (MAX_RRULE_STEPS + 1)
            if (requiredSteps > remainingSteps) {
                return RruleExpansion(emptyList(), remainingSteps, stepLimitExceeded = true)
            }
        }

        val durationMs = (base.endUtcMillis - base.startUtcMillis).coerceAtLeast(0L)
        val out = mutableListOf<ParsedIcsEvent>()
        var current: IsoDate? = base.startDate
        var steps = 0

        while (current != null && current.jdn <= windowEnd.jdn && out.size < MAX_SINGLE_SERIES_OCCURRENCES) {
            steps += 1
            if (steps > remainingSteps) {
                return RruleExpansion(emptyList(), steps, stepLimitExceeded = true)
            }
            if (current.jdn >= windowStart.jdn) {
                val shiftMs = (current.jdn - base.startDate.jdn).toLong() * MS_PER_DAY
                out += base.copy(
                    recurrenceId = if (out.isEmpty()) base.recurrenceId else current.formatIso(),
                    startDate = current,
                    endDate = current.plusDays((base.endDate.jdn - base.startDate.jdn).coerceAtLeast(0)),
                    startUtcMillis = base.startUtcMillis + shiftMs,
                    endUtcMillis = base.startUtcMillis + shiftMs + durationMs,
                )
            }
            val reachedCount = countLimit != null && steps >= countLimit
            current = if (reachedCount) null else advanceDate(current, freq, interval)
        }

        return RruleExpansion(
            events = if (out.isEmpty()) listOf(base) else out,
            stepsUsed = steps,
            stepLimitExceeded = false,
        )
    }

    private fun advanceDate(date: IsoDate, freq: String, interval: Int): IsoDate? = when (freq) {
        "DAILY" -> date.plusDays(interval)
        "WEEKLY" -> date.plusDays(interval * 7)
        "MONTHLY" -> {
            val totalMonths = (date.year * 12 + (date.month - 1)) + interval
            val ny = totalMonths / 12
            val nm = (totalMonths % 12) + 1
            if (ny > IsoDate.MAX_YEAR) null else IsoDate(ny, nm, date.day.coerceAtMost(28))
        }
        "YEARLY" -> {
            val ny = date.year + interval
            if (ny > IsoDate.MAX_YEAR) null else IsoDate(ny, date.month, date.day.coerceAtMost(28))
        }
        else -> null
    }

    private fun summarizeRruleVi(rrule: String): String {
        val upper = rrule.uppercase()
        return when {
            upper.contains("FREQ=YEARLY") -> "Lặp hằng năm"
            upper.contains("FREQ=MONTHLY") -> "Lặp hằng tháng"
            upper.contains("FREQ=WEEKLY") -> "Lặp hằng tuần"
            upper.contains("FREQ=DAILY") -> "Lặp hằng ngày"
            else -> "Lặp định kỳ"
        }
    }

    private fun parseTriggerMinutes(trigger: String?): Int? {
        val raw = trigger?.trim()?.uppercase() ?: return null
        val match = Regex("""-?P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?)?""").matchEntire(raw) ?: return null
        val days = match.groupValues[1].toIntOrNull() ?: 0
        val hours = match.groupValues[2].toIntOrNull() ?: 0
        val minutes = match.groupValues[3].toIntOrNull() ?: 0
        val total = days * 1440 + hours * 60 + minutes
        return total.takeIf { it > 0 }
    }

    private fun propertyValue(block: List<String>, name: String): String? =
        block.firstOrNull { line ->
            line.startsWith("$name:", ignoreCase = true) || line.startsWith("$name;", ignoreCase = true)
        }?.substringAfter(':', "")

    private fun unescapeIcsText(raw: String): String =
        raw.replace("\\n", "\n")
            .replace("\\N", "\n")
            .replace("\\,", ",")
            .replace("\\;", ";")
            .replace("\\\\", "\\")
            .trim()

    private const val MS_PER_DAY = 86_400_000L
    private const val MAX_SINGLE_SERIES_OCCURRENCES = 64
}
