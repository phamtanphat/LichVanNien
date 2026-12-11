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
            if (knownTypes.isNotEmpty() && raw.type !in knownTypes) {
                warnings += "WARN_COMPONENT_UNKNOWN:${raw.type}"
                continue
            }
            val col = raw.col ?: continue
            val row = raw.row ?: continue
            val colSpan = (raw.colSpan ?: 1).coerceAtLeast(1)
            val rowSpan = (raw.rowSpan ?: 1).coerceAtLeast(1)

            if (col < 0 || row < 0 || col + colSpan > cols || row + rowSpan > maxRows) {
                warnings += "ERR_GRID_OUT_OF_BOUNDS:${raw.type}"
                continue
            }
            if (touchesForbidden(col, row, colSpan, rowSpan, slots.grid.forbidden)) {
                warnings += "ERR_GRID_FORBIDDEN_CELL:${raw.type}"
                continue
            }
            if (overlapsOccupied(col, row, colSpan, rowSpan, occupied)) {
                warnings += "ERR_GRID_OVERLAP:${raw.type}"
                continue
            }

            for (r in row until row + rowSpan) {
                for (c in col until col + colSpan) {
                    occupied[r][c] = true
                }
            }

            val st = raw.style
            val scale = st?.scale?.let { clampDouble("component.style.scale", it, rules, warnings) } ?: 1f
            val opacity = st?.opacity?.let { clampDouble("component.style.opacity", it, rules, warnings) } ?: 1f
            val font = st?.font?.let { validateFontSlug(it, "inter", slots, warnings) }
            val rotation = if (raw.type == "divider" || raw.type == "spacer") 0 else snapRotation(st?.rotation)

            accepted += GridBlock(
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
        return accepted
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
