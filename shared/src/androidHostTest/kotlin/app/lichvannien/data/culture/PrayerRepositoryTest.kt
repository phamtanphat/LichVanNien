package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.db.LichVanNienDb
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private class FakePrayerPrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

class PrayerRepositoryTest {

    private fun createInMemoryDb(): LichVanNienDb {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LichVanNienDb.Schema.create(driver)
        return LichVanNienDb(driver)
    }

    @Test
    fun loadsAllEightBuiltinCategoriesAndSupportsCustomCrudAndPlaceholderFilling() = runTest {
        val baseDir = File("src/commonMain/composeResources/files")
        val reader = ResourceByteReader { relativePath ->
            File(baseDir, relativePath.trimStart('/')).readBytes()
        }
        val db = createInMemoryDb()
        val repo = PrayerRepository(reader, db, FakePrayerPrefStore())

        val categories = repo.getBuiltinCategories()
        assertEquals(8, categories.size)
        val prayers = repo.getBuiltinPrayers()
        assertTrue(prayers.size >= 15)

        val saved = repo.saveCustomPrayer(
            title = "Văn khấn Gia tiên họ Phạm",
            occasion = "Ngày giỗ Tổ",
            body = "Hôm nay là {{NgayAmHomNay}}, tín chủ {{TinChu}} ngụ tại {{DiaChi}}.",
        )
        assertEquals(1, repo.getCustomPrayers().size)

        repo.updateHouseholdInfo("Phạm Văn Minh", "Hà Nội")
        val prefs = repo.readerPrefs.first()
        assertEquals("Phạm Văn Minh", prefs.householdName)

        val filled = PrayerPlaceholderFiller.fill(
            rawBody = saved.parts.first().body,
            context = PrayerFillContext(
                date = IsoDate(2026, 2, 17),
                householdName = prefs.householdName,
                householdAddress = prefs.householdAddress,
            ),
        )
        assertTrue(filled.contains("Phạm Văn Minh"))
        assertTrue(filled.contains("Hà Nội"))
        assertTrue(filled.contains("mùng 1 tháng Giêng"))

        repo.softDeleteCustomPrayer(saved.id)
        assertNull(repo.getCustomPrayerById(saved.id))
        assertTrue(repo.getCustomPrayers().isEmpty())
    }
}
