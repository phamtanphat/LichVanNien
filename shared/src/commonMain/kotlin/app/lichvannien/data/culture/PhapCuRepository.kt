package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.search.VietnameseTextNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

@Serializable
data class PhapCuVerse(
    val number: Int,
    val chapterId: String,
    val chapterVi: String,
    val verse: String,
    val reflection: String,
) {
    fun toShareText(): String = buildString {
        appendLine("Kinh Pháp Cú · Kệ số $number ($chapterVi)")
        appendLine("“$verse”")
        appendLine()
        append(reflection)
    }
}

data class UposathaDayInfo(
    val isUposatha: Boolean,
    val lunarDay: Int,
    val lunarMonth: Int,
    val isLeapMonth: Boolean,
    val labelVi: String?,
)

interface PhapCuDataSource {
    val favoriteNumbers: Flow<Set<Int>>
    suspend fun getAllVerses(): List<PhapCuVerse>
    suspend fun toggleFavorite(verseNumber: Int)
}

class PhapCuRepository(
    private val reader: ResourceByteReader,
    private val dataStore: DataStore<Preferences>,
) : PhapCuDataSource {

    private val mutex = Mutex()
    private var cache: List<PhapCuVerse>? = null

    override val favoriteNumbers: Flow<Set<Int>> = dataStore.data.map { prefs ->
        prefs[KEY_FAVORITE_PHAP_CU]
            .orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()
    }

    override suspend fun getAllVerses(): List<PhapCuVerse> = mutex.withLock {
        cache ?: run {
            val raw = reader.readBytes("phap_cu_authored.json").decodeToString()
            StaticContentRepository.DefaultJson.decodeFromString<List<PhapCuVerse>>(raw)
                .also { cache = it }
        }
    }

    override suspend fun toggleFavorite(verseNumber: Int) {
        val key = verseNumber.toString()
        dataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_PHAP_CU].orEmpty().toMutableSet()
            if (!current.add(key)) {
                current.remove(key)
            }
            prefs[KEY_FAVORITE_PHAP_CU] = current
        }
    }

    companion object {
        const val CHAPTER_ALL = "all"
        const val CHAPTER_FAVORITES = "favorites"

        private val KEY_FAVORITE_PHAP_CU = stringSetPreferencesKey("favorite_phap_cu_numbers")
        private val TEN_DAY_UPOSATHA_FULL = setOf(1, 8, 14, 15, 18, 23, 24, 28, 29, 30)
        private val TEN_DAY_UPOSATHA_SHORT = setOf(1, 8, 14, 15, 18, 23, 24, 27, 28, 29)

        fun verseOfDay(jdn: Int, verses: List<PhapCuVerse>): PhapCuVerse? {
            if (verses.isEmpty()) return null
            val idx = ((jdn % verses.size) + verses.size) % verses.size
            return verses[idx]
        }

        fun checkUposatha(date: IsoDate): UposathaDayInfo {
            val lunar = LunarCalendar.solarToLunar(date)
            val isShortMonth = lunar.monthLength <= 29
            val observanceDays = if (isShortMonth) TEN_DAY_UPOSATHA_SHORT else TEN_DAY_UPOSATHA_FULL
            val isUposatha = lunar.day in observanceDays
            val label = when {
                !isUposatha -> null
                lunar.day == 1 -> "Ngày Trai · Mùng 1 Âm lịch"
                lunar.day == 15 -> "Ngày Trai · Rằm Âm lịch"
                lunar.day == lunar.monthLength -> "Ngày Trai · Cuối tháng (${lunar.day} Âm)"
                else -> "Ngày Thập Trai (${lunar.day}/${lunar.month} Âm)"
            }
            return UposathaDayInfo(
                isUposatha = isUposatha,
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                isLeapMonth = lunar.isLeap,
                labelVi = label,
            )
        }

        fun filterVerses(
            verses: List<PhapCuVerse>,
            chapterId: String,
            query: String,
            favoriteNumbers: Set<Int>,
        ): List<PhapCuVerse> {
            val tokens = VietnameseTextNormalizer.tokenize(query)
            return verses.filter { item ->
                val matchesChapter = when (chapterId) {
                    CHAPTER_ALL -> true
                    CHAPTER_FAVORITES -> item.number in favoriteNumbers
                    else -> item.chapterId == chapterId
                }
                val matchesQuery = tokens.isEmpty() || VietnameseTextNormalizer.matchesAllTokens(
                    "${item.number} ${item.chapterVi} ${item.verse} ${item.reflection}",
                    tokens,
                )
                matchesChapter && matchesQuery
            }
        }
    }
}
