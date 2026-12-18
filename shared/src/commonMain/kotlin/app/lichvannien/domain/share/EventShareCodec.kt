package app.lichvannien.domain.share

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.events.RepeatRule
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

@Serializable
data class EventSharePayload(
    val v: Int = 1,
    val title: String,
    val dateIso: String,
    val isLunar: Boolean = false,
    val lunarDay: Int? = null,
    val lunarMonth: Int? = null,
    val lunarLeap: Boolean = false,
    val repeatRule: String = RepeatRule.NONE.name,
    val location: String? = null,
    val notes: String? = null,
)

/**
 * Privacy-preserving offline event share codec (`lichvannien://event-share#<base64url>`).
 * Enforces a strict 4 KiB payload cap and control-character sanitization on decode.
 */
object EventShareCodec {

    const val URL_PREFIX = "lichvannien://event-share#"
    const val MAX_PAYLOAD_BYTES = 4096

    @OptIn(ExperimentalEncodingApi::class)
    fun encodeToUrl(payload: EventSharePayload): String {
        val sanitized = payload.sanitized()
        val jsonBytes = StaticContentRepository.DefaultJson
            .encodeToString(sanitized)
            .encodeToByteArray()
        require(jsonBytes.size <= MAX_PAYLOAD_BYTES) {
            "Share payload exceeds $MAX_PAYLOAD_BYTES bytes"
        }
        val encoded = Base64.UrlSafe.encode(jsonBytes).trimEnd('=')
        return "$URL_PREFIX$encoded"
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun decodeFromUrl(url: String): EventSharePayload? {
        val trimmed = url.trim()
        if (!trimmed.startsWith(URL_PREFIX)) return null
        val fragment = trimmed.removePrefix(URL_PREFIX)
        if (fragment.isEmpty() || fragment.length > MAX_ENCODED_CHARS) return null

        return runCatching {
            val padded = padBase64Url(fragment)
            val bytes = Base64.UrlSafe.decode(padded)
            if (bytes.size > MAX_PAYLOAD_BYTES) return null
            val decoded = StaticContentRepository.DefaultJson
                .decodeFromString<EventSharePayload>(bytes.decodeToString())
            if (decoded.title.isBlank()) return null
            decoded.sanitized()
        }.getOrNull()
    }

    fun formatHumanSummary(payload: EventSharePayload): String {
        val clean = payload.sanitized()
        val solar = IsoDate.parseIsoOrNull(clean.dateIso)
        val solarLabel = solar?.formatDisplayVi() ?: clean.dateIso
        val lunar = solar?.let(LunarCalendar::solarToLunar)
        val lunarLabel = if (clean.isLunar && clean.lunarDay != null && clean.lunarMonth != null) {
            val leapSuffix = if (clean.lunarLeap) " (nhuận)" else ""
            "${clean.lunarDay}/${clean.lunarMonth}$leapSuffix Âm lịch"
        } else if (lunar != null) {
            "${lunar.day}/${lunar.month} Âm lịch"
        } else {
            ""
        }
        val repeatLabel = RepeatRule.fromStored(clean.repeatRule).labelVi
        val link = runCatching { encodeToUrl(clean) }.getOrNull()

        return buildString {
            append(clean.title)
            append('\n')
            append("Ngày Dương: ").append(solarLabel)
            if (lunarLabel.isNotEmpty()) {
                append('\n')
                append("Ngày Âm: ").append(lunarLabel)
            }
            if (clean.repeatRule != RepeatRule.NONE.name) {
                append('\n')
                append("Lặp lại: ").append(repeatLabel)
            }
            if (!clean.location.isNullOrBlank()) {
                append('\n')
                append("Địa điểm: ").append(clean.location)
            }
            if (!clean.notes.isNullOrBlank()) {
                append('\n')
                append("Ghi chú: ").append(clean.notes)
            }
            if (link != null) {
                appendLine()
                appendLine()
                appendLine("Mở trong Lịch Vạn Niên:")
                append(link)
            }
        }
    }

    private fun padBase64Url(input: String): String {
        val rem = input.length % 4
        return when (rem) {
            2 -> "$input=="
            3 -> "$input="
            else -> input
        }
    }

    private fun EventSharePayload.sanitized(): EventSharePayload = copy(
        title = sanitizeText(title, MAX_TITLE_LEN),
        dateIso = sanitizeText(dateIso, 16),
        repeatRule = RepeatRule.fromStored(repeatRule).name,
        location = location?.let { sanitizeText(it, MAX_LOCATION_LEN).takeIf(String::isNotEmpty) },
        notes = notes?.let { sanitizeText(it, MAX_NOTES_LEN).takeIf(String::isNotEmpty) },
    )

    private fun sanitizeText(raw: String, maxLen: Int): String {
        val cleaned = buildString(raw.length) {
            for (ch in raw) {
                if (ch == '\n' || ch == '\t' || !ch.isISOControl()) {
                    append(ch)
                }
            }
        }
        return cleaned.trim().take(maxLen)
    }

    private const val MAX_ENCODED_CHARS = 5600
    private const val MAX_TITLE_LEN = 120
    private const val MAX_LOCATION_LEN = 120
    private const val MAX_NOTES_LEN = 500
}
