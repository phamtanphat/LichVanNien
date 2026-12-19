package app.lichvannien.data.calendar

import app.lichvannien.db.Calendar_source
import app.lichvannien.db.Imported_occurrence
import app.lichvannien.db.LichVanNienDb
import app.lichvannien.domain.ics.IanaTimezoneTable
import app.lichvannien.domain.ics.ParsedIcsEvent
import app.lichvannien.domain.search.VietnameseTextNormalizer
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class CalendarSourceModel(
    val id: String,
    val url: String,
    val name: String,
    val floatingZone: String,
    val enabled: Boolean,
    val revision: Long,
    val lastRefresh: Long?,
)

data class ImportedOccurrenceModel(
    val sourceId: String,
    val uid: String,
    val recurrenceId: String,
    val title: String,
    val location: String?,
    val notes: String?,
    val startUtc: Long,
    val endUtc: Long,
    val isAllDay: Boolean,
    val reminderMinutes: Int?,
    val startCivilDate: String?,
    val endCivilDate: String?,
)

interface CalendarSourceDataSource {
    suspend fun listSources(): List<CalendarSourceModel>
    suspend fun saveSourceWithOccurrences(
        sourceId: String? = null,
        url: String,
        name: String,
        rawContent: String?,
        events: List<ParsedIcsEvent>,
    ): CalendarSourceModel

    suspend fun setSourceEnabled(sourceId: String, enabled: Boolean)
    suspend fun deleteSource(sourceId: String)
    suspend fun listEnabledOccurrences(): List<ImportedOccurrenceModel>
    suspend fun listOccurrencesBySource(sourceId: String): List<ImportedOccurrenceModel>
    suspend fun queryImportedOccurrences(
        sourceId: String? = null,
        query: String = "",
    ): List<ImportedOccurrenceModel> {
        val base = if (sourceId.isNullOrBlank()) {
            listEnabledOccurrences()
        } else {
            listOccurrencesBySource(sourceId)
        }
        val tokens = VietnameseTextNormalizer.tokenize(query)
        return if (tokens.isEmpty()) {
            base
        } else {
            base.filter { occ ->
                val haystack = "${occ.title} ${occ.location.orEmpty()} ${occ.notes.orEmpty()} ${occ.startCivilDate.orEmpty()}"
                VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
            }
        }
    }
}

class CalendarSourceRepository(
    private val db: LichVanNienDb,
) : CalendarSourceDataSource {

    override suspend fun listSources(): List<CalendarSourceModel> =
        db.calendarImportQueries
            .allActiveCalendarSources()
            .executeAsList()
            .map(::toSourceModel)

    @OptIn(ExperimentalTime::class)
    override suspend fun saveSourceWithOccurrences(
        sourceId: String?,
        url: String,
        name: String,
        rawContent: String?,
        events: List<ParsedIcsEvent>,
    ): CalendarSourceModel {
        val now = Clock.System.now().toEpochMilliseconds()
        val resolvedId = sourceId?.takeIf { it.isNotBlank() } ?: "src_${now}_${Random.nextInt(1000, 9999)}"
        val existing = db.calendarImportQueries.calendarSourceById(resolvedId).executeAsOneOrNull()
        val nextRev = (existing?.revision ?: 0L) + 1L

        db.transaction {
            db.calendarImportQueries.insertCalendarSource(
                id = resolvedId,
                url = url.trim(),
                name = name.trim().ifEmpty { "Lịch đã nhập" },
                floating_zone = IanaTimezoneTable.DEFAULT_ZONE_ID,
                enabled = 1L,
                revision = nextRev,
                raw_content = rawContent,
                last_refresh = now,
                deleted = 0L,
            )
            db.calendarImportQueries.deleteOccurrencesBySource(resolvedId)
            events.forEach { ev ->
                db.calendarImportQueries.insertImportedOccurrence(
                    source_id = resolvedId,
                    uid = ev.uid,
                    recurrence_id = ev.recurrenceId,
                    title = ev.title,
                    location = ev.location,
                    notes = ev.notes,
                    start_utc = ev.startUtcMillis,
                    end_utc = ev.endUtcMillis,
                    is_all_day = if (ev.isAllDay) 1L else 0L,
                    reminder_minutes = ev.reminderMinutesBefore?.toLong(),
                    start_civil_date = ev.startDate.formatIso(),
                    end_civil_date = ev.endDate.formatIso(),
                    alarm_json = null,
                )
            }
        }

        return CalendarSourceModel(
            id = resolvedId,
            url = url.trim(),
            name = name.trim().ifEmpty { "Lịch đã nhập" },
            floatingZone = IanaTimezoneTable.DEFAULT_ZONE_ID,
            enabled = true,
            revision = nextRev,
            lastRefresh = now,
        )
    }

    override suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) {
        db.calendarImportQueries.updateCalendarSourceEnabled(
            enabled = if (enabled) 1L else 0L,
            id = sourceId,
        )
    }

    override suspend fun deleteSource(sourceId: String) {
        db.transaction {
            db.calendarImportQueries.deleteOccurrencesBySource(sourceId)
            db.calendarImportQueries.softDeleteCalendarSource(sourceId)
        }
    }

    override suspend fun listEnabledOccurrences(): List<ImportedOccurrenceModel> =
        db.calendarImportQueries
            .allEnabledImportedOccurrences()
            .executeAsList()
            .map(::toOccurrenceModel)

    override suspend fun listOccurrencesBySource(sourceId: String): List<ImportedOccurrenceModel> =
        db.calendarImportQueries
            .importedOccurrencesBySource(sourceId)
            .executeAsList()
            .map(::toOccurrenceModel)

    private fun toSourceModel(row: Calendar_source): CalendarSourceModel = CalendarSourceModel(
        id = row.id,
        url = row.url,
        name = row.name,
        floatingZone = row.floating_zone,
        enabled = row.enabled != 0L,
        revision = row.revision,
        lastRefresh = row.last_refresh,
    )

    private fun toOccurrenceModel(row: Imported_occurrence): ImportedOccurrenceModel = ImportedOccurrenceModel(
        sourceId = row.source_id,
        uid = row.uid,
        recurrenceId = row.recurrence_id,
        title = sanitizePlainText(row.title).ifBlank { "Sự kiện lịch ngoài" },
        location = row.location?.let(::sanitizePlainText)?.takeIf { it.isNotBlank() },
        notes = row.notes?.let(::sanitizePlainText)?.takeIf { it.isNotBlank() },
        startUtc = row.start_utc,
        endUtc = row.end_utc,
        isAllDay = row.is_all_day != 0L,
        reminderMinutes = row.reminder_minutes?.toInt(),
        startCivilDate = row.start_civil_date,
        endCivilDate = row.end_civil_date,
    )

    companion object {
        private val HTML_TAG_REGEX = Regex("<[^>]*>")

        fun sanitizePlainText(raw: String): String =
            raw.replace("<br>", "\n", ignoreCase = true)
                .replace("<br/>", "\n", ignoreCase = true)
                .replace("<br />", "\n", ignoreCase = true)
                .replace(HTML_TAG_REGEX, "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim()
    }
}
