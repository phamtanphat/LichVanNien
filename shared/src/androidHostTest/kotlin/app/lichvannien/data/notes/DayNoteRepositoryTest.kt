package app.lichvannien.data.notes

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.db.LichVanNienDb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class DayNoteRepositoryTest {

    private fun createDb(): LichVanNienDb {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LichVanNienDb.Schema.create(driver)
        return LichVanNienDb(driver)
    }

    @Test
    fun dailyNotesCrudAndPartitioning_ignoresMemoryKeys() = runTest {
        val db = createDb()
        val repo = DayNoteRepository(db)

        // Insert a memory:* row directly — must NOT leak into daily notes list
        db.dayNoteAndTodoQueries.insertDayNote(
            id = "mem-1",
            date_key = "memory:2026-12-09:abc",
            content = "Một ký ức nhanh",
            updated_at = 1_800_000_000_000L,
            deleted = 0L,
            format = null,
        )

        val date = IsoDate(2026, 12, 9)
        repo.upsertDayNote(date, "Họp cuối năm và chuẩn bị quà Tết")

        val list = repo.listDailyNotes()
        assertEquals(1, list.size)
        assertEquals("2026-12-09", list.first().dateKey)
        assertNotNull(repo.getNoteByDate(date))

        repo.softDeleteDayNote(date)
        assertNull(repo.getNoteByDate(date))
        assertEquals(0, repo.listDailyNotes().size)
    }
}
