package app.lichvannien.domain.search

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DateQueryParserTest {

    private val refDate = IsoDate(2026, 4, 15)

    @Test
    fun parsesMidAutumnLunarSlashExpression() {
        val match = DateQueryParser.parse("15/8 âm", refDate)
        assertNotNull(match)
        assertTrue(match.isLunarQuery)
        assertEquals(15, match.lunarDate.day)
        assertEquals(8, match.lunarDate.month)
        assertEquals(2026, match.lunarDate.year)
        assertEquals(IsoDate(2026, 9, 25), match.solarDate)
    }

    @Test
    fun parsesUnaccentedRamThang7() {
        val match = DateQueryParser.parse("ram thang 7", refDate)
        assertNotNull(match)
        assertTrue(match.isLunarQuery)
        assertEquals(15, match.lunarDate.day)
        assertEquals(7, match.lunarDate.month)
        assertEquals(2026, match.lunarDate.year)
    }

    @Test
    fun parsesLeapYearSolarDateAndRejectsNonLeapFeb29() {
        val valid = DateQueryParser.parse("29/02/2024", refDate)
        assertNotNull(valid)
        assertEquals(IsoDate(2024, 2, 29), valid.solarDate)

        val invalid = DateQueryParser.parse("29/02/2025", refDate)
        assertNull(invalid)
    }

    @Test
    fun parsesLeapMonthLunarExpressionAndTetYear() {
        val leapMatch = DateQueryParser.parse("mùng 1 tháng 6 nhuận 2025", refDate)
        assertNotNull(leapMatch)
        assertTrue(leapMatch.lunarDate.isLeap)
        assertEquals(1, leapMatch.lunarDate.day)
        assertEquals(6, leapMatch.lunarDate.month)
        assertEquals(2025, leapMatch.lunarDate.year)

        val tet2027 = DateQueryParser.parse("tết 2027", refDate)
        assertNotNull(tet2027)
        assertEquals(1, tet2027.lunarDate.day)
        assertEquals(1, tet2027.lunarDate.month)
        assertEquals(2027, tet2027.lunarDate.year)
        assertEquals(IsoDate(2027, 2, 6), tet2027.solarDate)
    }

    @Test
    fun normalizerFoldsDiacriticsAndSanitizesSqlWildcards() {
        assertEquals("gio hoang dao", VietnameseTextNormalizer.normalize("Giờ Hoàng Đạo!"))
        assertEquals("100\\%\\_test", VietnameseTextNormalizer.sanitizeSqlWildcards("100%_test"))
        val range = VietnameseTextNormalizer.findHighlightRange("Tết Trung Thu", "trung thu")
        assertEquals(4..12, range)
    }
}
