package app.lichvannien.core.fengshui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LamNhaEngineTest {

    @Test
    fun hoangOcDecadesAndUnitsMatchClassicalTable() {
        assertEquals(HoangOcPalace.UNDER_TEN, LamNhaEngine.checkHoangOc(9))
        assertEquals(HoangOcPalace.NHAT_CAT, LamNhaEngine.checkHoangOc(10))
        assertEquals(HoangOcPalace.NHI_NGHI, LamNhaEngine.checkHoangOc(20))
        assertEquals(HoangOcPalace.TAM_DIA_SAT, LamNhaEngine.checkHoangOc(30))
        assertEquals(HoangOcPalace.TU_TAN_TAI, LamNhaEngine.checkHoangOc(40))
        assertEquals(HoangOcPalace.NGU_THO_TU, LamNhaEngine.checkHoangOc(50))
        assertEquals(HoangOcPalace.LUC_HOANG_OC, LamNhaEngine.checkHoangOc(60))
        assertEquals(HoangOcPalace.NHAT_CAT, LamNhaEngine.checkHoangOc(70))
        assertEquals(HoangOcPalace.TU_TAN_TAI, LamNhaEngine.checkHoangOc(31))
        assertEquals(HoangOcPalace.NGU_THO_TU, LamNhaEngine.checkHoangOc(32))
    }

    @Test
    fun kimLauDetectsAllFourTabooRemainders() {
        assertEquals(KimLauKind.THAN, LamNhaEngine.checkKimLau(28))    // 28 % 9 = 1
        assertEquals(KimLauKind.THE, LamNhaEngine.checkKimLau(30))     // 30 % 9 = 3
        assertEquals(KimLauKind.TU, LamNhaEngine.checkKimLau(33))      // 33 % 9 = 6
        assertEquals(KimLauKind.LUC_SUC, LamNhaEngine.checkKimLau(35)) // 35 % 9 = 8
        assertEquals(KimLauKind.NONE, LamNhaEngine.checkKimLau(29))
    }

    @Test
    fun tamTaiAndBorrowedAgesWorkAccurately() {
        // 1992 Nhâm Thân (chi=8) has Tam Tai in Dần(2), Mão(3), Thìn(4). 2024 Giáp Thìn -> Tam Tai!
        val eval2024 = LamNhaEngine.evaluate(1992, 2024)
        assertTrue(eval2024.tamTai.isBad)
        assertFalse(eval2024.isAllClear)

        val borrowed = LamNhaEngine.recommendBorrowedAges(2026)
        assertTrue(borrowed.isNotEmpty())
        assertTrue(borrowed.all { LamNhaEngine.evaluate(it.birthYear, 2026).isAllClear })
    }
}
