package app.lichvannien.domain.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface QuoteFavoritesDataSource {
    val favoriteIds: Flow<Set<Long>>
    suspend fun toggleFavorite(quoteId: Long)
}

class QuoteFavoritesRepository(
    private val dataStore: DataStore<Preferences>,
) : QuoteFavoritesDataSource {

    override val favoriteIds: Flow<Set<Long>> = dataStore.data.map { prefs ->
        prefs[KEY_FAVORITE_QUOTES]
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    override suspend fun toggleFavorite(quoteId: Long) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_QUOTES].orEmpty().toMutableSet()
            val raw = quoteId.toString()
            if (!current.add(raw)) {
                current.remove(raw)
            }
            prefs[KEY_FAVORITE_QUOTES] = current
        }
    }

    companion object {
        private val KEY_FAVORITE_QUOTES = stringSetPreferencesKey("favorite_quote_ids")
    }
}
