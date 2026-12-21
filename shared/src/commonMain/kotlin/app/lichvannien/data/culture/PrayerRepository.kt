package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.db.LichVanNienDb
import app.lichvannien.db.Prayer
import app.lichvannien.domain.search.VietnameseTextNormalizer
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

@Serializable
data class VanKhanPartDto(
    val nhan: String? = null,
    val nhanEn: String? = null,
    val loi: String,
    val dipKhan: String? = null,
)

@Serializable
data class VanKhanItemDto(
    val id: String,
    val ten: String,
    val tenEn: String = "",
    val dip: String = "",
    val dipEn: String = "",
    val dipKhan: String? = null,
    val tuKhoa: List<String> = emptyList(),
    val phan: List<VanKhanPartDto> = emptyList(),
    val ghiChu: List<String> = emptyList(),
)

@Serializable
data class VanKhanCategoryDto(
    val id: String,
    val ten: String,
    val tenEn: String = "",
    val bai: List<VanKhanItemDto> = emptyList(),
)

data class PrayerPart(
    val labelVi: String?,
    val body: String,
)

data class PrayerItem(
    val id: String,
    val categoryId: String,
    val categoryLabelVi: String,
    val title: String,
    val occasionVi: String,
    val keywords: List<String>,
    val parts: List<PrayerPart>,
    val notes: List<String>,
    val isCustom: Boolean,
    val sortOrder: Int = 0,
    val updatedAt: Long = 0L,
) {
    fun combinedRawBody(): String =
        parts.joinToString(separator = "\n\n") { part ->
            if (!part.labelVi.isNullOrBlank()) "[${part.labelVi}]\n${part.body}" else part.body
        }
}

data class PrayerReaderPrefs(
    val householdName: String = "",
    val householdAddress: String = "",
    val autoFillEnabled: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val fontSizeSp: Int = PrayerRepository.DEFAULT_FONT_SP,
)

interface PrayerDataSource {
    val readerPrefs: Flow<PrayerReaderPrefs>
    suspend fun getBuiltinCategories(): List<VanKhanCategoryDto>
    suspend fun getBuiltinPrayers(): List<PrayerItem>
    suspend fun getCustomPrayers(): List<PrayerItem>
    suspend fun getCustomPrayerById(id: String): PrayerItem?
    suspend fun saveCustomPrayer(
        id: String? = null,
        title: String,
        occasion: String,
        body: String,
        sortOrder: Int = 0,
    ): PrayerItem
    suspend fun softDeleteCustomPrayer(id: String)
    suspend fun updateHouseholdInfo(name: String, address: String)
    suspend fun setAutoFillEnabled(enabled: Boolean)
    suspend fun setKeepScreenAwake(enabled: Boolean)
    suspend fun setFontSizeSp(sizeSp: Int)
}

class PrayerRepository(
    private val reader: ResourceByteReader,
    private val db: LichVanNienDb,
    private val dataStore: DataStore<Preferences>,
) : PrayerDataSource {

    private val mutex = Mutex()
    private var cachedCategories: List<VanKhanCategoryDto>? = null

    override val readerPrefs: Flow<PrayerReaderPrefs> = dataStore.data.map { prefs ->
        PrayerReaderPrefs(
            householdName = prefs[KEY_HOUSEHOLD_NAME].orEmpty(),
            householdAddress = prefs[KEY_HOUSEHOLD_ADDRESS].orEmpty(),
            autoFillEnabled = prefs[KEY_AUTO_FILL] ?: true,
            keepScreenAwake = prefs[KEY_KEEP_AWAKE] ?: true,
            fontSizeSp = (prefs[KEY_FONT_SP] ?: DEFAULT_FONT_SP).coerceIn(MIN_FONT_SP, MAX_FONT_SP),
        )
    }

    override suspend fun getBuiltinCategories(): List<VanKhanCategoryDto> = mutex.withLock {
        cachedCategories ?: run {
            val raw = reader.readBytes("van_khan.json").decodeToString()
            StaticContentRepository.DefaultJson.decodeFromString<List<VanKhanCategoryDto>>(raw)
                .also { cachedCategories = it }
        }
    }

    override suspend fun getBuiltinPrayers(): List<PrayerItem> {
        val categories = getBuiltinCategories()
        return categories.flatMap { cat ->
            cat.bai.map { item ->
                PrayerItem(
                    id = item.id,
                    categoryId = cat.id,
                    categoryLabelVi = cat.ten,
                    title = item.ten,
                    occasionVi = item.dip,
                    keywords = item.tuKhoa,
                    parts = item.phan.map { p -> PrayerPart(labelVi = p.nhan, body = p.loi) },
                    notes = item.ghiChu,
                    isCustom = false,
                )
            }
        }
    }

    override suspend fun getCustomPrayers(): List<PrayerItem> =
        db.traditionAndToolsQueries
            .allActivePrayers()
            .executeAsList()
            .map(::rowToPrayerItem)

    override suspend fun getCustomPrayerById(id: String): PrayerItem? =
        db.traditionAndToolsQueries
            .prayerById(id)
            .executeAsOneOrNull()
            ?.let(::rowToPrayerItem)

    @OptIn(ExperimentalTime::class)
    override suspend fun saveCustomPrayer(
        id: String?,
        title: String,
        occasion: String,
        body: String,
        sortOrder: Int,
    ): PrayerItem {
        val now = Clock.System.now().toEpochMilliseconds()
        val resolvedId = id?.takeIf { it.isNotBlank() } ?: generatePrayerUuid(now)
        val cleanTitle = title.trim().ifEmpty { "Bài văn khấn gia đình" }
        val cleanOccasion = occasion.trim()
        val cleanBody = body.trim().take(MAX_PRAYER_BODY_CHARS)
        db.traditionAndToolsQueries.upsertPrayer(
            id = resolvedId,
            title = cleanTitle,
            body = cleanBody,
            occasion = cleanOccasion,
            sort_order = sortOrder.toLong(),
            updated_at = now,
            deleted = 0L,
        )
        return PrayerItem(
            id = resolvedId,
            categoryId = CATEGORY_CUSTOM,
            categoryLabelVi = "Của tôi",
            title = cleanTitle,
            occasionVi = cleanOccasion.ifEmpty { "Bài khấn cá nhân" },
            keywords = emptyList(),
            parts = listOf(PrayerPart(labelVi = null, body = cleanBody)),
            notes = emptyList(),
            isCustom = true,
            sortOrder = sortOrder,
            updatedAt = now,
        )
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun softDeleteCustomPrayer(id: String) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.traditionAndToolsQueries.softDeletePrayer(
            updatedAt = now,
            id = id,
        )
    }

    override suspend fun updateHouseholdInfo(name: String, address: String) {
        dataStore.edit { prefs ->
            prefs[KEY_HOUSEHOLD_NAME] = name.trim().take(120)
            prefs[KEY_HOUSEHOLD_ADDRESS] = address.trim().take(240)
        }
    }

    override suspend fun setAutoFillEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_AUTO_FILL] = enabled }
    }

    override suspend fun setKeepScreenAwake(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_KEEP_AWAKE] = enabled }
    }

    override suspend fun setFontSizeSp(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(MIN_FONT_SP, MAX_FONT_SP)
        dataStore.edit { prefs -> prefs[KEY_FONT_SP] = clamped }
    }

    private fun rowToPrayerItem(row: Prayer): PrayerItem = PrayerItem(
        id = row.id,
        categoryId = CATEGORY_CUSTOM,
        categoryLabelVi = "Của tôi",
        title = row.title,
        occasionVi = row.occasion.ifBlank { "Bài khấn cá nhân" },
        keywords = emptyList(),
        parts = listOf(PrayerPart(labelVi = null, body = row.body)),
        notes = emptyList(),
        isCustom = true,
        sortOrder = row.sort_order.toInt(),
        updatedAt = row.updated_at,
    )

    private fun generatePrayerUuid(nowMillis: Long): String {
        val randA = Random.nextInt(0x1000, 0xFFFF).toString(16)
        val randB = Random.nextInt(0x1000, 0xFFFF).toString(16)
        return "prayer-${nowMillis.toString(16)}-$randA-$randB"
    }

    companion object {
        const val CATEGORY_ALL = "all"
        const val CATEGORY_CUSTOM = "custom"
        const val MIN_FONT_SP = 18
        const val DEFAULT_FONT_SP = 20
        const val MAX_FONT_SP = 28
        const val FONT_STEP_SP = 2
        const val MAX_PRAYER_BODY_CHARS = 20_000

        private val KEY_HOUSEHOLD_NAME = stringPreferencesKey("vankhan_household_name")
        private val KEY_HOUSEHOLD_ADDRESS = stringPreferencesKey("vankhan_household_address")
        private val KEY_AUTO_FILL = booleanPreferencesKey("vankhan_auto_fill")
        private val KEY_KEEP_AWAKE = booleanPreferencesKey("vankhan_keep_awake")
        private val KEY_FONT_SP = intPreferencesKey("vankhan_font_sp")

        fun filterPrayers(
            builtin: List<PrayerItem>,
            custom: List<PrayerItem>,
            categoryId: String,
            query: String,
        ): List<PrayerItem> {
            val pool = when (categoryId) {
                CATEGORY_ALL -> custom + builtin
                CATEGORY_CUSTOM -> custom
                else -> builtin.filter { it.categoryId == categoryId }
            }
            val tokens = VietnameseTextNormalizer.tokenize(query)
            if (tokens.isEmpty()) return pool
            return pool.filter { item ->
                val haystack = buildString {
                    append(item.title)
                    append(' ')
                    append(item.occasionVi)
                    append(' ')
                    append(item.categoryLabelVi)
                    append(' ')
                    append(item.keywords.joinToString(" "))
                }
                VietnameseTextNormalizer.matchesAllTokens(haystack, tokens)
            }
        }
    }
}
