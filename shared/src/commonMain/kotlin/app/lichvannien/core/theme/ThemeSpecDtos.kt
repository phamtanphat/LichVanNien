package app.lichvannien.core.theme

import kotlinx.serialization.Serializable

@Serializable
data class BuiltinThemeIndex(
    val builtins: List<String> = emptyList(),
)

@Serializable
data class ForbiddenRect(
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int,
    val why: String = "",
)

@Serializable
data class GridSpec(
    val cols: Int = 12,
    val maxRows: Int = 24,
    val maxComponents: Int = 12,
    val rowMinHeightDp: Int = 16,
    val forbidden: List<ForbiddenRect> = emptyList(),
)

@Serializable
data class ComponentSpec(
    val type: String,
    val action: String = "NONE",
    val minColSpan: Int = 1,
    val minRowSpan: Int = 1,
    val styleKeys: List<String> = emptyList(),
)

@Serializable
data class SlotsSpec(
    val formatVersion: Int = 2,
    val grid: GridSpec = GridSpec(),
    val components: List<ComponentSpec> = emptyList(),
    val fonts: List<String> = emptyList(),
    val colorTokens: List<String> = emptyList(),
    val patterns: List<String> = emptyList(),
)

@Serializable
data class ClampRange(
    val min: Double,
    val max: Double,
)

@Serializable
data class ContrastRule(
    val pass: Double = 4.5,
    val warn: Double = 3.0,
)

@Serializable
data class ThemeRulesSpec(
    val formatVersion: Int = 1,
    val clamps: Map<String, ClampRange> = emptyMap(),
    val contrast: ContrastRule = ContrastRule(),
)

@Serializable
data class LocalizedText(
    val vi: String = "",
    val en: String? = null,
) {
    fun forLocale(locale: String): String =
        if (locale.startsWith("en", ignoreCase = true) && !en.isNullOrBlank()) en else vi
}

@Serializable
data class RawThemeColors(
    val paper: String? = null,
    val paperShade: String? = null,
    val ink: String? = null,
    val inkFaint: String? = null,
    val vermilion: String? = null,
    val seal: String? = null,
    val jade: String? = null,
    val gold: String? = null,
    val divider: String? = null,
    val surface: String? = null,
    val onSurface: String? = null,
)

@Serializable
data class RawTypographyScale(
    val dayNumber: Double? = null,
    val body: Double? = null,
)

@Serializable
data class RawTypography(
    val fontDisplay: String? = null,
    val fontBody: String? = null,
    val scale: RawTypographyScale? = null,
)

@Serializable
data class RawTexture(
    val grainAlpha: Double? = null,
    val stainAlpha: Double? = null,
    val inkBleed: Double? = null,
    val tornEdge: Boolean? = null,
    val pattern: String? = null,
    val patternAlpha: Double? = null,
    val patternScale: Double? = null,
)

@Serializable
data class RawShapes(
    val cornerRadius: Double? = null,
    val borderWidth: Double? = null,
    val dividerWidth: Double? = null,
)

@Serializable
data class RawComponentStyle(
    val color: String? = null,
    val font: String? = null,
    val scale: Double? = null,
    val weight: String? = null,
    val opacity: Double? = null,
    val align: String? = null,
    val rotation: Int? = null,
    val thickness: Double? = null,
    val src: String? = null,
)

@Serializable
data class RawComponentBlock(
    val type: String,
    val col: Int? = null,
    val row: Int? = null,
    val colSpan: Int? = null,
    val rowSpan: Int? = null,
    val style: RawComponentStyle? = null,
)

@Serializable
data class RawTodayV1Layout(
    val header: List<RawComponentBlock> = emptyList(),
    val hero: List<RawComponentBlock> = emptyList(),
    val lunar: List<RawComponentBlock> = emptyList(),
    val info: List<RawComponentBlock> = emptyList(),
    val footer: List<RawComponentBlock> = emptyList(),
)

@Serializable
data class RawLayout(
    val rows: Int? = null,
    val today: RawTodayV1Layout? = null,
    val phone: List<RawComponentBlock>? = null,
    val tablet: List<RawComponentBlock>? = null,
    val imagePhone: List<RawComponentBlock>? = null,
)

@Serializable
data class RawThemeSpec(
    val formatVersion: Int = 1,
    val id: String,
    val name: LocalizedText = LocalizedText(),
    val author: String? = null,
    val license: String? = null,
    val description: LocalizedText = LocalizedText(),
    val isDark: Boolean = false,
    val basedOn: String? = null,
    val colors: RawThemeColors? = null,
    val darkVariant: RawThemeColors? = null,
    val typography: RawTypography? = null,
    val texture: RawTexture? = null,
    val shapes: RawShapes? = null,
    val layout: RawLayout? = null,
)

// --- Resolved immutable runtime models ---

data class ResolvedColorPalette(
    val paper: Long,
    val paperShade: Long,
    val ink: Long,
    val inkFaint: Long,
    val vermilion: Long,
    val seal: Long,
    val jade: Long,
    val gold: Long,
    val divider: Long,
    val surface: Long,
    val onSurface: Long,
)

data class ResolvedTypography(
    val fontDisplay: String,
    val fontBody: String,
    val dayNumberScale: Float,
    val bodyScale: Float,
)

data class ResolvedTexture(
    val grainAlpha: Float,
    val stainAlpha: Float,
    val inkBleed: Float,
    val tornEdge: Boolean,
    val pattern: String?,
    val patternAlpha: Float,
    val patternScale: Float,
)

data class ResolvedShapes(
    val cornerRadiusDp: Float,
    val borderWidthDp: Float,
    val dividerWidthDp: Float,
)

data class GridBlock(
    val type: String,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int,
    val colorToken: String? = null,
    val fontSlug: String? = null,
    val scale: Float = 1f,
    val weight: String? = null,
    val opacity: Float = 1f,
    val align: String = "center",
    val rotationDeg: Int = 0,
    val thicknessDp: Float = 1f,
    val src: String? = null,
)

data class ResolvedTheme(
    val id: String,
    val name: LocalizedText,
    val description: LocalizedText,
    val isDark: Boolean,
    val palette: ResolvedColorPalette,
    val typography: ResolvedTypography,
    val texture: ResolvedTexture,
    val shapes: ResolvedShapes,
    val phoneBlocks: List<GridBlock>,
    val tabletBlocks: List<GridBlock>?,
    val warnings: List<String> = emptyList(),
)
