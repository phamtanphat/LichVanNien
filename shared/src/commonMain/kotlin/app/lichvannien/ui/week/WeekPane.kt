package app.lichvannien.ui.week

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun WeekPane(
    weekIndex: Int,
    selectedDate: IsoDate,
    todayDate: IsoDate,
    loadWeekSummary: suspend (Int) -> WeekSummaryModel,
    onSelectDate: (IsoDate) -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    var summary by remember(weekIndex) { mutableStateOf<WeekSummaryModel?>(null) }

    LaunchedEffect(weekIndex) {
        summary = loadWeekSummary(weekIndex)
    }

    val model = summary
    if (model == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Đang tải lịch tuần...", style = MaterialTheme.typography.bodySmall, color = colors.inkFaint)
        }
        return
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        // 7-day horizontal selector strip (T2..CN)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.screenHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            model.days.forEach { row ->
                WeekDaySelectorPill(
                    row = row,
                    isSelected = row.isInSupportedRange && row.date == selectedDate,
                    isToday = row.isInSupportedRange && row.date == todayDate,
                    onClick = { if (row.isInSupportedRange) onSelectDate(row.date) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 7-day vertical agenda cards
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = layout.screenHorizontalPadding,
                vertical = layout.spaceSm,
            ),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            items(
                items = model.days.filter { it.isInSupportedRange },
                key = { it.date.jdn },
            ) { row ->
                WeekAgendaDayCard(
                    row = row,
                    isSelected = row.date == selectedDate,
                    isToday = row.date == todayDate,
                    onClick = {
                        onSelectDate(row.date)
                        onOpenDayDetail(row.date)
                    },
                )
            }
            item(key = "bottom-spacer") {
                Spacer(Modifier.height(layout.spaceLg))
            }
        }
    }
}

@Composable
private fun WeekDaySelectorPill(
    row: WeekDayRowModel,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val bgColor = when {
        isSelected -> colors.vermilion
        isToday -> colors.vermilion.copy(alpha = 0.10f)
        else -> colors.surface
    }
    val border = when {
        isSelected -> BorderStroke(layout.selectedBorderStrokeWidth, colors.vermilion)
        isToday -> BorderStroke(layout.selectedBorderStrokeWidth, colors.vermilion)
        else -> BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f))
    }
    val solarTextColor = when {
        isSelected -> colors.paper
        row.slotOffset == 6 -> colors.vermilion
        else -> colors.ink
    }
    val subTextColor = when {
        isSelected -> colors.paper.copy(alpha = 0.9f)
        row.lunar.day == 1 -> colors.vermilion
        else -> colors.inkFaint
    }

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = bgColor,
        border = border,
        modifier = modifier
            .defaultMinSize(minHeight = layout.dp(58f))
            .alpha(if (row.isInSupportedRange) 1f else 0.35f)
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(enabled = row.isInSupportedRange, role = Role.Tab, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = layout.spaceXs, horizontal = layout.dp(2f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
        ) {
            Text(
                text = row.shortWeekdayLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = layout.sp(10f)),
                color = if (isSelected) colors.paper.copy(alpha = 0.88f) else colors.inkFaint,
                maxLines = 1,
            )
            Text(
                text = row.date.day.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = solarTextColor,
                maxLines = 1,
            )
            Text(
                text = row.lunarSubscript,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = layout.sp(10f),
                    fontFeatureSettings = "tnum",
                ),
                color = subTextColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeekAgendaDayCard(
    row: WeekDayRowModel,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val border = when {
        isSelected -> BorderStroke(layout.selectedBorderStrokeWidth, colors.vermilion)
        isToday -> BorderStroke(layout.borderStrokeWidth, colors.vermilion.copy(alpha = 0.6f))
        else -> BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.8f))
    }

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    Text(
                        text = "${row.date.weekdayVi()} · ${row.date.day.toString().padStart(2, '0')}/" +
                            row.date.month.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (row.date.isSunday) colors.vermilion else colors.ink,
                    )
                    if (isToday) {
                        Text(
                            text = "Hôm nay",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.vermilion,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.dp(5f)),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (row.isHoangDao) colors.jade else colors.seal,
                        modifier = Modifier.size(layout.dp(6f)),
                    ) {}
                    Text(
                        text = "${row.dayCanChi} · ${row.deityName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = if (row.isHoangDao) colors.jade else colors.inkFaint,
                    )
                }
            }

            Text(
                text = "Âm lịch: ${row.lunar.formatShortVi()} · Giờ tốt: ${row.topGoodHours.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.inkFaint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (row.holidayNames.isNotEmpty() || row.userItemCount > 0) {
                val badges = buildList {
                    addAll(row.holidayNames)
                    if (row.userItemCount > 0) add("${row.userItemCount} mục cá nhân")
                }
                Text(
                    text = badges.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.vermilion,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
