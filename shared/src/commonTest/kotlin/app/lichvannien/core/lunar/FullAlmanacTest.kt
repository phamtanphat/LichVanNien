package app.lichvannien.core.lunar

import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class FullAlmanacTest {

    private fun stubReader(): ResourceByteReader = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "holidays.json" -> "[]".encodeToByteArray()
            "quotes.json" -> """[{"id":1,"text":"Có công mài sắt có ngày nên kim.","author":"Tục ngữ","source":"wikiquote"}]""".encodeToByteArray()
            "nhi_thap_bat_tu.json" -> {
                val items = (0 until 28).joinToString(",") { i ->
                    """{"index":$i,"title":"Sao $i","name":"Sao $i","nickname":"N$i","verdict":"Tốt","body":"Body $i"}"""
                }
                "[$items]".encodeToByteArray()
            }
            "sao_tot.json" -> {
                val canArr = (0 until 10).joinToString(",") { """["Thiên Đức","Nguyệt Ân"]""" }
                val chiArr = (0 until 12).joinToString(",") { """["Nguyệt Ân","Sinh Khí"]""" }
                val months = (0 until 12).joinToString(",") { """{"can":[$canArr],"chi":[$chiArr]}""" }
                """{"data":[$months]}""".encodeToByteArray()
            }
            "sao_xau.json" -> {
                val canArr = (0 until 10).joinToString(",") { """["Thiên Lại"]""" }
                val chiArr = (0 until 12).joinToString(",") { """["Thiên Lại","Cô Thần"]""" }
                val months = (0 until 12).joinToString(",") { """{"can":[$canArr],"chi":[$chiArr]}""" }
                """{"data":[$months]}""".encodeToByteArray()
            }
            else -> "[]".encodeToByteArray()
        }
    }

    @Test
    fun napAm_coversAll60SexagenaryPairsAndKnownAnchors() {
        // Giáp Tý (0,0) and Ất Sửu (1,1) -> Hải Trung Kim (index 0)
        val giapTy = NapAm.forCanChi(CanChiPair(0, 0))
        val atSuu = NapAm.forCanChi(CanChiPair(1, 1))
        assertEquals("Hải Trung Kim", giapTy.nameVi)
        assertEquals(FiveElement.KIM, giapTy.element)
        assertEquals(giapTy, atSuu)

        // Nhâm Tuất (8,10) and Quý Hợi (9,11) -> Đại Hải Thủy (index 29)
        val quyHoi = NapAm.forCanChi(CanChiPair(9, 11))
        assertEquals("Đại Hải Thủy", quyHoi.nameVi)
        assertEquals(FiveElement.THUY, quyHoi.element)

        // All 60 valid Can-Chi pairs map cleanly to 30 unique Nạp Âm entries across all 5 elements
        val seenPairs = (0 until 60).map { i ->
            val pair = CanChiPair(i % 10, i % 12)
            assertEquals(i, NapAm.sexagenaryIndex(pair.canIndex, pair.chiIndex))
            NapAm.forCanChi(pair)
        }
        assertEquals(30, seenPairs.map { it.nameVi }.distinct().size)
        assertEquals(5, seenPairs.map { it.element }.distinct().size)
    }

    @Test
    fun directionsAndClash_giapTyMatchesTraditionalTable() {
        val info = DirectionsAndClash.evaluate(CanChiPair(0, 0)) // Giáp Tý
        assertEquals("Đông Bắc", info.hyThan)
        assertEquals("Đông Nam", info.taiThan)
        assertEquals("Sửu", info.lucHopChi)
        assertEquals(listOf("Thân", "Thìn"), info.tamHopChis)
        assertEquals(listOf("Mậu Ngọ", "Nhâm Ngọ", "Canh Dần", "Canh Thân"), info.clashingAges)
    }

    @Test
    fun moonPhase_tracksNewQuarterFullAndWaning() {
        val newMoon = MoonPhase.forLunarDate(LunarDate(day = 1, month = 11, year = 2026, isLeap = false, monthLength = 30))
        val firstQ = MoonPhase.forLunarDate(LunarDate(day = 8, month = 11, year = 2026, isLeap = false, monthLength = 30))
        val fullMoon = MoonPhase.forLunarDate(LunarDate(day = 15, month = 11, year = 2026, isLeap = false, monthLength = 30))
        val lastQ = MoonPhase.forLunarDate(LunarDate(day = 22, month = 11, year = 2026, isLeap = false, monthLength = 30))

        assertEquals(MoonPhaseType.NEW_MOON, newMoon.phase)
        assertTrue(newMoon.illuminationFraction < 0.05f)
        assertEquals(MoonPhaseType.FIRST_QUARTER, firstQ.phase)
        assertEquals(MoonPhaseType.FULL_MOON, fullMoon.phase)
        assertTrue(fullMoon.illuminationFraction > 0.95f)
        assertEquals(MoonPhaseType.LAST_QUARTER, lastQ.phase)
    }

    @Test
    fun lucNham_cyclesAcrossAll6PalacesForDayAndHours() {
        assertEquals(LucNhamPalace.DAI_AN, LucNham.forDay(1, 1))
        assertEquals(LucNhamPalace.LUU_LIEN, LucNham.forDay(1, 2))
        val hourPalaces = (0 until 12).map { LucNham.forHour(1, 1, it) }
        assertEquals(6, hourPalaces.distinct().size)
    }

    @Test
    fun fullForDate_satisfies28MansionWeekdayInvariantAndDeduplicatesStars() = runTest {
        val almanac = LunarAlmanac(StaticContentRepository(stubReader()))
        val startDate = IsoDate(2026, 12, 6) // Sunday

        for (offset in 0 until 28) {
            val d = startDate.plusDays(offset)
            val full = almanac.fullForDate(d)
            val star28 = full.base.star28
            assertNotNull(star28)
            assertEquals(
                ((d.jdn + 1) % 7 + 7) % 7,
                star28.index % 7,
                "28-mansion weekday invariant failed for ${d.formatIso()}",
            )
        }

        val sample = almanac.fullForDate(IsoDate(2026, 12, 9))
        assertEquals(12, sample.allHours.size)
        assertEquals(6, sample.allHours.count { it.slot.isHoangDao })
        assertEquals(listOf("Thiên Đức", "Nguyệt Ân", "Sinh Khí"), sample.goodStars)
        assertEquals(listOf("Thiên Lại", "Cô Thần"), sample.badStars)
        assertTrue(sample.suitableActivities.isNotEmpty())
        assertTrue(sample.tabooActivities.isNotEmpty())
    }
}
