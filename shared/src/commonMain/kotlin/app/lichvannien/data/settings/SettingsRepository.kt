package app.lichvannien.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
) {
    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        val themeId = prefs[KEY_THEME_ID] ?: AppSettings.DEFAULT_THEME_ID
        val darkMode = prefs[KEY_DARK_MODE]
            ?.let { raw -> DarkModePref.entries.firstOrNull { it.name == raw } }
            ?: DarkModePref.SYSTEM
        val locale = prefs[KEY_LOCALE] ?: AppSettings.DEFAULT_LOCALE
        val navIdleDim = prefs[KEY_NAV_IDLE_DIM] ?: false
        val pinned = prefs[KEY_PINNED_HOLIDAYS]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
        val pinnedTools = prefs[KEY_PINNED_TOOLS]
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()
        val toolUsage = prefs[KEY_TOOL_USAGE]
            ?.mapNotNull(::decodeToolUsageEntry)
            ?.toMap()
            ?: emptyMap()
        AppSettings(
            themeId = themeId,
            darkModePref = darkMode,
            locale = locale,
            navIdleDim = navIdleDim,
            pinnedHolidayIds = pinned,
            pinnedToolIds = pinnedTools,
            toolUsage = toolUsage,
        )
    }

    suspend fun setThemeId(themeId: String) {
        dataStore.edit { it[KEY_THEME_ID] = themeId }
    }

    suspend fun setDarkModePref(pref: DarkModePref) {
        dataStore.edit { it[KEY_DARK_MODE] = pref.name }
    }

    suspend fun setLocale(locale: String) {
        dataStore.edit { it[KEY_LOCALE] = locale }
    }

    suspend fun setNavIdleDim(enabled: Boolean) {
        dataStore.edit { it[KEY_NAV_IDLE_DIM] = enabled }
    }

    suspend fun toggleHolidayPin(holidayId: Int) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_PINNED_HOLIDAYS].orEmpty().toMutableSet()
            val key = holidayId.toString()
            if (!current.add(key)) {
                current.remove(key)
            }
            prefs[KEY_PINNED_HOLIDAYS] = current
        }
    }

    suspend fun toggleToolPin(toolId: String) {
        val cleanId = toolId.trim()
        if (cleanId.isEmpty()) return
        dataStore.edit { prefs ->
            val current = prefs[KEY_PINNED_TOOLS].orEmpty().toMutableSet()
            if (!current.add(cleanId)) {
                current.remove(cleanId)
            }
            prefs[KEY_PINNED_TOOLS] = current
        }
    }

    suspend fun recordToolOpen(toolId: String, todayJdn: Int) {
        val cleanId = toolId.trim()
        if (cleanId.isEmpty()) return
        dataStore.edit { prefs ->
            val map = prefs[KEY_TOOL_USAGE]
                .orEmpty()
                .mapNotNull(::decodeToolUsageEntry)
                .toMap()
                .toMutableMap()
            val prev = map[cleanId]
            val nextCount = ((prev?.openCount ?: 0) + 1).coerceAtMost(MAX_TOOL_OPEN_COUNT)
            map[cleanId] = ToolUsageStat(openCount = nextCount, lastOpenedJdn = todayJdn)
            prefs[KEY_TOOL_USAGE] = map.entries
                .map { (id, stat) -> "$id:${stat.openCount}:${stat.lastOpenedJdn}" }
                .toSet()
        }
    }

    companion object {
        private const val MAX_TOOL_OPEN_COUNT = 100_000
        private val KEY_THEME_ID = stringPreferencesKey("theme_id")
        private val KEY_DARK_MODE = stringPreferencesKey("dark_mode_pref")
        private val KEY_LOCALE = stringPreferencesKey("locale")
        private val KEY_NAV_IDLE_DIM = booleanPreferencesKey("nav_idle_dim")
        private val KEY_PINNED_HOLIDAYS = stringSetPreferencesKey("pinned_holiday_ids")
        private val KEY_PINNED_TOOLS = stringSetPreferencesKey("pinned_tool_ids")
        private val KEY_TOOL_USAGE = stringSetPreferencesKey("tool_usage_entries")

        private fun decodeToolUsageEntry(raw: String): Pair<String, ToolUsageStat>? {
            val parts = raw.split(':')
            if (parts.size != 3) return null
            val id = parts[0].trim().takeIf { it.isNotEmpty() } ?: return null
            val count = parts[1].toIntOrNull()?.takeIf { it >= 0 } ?: return null
            val jdn = parts[2].toIntOrNull() ?: return null
            return id to ToolUsageStat(openCount = count, lastOpenedJdn = jdn)
        }
    }
}
