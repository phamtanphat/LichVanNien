package app.lichvannien.core.lunar

import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class LunarAlmanacTest {

    private fun stubReader(): ResourceByteReader = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "holidays.json" -> """
                [
                  {"id":20,"day":1,"month":1,"isLunar":false,"isHoliday":true,"name":"Tết Dương lịch"},
                  {"id":2,"day":1,"month":1,"isLunar":true,"isHoliday":true,"name":"Mồng 1 Tết Nguyên đán"},
                  {"id":54,"day":0,"month":12,"isLunar":true,"isHoliday":false,"name":"Tất niên · Giao thừa"},
                  {"id":99,"day":1,"month":6,"isLunar":true,"isHoliday":false,"name":"Lễ mùng 1 tháng 6"}
                ]
            """.trimIndent().encodeToByteArray()

            "quotes.json" -> """
                [
                  {"id":1,"text":"App cũ bị lọc","author":"X","source":"app-cu"},
                  {"id":2,"text":"Câu 1","author":"Tác giả A","source":"wikiquote"},
                  {"id":3,"text":"Câu 2","author":"Tác giả B","source":"wikiquote"}
                ]
            """.trimIndent().encodeToByteArray()

            "nhi_thap_bat_tu.json" -> {
                val items = (0 until 28).joinToString(",") { i ->
                    """{"index":$i,"title":"Sao $i","name":"Sao $i","nickname":"N$i","verdict":"Tốt","body":"Body $i"}"""
                }
                "[$items]".encodeToByteArray()
            }

            else -> """{"data":[]}""".encodeToByteArray()
        }
    }

    @Test
    fun forDate_matchesSolarAndLunarHolidaysAndHandlesGiaoThua29DayFallback() = runTest {
        // Arrange
        val almanac = LunarAlmanac(StaticContentRepository(stubReader()))
        val newYearSolar = IsoDate(2026, 1, 1)
        val tet2026 = IsoDate(2026, 2, 17)
        val giaoThua2025 = LunarCalendar.lunarToSolarStrict(29, 12, 2025)!! // 29-day tháng Chạp thiếu

        // Act
        val newYearData = almanac.forDate(newYearSolar)
        val tetData = almanac.forDate(tet2026)
        val giaoThuaData = almanac.forDate(giaoThua2025)

        // Assert
        assertTrue(newYearData.holidays.any { it.name == "Tết Dương lịch" })
        assertTrue(tetData.holidays.any { it.name == "Mồng 1 Tết Nguyên đán" })
        assertTrue(giaoThuaData.holidays.any { it.id == 54 && it.name == "Tất niên · Giao thừa" })
    }

    @Test
    fun forDate_leapMonthDoesNotDuplicateNonLeapLunarHoliday() = runTest {
        // Arrange — 2025-07-25 is 1/6 Nhuận; 2025-06-25 is regular 1/6
        val almanac = LunarAlmanac(StaticContentRepository(stubReader()))
        val regularFirstSixth = IsoDate(2025, 6, 25)
        val leapFirstSixth = IsoDate(2025, 7, 25)

        // Act
        val regularData = almanac.forDate(regularFirstSixth)
        val leapData = almanac.forDate(leapFirstSixth)

        // Assert
        assertTrue(regularData.holidays.any { it.id == 99 })
        assertTrue(leapData.holidays.none { it.id == 99 }, "Leap month must not duplicate regular lunar holiday")
    }

    @Test
    fun forDate_rotatesQuotesAnd28MansionsDeterministicallyByJdn() = runTest {
        // Arrange
        val almanac = LunarAlmanac(StaticContentRepository(stubReader()))
        val day1 = IsoDate(2026, 12, 9)
        val day2 = day1.plusDays(1)

        // Act
        val data1 = almanac.forDate(day1)
        val data2 = almanac.forDate(day2)

        // Assert
        assertNotNull(data1.quote)
        assertNotNull(data2.quote)
        assertNotEquals("app-cu", data1.quote?.source)
        assertNotEquals(data1.quote?.id, data2.quote?.id)
        assertNotNull(data1.star28)
        assertNotNull(data2.star28)
        assertEquals((data1.star28!!.index + 1) % 28, data2.star28!!.index)
    }
}
