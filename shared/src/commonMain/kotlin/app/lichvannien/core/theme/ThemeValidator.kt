package app.lichvannien.core.theme

import kotlin.math.abs

/**
 * Validates and clamps theme parameters per `theme-rules.json` and `slots.v2.json`.
 * Clamps out-of-range numeric values with warnings rather than rejecting valid user themes.
 */
object ThemeValidator {
    private val VALID_ROTATIONS = intArrayOf(0, 90, 180, 270)

    fun clampDouble(
        key: String,
        value: Double,
        rules: ThemeRulesSpec,
        warnings: MutableList<String>,
    ): Float {
        val range = rules.clamps[key] ?: return value.toFloat()
        val clamped = value.coerceIn(range.min, range.max)
        if (clamped != value) {
            warnings += "WARN_VALUE_CLAMPED:$key"
        }
        return clamped.toFloat()
    }

    fun snapRotation(rawDeg: Int?): Int {
        if (rawDeg == null) return 0
        val normalized = ((rawDeg % 360) + 360) % 360
        return VALID_ROTATIONS.minBy { r ->
            val d = abs(normalized - r)
            minOf(d, 360 - d)
        }
    }

    fun validateFontSlug(
        slug: String?,
        defaultSlug: String,
        slots: SlotsSpec,
        warnings: MutableList<String>,
    ): String {
        if (slug.isNullOrBlank()) return defaultSlug
        return if (slots.fonts.isEmpty() || slug in slots.fonts) {
            slug
        } else {
            warnings += "WARN_FONT_SLUG_UNKNOWN:$slug"
            defaultSlug
        }
    }

    fun validateContrast(
        palette: ResolvedColorPalette,
        rules: ThemeRulesSpec,
        warnings: MutableList<String>,
    ) {
        val ratio = OkLab.wcagContrastRatio(palette.ink, palette.paper)
        when {
            ratio < rules.contrast.warn -> warnings += "WARN_CONTRAST_VERY_LOW:${formatRatio(ratio)}"
            ratio < rules.contrast.pass -> warnings += "WARN_CONTRAST_LOW:${formatRatio(ratio)}"
        }
    }

    fun validateGridBlocks(
        rawBlocks: List<RawComponentBlock>,
        slots: SlotsSpec,
        rules: ThemeRulesSpec,
        warnings: MutableList<String>,
    ): List<GridBlock> {
        val cols = slots.grid.cols
        val maxRows = slots.grid.maxRows
        val maxComponents = slots.grid.maxComponents
        val knownTypes = slots.components.associateBy { it.type }
        val occupied = Array(maxRows) { BooleanArray(cols) }
        val accepted = mutableListOf<GridBlock>()

        for (raw in rawBlocks) {
            if (accepted.size >= maxComponents) {
                warnings += "ERR_GRID_TOO_MANY"
                break
            }
            val block = validateSingleBlock(raw, slots, rules, knownTypes, occupied, warnings)
            if (block != null) {
                markOccupied(block, occupied)
                accepted += block
            }
        }
        return accepted
    }

    private fun validateSingleBlock(
        raw: RawComponentBlock,
        slots: SlotsSpec,
        rules: ThemeRulesSpec,
        knownTypes: Map<String, ComponentSpec>,
        occupied: Array<BooleanArray>,
        warnings: MutableList<String>,
    ): GridBlock? {
        if (knownTypes.isNotEmpty() && raw.type !in knownTypes) {
            warnings += "WARN_COMPONENT_UNKNOWN:${raw.type}"
            return null
        }
        val col = raw.col ?: return null
        val row = raw.row ?: return null
        val colSpan = (raw.colSpan ?: 1).coerceAtLeast(1)
        val rowSpan = (raw.rowSpan ?: 1).coerceAtLeast(1)

        val placementErr = placementError(raw.type, col, row, colSpan, rowSpan, slots.grid, occupied)
        if (placementErr != null) {
            warnings += placementErr
            return null
        }

        val st = raw.style
        val scale = st?.scale?.let { clampDouble("component.style.scale", it, rules, warnings) } ?: 1f
        val opacity = st?.opacity?.let { clampDouble("component.style.opacity", it, rules, warnings) } ?: 1f
        val font = st?.font?.let { validateFontSlug(it, "inter", slots, warnings) }
        val rotation = if (raw.type == "divider" || raw.type == "spacer") 0 else snapRotation(st?.rotation)

        return GridBlock(
            type = raw.type,
            col = col,
            row = row,
            colSpan = colSpan,
            rowSpan = rowSpan,
            colorToken = st?.color,
            fontSlug = font,
            scale = scale,
            weight = st?.weight,
            opacity = opacity,
            align = st?.align ?: "center",
            rotationDeg = rotation,
            thicknessDp = st?.thickness?.toFloat()?.coerceIn(0.5f, 4f) ?: 1f,
            src = st?.src,
        )
    }

    private fun placementError(
        type: String,
        col: Int,
        row: Int,
        colSpan: Int,
        rowSpan: Int,
        grid: GridSpec,
        occupied: Array<BooleanArray>,
    ): String? = when {
        isOutOfBounds(col, row, colSpan, rowSpan, grid) -> "ERR_GRID_OUT_OF_BOUNDS:$type"
        touchesForbidden(col, row, colSpan, rowSpan, grid.forbidden) -> "ERR_GRID_FORBIDDEN_CELL:$type"
        overlapsOccupied(col, row, colSpan, rowSpan, occupied) -> "ERR_GRID_OVERLAP:$type"
        else -> null
    }

    private fun isOutOfBounds(col: Int, row: Int, colSpan: Int, rowSpan: Int, grid: GridSpec): Boolean {
        val negative = col < 0 || row < 0
        val overflow = col + colSpan > grid.cols || row + rowSpan > grid.maxRows
        return negative || overflow
    }

    private fun markOccupied(block: GridBlock, occupied: Array<BooleanArray>) {
        for (r in block.row until block.row + block.rowSpan) {
            for (c in block.col until block.col + block.colSpan) {
                occupied[r][c] = true
            }
        }
    }

    private fun touchesForbidden(
        col: Int,
        row: Int,
        colSpan: Int,
        rowSpan: Int,
        forbidden: List<ForbiddenRect>,
    ): Boolean = forbidden.any { f ->
        col < f.col + f.colSpan &&
            col + colSpan > f.col &&
            row < f.row + f.rowSpan &&
            row + rowSpan > f.row
    }

    private fun overlapsOccupied(
        col: Int,
        row: Int,
        colSpan: Int,
        rowSpan: Int,
        occupied: Array<BooleanArray>,
    ): Boolean {
        for (r in row until row + rowSpan) {
            for (c in col until col + colSpan) {
                if (occupied[r][c]) return true
            }
        }
        return false
    }

    private fun formatRatio(ratio: Double): String {
        val rounded = (ratio * 10.0).toInt() / 10.0
        return "$rounded"
    }
}
