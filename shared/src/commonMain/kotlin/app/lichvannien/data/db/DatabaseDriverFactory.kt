package app.lichvannien.data.db

import app.cash.sqldelight.db.SqlDriver
import app.lichvannien.db.LichVanNienDb

internal const val DATABASE_NAME: String = "lich_van_nien.db"

expect fun createDatabaseDriver(): SqlDriver

fun createLichVanNienDb(driver: SqlDriver = createDatabaseDriver()): LichVanNienDb =
    LichVanNienDb(driver)
