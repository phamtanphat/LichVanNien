package app.lichvannien.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun createSettingsDataStore(): DataStore<Preferences> = createPreferencesDataStore {
    val fileManager = NSFileManager.defaultManager
    val dirUrl: NSURL = requireNotNull(
        fileManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        ),
    )
    dirUrl.setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    val basePath = requireNotNull(dirUrl.path)
    "$basePath/$SETTINGS_DATASTORE_FILE_NAME"
}
