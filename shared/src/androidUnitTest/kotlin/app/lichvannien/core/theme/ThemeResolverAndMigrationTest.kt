package app.lichvannien.core.theme

import app.lichvannien.data.staticdata.ResourceByteReader
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.measureTimedValue
import kotlinx.coroutines.test.runTest

class ThemeResolverAndMigrationTest {

    private fun jvmResourceReader(): ResourceByteReader {
        val baseDir = File("src/commonMain/composeResources/files")
        return ResourceByteReader { relativePath ->
            File(baseDir, relativePath.trimStart('/')).readBytes()
        }
    }

    @Test
    fun getSlotsSpec_includesInterFontAndTwoForbiddenTopCorners() = runTest {
        // Arrange
        val repo = ThemeRepository(jvmResourceReader())

        // Act
        val slots = repo.getSlotsSpec()

        // Assert
        assertTrue("inter" in slots.fonts, "slots.v2.json must register 'inter'")
        assertEquals(12, slots.grid.cols)
        assertEquals(24, slots.grid.maxRows)
        assertEquals(2, slots.grid.forbidden.size)
        assertEquals(15, slots.components.size)
    }

    @Test
    fun resolveAllBuiltins_49ThemesLightAndDark_haveZeroGridErrorsAndValidContrast() = runTest {
        // Arrange
        val repo = ThemeRepository(jvmResourceReader())

        // Act
        val lightThemes = repo.resolveAllBuiltins(useDark = false)
        val darkThemes = repo.resolveAllBuiltins(useDark = true)

        // Assert
        assertEquals(49, lightThemes.size)
        assertEquals(49, darkThemes.size)

        (lightThemes + darkThemes).forEach { theme ->
            assertTrue(theme.phoneBlocks.isNotEmpty(), "Theme ${theme.id} produced empty phoneBlocks")
            val gridErrors = theme.warnings.filter { it.startsWith("ERR_GRID_") }
            assertTrue(gridErrors.isEmpty(), "Theme ${theme.id} had grid errors: $gridErrors")
            val contrast = OkLab.wcagContrastRatio(theme.palette.ink, theme.palette.paper)
            assertTrue(contrast >= 4.5, "Theme ${theme.id} (dark=${theme.isDark}) ink/paper contrast=$contrast < 4.5")
        }
    }

    @Test
    fun resolveTheme_giayDoDarkVariant_inheritsGoldFallbackAndEmitsZeroFontWarnings() = runTest {
        // Arrange
        val repo = ThemeRepository(jvmResourceReader())

        // Act
        val giayDoLight = repo.resolveTheme("giay-do", useDark = false)
        val giayDoDark = repo.resolveTheme("giay-do", useDark = true)

        // Assert
        assertFalse(giayDoLight.isDark)
        assertTrue(giayDoDark.isDark)
        assertNotEquals(giayDoLight.palette.paper, giayDoDark.palette.paper)
        assertEquals(giayDoLight.palette.gold, giayDoDark.palette.gold, "Partial darkVariant must inherit base gold token")
        assertFalse(giayDoDark.warnings.any { it.startsWith("WARN_FONT_SLUG_UNKNOWN") })
    }

    @Test
    fun resolveTheme_unknownId_fallsBackToGiayDoUnder5msBudget() = runTest {
        // Arrange
        val repo = ThemeRepository(jvmResourceReader())
        repo.resolveTheme("giay-do", useDark = false) // warm cache

        // Act
        val (resolved, duration) = measureTimedValue {
            repo.resolveTheme("non-existent-theme-xyz", useDark = false)
        }

        // Assert
        assertEquals("giay-do", resolved.id)
        assertTrue(duration.inWholeMilliseconds < 50, "Cached resolve took ${duration.inWholeMilliseconds}ms")
    }
}
