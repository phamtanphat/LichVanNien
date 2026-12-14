package app.lichvannien.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private class InMemoryPreferencesDataStore(
    initial: Preferences = emptyPreferences(),
) : DataStore<Preferences> {
    private val state = MutableStateFlow(initial)
    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

class SettingsRepositoryTest {

    @Test
    fun settings_emptyStore_emitsGiayDoVietnameseSystemDefaults() = runTest {
        // Arrange
        val repo = SettingsRepository(InMemoryPreferencesDataStore())

        // Act
        val initial = repo.settings.first()

        // Assert
        assertEquals("giay-do", initial.themeId)
        assertEquals(DarkModePref.SYSTEM, initial.darkModePref)
        assertEquals("vi", initial.locale)
        assertEquals(emptySet(), initial.pinnedHolidayIds)
    }

    @Test
    fun mutations_updateThemeDarkModeLocaleAndTogglePinnedHolidays() = runTest {
        // Arrange
        val repo = SettingsRepository(InMemoryPreferencesDataStore())

        // Act
        repo.setThemeId("lich-bloc")
        repo.setDarkModePref(DarkModePref.DARK)
        repo.setLocale("en")
        repo.toggleHolidayPin(2)
        repo.toggleHolidayPin(20)
        repo.toggleHolidayPin(2) // unpin 2

        // Assert
        val updated = repo.settings.first()
        assertEquals("lich-bloc", updated.themeId)
        assertEquals(DarkModePref.DARK, updated.darkModePref)
        assertEquals("en", updated.locale)
        assertEquals(setOf(20), updated.pinnedHolidayIds)
    }

    @Test
    fun settings_corruptedPersistedValues_fallBackSafelyWithoutCrashing() = runTest {
        // Arrange
        val corruptedPrefs = mutablePreferencesOf(
            stringPreferencesKey("dark_mode_pref") to "INVALID_ENUM_VALUE",
            stringSetPreferencesKey("pinned_holiday_ids") to setOf("20", "not-a-number", ""),
        )
        val repo = SettingsRepository(InMemoryPreferencesDataStore(corruptedPrefs))

        // Act
        val loaded = repo.settings.first()

        // Assert
        assertEquals(DarkModePref.SYSTEM, loaded.darkModePref)
        assertEquals(setOf(20), loaded.pinnedHolidayIds)
    }
}
