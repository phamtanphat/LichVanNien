package app.lichvannien.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

internal const val SETTINGS_DATASTORE_FILE_NAME = "lichvannien_settings.preferences_pb"

/**
 * Platform-specific DataStore<Preferences> stored in a NoBackup location.
 */
expect fun createSettingsDataStore(): DataStore<Preferences>

/**
 * Shared helper to construct a DataStore<Preferences> from a file path.
 */
fun createPreferencesDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = { producePath().toPath() },
    )
