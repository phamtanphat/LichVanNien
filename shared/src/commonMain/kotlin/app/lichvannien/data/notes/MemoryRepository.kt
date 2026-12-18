package app.lichvannien.data.notes

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.db.Day_note
import app.lichvannien.db.LichVanNienDb
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class MemoryTag(val code: String, val labelVi: String) {
    KY_UC("ky-uc", "Ký ức"),
    GIAC_MO("giac-mo", "Giấc mơ"),
    BIET_ON("biet-on", "Biết ơn"),
    Y_TUONG("y-tuong", "Ý tưởng"),
    ;

    companion object {
        fun fromCode(code: String?): MemoryTag =
            entries.firstOrNull { it.code == code } ?: KY_UC
    }
}

data class MemoryEntry(
    val id: String,
    val dateKey: String,
    val date: IsoDate,
    val lunarDate: LunarDate,
    val tag: MemoryTag,
    val content: String,
    val updatedAt: Long,
)

interface MemoryDataSource {
    suspend fun listMemories(): List<MemoryEntry>
    suspend fun getMemoryById(id: String): MemoryEntry?
    suspend fun saveMemory(
        id: String? = null,
        date: IsoDate,
        tag: MemoryTag,
        content: String,
    ): MemoryEntry

    suspend fun deleteMemory(id: String)
}

class MemoryRepository(
    private val db: LichVanNienDb,
) : MemoryDataSource {

    override suspend fun listMemories(): List<MemoryEntry> =
        db.dayNoteAndTodoQueries
            .allActiveMemories()
            .executeAsList()
            .map(::toEntry)

    override suspend fun getMemoryById(id: String): MemoryEntry? =
        db.dayNoteAndTodoQueries
            .memoryById(id)
            .executeAsOneOrNull()
            ?.let(::toEntry)

    @OptIn(ExperimentalTime::class)
    override suspend fun saveMemory(
        id: String?,
        date: IsoDate,
        tag: MemoryTag,
        content: String,
    ): MemoryEntry {
        val now = Clock.System.now().toEpochMilliseconds()
        val resolvedId = id?.takeIf { it.isNotBlank() } ?: "mem_${now}_${Random.nextInt(1000, 9999)}"
        val dateKey = "$KEY_PREFIX${date.formatIso()}:${tag.code}:$resolvedId"
        db.dayNoteAndTodoQueries.insertDayNote(
            id = resolvedId,
            date_key = dateKey,
            content = content.trim(),
            updated_at = now,
            deleted = 0L,
            format = null,
        )
        return MemoryEntry(
            id = resolvedId,
            dateKey = dateKey,
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            tag = tag,
            content = content.trim(),
            updatedAt = now,
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun deleteMemory(id: String) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.dayNoteAndTodoQueries.softDeleteDayNoteById(updatedAt = now, id = id)
    }

    private fun toEntry(row: Day_note): MemoryEntry {
        val parts = row.date_key.removePrefix(KEY_PREFIX).split(':')
        val date = parts.getOrNull(0)?.let(IsoDate::parseIsoOrNull) ?: IsoDate.todayInVietnam()
        val tag = MemoryTag.fromCode(parts.getOrNull(1))
        return MemoryEntry(
            id = row.id,
            dateKey = row.date_key,
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            tag = tag,
            content = row.content,
            updatedAt = row.updated_at,
        )
    }

    companion object {
        const val KEY_PREFIX = "memory:"
    }
}
