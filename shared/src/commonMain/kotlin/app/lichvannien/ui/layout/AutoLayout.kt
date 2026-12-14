package app.lichvannien.ui.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

/**
 * Canonical Material 3 adaptive width classes for phone, foldable, and tablet viewports.
 */
enum class WindowWidthClass {
    Compact,
    Medium,
    Expanded,
}

/**
 * Canonical Material 3 adaptive height classes.
 */
enum class WindowHeightClass {
    Compact,
    Medium,
    Expanded,
}

/**
 * Centralized, viewport-driven auto-layout metrics computed dynamically from the live
 * container dimensions (`availableWidth`, `availableHeight`).
 *
 * UI screens should read dimensions, spacing, radii, and typography scale from
 * [LocalAutoLayout] instead of hardcoding dp/sp literals.
 */
@Immutable
data class AutoLayout(
    val availableWidth: Dp,
    val availableHeight: Dp,
    val widthClass: WindowWidthClass,
    val heightClass: WindowHeightClass,
    val isLandscape: Boolean,
    val scaleFactor: Float,
    val fontScaleMultiplier: Float,
    val useSideNavRail: Boolean,
    val useTabletBlocks: Boolean,
    val useTwoPaneSplit: Boolean,
    val primaryPaneWeight: Float,
    val secondaryPaneWeight: Float,
    val contentMaxWidth: Dp,
    val navRailWidth: Dp,
    val navBarCornerRadius: Dp,
    val navBarHorizontalPadding: Dp,
    val navBarVerticalPadding: Dp,
    val navItemCornerRadius: Dp,
    val navItemIconSize: Dp,
    val minTouchTarget: Dp,
    val cornerActionSize: Dp,
    val cornerActionIconSize: Dp,
    val cornerActionInset: Dp,
    val screenHorizontalPadding: Dp,
    val screenVerticalPadding: Dp,
    val bottomOverlayClearance: Dp,
    val gridRowMinHeight: Dp,
    val spaceXs: Dp,
    val spaceSm: Dp,
    val spaceMd: Dp,
    val spaceLg: Dp,
    val spaceXl: Dp,
    val cardCornerRadius: Dp,
    val surfaceCornerRadius: Dp,
    val pillCornerRadius: Dp,
    val borderStrokeWidth: Dp,
    val selectedBorderStrokeWidth: Dp,
) {
    val isTablet: Boolean
        get() = widthClass != WindowWidthClass.Compact

    /**
     * Scales a base dp measurement proportionally with the viewport [scaleFactor].
     */
    fun dp(base: Float): Dp = (base * scaleFactor).dp

    /**
     * Scales a base sp measurement proportionally with [fontScaleMultiplier],
     * enforcing the design system's minimum readable floor (`10.sp`).
     */
    fun sp(base: Float, minSp: Float = MIN_READABLE_FONT_SP): TextUnit =
        (base * fontScaleMultiplier).coerceAtLeast(minSp).sp

    companion object {
        private const val REFERENCE_WIDTH_DP = 390f
        private const val MEDIUM_WIDTH_BREAKPOINT_DP = 600f
        private const val TWO_PANE_WIDTH_BREAKPOINT_DP = 720f
        private const val EXPANDED_WIDTH_BREAKPOINT_DP = 840f
        private const val PRIMARY_PANE_WEIGHT = 0.55f
        private const val SECONDARY_PANE_WEIGHT = 0.45f
        private const val MEDIUM_HEIGHT_BREAKPOINT_DP = 480f
        private const val EXPANDED_HEIGHT_BREAKPOINT_DP = 900f
        private const val MIN_TOUCH_TARGET_DP = 48f
        private const val MIN_READABLE_FONT_SP = 10f
        private const val PILL_RADIUS_DP = 999f

        /**
         * Pure factory computing all responsive metrics from viewport dimensions.
         * Safe to call in unit tests without Compose runtime.
         */
        fun fromViewport(
            availableWidth: Dp,
            availableHeight: Dp,
        ): AutoLayout {
            val widthDp = availableWidth.value.coerceAtLeast(1f)
            val heightDp = availableHeight.value.coerceAtLeast(1f)

            val widthClass = when {
                widthDp >= EXPANDED_WIDTH_BREAKPOINT_DP -> WindowWidthClass.Expanded
                widthDp >= MEDIUM_WIDTH_BREAKPOINT_DP -> WindowWidthClass.Medium
                else -> WindowWidthClass.Compact
            }
            val heightClass = when {
                heightDp >= EXPANDED_HEIGHT_BREAKPOINT_DP -> WindowHeightClass.Expanded
                heightDp >= MEDIUM_HEIGHT_BREAKPOINT_DP -> WindowHeightClass.Medium
                else -> WindowHeightClass.Compact
            }
            val isLandscape = widthDp > heightDp
            val shortestSide = min(widthDp, heightDp)

            // Smooth proportional scaling anchored on shortest side (390dp phone baseline).
            val rawScale = shortestSide / REFERENCE_WIDTH_DP
            val scaleFactor = rawScale.coerceIn(0.85f, 1.35f)
            val fontScaleMultiplier = (1f + (scaleFactor - 1f) * 0.65f).coerceIn(0.90f, 1.25f)

            val useSideNavRail = widthClass != WindowWidthClass.Compact
            val useTabletBlocks = widthClass != WindowWidthClass.Compact
            val useTwoPaneSplit = widthDp >= TWO_PANE_WIDTH_BREAKPOINT_DP

            val navRailWidthDp = when (widthClass) {
                WindowWidthClass.Compact -> 0f
                WindowWidthClass.Medium -> (widthDp * 0.12f).coerceIn(80f, 96f)
                WindowWidthClass.Expanded -> (widthDp * 0.09f).coerceIn(88f, 108f)
            }

            // Available content width after subtracting side rail when present.
            val contentAreaWidth = (widthDp - navRailWidthDp).coerceAtLeast(1f)
            val contentMaxWidthDp = when (widthClass) {
                WindowWidthClass.Compact -> contentAreaWidth
                WindowWidthClass.Medium -> (contentAreaWidth * 0.86f).coerceAtMost(contentAreaWidth)
                WindowWidthClass.Expanded -> (contentAreaWidth * 0.72f).coerceAtMost(contentAreaWidth)
            }

            fun scaled(base: Float): Dp = (base * scaleFactor).dp

            val minTouchTarget = MIN_TOUCH_TARGET_DP.dp
            val cornerActionSize = (MIN_TOUCH_TARGET_DP * scaleFactor).coerceAtLeast(MIN_TOUCH_TARGET_DP).dp

            return AutoLayout(
                availableWidth = availableWidth,
                availableHeight = availableHeight,
                widthClass = widthClass,
                heightClass = heightClass,
                isLandscape = isLandscape,
                scaleFactor = scaleFactor,
                fontScaleMultiplier = fontScaleMultiplier,
                useSideNavRail = useSideNavRail,
                useTabletBlocks = useTabletBlocks,
                useTwoPaneSplit = useTwoPaneSplit,
                primaryPaneWeight = PRIMARY_PANE_WEIGHT,
                secondaryPaneWeight = SECONDARY_PANE_WEIGHT,
                contentMaxWidth = contentMaxWidthDp.dp,
                navRailWidth = navRailWidthDp.dp,
                navBarCornerRadius = scaled(24f),
                navBarHorizontalPadding = scaled(16f),
                navBarVerticalPadding = scaled(10f),
                navItemCornerRadius = scaled(16f),
                navItemIconSize = scaled(22f),
                minTouchTarget = minTouchTarget,
                cornerActionSize = cornerActionSize,
                cornerActionIconSize = scaled(20f),
                cornerActionInset = scaled(12f),
                screenHorizontalPadding = when (widthClass) {
                    WindowWidthClass.Compact -> scaled(16f)
                    WindowWidthClass.Medium -> scaled(24f)
                    WindowWidthClass.Expanded -> scaled(32f)
                },
                screenVerticalPadding = scaled(14f),
                bottomOverlayClearance = cornerActionSize + scaled(28f),
                gridRowMinHeight = scaled(16f),
                spaceXs = scaled(4f),
                spaceSm = scaled(8f),
                spaceMd = scaled(12f),
                spaceLg = scaled(16f),
                spaceXl = scaled(24f),
                cardCornerRadius = scaled(16f),
                surfaceCornerRadius = scaled(20f),
                pillCornerRadius = PILL_RADIUS_DP.dp,
                borderStrokeWidth = 1.dp,
                selectedBorderStrokeWidth = 1.5.dp,
            )
        }

        val Default: AutoLayout = fromViewport(
            availableWidth = REFERENCE_WIDTH_DP.dp,
            availableHeight = 844.dp,
        )
    }
}

val LocalAutoLayout = staticCompositionLocalOf { AutoLayout.Default }

/**
 * Measures the root viewport via [BoxWithConstraints] and provides an up-to-date
 * [AutoLayout] instance to all descendants via [LocalAutoLayout].
 */
@Composable
fun ProvideAutoLayout(
    modifier: Modifier = Modifier,
    content: @Composable (AutoLayout) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layout = remember(maxWidth, maxHeight) {
            AutoLayout.fromViewport(
                availableWidth = maxWidth,
                availableHeight = maxHeight,
            )
        }
        CompositionLocalProvider(LocalAutoLayout provides layout) {
            content(layout)
        }
    }
}
