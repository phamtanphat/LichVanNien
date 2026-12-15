package app.lichvannien.core.lunar

data class SexagenaryMatch(
    val canChi: CanChiPair,
    val napAm: NapAmEntry,
    val years: List<Int>,
)

/**
 * Finds all Gregorian/Lunar years in 1900..2199 matching a given Can-Chi (Đồng Can Chi)
 * along with their Ngũ Hành Nạp Âm.
 */
object SexagenaryYears {
    fun allValidPairs(): List<CanChiPair> =
        (0 until 60).map { i -> CanChiPair(i % 10, i % 12) }

    fun yearsForCanChi(canIndex: Int, chiIndex: Int): SexagenaryMatch? {
        val c = ((canIndex % 10) + 10) % 10
        val z = ((chiIndex % 12) + 12) % 12
        if (c % 2 != z % 2) return null

        val pair = CanChiPair(c, z)
        val napAm = NapAm.forCanChi(pair)
        val matchingYears = (IsoDate.MIN_YEAR..IsoDate.MAX_YEAR).filter { year ->
            CanChi.yearCanChi(year) == pair
        }
        return SexagenaryMatch(
            canChi = pair,
            napAm = napAm,
            years = matchingYears,
        )
    }

    fun forYear(year: Int): SexagenaryMatch {
        val pair = CanChi.yearCanChi(year)
        return requireNotNull(yearsForCanChi(pair.canIndex, pair.chiIndex))
    }
}
