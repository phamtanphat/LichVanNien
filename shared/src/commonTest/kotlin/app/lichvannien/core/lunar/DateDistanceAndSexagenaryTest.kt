package app.lichvannien.core.lunar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DateDistanceAndSexagenaryTest {

    @Test
    fun dateDistanceBetween_supportsExclusiveAndInclusiveEndDate() {
        val start = IsoDate(2026, 1, 1)
        val end = IsoDate(2026, 1, 10)

        val exclusive = DateDistance.between(start, end, includeEndDate = false)
        assertEquals(9, exclusive.totalDays)
        assertEquals(1, exclusive.weeks)
        assertEquals(2, exclusive.remainderDays)

        val inclusive = DateDistance.between(start, end, includeEndDate = true)
        assertEquals(10, inclusive.totalDays)
        assertEquals(1, inclusive.weeks)
        assertEquals(3, inclusive.remainderDays)
    }

    @Test
    fun dateDistanceAddDays_computesMemorial49And100AndGuardsRange() {
        val base = IsoDate(2026, 2, 17) // Tết 2026
        val plus49 = DateDistance.addDays(base, 49)
        assertEquals(IsoDate(2026, 4, 7), plus49.target)
        assertNotNull(plus49.targetLunar)

        val plus100 = DateDistance.addDays(base, 100)
        assertEquals(IsoDate(2026, 5, 28), plus100.target)

        val overflow = DateDistance.addDays(IsoDate.MAX_DATE, 10)
        assertNull(overflow.target)
    }

    @Test
    fun sexagenaryYears_findsAll60YearCycleMatchesAndRejectsInvalidParity() {
        // Invalid parity: Giáp (0, even) + Sửu (1, odd)
        assertNull(SexagenaryYears.yearsForCanChi(0, 1))

        // Bính Ngọ: 2026 -> 1906, 1966, 2026, 2086, 2146
        val binhNgo = SexagenaryYears.forYear(2026)
        assertEquals("Bính Ngọ", binhNgo.canChi.label)
        assertEquals("Thiên Hà Thủy", binhNgo.napAm.nameVi)
        assertEquals(listOf(1906, 1966, 2026, 2086, 2146), binhNgo.years)
        assertTrue(SexagenaryYears.allValidPairs().size == 60)
    }
}
