package app.lichvannien.android

import android.app.Application
import app.lichvannien.data.db.initDatabaseDriver
import app.lichvannien.data.settings.initSettingsDataStore
import app.lichvannien.di.initKoin
import app.lichvannien.domain.alarm.initPlatformAlarmScheduler
import app.lichvannien.domain.reminder.initNotificationScheduler
import app.lichvannien.platform.initPlatformShareSheet
import app.lichvannien.platform.initPlatformSpeaker
import app.lichvannien.platform.initSystemCalendarBridge
import org.koin.android.ext.koin.androidContext

class LichVanNienApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initSettingsDataStore(this)
        initDatabaseDriver(this)
        initNotificationScheduler(this)
        initPlatformAlarmScheduler(this)
        initPlatformShareSheet(this)
        initPlatformSpeaker(this)
        initSystemCalendarBridge(this)
        initKoin {
            androidContext(this@LichVanNienApplication)
        }
    }
}
