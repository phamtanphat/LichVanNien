package app.lichvannien.android

import android.app.Application
import app.lichvannien.data.db.initDatabaseDriver
import app.lichvannien.data.settings.initSettingsDataStore
import app.lichvannien.di.initKoin
import app.lichvannien.domain.reminder.initNotificationScheduler
import org.koin.android.ext.koin.androidContext

class LichVanNienApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initSettingsDataStore(this)
        initDatabaseDriver(this)
        initNotificationScheduler(this)
        initKoin {
            androidContext(this@LichVanNienApplication)
        }
    }
}
