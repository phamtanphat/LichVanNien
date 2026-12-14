package app.lichvannien.data.staticdata

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class StaticContentRepositoryTest {

    private fun countingJvmReader(readCounts: MutableMap<String, Int>): ResourceByteReader {
        val baseDir = File("src/commonMain/composeResources/files")
        return ResourceByteReader { relativePath ->
            val key = relativePath.trimStart('/')
            readCounts[key] = (readCounts[key] ?: 0) + 1
            File(baseDir, key).readBytes()
        }
    }

    @Test
    fun getHolidays_loads74EntriesWithValidCalendarBounds() = runTest {
        // Arrange
        val repo = StaticContentRepository(countingJvmReader(mutableMapOf()))

        // Act
        val holidays = repo.getHolidays()

        // Assert
        assertEquals(74, holidays.size)
        holidays.forEach { h ->
            assertTrue(h.month in 1..12, "Invalid month on holiday ${h.id}")
            assertTrue(
                h.day in 1..31 || (h.isLunar && h.day == 0),
                "Invalid day on holiday ${h.id}: day=${h.day}, isLunar=${h.isLunar}",
            )
            assertTrue(h.name.isNotBlank(), "Blank name on holiday ${h.id}")
        }
    }

    @Test
    fun getQuotes_filtersOutAllAppCuEntriesAndRetains344CleanQuotes() = runTest {
        // Arrange
        val repo = StaticContentRepository(countingJvmReader(mutableMapOf()))

        // Act
        val quotes = repo.getQuotes()

        // Assert
        assertEquals(344, quotes.size)
        assertTrue(quotes.none { it.source.equals("app-cu", ignoreCase = true) })
        assertTrue(quotes.all { it.text.isNotBlank() })
    }

    @Test
    fun getStarsDatasets_loads28MansionsAnd12MonthsOfCanChiStars() = runTest {
        // Arrange
        val repo = StaticContentRepository(countingJvmReader(mutableMapOf()))

        // Act
        val stars28 = repo.getNhiThapBatTu()
        val goodStars = repo.getGoodStarsByLunarMonth()
        val badStars = repo.getBadStarsByLunarMonth()

        // Assert
        assertEquals((0 until 28).toList(), stars28.map { it.index })
        assertEquals(12, goodStars.size)
        assertEquals(12, badStars.size)
        goodStars.forEach { month ->
            assertEquals(10, month.can.size)
            assertEquals(12, month.chi.size)
        }
        badStars.forEach { month ->
            assertEquals(10, month.can.size)
            assertEquals(12, month.chi.size)
        }
    }

    @Test
    fun repository_cachesDecodedDatasetsAfterFirstRead() = runTest {
        // Arrange
        val counts = mutableMapOf<String, Int>()
        val repo = StaticContentRepository(countingJvmReader(counts))

        // Act
        repo.getHolidays()
        repo.getHolidays()
        repo.getQuotes()
        repo.getQuotes()

        // Assert
        assertEquals(1, counts["holidays.json"], "holidays.json must be read from disk only once")
        assertEquals(1, counts["quotes.json"], "quotes.json must be read from disk only once")
    }
}
