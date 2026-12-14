package app.lichvannien.ui.month

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

private val WEEKDAY_HEADERS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
private const val GRID_ROWS = 6
private const val GRID_COLS = 7
private const val ADJACENT_MONTH_ALPHA = 0.45f

@Composable
fun MonthPane(
    yearMonth: YearMonthKey,
    selectedDate: IsoDate,
    todayDate: IsoDate,
    loadMonthGrid: suspend (YearMonthKey) -> MonthGridData,
    onSelectDate: (IsoDate) -> Unit,
    onSubtitleResolved: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    var gridData by remember(yearMonth) { mutableStateOf<MonthGridData?>(null) }

    LaunchedEffect(yearMonth) {
        val loaded = loadMonthGrid(yearMonth)
        gridData = loaded
        onSubtitleResolved(loaded.lunarRangeSubtitle)
    }

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceSm, vertical = layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            WeekdayHeaderStrip()

            val data = gridData
            if (data == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(layout.dp(312f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colors.vermilion)
                }
            } else {
                MonthMatrix(
                    cells = data.cells,
                    selectedDate = selectedDate,
                    todayDate = todayDate,
                    onSelectDate = onSelectDate,
                )
            }
        }
    }
}

@Composable
private fun WeekdayHeaderStrip() {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = layout.spaceXs),
    ) {
        WEEKDAY_HEADERS.forEachIndexed { idx, label ->
            val isSunday = idx == GRID_COLS - 1
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSunday) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = layout.sp(12f),
                ),
                color = if (isSunday) colors.vermilion else colors.inkFaint,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MonthMatrix(
    cells: List<MonthCellModel>,
    selectedDate: IsoDate,
    todayDate: IsoDate,
    onSelectDate: (IsoDate) -> Unit,
) {
    val layout = LocalAutoLayout.current
    Column(verticalArrangement = Arrangement.spacedBy(layout.dp(2f))) {
        for (row in 0 until GRID_ROWS) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.dp(2f)),
            ) {
                for (col in 0 until GRID_COLS) {
                    val cell = cells[row * GRID_COLS + col]
                    MonthDayCell(
                        cell = cell,
                        isSelected = cell.date == selectedDate,
                        isToday = cell.date == todayDate,
                        onClick = { onSelectDate(cell.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private data class CellVisualStyle(
    val background: Color,
    val border: BorderStroke?,
    val solarColor: Color,
    val lunarColor: Color,
    val markerColor: Color,
)

@Composable
private fun resolveCellVisualStyle(
    cell: MonthCellModel,
    isSelected: Boolean,
    isToday: Boolean,
): CellVisualStyle {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val background = when {
        isSelected -> colors.vermilion
        isToday -> colors.vermilion.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val border = when {
        isSelected && isToday -> BorderStroke(layout.dp(2f), colors.gold)
        isToday -> BorderStroke(layout.selectedBorderStrokeWidth, colors.vermilion)
        else -> null
    }
    val solarColor = when {
        isSelected -> colors.paper
        cell.isSunday -> colors.vermilion
        else -> colors.ink
    }
    val lunarColor = when {
        isSelected -> colors.paper.copy(alpha = 0.90f)
        cell.isLunarMonthStart -> colors.vermilion
        cell.isFullMoon -> colors.gold
        else -> colors.inkFaint
    }
    val markerColor = when {
        isSelected -> colors.paper
        cell.hasHoliday -> colors.vermilion
        else -> colors.gold
    }
    return CellVisualStyle(background, border, solarColor, lunarColor, markerColor)
}

@Composable
private fun MonthDayCell(
    cell: MonthCellModel,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val shape = RoundedCornerShape(layout.dp(8f))
    val style = resolveCellVisualStyle(cell, isSelected, isToday)
    val qualityText = if (cell.isHoangDao) "Ngày Hoàng Đạo" else "Ngày thường"
    val cellA11y = "Ngày ${cell.date.day}/${cell.date.month}, Âm lịch ${cell.lunarLabel}, $qualityText"

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = layout.dp(52f))
            .alpha(if (cell.inCurrentMonth || isSelected) 1f else ADJACENT_MONTH_ALPHA)
            .clip(shape)
            .background(style.background)
            .let { mod -> if (style.border != null) mod.border(style.border, shape) else mod }
            .semantics { contentDescription = cellA11y }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = layout.dp(3f), vertical = layout.spaceXs),
    ) {
        if (cell.isHoangDao) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(layout.dp(5f))
                    .clip(CircleShape)
                    .background(if (isSelected) colors.paper else colors.jade),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.dp(1f)),
        ) {
            Text(
                text = cell.date.day.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = layout.sp(15f),
                    fontFeatureSettings = "tnum",
                ),
                color = style.solarColor,
                maxLines = 1,
            )
            Text(
                text = cell.lunarLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (cell.isLunarMonthStart) FontWeight.Bold else FontWeight.Medium,
                    fontSize = layout.sp(10f, minSp = 10f),
                    fontFeatureSettings = "tnum",
                ),
                color = style.lunarColor,
                maxLines = 1,
            )
            MonthCellMarkerBar(visible = cell.hasMarker, color = style.markerColor)
        }
    }
}

@Composable
private fun MonthCellMarkerBar(visible: Boolean, color: Color) {
    val layout = LocalAutoLayout.current
    if (visible) {
        Box(
            modifier = Modifier
                .width(layout.dp(16f))
                .height(layout.dp(2f))
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .background(color),
        )
    } else {
        Spacer(Modifier.height(layout.dp(2f)))
    }
}
