package app.lichvannien.core.theme

/**
 * Resolves a [RawThemeSpec] by deep-merging its `basedOn` chain, applying `darkVariant`
 * (with clean fallback when partial tokens like `gold` are omitted), migrating v1 layouts
 * to v2 `12×24` grids, and running [ThemeValidator].
 */
class ThemeResolver(
    private val slots: SlotsSpec,
    private val rules: ThemeRulesSpec,
) {
    fun resolve(
        themeId: String,
        allRawThemes: Map<String, RawThemeSpec>,
        useDark: Boolean,
    ): ResolvedTheme {
        val chain = collectInheritanceChain(themeId, allRawThemes)
        val leaf = chain.last()
        val warnings = mutableListOf<String>()

        val mergedLightColors = mergeColors(chain.mapNotNull { it.colors })
        val mergedDarkColors = mergeColors(chain.mapNotNull { it.darkVariant })
        val effectiveDark = leaf.isDark || useDark
        val effectiveRawColors = if (useDark && !leaf.isDark && chain.any { it.darkVariant != null }) {
            mergeColors(listOf(mergedLightColors, mergedDarkColors))
        } else {
            mergedLightColors
        }

        val palette = toResolvedPalette(effectiveRawColors, effectiveDark)
        ThemeValidator.validateContrast(palette, rules, warnings)

        val mergedTypo = mergeTypography(chain.mapNotNull { it.typography })
        val typography = ResolvedTypography(
            fontDisplay = ThemeValidator.validateFontSlug(mergedTypo.fontDisplay, "inter", slots, warnings),
            fontBody = ThemeValidator.validateFontSlug(mergedTypo.fontBody, "inter", slots, warnings),
            dayNumberScale = ThemeValidator.clampDouble(
                "typography.scale.dayNumber",
                mergedTypo.scale?.dayNumber ?: 1.0,
                rules,
                warnings,
            ),
            bodyScale = ThemeValidator.clampDouble(
                "typography.scale.body",
                mergedTypo.scale?.body ?: 1.0,
                rules,
                warnings,
            ),
        )

        val mergedTex = mergeTexture(chain.mapNotNull { it.texture })
        val texture = ResolvedTexture(
            grainAlpha = ThemeValidator.clampDouble("texture.grainAlpha", mergedTex.grainAlpha ?: 0.04, rules, warnings),
            stainAlpha = ThemeValidator.clampDouble("texture.stainAlpha", mergedTex.stainAlpha ?: 0.02, rules, warnings),
            inkBleed = ThemeValidator.clampDouble("texture.inkBleed", mergedTex.inkBleed ?: 0.3, rules, warnings),
            tornEdge = mergedTex.tornEdge ?: false,
            pattern = mergedTex.pattern,
            patternAlpha = ThemeValidator.clampDouble("texture.patternAlpha", mergedTex.patternAlpha ?: 0.0, rules, warnings),
            patternScale = ThemeValidator.clampDouble("texture.patternScale", mergedTex.patternScale ?: 1.0, rules, warnings),
        )

        val mergedShapes = mergeShapes(chain.mapNotNull { it.shapes })
        val shapes = ResolvedShapes(
            cornerRadiusDp = ThemeValidator.clampDouble("shapes.cornerRadius", mergedShapes.cornerRadius ?: 16.0, rules, warnings),
            borderWidthDp = ThemeValidator.clampDouble("shapes.borderWidth", mergedShapes.borderWidth ?: 1.0, rules, warnings),
            dividerWidthDp = ThemeValidator.clampDouble("shapes.dividerWidth", mergedShapes.dividerWidth ?: 1.0, rules, warnings),
        )

        val rawLayout = chain.asReversed().firstNotNullOfOrNull { it.layout }
        val rawPhoneBlocks = when {
            rawLayout?.phone != null -> rawLayout.phone
            rawLayout?.today != null -> GridMigration.migrateV1ToV2(rawLayout.today, slots.grid.maxRows)
            else -> defaultFallbackBlocks()
        }
        val phoneBlocks = ThemeValidator.validateGridBlocks(rawPhoneBlocks, slots, rules, warnings)
        val tabletBlocks = rawLayout?.tablet?.let {
            ThemeValidator.validateGridBlocks(it, slots, rules, warnings)
        }

        return ResolvedTheme(
            id = leaf.id,
            name = leaf.name,
            description = leaf.description,
            isDark = effectiveDark,
            palette = palette,
            typography = typography,
            texture = texture,
            shapes = shapes,
            phoneBlocks = phoneBlocks,
            tabletBlocks = tabletBlocks,
            warnings = warnings,
        )
    }

    private fun collectInheritanceChain(
        themeId: String,
        allRawThemes: Map<String, RawThemeSpec>,
    ): List<RawThemeSpec> {
        val visited = mutableSetOf<String>()
        val reversed = mutableListOf<RawThemeSpec>()
        var cursor: String? = themeId
        while (cursor != null && visited.add(cursor)) {
            val spec = allRawThemes[cursor] ?: break
            reversed += spec
            cursor = spec.basedOn
        }
        require(reversed.isNotEmpty()) { "Unknown theme id: $themeId" }
        return reversed.asReversed()
    }

    private fun mergeColors(list: List<RawThemeColors>): RawThemeColors =
        list.fold(RawThemeColors()) { acc, next ->
            RawThemeColors(
                paper = next.paper ?: acc.paper,
                paperShade = next.paperShade ?: acc.paperShade,
                ink = next.ink ?: acc.ink,
                inkFaint = next.inkFaint ?: acc.inkFaint,
                vermilion = next.vermilion ?: acc.vermilion,
                seal = next.seal ?: acc.seal,
                jade = next.jade ?: acc.jade,
                gold = next.gold ?: acc.gold,
                divider = next.divider ?: acc.divider,
                surface = next.surface ?: acc.surface,
                onSurface = next.onSurface ?: acc.onSurface,
            )
        }

    private fun mergeTypography(list: List<RawTypography>): RawTypography =
        list.fold(RawTypography()) { acc, next ->
            RawTypography(
                fontDisplay = next.fontDisplay ?: acc.fontDisplay,
                fontBody = next.fontBody ?: acc.fontBody,
                scale = RawTypographyScale(
                    dayNumber = next.scale?.dayNumber ?: acc.scale?.dayNumber,
                    body = next.scale?.body ?: acc.scale?.body,
                ),
            )
        }

    private fun mergeTexture(list: List<RawTexture>): RawTexture =
        list.fold(RawTexture()) { acc, next ->
            RawTexture(
                grainAlpha = next.grainAlpha ?: acc.grainAlpha,
                stainAlpha = next.stainAlpha ?: acc.stainAlpha,
                inkBleed = next.inkBleed ?: acc.inkBleed,
                tornEdge = next.tornEdge ?: acc.tornEdge,
                pattern = next.pattern ?: acc.pattern,
                patternAlpha = next.patternAlpha ?: acc.patternAlpha,
                patternScale = next.patternScale ?: acc.patternScale,
            )
        }

    private fun mergeShapes(list: List<RawShapes>): RawShapes =
        list.fold(RawShapes()) { acc, next ->
            RawShapes(
                cornerRadius = next.cornerRadius ?: acc.cornerRadius,
                borderWidth = next.borderWidth ?: acc.borderWidth,
                dividerWidth = next.dividerWidth ?: acc.dividerWidth,
            )
        }

    private fun toResolvedPalette(raw: RawThemeColors, isDark: Boolean): ResolvedColorPalette {
        fun col(hex: String?, fallbackLight: Long, fallbackDark: Long): Long =
            hex?.let(OkLab::parseHexArgb) ?: if (isDark) fallbackDark else fallbackLight

        return ResolvedColorPalette(
            paper = col(raw.paper, 0xFFF6F0E2, 0xFF1B1915),
            paperShade = col(raw.paperShade, 0xFFEAE2CF, 0xFF232019),
            ink = col(raw.ink, 0xFF33302A, 0xFFEFE7D5),
            inkFaint = col(raw.inkFaint, 0xFF716B60, 0xFF9C9484),
            vermilion = col(raw.vermilion, 0xFFB5453A, 0xFFDB7264),
            seal = col(raw.seal, 0xFF8E3229, 0xFFDA6F75),
            jade = col(raw.jade, 0xFF627156, 0xFF879577),
            gold = col(raw.gold, 0xFFB39247, 0xFFD4B460),
            divider = col(raw.divider, 0xFFD8CDB4, 0xFF3A352B),
            surface = col(raw.surface, 0xFFFBF7EC, 0xFF221F19),
            onSurface = col(raw.onSurface, 0xFF33302A, 0xFFEFE7D5),
        )
    }

    private fun defaultFallbackBlocks(): List<RawComponentBlock> = listOf(
        RawComponentBlock("month-year", col = 2, row = 0, colSpan = 8, rowSpan = 1),
        RawComponentBlock("weekday", col = 2, row = 1, colSpan = 8, rowSpan = 1),
        RawComponentBlock("day-number", col = 0, row = 2, colSpan = 12, rowSpan = 6),
        RawComponentBlock("lunar-date", col = 0, row = 8, colSpan = 12, rowSpan = 1),
        RawComponentBlock("can-chi", col = 0, row = 9, colSpan = 12, rowSpan = 1),
        RawComponentBlock("good-hours", col = 0, row = 10, colSpan = 12, rowSpan = 3),
        RawComponentBlock("quote", col = 0, row = 13, colSpan = 12, rowSpan = 2),
    )
}
