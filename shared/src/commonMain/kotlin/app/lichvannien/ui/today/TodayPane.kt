package app.lichvannien.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.lichvannien.core.lunar.DayAlmanac
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.theme.GridBlock
import app.lichvannien.perf.PerfTierDetector
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme
import app.lichvannien.ui.theme.paperTexture
import app.lichvannien.ui.theme.tornPaperTopEdge

@Composable
fun TodayPane(
    date: IsoDate,
    loadAlmanac: suspend (IsoDate) -> DayAlmanac,
    onBlockClick: (GridBlock) -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalLichTheme.current
    val layout = LocalAutoLayout.current
    val colors = themeState.colors
    val texture = themeState.theme.texture
    val perfTier = remember { PerfTierDetector.detect() }

    var dayAlmanac by remember(date) { mutableStateOf<DayAlmanac?>(null) }

    LaunchedEffect(date) {
        dayAlmanac = loadAlmanac(date)
    }

    val blocks = remember(
        themeState.theme.id,
        themeState.theme.phoneBlocks,
        themeState.theme.tabletBlocks,
        layout.useTabletBlocks,
    ) {
        val preferred = if (layout.useTabletBlocks) {
            themeState.theme.tabletBlocks?.takeIf { it.isNotEmpty() }
                ?: themeState.theme.phoneBlocks
        } else {
            themeState.theme.phoneBlocks
        }
        preferred.ifEmpty { defaultCalmBlocks() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .paperTexture(
                inkColor = colors.ink,
                grainAlpha = texture.grainAlpha,
                perfTier = perfTier,
            )
            .tornPaperTopEdge(
                dividerColor = colors.divider,
                enabled = texture.tornEdge,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        val data = dayAlmanac
        if (data == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.vermilion)
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = layout.contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = layout.screenHorizontalPadding,
                        vertical = layout.screenVerticalPadding,
                    ),
            ) {
                LayoutRenderer(
                    blocks = blocks,
                    almanac = data,
                    onBlockClick = onBlockClick,
                    rowMinHeight = layout.gridRowMinHeight,
                )
                Spacer(Modifier.height(layout.bottomOverlayClearance))
            }
        }
    }
}

private fun defaultCalmBlocks(): List<GridBlock> = listOf(
    GridBlock("month-year", col = 2, row = 0, colSpan = 8, rowSpan = 1, align = "center"),
    GridBlock("weekday", col = 2, row = 1, colSpan = 8, rowSpan = 1, align = "center"),
    GridBlock("day-number", col = 0, row = 2, colSpan = 12, rowSpan = 6, align = "center"),
    GridBlock("holiday-banner", col = 0, row = 8, colSpan = 12, rowSpan = 1, align = "center"),
    GridBlock("lunar-date", col = 0, row = 9, colSpan = 12, rowSpan = 1, align = "center"),
    GridBlock("can-chi", col = 0, row = 10, colSpan = 12, rowSpan = 1, align = "center"),
    GridBlock("solar-term", col = 0, row = 11, colSpan = 12, rowSpan = 1, align = "center"),
    GridBlock("good-hours", col = 0, row = 12, colSpan = 12, rowSpan = 3, align = "start"),
    GridBlock("divider", col = 0, row = 15, colSpan = 12, rowSpan = 1),
    GridBlock("quote", col = 0, row = 16, colSpan = 12, rowSpan = 2, align = "center"),
)
