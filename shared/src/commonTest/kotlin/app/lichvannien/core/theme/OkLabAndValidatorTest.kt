package app.lichvannien.core.theme

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OkLabAndValidatorTest {

    private val defaultSlots = SlotsSpec(
        grid = GridSpec(
            cols = 12,
            maxRows = 24,
            maxComponents = 12,
            rowMinHeightDp = 16,
            forbidden = listOf(
                ForbiddenRect(0, 0, 2, 2, "menu"),
                ForbiddenRect(10, 0, 2, 2, "share"),
            ),
        ),
        components = listOf(
            ComponentSpec("month-year"),
            ComponentSpec("day-number"),
            ComponentSpec("divider"),
            ComponentSpec("spacer"),
            ComponentSpec("quote"),
        ),
        fonts = listOf("inter", "be-vietnam-pro", "playfair-display"),
    )

    private val defaultRules = ThemeRulesSpec(
        clamps = mapOf(
            "component.style.scale" to ClampRange(0.7, 1.4),
            "component.style.opacity" to ClampRange(0.2, 1.0),
            "texture.grainAlpha" to ClampRange(0.0, 0.25),
        ),
        contrast = ContrastRule(pass = 4.5, warn = 3.0),
    )

    @Test
    fun okLab_parseHexArgb_handlesRgbArgbAndRejectsMalformed() {
        // Arrange & Act & Assert
        assertEquals(0xFFF6F0E2L, OkLab.parseHexArgb("#F6F0E2"))
        assertEquals(0x80B5453AL, OkLab.parseHexArgb("#80B5453A"))
        assertEquals(0xFF33302AL, OkLab.parseHexArgb("  33302A  "))
        assertNull(OkLab.parseHexArgb("#FFF"))
        assertNull(OkLab.parseHexArgb("#GGGGGG"))
        assertNull(OkLab.parseHexArgb(""))
    }

    @Test
    fun okLab_wcagContrastRatio_matchesW3cReferenceValues() {
        // Arrange
        val black = 0xFF000000L
        val white = 0xFFFFFFFFL
        val giayDoInk = 0xFF33302AL
        val giayDoPaper = 0xFFF6F0E2L

        // Act
        val maxContrast = OkLab.wcagContrastRatio(black, white)
        val sameColor = OkLab.wcagContrastRatio(white, white)
        val giayDoContrast = OkLab.wcagContrastRatio(giayDoInk, giayDoPaper)

        // Assert
        assertTrue(abs(maxContrast - 21.0) < 0.01, "Black/White contrast must be 21:1, got $maxContrast")
        assertTrue(abs(sameColor - 1.0) < 0.001, "Same color contrast must be 1:1")
        assertTrue(giayDoContrast >= 10.0, "Giấy Dó ink/paper must exceed WCAG AAA, got $giayDoContrast")

        val lBlack = OkLab.argbToOkLab(black).l
        val lWhite = OkLab.argbToOkLab(white).l
        assertTrue(lBlack < lWhite, "OkLab lightness must increase from black to white")
    }

    @Test
    fun themeValidator_clampDouble_clampsBelowMinAboveMaxAndRecordsWarnings() {
        // Arrange
        val warnings = mutableListOf<String>()

        // Act
        val low = ThemeValidator.clampDouble("texture.grainAlpha", -0.5, defaultRules, warnings)
        val high = ThemeValidator.clampDouble("texture.grainAlpha", 0.9, defaultRules, warnings)
        val inside = ThemeValidator.clampDouble("texture.grainAlpha", 0.1, defaultRules, warnings)

        // Assert
        assertEquals(0.0f, low)
        assertEquals(0.25f, high)
        assertEquals(0.1f, inside)
        assertEquals(2, warnings.count { it == "WARN_VALUE_CLAMPED:texture.grainAlpha" })
    }

    @Test
    fun themeValidator_validateGridBlocks_rejectsForbiddenOverlapOutOfBoundsAndUnknown() {
        // Arrange
        val warnings = mutableListOf<String>()
        val rawBlocks = listOf(
            // Valid header block avoiding corners
            RawComponentBlock("month-year", col = 2, row = 0, colSpan = 8, rowSpan = 1, style = RawComponentStyle(scale = 2.5, opacity = 0.05, rotation = 85)),
            // Touches forbidden top-left (0..1, 0..1)
            RawComponentBlock("day-number", col = 0, row = 0, colSpan = 4, rowSpan = 2),
            // Touches forbidden top-right (10..11, 0..1)
            RawComponentBlock("quote", col = 9, row = 1, colSpan = 3, rowSpan = 2),
            // Overlaps first valid block
            RawComponentBlock("quote", col = 4, row = 0, colSpan = 4, rowSpan = 2),
            // Out of bounds (col 10 + span 4 > 12)
            RawComponentBlock("quote", col = 10, row = 5, colSpan = 4, rowSpan = 2),
            // Unknown component type
            RawComponentBlock("unknown-widget", col = 0, row = 5, colSpan = 4, rowSpan = 2),
            // Valid divider whose rotation must be forced to 0
            RawComponentBlock("divider", col = 0, row = 6, colSpan = 12, rowSpan = 1, style = RawComponentStyle(rotation = 90, font = "mystery-font")),
        )

        // Act
        val accepted = ThemeValidator.validateGridBlocks(rawBlocks, defaultSlots, defaultRules, warnings)

        // Assert
        assertEquals(2, accepted.size)
        assertEquals("month-year", accepted[0].type)
        assertEquals(1.4f, accepted[0].scale)
        assertEquals(0.2f, accepted[0].opacity)
        assertEquals(90, accepted[0].rotationDeg)
        assertEquals("divider", accepted[1].type)
        assertEquals(0, accepted[1].rotationDeg, "Divider rotation must be forced to 0")
        assertEquals("inter", accepted[1].fontSlug, "Unknown font slug must fall back to 'inter'")

        assertTrue(warnings.any { it == "ERR_GRID_FORBIDDEN_CELL:day-number" })
        assertTrue(warnings.any { it == "ERR_GRID_FORBIDDEN_CELL:quote" })
        assertTrue(warnings.any { it == "ERR_GRID_OVERLAP:quote" })
        assertTrue(warnings.any { it == "ERR_GRID_OUT_OF_BOUNDS:quote" })
        assertTrue(warnings.any { it == "WARN_COMPONENT_UNKNOWN:unknown-widget" })
        assertTrue(warnings.any { it == "WARN_FONT_SLUG_UNKNOWN:mystery-font" })
    }

    @Test
    fun themeValidator_validateContrast_emitsLowAndVeryLowWarnings() {
        // Arrange
        val lowContrastPalette = ResolvedColorPalette(
            paper = 0xFFFFFFFF, paperShade = 0xFFEEEEEE, ink = 0xFF888888, inkFaint = 0xFF999999,
            vermilion = 0xFFB5453A, seal = 0xFF8E3229, jade = 0xFF627156, gold = 0xFFB39247,
            divider = 0xFFDDDDDD, surface = 0xFFFFFFFF, onSurface = 0xFF888888,
        )
        val veryLowPalette = lowContrastPalette.copy(ink = 0xFFCCCCCC)
        val lowWarnings = mutableListOf<String>()
        val veryLowWarnings = mutableListOf<String>()

        // Act
        ThemeValidator.validateContrast(lowContrastPalette, defaultRules, lowWarnings)
        ThemeValidator.validateContrast(veryLowPalette, defaultRules, veryLowWarnings)

        // Assert
        assertTrue(lowWarnings.any { it.startsWith("WARN_CONTRAST_LOW:") })
        assertTrue(veryLowWarnings.any { it.startsWith("WARN_CONTRAST_VERY_LOW:") })
    }

    @Test
    fun themeResolver_cyclicBasedOnChain_terminatesSafelyWithoutInfiniteLoop() {
        // Arrange
        val resolver = ThemeResolver(defaultSlots, defaultRules)
        val cyclicMap = mapOf(
            "a" to RawThemeSpec(id = "a", basedOn = "b"),
            "b" to RawThemeSpec(id = "b", basedOn = "a"),
        )

        // Act
        val resolved = resolver.resolve("a", cyclicMap, useDark = false)

        // Assert
        assertEquals("a", resolved.id)
        assertTrue(resolved.phoneBlocks.isNotEmpty())
    }
}
