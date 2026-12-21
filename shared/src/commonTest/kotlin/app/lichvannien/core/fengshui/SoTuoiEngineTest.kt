package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.IsoDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SoTuoiEngineTest {

    @Test
    fun tetVsLapXuanBoundaryDiffersOnFeb10_2026() {
        // 2026-02-10 is AFTER Lập Xuân (2026-02-04) and BEFORE Tết Bính Ngọ (2026-02-17).
        val feb10 = IsoDate(2026, 2, 10)
        assertEquals(2025, YearBoundaryMode.TET.resolveBirthYear(feb10))
        assertEquals(2026, YearBoundaryMode.LAP_XUAN.resolveBirthYear(feb10))

        val person = CompatibilityPerson(
            id = "p1",
            name = "Bé Xuân",
            birthDate = feb10,
            gender = ProfileGender.MALE,
        )
        val tetProfile = SoTuoiEngine.resolveProfile(person, YearBoundaryMode.TET)
        val lapXuanProfile = SoTuoiEngine.resolveProfile(person, YearBoundaryMode.LAP_XUAN)
        assertEquals("Ất Tỵ", tetProfile.yearCanChi.label)
        assertEquals("Bính Ngọ", lapXuanProfile.yearCanChi.label)
    }

    @Test
    fun tamHopScoresHigherThanTuHanhXungOnDiaChi() {
        // 1992 Nhâm Thân (chi=8) & 1996 Bính Tý (chi=0) -> Thân - Tý Tam Hợp (25 pts)
        val a = CompatibilityPerson("a", "A", IsoDate(1992, 6, 15), ProfileGender.MALE)
        val bTamHop = CompatibilityPerson("b1", "B1", IsoDate(1996, 8, 20), ProfileGender.FEMALE)
        // 1998 Mậu Dần (chi=2) -> Thân - Dần Lục Xung (4 pts)
        val bLucXung = CompatibilityPerson("b2", "B2", IsoDate(1998, 8, 20), ProfileGender.FEMALE)

        val resTamHop = SoTuoiEngine.evaluatePair(a, bTamHop, YearBoundaryMode.TET)
        val resLucXung = SoTuoiEngine.evaluatePair(a, bLucXung, YearBoundaryMode.TET)

        val chiTamHop = resTamHop.factors.first { it.key == "dia_chi" }
        val chiLucXung = resLucXung.factors.first { it.key == "dia_chi" }
        assertEquals("Tam Hợp", chiTamHop.relationLabelVi)
        assertEquals(25, chiTamHop.score)
        assertEquals("Lục Xung", chiLucXung.relationLabelVi)
        assertEquals(4, chiLucXung.score)
        assertEquals(100, resTamHop.factors.sumOf { it.maxScore })
    }

    @Test
    fun groupMatrixEvaluatesAll15PairsForSixMembers() {
        val members = listOf(
            CompatibilityPerson("1", "An", IsoDate(1990, 5, 10), ProfileGender.MALE),
            CompatibilityPerson("2", "Bình", IsoDate(1992, 6, 15), ProfileGender.FEMALE),
            CompatibilityPerson("3", "Chi", IsoDate(1994, 7, 20), ProfileGender.FEMALE),
            CompatibilityPerson("4", "Dũng", IsoDate(1996, 8, 25), ProfileGender.MALE),
            CompatibilityPerson("5", "Em", IsoDate(1998, 9, 12), ProfileGender.FEMALE),
            CompatibilityPerson("6", "Phúc", IsoDate(2000, 10, 18), ProfileGender.MALE),
        )
        val result = NhomSoTuoiEngine.evaluateGroup(members, YearBoundaryMode.TET)
        assertNotNull(result)
        assertEquals(15, result.pairs.size)
        assertTrue(result.averageScore in 0..100)
        assertNotNull(result.strongestPair)
        assertNotNull(result.bottleneckPair)
        assertEquals(result.scoreBetween(0, 3)?.totalScore, result.scoreBetween(3, 0)?.totalScore)
    }

    @Test
    fun groupRequiresAtLeastThreeMembers() {
        val two = listOf(
            CompatibilityPerson("1", "An", IsoDate(1990, 5, 10), ProfileGender.MALE),
            CompatibilityPerson("2", "Bình", IsoDate(1992, 6, 15), ProfileGender.FEMALE),
        )
        assertNull(NhomSoTuoiEngine.evaluateGroup(two))
    }
}
