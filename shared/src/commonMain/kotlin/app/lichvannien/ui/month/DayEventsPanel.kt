package app.lichvannien.ui.month

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.db.UserItemKind
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

private const val QUICK_GOOD_HOURS_LIMIT = 3

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayEventsPanel(
    panel: SelectedDayPanelModel?,
    onOpenDayDetail: () -> Unit,
    onAddEvent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        if (panel == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(layout.spaceXl),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.vermilion)
            }
            return@Surface
        }

        val almanac = panel.almanac
        val isHoangDao = almanac.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO
        val qualityLabel = if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo"
        val qualityColor = if (isHoangDao) colors.jade else colors.inkFaint

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            PanelHeaderRow(
                solarTitle = "${almanac.solar.weekdayVi()}, ${almanac.solar.day.toString().padStart(2, '0')}/" +
                    "${almanac.solar.month.toString().padStart(2, '0')}/${almanac.solar.year}",
                lunarSubtitle = "${almanac.lunar.formatShortVi()} · Ngày ${almanac.fourPillars.day.label} · $qualityLabel",
                qualityColor = qualityColor,
                onOpenDayDetail = onOpenDayDetail,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.dp(6f)),
                verticalArrangement = Arrangement.spacedBy(layout.dp(6f)),
            ) {
                PanelPill(
                    text = "Tiết ${almanac.solarTerm.nameVi}",
                    textColor = colors.gold,
                    bgColor = colors.gold.copy(alpha = 0.12f),
                )
                almanac.goodHours.take(QUICK_GOOD_HOURS_LIMIT).forEach { slot ->
                    PanelPill(
                        text = "${slot.chiName} ${slot.rangeLabel}",
                        textColor = colors.ink,
                        bgColor = colors.paperShade.copy(alpha = 0.75f),
                    )
                }
            }

            HorizontalDivider(
                thickness = layout.borderStrokeWidth,
                color = colors.divider.copy(alpha = 0.6f),
            )

            DayItemsList(
                holidays = almanac.holidays.map { it.name },
                userItems = panel.userItems,
            )

            AddEventActionRow(onAddEvent = onAddEvent)
        }
    }
}

@Composable
private fun PanelHeaderRow(
    solarTitle: String,
    lunarSubtitle: String,
    qualityColor: Color,
    onOpenDayDetail: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = layout.spaceSm),
            verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
        ) {
            Text(
                text = solarTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = layout.sp(16f),
                ),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = lunarSubtitle,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = layout.sp(12.5f)),
                color = qualityColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            shape = RoundedCornerShape(layout.pillCornerRadius),
            color = colors.vermilion.copy(alpha = 0.10f),
            modifier = Modifier
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .clickable(role = Role.Button, onClick = onOpenDayDetail),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Chi tiết →",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.vermilion,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DayItemsList(
    holidays: List<String>,
    userItems: List<UserDayItem>,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    if (holidays.isEmpty() && userItems.isEmpty()) {
        Text(
            text = "Chưa có sự kiện hay ghi chú nào trong ngày này.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = layout.sp(13f)),
            color = colors.inkFaint,
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
        holidays.forEach { holidayName ->
            PanelItemRow(
                badge = "Ngày lễ",
                badgeColor = colors.vermilion,
                title = holidayName,
                subtitle = null,
            )
        }
        userItems.forEach { item ->
            val (badge, badgeColor) = when (item.kind) {
                UserItemKind.EVENT -> "Sự kiện" to colors.jade
                UserItemKind.TODO -> "Việc cần làm" to colors.gold
                UserItemKind.NOTE -> "Ghi chú" to colors.inkFaint
            }
            PanelItemRow(
                badge = badge,
                badgeColor = badgeColor,
                title = item.title,
                subtitle = item.subtitle,
            )
        }
    }
}

@Composable
private fun PanelItemRow(
    badge: String,
    badgeColor: Color,
    title: String,
    subtitle: String?,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        PanelPill(
            text = badge,
            textColor = badgeColor,
            bgColor = badgeColor.copy(alpha = 0.12f),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = layout.sp(13.5f),
                ),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AddEventActionRow(onAddEvent: () -> Unit) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paperShade.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onAddEvent),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Icon(
                imageVector = LichIcons.Plus,
                contentDescription = null,
                tint = colors.vermilion,
                modifier = Modifier.size(layout.dp(18f)),
            )
            Text(
                text = "Thêm sự kiện cho ngày này",
                style = MaterialTheme.typography.titleSmall.copy(fontSize = layout.sp(13.5f)),
                color = colors.ink,
            )
        }
    }
}

@Composable
private fun PanelPill(
    text: String,
    textColor: Color,
    bgColor: Color,
) {
    val layout = LocalAutoLayout.current
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(layout.pillCornerRadius))
            .padding(horizontal = layout.dp(10f), vertical = layout.spaceXs),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = layout.sp(11f),
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}
