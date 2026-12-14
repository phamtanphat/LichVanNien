package app.lichvannien.ui.layout

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AutoLayoutTest {

    @Test
    fun compactPhoneUsesBottomBarAndFullContentWidth() {
        val layout = AutoLayout.fromViewport(
            availableWidth = 360.dp,
            availableHeight = 800.dp,
        )

        assertEquals(WindowWidthClass.Compact, layout.widthClass)
        assertFalse(layout.isTablet)
        assertFalse(layout.useSideNavRail)
        assertFalse(layout.useTabletBlocks)
        assertFalse(layout.useTwoPaneSplit)
        assertEquals(0.dp, layout.navRailWidth)
        assertEquals(360.dp, layout.contentMaxWidth)
        assertTrue(layout.minTouchTarget >= 48.dp)
        assertTrue(layout.cornerActionSize >= 48.dp)
    }

    @Test
    fun mediumTabletUsesSideRailAndProportionalContentWidth() {
        val layout = AutoLayout.fromViewport(
            availableWidth = 768.dp,
            availableHeight = 1024.dp,
        )

        assertEquals(WindowWidthClass.Medium, layout.widthClass)
        assertTrue(layout.isTablet)
        assertTrue(layout.useSideNavRail)
        assertTrue(layout.useTabletBlocks)
        assertTrue(layout.navRailWidth > 0.dp)
        val remaining = layout.availableWidth - layout.navRailWidth
        assertTrue(layout.contentMaxWidth < remaining)
        assertTrue(layout.contentMaxWidth > remaining * 0.5f)
    }

    @Test
    fun expandedTabletLandscapeScalesMonotonicallyAbovePhone() {
        val phone = AutoLayout.fromViewport(390.dp, 844.dp)
        val tablet = AutoLayout.fromViewport(1280.dp, 800.dp)

        assertEquals(WindowWidthClass.Expanded, tablet.widthClass)
        assertTrue(tablet.isLandscape)
        assertTrue(tablet.scaleFactor > phone.scaleFactor)
        assertTrue(tablet.fontScaleMultiplier > phone.fontScaleMultiplier)
        assertTrue(tablet.contentMaxWidth > phone.contentMaxWidth)
        assertTrue(tablet.screenHorizontalPadding > phone.screenHorizontalPadding)
    }

    @Test
    fun fontScalingEnforcesMinimumReadableFloor() {
        val small = AutoLayout.fromViewport(320.dp, 568.dp)

        assertTrue(small.sp(8f).value >= 10f)
        assertTrue(small.sp(10f).value >= 10f)
        assertTrue(small.minTouchTarget >= 48.dp)
        assertTrue(small.cornerActionSize >= 48.dp)
    }
}
