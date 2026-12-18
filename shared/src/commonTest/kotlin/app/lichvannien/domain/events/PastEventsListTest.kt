package app.lichvannien.domain.events

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PastEventsListTest {

    @Test
    fun project_sortsReverseChronologicallyAndCollapsesDailySeries() {
        val today = IsoDate(2026, 12, 9)
        val records = listOf(
            PastEventRecord(
                id = "ev-daily",
                title = "Thiền sáng",
                location = null,
                notes = null,
                anchorDate = IsoDate(2026, 11, 1),
                isLunar = false,
                lunarDay = null,
                lunarMonth = null,
                lunarLeap = false,
                repeatRule = RepeatRule.DAILY,
                repeatDaysMask = null,
                repeatUntilDays = null,
                excludedOccurrences = emptySet(),
                categoryId = "ca-nhan",
            ),
            PastEventRecord(
                id = "ev-single",
                title = "Họp lớp cũ",
                location = null,
                notes = null,
                anchorDate = IsoDate(2026, 10, 15),
                isLunar = false,
                lunarDay = null,
                lunarMonth = null,
                lunarLeap = false,
                repeatRule = RepeatRule.NONE,
                repeatDaysMask = null,
                repeatUntilDays = null,
                excludedOccurrences = emptySet(),
                categoryId = "gia-dinh",
            ),
        )

        val projected = PastEventsList.project(records, today, windowMonths = 24)
        // Daily series collapsed to 1 latest past occurrence (2026-12-08) + 1 single event
        assertEquals(2, projected.size)
        assertEquals("ev-daily", projected[0].eventId)
        assertEquals(IsoDate(2026, 12, 8), projected[0].occurrenceDate)
        assertEquals("ev-single", projected[1].eventId)

        val groups = PastEventsList.groupByYearMonth(projected)
        assertEquals(2, groups.size)
        assertEquals("Tháng 12/2026", groups[0].headerVi)
        assertTrue(groups[1].headerVi == "Tháng 10/2026")
    }
}
