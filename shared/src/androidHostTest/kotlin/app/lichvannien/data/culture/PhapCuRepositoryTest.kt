package app.lichvannien.data.culture

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.ResourceByteReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

private class FakePhapCuPrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

class PhapCuRepositoryTest {

    @Test
    fun loadsAuthoredVersesDetectsUposathaDaysAndPersistsFavorites() = runTest {
        val baseDir = File("src/commonMain/composeResources/files")
        val reader = ResourceByteReader { relativePath ->
            File(baseDir, relativePath.trimStart('/')).readBytes()
        }
        val repo = PhapCuRepository(reader, FakePhapCuPrefStore())

        val verses = repo.getAllVerses()
        assertTrue(verses.size >= 25)
        assertEquals(verses.size, verses.map { it.number }.distinct().size)
        assertTrue(verses.map { it.chapterId }.distinct().size >= 6)

        // 2026-02-17 = Mùng 1 tháng Giêng (Uposatha)
        val mung1 = PhapCuRepository.checkUposatha(IsoDate(2026, 2, 17))
        assertTrue(mung1.isUposatha)
        assertNotNull(mung1.labelVi)

        // 2026-03-03 = Rằm tháng Giêng (Uposatha)
        val ram = PhapCuRepository.checkUposatha(IsoDate(2026, 3, 3))
        assertTrue(ram.isUposatha)

        val dailyA = PhapCuRepository.verseOfDay(IsoDate(2026, 2, 17).jdn, verses)
        val dailyB = PhapCuRepository.verseOfDay(IsoDate(2026, 2, 17).jdn, verses)
        assertEquals(dailyA, dailyB)

        repo.toggleFavorite(verses.first().number)
        assertTrue(verses.first().number in repo.favoriteNumbers.first())
    }
}
