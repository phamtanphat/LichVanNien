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
        AppSettings(
            themeId = themeId,
            darkModePref = darkMode,
            locale = locale,
            navIdleDim = navIdleDim,
            pinnedHolidayIds = pinned,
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

    companion object {
        private val KEY_THEME_ID = stringPreferencesKey("theme_id")
        private val KEY_DARK_MODE = stringPreferencesKey("dark_mode_pref")
        private val KEY_LOCALE = stringPreferencesKey("locale")
        private val KEY_NAV_IDLE_DIM = booleanPreferencesKey("nav_idle_dim")
        private val KEY_PINNED_HOLIDAYS = stringSetPreferencesKey("pinned_holiday_ids")
    }
}
