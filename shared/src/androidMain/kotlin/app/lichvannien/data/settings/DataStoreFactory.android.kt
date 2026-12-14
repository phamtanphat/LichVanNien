package app.lichvannien.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import java.io.File

private var appContext: Context? = null

fun initSettingsDataStore(context: Context) {
    appContext = context.applicationContext
}

actual fun createSettingsDataStore(): DataStore<Preferences> {
    val context = requireNotNull(appContext) {
        "initSettingsDataStore(context) must be called in LichVanNienApplication.onCreate()"
    }
    return createPreferencesDataStore {
        File(context.noBackupFilesDir, SETTINGS_DATASTORE_FILE_NAME).absolutePath
    }
}
