package app.lichvannien.data.notes

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.db.Day_note
import app.lichvannien.db.LichVanNienDb
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class DayNoteModel(
    val id: String,
    val dateKey: String,
    val date: IsoDate,
    val lunarDate: LunarDate,
    val content: String,
    val formatJson: String?,
    val updatedAt: Long,
) {
    fun previewSnippet(maxChars: Int = 140): String {
        val singleLine = content
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" · ")
        return if (singleLine.length <= maxChars) singleLine else singleLine.take(maxChars).trimEnd() + "…"
    }
}

interface DayNoteDataSource {
    suspend fun listDailyNotes(): List<DayNoteModel>
    suspend fun getNoteByDate(date: IsoDate): DayNoteModel?
    suspend fun upsertDayNote(date: IsoDate, content: String, formatJson: String? = null): DayNoteModel
    suspend fun softDeleteDayNote(date: IsoDate)
}

class DayNoteRepository(
    private val db: LichVanNienDb,
) : DayNoteDataSource {

    override suspend fun listDailyNotes(): List<DayNoteModel> =
        db.dayNoteAndTodoQueries
            .allActiveDailyNotes()
            .executeAsList()
            .mapNotNull(::toModelOrNull)

    override suspend fun getNoteByDate(date: IsoDate): DayNoteModel? =
        db.dayNoteAndTodoQueries
            .noteForDateKey(date.formatIso())
            .executeAsOneOrNull()
            ?.let(::toModelOrNull)

    @OptIn(ExperimentalTime::class)
    override suspend fun upsertDayNote(
        date: IsoDate,
        content: String,
        formatJson: String?,
    ): DayNoteModel {
        val dateKey = date.formatIso()
        val now = Clock.System.now().toEpochMilliseconds()
        val existing = db.dayNoteAndTodoQueries.noteForDateKey(dateKey).executeAsOneOrNull()
        val id = existing?.id ?: "note_${dateKey}_${Random.nextInt(1000, 9999)}"
        db.dayNoteAndTodoQueries.insertDayNote(
            id = id,
            date_key = dateKey,
            content = content,
            updated_at = now,
            deleted = 0L,
            format = formatJson,
        )
        return DayNoteModel(
            id = id,
            dateKey = dateKey,
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            content = content,
            formatJson = formatJson,
            updatedAt = now,
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun softDeleteDayNote(date: IsoDate) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.dayNoteAndTodoQueries.softDeleteDayNoteByDateKey(
            updatedAt = now,
            dateKey = date.formatIso(),
        )
    }

    private fun toModelOrNull(row: Day_note): DayNoteModel? {
        val date = IsoDate.parseIsoOrNull(row.date_key) ?: return null
        return DayNoteModel(
            id = row.id,
            dateKey = row.date_key,
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            content = row.content,
            formatJson = row.format,
            updatedAt = row.updated_at,
        )
    }
}
