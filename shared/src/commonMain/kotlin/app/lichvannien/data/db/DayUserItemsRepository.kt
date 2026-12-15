package app.lichvannien.data.db

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.db.LichVanNienDb
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

enum class UserItemKind {
    EVENT,
    TODO,
    NOTE,
}

data class UserDayItem(
    val id: String,
    val title: String,
    val kind: UserItemKind,
    val subtitle: String? = null,
)

interface DayUserItemsSource {
    suspend fun itemCountsForDates(dates: List<IsoDate>, lunarsByJdn: Map<Int, LunarDate>): Map<Int, Int>
    suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem>
}

/**
 * Queries SQLDelight v36 tables (`event`, `todo`, `day_note`) for month cell badges
 * and the selected-day panel.
 */
class DayUserItemsRepository(
    private val db: LichVanNienDb,
) : DayUserItemsSource {

    override suspend fun itemCountsForDates(
        dates: List<IsoDate>,
        lunarsByJdn: Map<Int, LunarDate>,
    ): Map<Int, Int> {
        if (dates.isEmpty()) return emptyMap()
        val first = dates.first()
        val last = dates.last()
        val fromIso = first.formatIso()
        val toIso = last.formatIso()
        val fromUtc = startOfDayUtcMillis(first)
        val toUtc = startOfDayUtcMillis(last.plusDays(1))

        val counts = mutableMapOf<Int, Int>()
        val isoToJdn = dates.associate { it.formatIso() to it.jdn }

        fun bump(jdn: Int?) {
            if (jdn != null) counts[jdn] = (counts[jdn] ?: 0) + 1
        }

        // Solar timed events
        db.eventQueries.eventsInUtcRange(fromUtc, toUtc).executeAsList().forEach { ev ->
            val key = ev.all_day_date ?: utcMillisToIsoDate(ev.start_utc)
            bump(isoToJdn[key])
        }

        // Solar all-day events (avoid double counting if already in UTC range)
        val timedIds = db.eventQueries.eventsInUtcRange(fromUtc, toUtc)
            .executeAsList()
            .mapTo(mutableSetOf()) { it.id }
        db.eventQueries.eventsForAllDayDateRange(fromIso, toIso).executeAsList().forEach { ev ->
            if (ev.id !in timedIds) {
                bump(isoToJdn[ev.all_day_date])
            }
        }

        // Lunar events matched against visible grid cells
        val lunarEvents = db.eventQueries.allActiveLunarEvents().executeAsList()
        if (lunarEvents.isNotEmpty()) {
            for (date in dates) {
                val lunar = lunarsByJdn[date.jdn] ?: continue
                val matched = lunarEvents.count { ev ->
                    ev.lunar_month?.toInt() == lunar.month &&
                        ev.lunar_day?.toInt() == lunar.day &&
                        ((ev.lunar_leap ?: 0L) == 1L) == lunar.isLeap
                }
                if (matched > 0) {
                    counts[date.jdn] = (counts[date.jdn] ?: 0) + matched
                }
            }
        }

        // Day notes
        db.dayNoteAndTodoQueries.notesForDateRange(fromIso, toIso).executeAsList().forEach { note ->
            bump(isoToJdn[note.date_key])
        }

        // Todos
        db.dayNoteAndTodoQueries.todosInRange(fromIso, toIso, fromUtc, toUtc).executeAsList().forEach { todo ->
            val key = todo.all_day_date ?: utcMillisToIsoDate(todo.due_utc)
            bump(isoToJdn[key])
        }

        return counts
    }

    override suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem> {
        val isoKey = date.formatIso()
        val fromUtc = startOfDayUtcMillis(date)
        val toUtc = startOfDayUtcMillis(date.plusDays(1))
        val items = mutableListOf<UserDayItem>()

        val seenEventIds = mutableSetOf<String>()
        db.eventQueries.eventsInUtcRange(fromUtc, toUtc).executeAsList().forEach { ev ->
            if (seenEventIds.add(ev.id)) {
                items += UserDayItem(
                    id = ev.id,
                    title = ev.title,
                    kind = UserItemKind.EVENT,
                    subtitle = ev.location?.takeIf { it.isNotBlank() },
                )
            }
        }
        db.eventQueries.eventsForAllDayDateRange(isoKey, isoKey).executeAsList().forEach { ev ->
            if (seenEventIds.add(ev.id)) {
                items += UserDayItem(
                    id = ev.id,
                    title = ev.title,
                    kind = UserItemKind.EVENT,
                    subtitle = ev.location?.takeIf { it.isNotBlank() },
                )
            }
        }
        db.eventQueries.lunarEventsForMonthDay(
            lunarMonth = lunar.month.toLong(),
            lunarDay = lunar.day.toLong(),
        ).executeAsList().forEach { ev ->
            val matchesLeap = ((ev.lunar_leap ?: 0L) == 1L) == lunar.isLeap
            if (matchesLeap && seenEventIds.add(ev.id)) {
                items += UserDayItem(
                    id = ev.id,
                    title = ev.title,
                    kind = UserItemKind.EVENT,
                    subtitle = "Sự kiện Âm lịch",
                )
            }
        }

        db.dayNoteAndTodoQueries.todosForDate(isoKey, fromUtc, toUtc).executeAsList().forEach { todo ->
            items += UserDayItem(
                id = todo.id,
                title = todo.title,
                kind = UserItemKind.TODO,
                subtitle = todo.notes?.takeIf { it.isNotBlank() },
            )
        }

        db.dayNoteAndTodoQueries.noteForDateKey(isoKey).executeAsOneOrNull()?.let { note ->
            val preview = note.content.trim().lineSequence().firstOrNull().orEmpty()
            if (preview.isNotEmpty()) {
                items += UserDayItem(
                    id = note.id,
                    title = preview,
                    kind = UserItemKind.NOTE,
                    subtitle = "Ghi chú trong ngày",
                )
            }
        }

        return items
    }

    companion object {
        private val VN_TZ: TimeZone = TimeZone.of("Asia/Ho_Chi_Minh")

        @OptIn(ExperimentalTime::class)
        fun startOfDayUtcMillis(date: IsoDate): Long =
            LocalDate(date.year, date.month, date.day)
                .atStartOfDayIn(VN_TZ)
                .toEpochMilliseconds()

        @OptIn(ExperimentalTime::class)
        private fun utcMillisToIsoDate(epochMillis: Long): String {
            val ldt = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(VN_TZ)
            val y = ldt.year.toString().padStart(4, '0')
            val m = ldt.month.number.toString().padStart(2, '0')
            val d = ldt.day.toString().padStart(2, '0')
            return "$y-$m-$d"
        }
    }
}
