package app.lichvannien.data.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.lichvannien.db.LichVanNienDb

actual fun createDatabaseDriver(): SqlDriver {
    val driver = NativeSqliteDriver(
        schema = LichVanNienDb.Schema,
        name = DATABASE_NAME,
    )
    driver.execute(identifier = null, sql = "PRAGMA foreign_keys = ON;", parameters = 0)
    return driver
}
