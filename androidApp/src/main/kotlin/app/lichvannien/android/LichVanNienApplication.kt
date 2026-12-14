package app.lichvannien.android

import android.app.Application
import app.lichvannien.data.db.initDatabaseDriver
import app.lichvannien.data.settings.initSettingsDataStore
import app.lichvannien.di.initKoin
import org.koin.android.ext.koin.androidContext

class LichVanNienApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initSettingsDataStore(this)
        initDatabaseDriver(this)
        initKoin {
            androidContext(this@LichVanNienApplication)
        }
    }
}
