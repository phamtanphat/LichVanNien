package app.lichvannien.data.events

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.db.LichVanNienDb
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class TodoAndEventRepoTest {

    private fun createInMemoryDb(): Pair<JdbcSqliteDriver, LichVanNienDb> {
        val props = Properties().apply { put("foreign_keys", "true") }
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, props)
        LichVanNienDb.Schema.create(driver)
        return driver to LichVanNienDb(driver)
    }

    @Test
    fun todoCrudAndCompletionToggle_persistCleanly() = runTest {
        val (driver, db) = createInMemoryDb()
        try {
            val repo = TodoRepository(db)
            val today = IsoDate(2026, 12, 9)

            val created = repo.addQuickTodo("Mua hoa cúc Mùng 1", today, reminderMinutesBefore = 30)
            assertFalse(created.isDone)

            val listAfterAdd = repo.listTodos(today)
            assertEquals(1, listAfterAdd.size)
            assertEquals("Mua hoa cúc Mùng 1", listAfterAdd.first().title)

            repo.toggleTodoDone(created.id, today)
            assertTrue(repo.listTodos(today).first().isDone)

            repo.toggleTodoDone(created.id, today)
            assertFalse(repo.listTodos(today).first().isDone)

            repo.deleteTodo(created.id)
            assertTrue(repo.listTodos(today).isEmpty())
        } finally {
            driver.close()
        }
    }

    @Test
    fun eventCategoriesSeedAndUpcomingSolarLunarProjectionWithCountdownPin() = runTest {
        val (driver, db) = createInMemoryDb()
        try {
            val categoryRepo = EventCategoryRepository(db)
            val eventRepo = EventRepository(db)
            val today = IsoDate(2026, 12, 9)

            val categories = categoryRepo.listCategories()
            assertEquals(EventCategoryRepository.DEFAULT_CATEGORIES.size, categories.size)

            eventRepo.insertQuickEvent(
                id = "ev-gio",
                title = "Giỗ Ông Nội",
                date = IsoDate(2026, 12, 23), // 15/11 Âm
                isLunar = true,
                repeatRule = "LUNAR_YEARLY",
                categoryId = "ngay-gio",
                pinCountdown = true,
            )
            eventRepo.insertQuickEvent(
                id = "ev-hop",
                title = "Tổng kết cuối năm",
                date = IsoDate(2026, 12, 15),
                isLunar = false,
                repeatRule = "NONE",
                categoryId = "cong-viec",
                pinCountdown = false,
            )

            val upcoming = eventRepo.listUpcomingEvents(today)
            assertEquals(2, upcoming.size)
            // Ordered chronologically: 15/12 then 23/12
            assertEquals("ev-hop", upcoming[0].id)
            assertEquals(6, upcoming[0].daysRemaining)
            assertFalse(upcoming[0].isCountdownPinned)

            assertEquals("ev-gio", upcoming[1].id)
            assertEquals(14, upcoming[1].daysRemaining)
            assertTrue(upcoming[1].isLunar)
            assertTrue(upcoming[1].isCountdownPinned)

            // Toggle countdown pin off for ev-gio
            val stillPinned = eventRepo.toggleCountdownPin("ev-gio")
            assertFalse(stillPinned)
            assertFalse(eventRepo.listUpcomingEvents(today)[1].isCountdownPinned)
        } finally {
            driver.close()
        }
    }
}
