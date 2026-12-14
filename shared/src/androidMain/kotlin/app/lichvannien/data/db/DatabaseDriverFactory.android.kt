package app.lichvannien.data.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.lichvannien.db.LichVanNienDb

private var appContext: Context? = null

fun initDatabaseDriver(context: Context) {
    appContext = context.applicationContext
}

actual fun createDatabaseDriver(): SqlDriver {
    val context = requireNotNull(appContext) {
        "initDatabaseDriver(context) must be called in LichVanNienApplication.onCreate()"
    }
    return AndroidSqliteDriver(
        schema = LichVanNienDb.Schema,
        context = context,
        name = DATABASE_NAME,
        callback = object : AndroidSqliteDriver.Callback(LichVanNienDb.Schema) {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.setForeignKeyConstraintsEnabled(true)
            }
        },
    )
}
