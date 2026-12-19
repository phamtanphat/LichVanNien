package app.lichvannien.data.culture

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.lichvannien.data.staticdata.ResourceByteReader
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class GreetingsRepositoryTest {

    @Test
    fun loadsAllEightAuthoredOccasionsAndThreeTones() = runTest {
        val baseDir = File("src/commonMain/composeResources/files")
        val reader = ResourceByteReader { relativePath ->
            File(baseDir, relativePath.trimStart('/')).readBytes()
        }
        val tmpFile = Files.createTempFile("greetings_test_", ".preferences_pb").toFile()
        tmpFile.delete()
        val ds = PreferenceDataStoreFactory.create(scope = backgroundScope) { tmpFile }
        val repo = GreetingsRepository(reader, ds)

        val entries = repo.getAllGreetings()
        assertTrue(entries.size >= 24)

        val expectedOccasions = GreetingOccasion.entries
            .filterNot { it == GreetingOccasion.ALL || it == GreetingOccasion.FAVORITES }
            .map { it.code }
        expectedOccasions.forEach { occCode ->
            assertTrue(entries.any { it.occasion == occCode }, "Missing occasion $occCode")
        }

        val expectedTones = GreetingTone.entries
            .filterNot { it == GreetingTone.ALL }
            .map { it.code }
        expectedTones.forEach { toneCode ->
            assertTrue(entries.any { it.tone == toneCode }, "Missing tone $toneCode")
        }
    }
}
