package app.lichvannien.core.theme

import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class ThemeRepository(
    private val reader: ResourceByteReader,
    private val json: Json = StaticContentRepository.DefaultJson,
) {
    private val mutex = Mutex()
    private var slotsCache: SlotsSpec? = null
    private var rulesCache: ThemeRulesSpec? = null
    private var rawThemesCache: Map<String, RawThemeSpec>? = null
    private var resolverCache: ThemeResolver? = null

    suspend fun getSlotsSpec(): SlotsSpec = mutex.withLock { ensureLoaded(); slotsCache!! }

    suspend fun getRulesSpec(): ThemeRulesSpec = mutex.withLock { ensureLoaded(); rulesCache!! }

    suspend fun listBuiltinIds(): List<String> = mutex.withLock {
        ensureLoaded()
        rawThemesCache!!.keys.toList()
    }

    suspend fun resolveTheme(themeId: String, useDark: Boolean): ResolvedTheme = mutex.withLock {
        ensureLoaded()
        val rawMap = rawThemesCache!!
        val safeId = if (themeId in rawMap) themeId else DEFAULT_THEME_ID
        resolverCache!!.resolve(safeId, rawMap, useDark)
    }

    suspend fun resolveAllBuiltins(useDark: Boolean = false): List<ResolvedTheme> = mutex.withLock {
        ensureLoaded()
        val rawMap = rawThemesCache!!
        val resolver = resolverCache!!
        rawMap.keys.map { id -> resolver.resolve(id, rawMap, useDark) }
    }

    private suspend fun ensureLoaded() {
        if (resolverCache != null) return
        val slots = decode<SlotsSpec>("spec/slots.v2.json")
        val rules = decode<ThemeRulesSpec>("spec/theme-rules.json")
        val index = decode<BuiltinThemeIndex>("spec/builtin-index.json")
        val rawMap = linkedMapOf<String, RawThemeSpec>()
        for (id in index.builtins) {
            rawMap[id] = decode("spec/builtin/$id.json")
        }
        slotsCache = slots
        rulesCache = rules
        rawThemesCache = rawMap
        resolverCache = ThemeResolver(slots, rules)
    }

    private suspend inline fun <reified T> decode(path: String): T {
        val text = reader.readBytes(path).decodeToString()
        return json.decodeFromString(text)
    }

    companion object {
        const val DEFAULT_THEME_ID = "giay-do"
    }
}
