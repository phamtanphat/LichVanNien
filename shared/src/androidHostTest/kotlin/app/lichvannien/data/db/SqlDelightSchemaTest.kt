package app.lichvannien.data.db

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.db.LichVanNienDb
import kotlinx.coroutines.test.runTest
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

class SqlDelightSchemaTest {

    private fun createInMemoryDriver(): JdbcSqliteDriver {
        val props = Properties().apply { put("foreign_keys", "true") }
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, props)
        LichVanNienDb.Schema.create(driver)
        return driver
    }

    private fun queryNames(driver: JdbcSqliteDriver, type: String): List<String> =
        driver.executeQuery(
            identifier = null,
            sql = "SELECT name FROM sqlite_master WHERE type = '$type' AND name NOT LIKE 'sqlite_%' ORDER BY name",
            mapper = { cursor ->
                val list = mutableListOf<String>()
                while (cursor.next().value) {
                    cursor.getString(0)?.let(list::add)
                }
                QueryResult.Value(list)
            },
            parameters = 0,
        ).value

    @Test
    fun schemaCreatesExact27Tables1ViewAnd11Indexes() {
        // Arrange & Act
        val driver = createInMemoryDriver()
        val tables = queryNames(driver, "table")
        val views = queryNames(driver, "view")
        val indexes = queryNames(driver, "index")

        // Assert
        assertEquals(27, tables.size, "Expected 27 tables, found: $tables")
        assertEquals(listOf("event_meta_full"), views)
        assertEquals(11, indexes.size, "Expected 11 indexes, found: $indexes")
        driver.close()
    }

    @Test
    fun foreignKeysAreEnforcedOnImportedOccurrence() {
        // Arrange
        val driver = createInMemoryDriver()
        val db = LichVanNienDb(driver)

        // Act & Assert
        assertFails {
            db.calendarImportQueries.insertImportedOccurrence(
                source_id = "missing-source",
                uid = "uid-1",
                recurrence_id = "",
                title = "Orphan Event",
                location = null,
                notes = null,
                start_utc = 1_700_000_000_000L,
                end_utc = 1_700_003_600_000L,
                is_all_day = 0L,
                reminder_minutes = null,
                start_civil_date = null,
                end_civil_date = null,
                alarm_json = null,
            )
        }
        driver.close()
    }

    @Test
    fun repositoryAggregatesSolarEventLunarEventTodoAndDayNote() = runTest {
        // Arrange
        val driver = createInMemoryDriver()
        val db = LichVanNienDb(driver)
        val repo = DayUserItemsRepository(db)
        val date = IsoDate(2026, 12, 9) // 1/11 Bính Ngọ
        val lunar = LunarCalendar.solarToLunar(date)
        val startUtc = DayUserItemsRepository.startOfDayUtcMillis(date) + 3_600_000L

        db.eventQueries.insertEvent(
            id = "ev-solar",
            title = "Họp nhóm",
            location = "Phòng A",
            notes = null,
            is_all_day = 0L,
            start_utc = startUtc,
            end_utc = startUtc + 3_600_000L,
            is_lunar = 0L,
            lunar_day = null,
            lunar_month = null,
            lunar_leap = null,
            repeat_rule = "NONE",
            reminder_min = 15L,
            category_id = null,
            system_event_id = null,
            updated_at = startUtc,
            deleted = 0L,
            member_id = null,
            all_day_date = null,
            repeat_days = null,
            repeat_until_days = null,
            excluded_occurrences = null,
            series_id = null,
            original_occurrence = null,
        )
        db.eventQueries.insertEvent(
            id = "ev-lunar",
            title = "Cúng Mùng 1",
            location = null,
            notes = null,
            is_all_day = 1L,
            start_utc = startUtc,
            end_utc = null,
            is_lunar = 1L,
            lunar_day = lunar.day.toLong(),
            lunar_month = lunar.month.toLong(),
            lunar_leap = if (lunar.isLeap) 1L else 0L,
            repeat_rule = "YEARLY",
            reminder_min = null,
            category_id = null,
            system_event_id = null,
            updated_at = startUtc,
            deleted = 0L,
            member_id = null,
            all_day_date = null,
            repeat_days = null,
            repeat_until_days = null,
            excluded_occurrences = null,
            series_id = null,
            original_occurrence = null,
        )
        db.dayNoteAndTodoQueries.insertDayNote(
            id = "note-1",
            date_key = date.formatIso(),
            content = "Ghi chú đầu tháng 11 Âm",
            updated_at = startUtc,
            deleted = 0L,
            format = null,
        )
        db.dayNoteAndTodoQueries.insertTodo(
            id = "todo-1",
            title = "Mua hoa tươi",
            notes = null,
            is_all_day = 1L,
            due_utc = startUtc,
            all_day_date = date.formatIso(),
            is_lunar = 0L,
            lunar_day = null,
            lunar_month = null,
            lunar_leap = 0L,
            repeat_rule = "NONE",
            repeat_days = null,
            repeat_until_days = null,
            reminder_min = null,
            category_id = null,
            done_for = null,
            updated_at = startUtc,
            deleted = 0L,
            excluded_occurrences = null,
        )

        // Act
        val counts = repo.itemCountsForDates(listOf(date), mapOf(date.jdn to lunar))
        val items = repo.itemsForDate(date, lunar)

        // Assert
        assertEquals(4, counts[date.jdn])
        assertEquals(4, items.size)
        assertTrue(items.any { it.kind == UserItemKind.EVENT && it.title == "Họp nhóm" })
        assertTrue(items.any { it.kind == UserItemKind.EVENT && it.title == "Cúng Mùng 1" })
        assertTrue(items.any { it.kind == UserItemKind.TODO && it.title == "Mua hoa tươi" })
        assertTrue(items.any { it.kind == UserItemKind.NOTE && it.title == "Ghi chú đầu tháng 11 Âm" })
        driver.close()
    }
}
