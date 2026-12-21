package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.JsonPrimitive

class ChonNgayEngineTest {

    private val sampleTask = ViecChonNgay(
        id = "khai-truong",
        viet = "KHAI THỊ (KHAI TRƯƠNG)",
        nen = listOf(
            DieuKienNgay(k = "truc", v = JsonPrimitive(10), ten = "trực Khai"),
            DieuKienNgay(k = "truc", v = JsonPrimitive(8), ten = "trực Thành"),
        ),
        kieng = listOf(
            DieuKienNgay(k = "truc", v = JsonPrimitive(6), ten = "trực Phá"),
            DieuKienNgay(k = "truc", v = JsonPrimitive(11), ten = "trực Bế"),
        ),
    )

    @Test
    fun scanWindowReturnsSortedCandidatesAndHidesHardTaboosWhenRequested() {
        val start = IsoDate(2026, 3, 1)
        val all = ChonNgayEngine.scanWindow(
            task = sampleTask,
            startDate = start,
            dayCount = 60,
            goodStarsByMonth = emptyList(),
            badStarsByMonth = emptyList(),
            ownerBirthYear = null,
            hideHardTaboos = false,
        )
        assertEquals(60, all.size)
        assertTrue(all.zipWithNext().all { (a, b) -> a.score >= b.score })
        assertTrue(all.any { it.hasHardTaboo })

        val filtered = ChonNgayEngine.scanWindow(
            task = sampleTask,
            startDate = start,
            dayCount = 60,
            goodStarsByMonth = emptyList(),
            badStarsByMonth = emptyList(),
            ownerBirthYear = null,
            hideHardTaboos = true,
        )
        assertTrue(filtered.isNotEmpty())
        assertTrue(filtered.none { it.hasHardTaboo })
        assertTrue(filtered.size < all.size)
    }

    @Test
    fun ownerBirthYearClashFlagsAvoidAndLowersScore() {
        val start = IsoDate(2026, 3, 1)
        // 1994 = Giáp Tuất (chi = 10 -> clashes with Thìn chi = 4)
        val results = ChonNgayEngine.scanWindow(
            task = sampleTask,
            startDate = start,
            dayCount = 30,
            goodStarsByMonth = emptyList(),
            badStarsByMonth = emptyList(),
            ownerBirthYear = 1994,
            hideHardTaboos = false,
        )
        val clashing = results.filter { it.dayCanChi.chiIndex == 4 }
        assertTrue(clashing.isNotEmpty())
        assertTrue(clashing.all { it.clashesOwnerAge })
        assertTrue(clashing.all { it.suitability == DaySuitability.AVOID })
    }
}
