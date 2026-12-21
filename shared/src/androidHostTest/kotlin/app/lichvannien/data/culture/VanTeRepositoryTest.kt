package app.lichvannien.data.culture

import app.lichvannien.data.staticdata.ResourceByteReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class VanTeRepositoryTest {

    @Test
    fun loadsAllThreeClassicalOrationsWithStanzasAndNotes() = runTest {
        val baseDir = File("src/commonMain/composeResources/files")
        val reader = ResourceByteReader { relativePath ->
            File(baseDir, relativePath.trimStart('/')).readBytes()
        }
        val repo = VanTeRepository(reader)
        val orations = repo.getAllOrations()

        assertEquals(3, orations.size)
        orations.forEach { oration ->
            assertTrue(oration.id.isNotBlank())
            assertTrue(oration.title.isNotBlank())
            assertTrue(oration.stanzas.size >= 2)
            assertTrue(oration.notes.isNotEmpty())
        }
    }
}
