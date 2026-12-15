package app.lichvannien.core.lunar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NextGoodHourTest {

    @Test
    fun activeChiIndex_mapsMidnightBoundariesCorrectly() {
        assertEquals(11, GioChap.activeChiIndex(22)) // Hợi (21-23)
        assertEquals(0, GioChap.activeChiIndex(23)) // Tý Đầu (23-00)
        assertEquals(0, GioChap.activeChiIndex(0)) // Tý Cuối (00-01)
        assertEquals(1, GioChap.activeChiIndex(1)) // Sửu (01-03)
    }

    @Test
    fun evaluateCountdown_handles2230And2315CrossMidnightAnd0001() {
        val date = IsoDate(2026, 12, 9)
        val at2230 = GioChap.evaluateCountdown(date, 22, 30)
        assertEquals(11, at2230.activeSlot.slot.chiIndex)
        assertTrue(at2230.minutesUntilNextGood >= 0)

        val at2315 = GioChap.evaluateCountdown(date, 23, 15)
        assertEquals(0, at2315.activeSlot.slot.chiIndex)
        assertTrue(at2315.isCurrentlyGood || at2315.crossesMidnight)
        assertTrue(at2315.minutesUntilNextGood >= 0)

        val at0001 = GioChap.evaluateCountdown(date, 0, 1)
        assertEquals(0, at0001.activeSlot.slot.chiIndex)
        assertTrue(at0001.minutesUntilNextGood >= 0)

        val note = GioChap.tyBoundaryNote(date)
        assertTrue(note.todayTyCanChi.endsWith("Tý"))
        assertTrue(note.nextDayTyCanChi.endsWith("Tý"))
        assertTrue(note.explanationVi.contains("23:00"))
    }
}
