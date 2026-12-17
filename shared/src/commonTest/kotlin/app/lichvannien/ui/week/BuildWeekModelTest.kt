package app.lichvannien.ui.week

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private class StubWeekItemsSource : DayUserItemsSource {
    override suspend fun itemCountsForDates(dates: List<IsoDate>, lunarsByJdn: Map<Int, LunarDate>): Map<Int, Int> =
        dates.firstOrNull()?.let { mapOf(it.jdn to 2) }.orEmpty()

    override suspend fun itemsForDate(date: IsoDate, lunar: LunarDate): List<UserDayItem> = emptyList()
}

class BuildWeekModelTest {

    private val reader = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "holidays.json" -> """[{"id":1,"day":1,"month":1,"isLunar":false,"isHoliday":true,"name":"Tết Dương lịch"}]""".encodeToByteArray()
            else -> "[]".encodeToByteArray()
        }
    }

    @Test
    fun build_alignsMondayFirstAndMarks2199OverflowDaysDisabled() = runTest {
        val staticRepo = StaticContentRepository(reader)
        val itemsSource = StubWeekItemsSource()

        // First week of 1900 starts on Monday 1900-01-01
        val firstWeek = BuildWeekModel.build(0, staticRepo, itemsSource)
        assertEquals(7, firstWeek.days.size)
        assertEquals(IsoDate(1900, 1, 1), firstWeek.days.first().date)
        assertEquals(1, firstWeek.days.first().date.dayOfWeek)
        assertTrue(firstWeek.days.all { it.isInSupportedRange })
        assertTrue(firstWeek.days.first().holidayNames.contains("Tết Dương lịch"))
        assertEquals(2, firstWeek.days.first().userItemCount)

        // Last week of 2199: 2199-12-31 is Tuesday -> Wed..Sun are out of supported range
        val lastWeekIdx = BuildWeekModel.TOTAL_WEEKS - 1
        val lastWeek = BuildWeekModel.build(lastWeekIdx, staticRepo, itemsSource)
        assertEquals(7, lastWeek.days.size)
        assertTrue(lastWeek.days[0].isInSupportedRange) // Mon 2199-12-30
        assertTrue(lastWeek.days[1].isInSupportedRange) // Tue 2199-12-31
        assertFalse(lastWeek.days[2].isInSupportedRange)
        assertFalse(lastWeek.days[6].isInSupportedRange)
    }
}
