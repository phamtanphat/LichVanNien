package app.lichvannien.domain.events

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.ChecklistDraftItem
import app.lichvannien.data.events.ChecklistRepository
import app.lichvannien.data.events.EventRepository
import app.lichvannien.data.events.ItemPeopleRepository
import app.lichvannien.db.LichVanNienDb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class RecurringEditServiceTest {

    private fun createInMemoryDb(): LichVanNienDb {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LichVanNienDb.Schema.create(driver)
        return LichVanNienDb(driver)
    }

    @Test
    fun saveEditThisOnlyAndThisAndFollowing_splitsSeriesAccurately() = runTest {
        val db = createInMemoryDb()
        val checklistRepo = ChecklistRepository(db)
        val peopleRepo = ItemPeopleRepository(db)
        val service = RecurringEditService(db, checklistRepo, peopleRepo)
        val eventRepo = EventRepository(db)

        val originalId = service.saveNewEvent(
            EventDraft(
                title = "Họp gia đình",
                date = IsoDate(2026, 12, 1),
                repeatRule = RepeatRule.WEEKLY,
                repeatDaysMask = 1 shl (IsoDate(2026, 12, 1).dayOfWeek - 1),
                checklistItems = listOf(ChecklistDraftItem("Chuẩn bị trà", offsetDays = 1)),
            ),
        )

        // Toggle checklist done_for and verify toggle works via checklistItemById
        val items = checklistRepo.listForEvent(originalId)
        assertEquals(1, items.size)
        checklistRepo.toggleDone(items.first().id, "2026-12-08")
        assertTrue(checklistRepo.listForEvent(originalId).first().isDoneForOccurrence("2026-12-08"))

        // Edit THIS_ONLY on 2026-12-08
        val detachedId = service.saveEditedEvent(
            existingEventId = originalId,
            occurrenceDate = IsoDate(2026, 12, 8),
            updated = EventDraft(
                title = "Họp gia đình (đổi giờ)",
                date = IsoDate(2026, 12, 8),
                repeatRule = RepeatRule.WEEKLY,
            ),
            scope = SeriesEditScope.THIS_ONLY,
        )
        assertNotEquals(originalId, detachedId)
        val parentRow = db.eventQueries.eventById(originalId).executeAsOneOrNull()
        assertNotNull(parentRow)
        assertTrue(parentRow.excluded_occurrences?.contains("2026-12-08") == true)
        assertEquals(1, checklistRepo.listForEvent(detachedId).size)

        // Edit THIS_AND_FOLLOWING from 2026-12-15
        val splitId = service.saveEditedEvent(
            existingEventId = originalId,
            occurrenceDate = IsoDate(2026, 12, 15),
            updated = EventDraft(
                title = "Họp gia đình mới",
                date = IsoDate(2026, 12, 15),
                repeatRule = RepeatRule.WEEKLY,
            ),
            scope = SeriesEditScope.THIS_AND_FOLLOWING,
        )
        assertNotEquals(originalId, splitId)
        val truncatedParent = db.eventQueries.eventById(originalId).executeAsOneOrNull()
        assertNotNull(truncatedParent?.repeat_until_days)
        assertEquals(13L, truncatedParent?.repeat_until_days)

        val upcoming = eventRepo.listUpcomingEvents(today = IsoDate(2026, 12, 1), horizonDays = 30)
        assertTrue(upcoming.any { it.id == detachedId })
        assertTrue(upcoming.any { it.id == splitId })
    }
}
