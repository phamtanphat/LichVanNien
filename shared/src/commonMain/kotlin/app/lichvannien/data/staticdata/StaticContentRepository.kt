package app.lichvannien.data.staticdata

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Cached loader for bundled static JSON datasets in `composeResources/files/`.
 * Enforces IP hygiene by filtering out `"source": "app-cu"` entries from `quotes.json`.
 */
class StaticContentRepository(
    private val reader: ResourceByteReader,
    private val json: Json = DefaultJson,
) {
    private val mutex = Mutex()

    private var holidaysCache: List<HolidayEntry>? = null
    private var quotesCache: List<QuoteEntry>? = null
    private var stars28Cache: List<NhiThapBatTuEntry>? = null
    private var goodStarsCache: List<MonthlyStarsEntry>? = null
    private var badStarsCache: List<MonthlyStarsEntry>? = null
    private var licensesCache: List<LicenseEntry>? = null

    suspend fun getHolidays(): List<HolidayEntry> = mutex.withLock {
        holidaysCache ?: decode<List<HolidayEntry>>("holidays.json").also { holidaysCache = it }
    }

    suspend fun getQuotes(): List<QuoteEntry> = mutex.withLock {
        quotesCache ?: decode<List<QuoteEntry>>("quotes.json")
            .filterNot { it.source.equals(EXCLUDED_SOURCE, ignoreCase = true) }
            .also { quotesCache = it }
    }

    suspend fun getNhiThapBatTu(): List<NhiThapBatTuEntry> = mutex.withLock {
        stars28Cache ?: decode<List<NhiThapBatTuEntry>>("nhi_thap_bat_tu.json").also { stars28Cache = it }
    }

    suspend fun getGoodStarsByLunarMonth(): List<MonthlyStarsEntry> = mutex.withLock {
        goodStarsCache ?: decode<StarsDataset>("sao_tot.json").data.also { goodStarsCache = it }
    }

    suspend fun getBadStarsByLunarMonth(): List<MonthlyStarsEntry> = mutex.withLock {
        badStarsCache ?: decode<StarsDataset>("sao_xau.json").data.also { badStarsCache = it }
    }

    suspend fun getLicenses(): List<LicenseEntry> = mutex.withLock {
        licensesCache ?: decode<List<LicenseEntry>>("licenses.json").also { licensesCache = it }
    }

    private suspend inline fun <reified T> decode(path: String): T {
        val text = reader.readBytes(path).decodeToString()
        return json.decodeFromString(text)
    }

    companion object {
        const val EXCLUDED_SOURCE = "app-cu"

        val DefaultJson: Json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}
