package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.search.VietnameseTextNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

enum class GreetingOccasion(val code: String, val labelVi: String) {
    ALL("all", "Tất cả"),
    TET("tet", "Tết Nguyên Đán"),
    MUNG_THO("mung-tho", "Mừng thọ"),
    KHAI_TRUONG("khai-truong", "Khai trương"),
    TAN_GIA("tan-gia", "Tân gia"),
    CUOI_HOI("cuoi-hoi", "Cưới hỏi"),
    TRUNG_THU("trung-thu", "Trung Thu"),
    VU_LAN("vu-lan", "Vu Lan"),
    SINH_NHAT("sinh-nhat", "Sinh nhật"),
    FAVORITES("favorites", "Yêu thích"),
}

enum class GreetingTone(val code: String, val labelVi: String) {
    ALL("all", "Mọi sắc thái"),
    TRANG_TRONG("trang-trong", "Trang trọng"),
    THAN_TINH("than-tinh", "Thân tình"),
    CAU_DOI("cau-doi", "Thơ · Câu đối"),
}

@Serializable
data class GreetingEntry(
    val id: String,
    val occasion: String,
    val tone: String,
    val recipientVi: String,
    val text: String,
) {
    val isCouplet: Boolean
        get() = tone == GreetingTone.CAU_DOI.code
}

interface GreetingsDataSource {
    val favoriteIds: Flow<Set<String>>
    suspend fun getAllGreetings(): List<GreetingEntry>
    suspend fun toggleFavorite(id: String)
}

class GreetingsRepository(
    private val reader: ResourceByteReader,
    private val dataStore: DataStore<Preferences>,
) : GreetingsDataSource {

    private val mutex = Mutex()
    private var cache: List<GreetingEntry>? = null

    override val favoriteIds: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[KEY_FAVORITE_GREETINGS].orEmpty()
    }

    override suspend fun getAllGreetings(): List<GreetingEntry> = mutex.withLock {
        cache ?: run {
            val raw = reader.readBytes("greetings_authored.json").decodeToString()
            StaticContentRepository.DefaultJson.decodeFromString<List<GreetingEntry>>(raw)
                .also { cache = it }
        }
    }

    override suspend fun toggleFavorite(id: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_GREETINGS].orEmpty().toMutableSet()
            if (!current.add(id)) {
                current.remove(id)
            }
            prefs[KEY_FAVORITE_GREETINGS] = current
        }
    }

    companion object {
        private val KEY_FAVORITE_GREETINGS = stringSetPreferencesKey("favorite_greeting_ids")

        fun filterGreetings(
            entries: List<GreetingEntry>,
            occasion: GreetingOccasion,
            tone: GreetingTone,
            query: String,
            favoriteIds: Set<String>,
        ): List<GreetingEntry> {
            val tokens = VietnameseTextNormalizer.tokenize(query)
            return entries.filter { item ->
                val matchesOccasion = when (occasion) {
                    GreetingOccasion.ALL -> true
                    GreetingOccasion.FAVORITES -> item.id in favoriteIds
                    else -> item.occasion == occasion.code
                }
                val matchesTone = tone == GreetingTone.ALL || item.tone == tone.code
                val matchesQuery = tokens.isEmpty() || VietnameseTextNormalizer.matchesAllTokens(
                    "${item.text} ${item.recipientVi}",
                    tokens,
                )
                matchesOccasion && matchesTone && matchesQuery
            }
        }
    }
}
