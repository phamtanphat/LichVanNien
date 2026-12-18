package app.lichvannien.domain.ics

import kotlinx.datetime.FixedOffsetTimeZone
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset

/**
 * Resolves IANA TZIDs and common Windows timezone aliases to kotlinx.datetime [TimeZone],
 * falling back cleanly to Vietnam time (UTC+7).
 */
object IanaTimezoneTable {

    const val DEFAULT_ZONE_ID = "Asia/Ho_Chi_Minh"
    val VIETNAM_ZONE: TimeZone = FixedOffsetTimeZone(UtcOffset(hours = 7))

    private val WINDOWS_TO_IANA: Map<String, String> = mapOf(
        "SE Asia Standard Time" to "Asia/Ho_Chi_Minh",
        "China Standard Time" to "Asia/Shanghai",
        "Taipei Standard Time" to "Asia/Taipei",
        "Tokyo Standard Time" to "Asia/Tokyo",
        "Korea Standard Time" to "Asia/Seoul",
        "Singapore Standard Time" to "Asia/Singapore",
        "UTC" to "UTC",
        "GMT Standard Time" to "Europe/London",
        "Eastern Standard Time" to "America/New_York",
        "Pacific Standard Time" to "America/Los_Angeles",
        "Central Standard Time" to "America/Chicago",
    )

    private val STATIC_OFFSETS_HOURS: Map<String, Int> = mapOf(
        "Asia/Ho_Chi_Minh" to 7,
        "Asia/Saigon" to 7,
        "Asia/Bangkok" to 7,
        "Asia/Jakarta" to 7,
        "Asia/Shanghai" to 8,
        "Asia/Taipei" to 8,
        "Asia/Singapore" to 8,
        "Asia/Hong_Kong" to 8,
        "Asia/Tokyo" to 9,
        "Asia/Seoul" to 9,
        "UTC" to 0,
        "Etc/UTC" to 0,
        "GMT" to 0,
        "Europe/London" to 0,
        "America/New_York" to -5,
        "America/Chicago" to -6,
        "America/Los_Angeles" to -8,
    )

    fun resolve(tzid: String?): TimeZone {
        val raw = tzid?.trim()?.trim('"').orEmpty()
        if (raw.isEmpty()) return VIETNAM_ZONE
        val canonical = WINDOWS_TO_IANA[raw] ?: raw
        runCatching { return TimeZone.of(canonical) }
        val offsetHours = STATIC_OFFSETS_HOURS[canonical]
        return if (offsetHours != null) {
            FixedOffsetTimeZone(UtcOffset(hours = offsetHours))
        } else {
            VIETNAM_ZONE
        }
    }
}
