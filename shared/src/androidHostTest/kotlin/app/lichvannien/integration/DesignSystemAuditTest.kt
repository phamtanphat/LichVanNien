package app.lichvannien.integration

import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class DesignSystemAuditTest {

    private fun sharedRoot(): File {
        val direct = File("src/commonMain")
        return if (direct.exists()) File(".") else File("shared")
    }

    private fun fileReader(): ResourceByteReader {
        val base = File(sharedRoot(), "src/commonMain/composeResources/files")
        return ResourceByteReader { path ->
            File(base, path.trimStart('/')).readBytes()
        }
    }

    @Test
    fun uiSources_haveZeroRawHexColorsOutsideThemePackageAndZeroStructuralEmojis() {
        val uiDir = File(sharedRoot(), "src/commonMain/kotlin/app/lichvannien/ui")
        assertTrue(uiDir.exists(), "Expected ui directory at ${uiDir.absolutePath}")

        val rawColorRegex = Regex("""Color\s*\(\s*0x[0-9A-Fa-f]+""")
        val violations = mutableListOf<String>()

        uiDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val normalizedPath = file.path.replace('\\', '/')
                val inThemePkg = normalizedPath.contains("/ui/theme/")
                val content = file.readText()
                if (!inThemePkg && rawColorRegex.containsMatchIn(content)) {
                    violations += "Raw Color(0x...) found in $normalizedPath"
                }
                val hasEmoji = content.codePoints().anyMatch { cp -> cp in 0x1F300..0x1FAFF }
                if (hasEmoji) {
                    violations += "Structural emoji found in $normalizedPath"
                }
            }

        assertTrue(violations.isEmpty(), "Design system hygiene violations:\n${violations.joinToString("\n")}")
    }

    @Test
    fun all49Builtins_resolveCleanlyAndSignaturePresetsPassWcagAaContrast() = runTest {
        val reader = fileReader()
        val themeRepo = ThemeRepository(reader)
        val staticRepo = StaticContentRepository(reader)

        val lightThemes = themeRepo.resolveAllBuiltins(useDark = false)
        val darkThemes = themeRepo.resolveAllBuiltins(useDark = true)
        assertTrue(lightThemes.size >= 49, "Expected >= 49 builtin themes, found ${lightThemes.size}")
        assertTrue(darkThemes.size == lightThemes.size)

        val signatures = setOf("giay-do", "lich-bloc", "muc-dem")
        lightThemes.filter { it.id in signatures }.forEach { theme ->
            val paperContrast = contrastRatio(theme.palette.ink, theme.palette.paper)
            val surfaceContrast = contrastRatio(theme.palette.onSurface, theme.palette.surface)
            assertTrue(
                paperContrast >= 4.5,
                "Theme ${theme.id} ink-on-paper contrast $paperContrast < 4.5",
            )
            assertTrue(
                surfaceContrast >= 4.5,
                "Theme ${theme.id} onSurface-on-surface contrast $surfaceContrast < 4.5",
            )
        }

        val licenses = staticRepo.getLicenses()
        assertTrue(licenses.size >= 300, "Expected >= 300 OSS licenses, found ${licenses.size}")
    }

    private fun contrastRatio(argb1: Long, argb2: Long): Double {
        val l1 = relativeLuminance(argb1)
        val l2 = relativeLuminance(argb2)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    private fun relativeLuminance(argb: Long): Double {
        val r = linearize(((argb shr 16) and 0xFF).toDouble() / 255.0)
        val g = linearize(((argb shr 8) and 0xFF).toDouble() / 255.0)
        val b = linearize((argb and 0xFF).toDouble() / 255.0)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearize(channel: Double): Double =
        if (channel <= 0.03928) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
}
