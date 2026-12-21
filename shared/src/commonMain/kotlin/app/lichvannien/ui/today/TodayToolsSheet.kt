package app.lichvannien.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

private data class QuickThemeOption(
    val id: String,
    val label: String,
    val subtitle: String,
)

private val QUICK_THEME_OPTIONS = listOf(
    QuickThemeOption("giay-do", "Giấy Dó", "Ngà ấm, tinh gọn mặc định"),
    QuickThemeOption("lich-bloc", "Lịch Bloc", "Tờ lịch xé truyền thống"),
    QuickThemeOption("muc-dem", "Mực Đêm", "Nền tối dịu mắt ban đêm"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayToolsSheet(
    activeThemeId: String,
    onSelectTheme: (String) -> Unit,
    onJumpToday: () -> Unit,
    onOpenToolsHub: () -> Unit = {},
    onOpenConverter: () -> Unit = {},
    onOpenHolidays: () -> Unit = {},
    onOpenHours: () -> Unit = {},
    onOpenWeek: () -> Unit = {},
    onOpenYear: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.dp(20f), vertical = layout.spaceSm),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                Icon(
                    imageVector = LichIcons.Palette,
                    contentDescription = null,
                    tint = colors.vermilion,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
                Text(
                    text = "Giao diện tờ lịch",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                )
            }

            QUICK_THEME_OPTIONS.forEach { opt ->
                val selected = activeThemeId == opt.id
                Surface(
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = if (selected) colors.vermilion.copy(alpha = 0.10f) else colors.paper,
                    border = BorderStroke(
                        width = if (selected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
                        color = if (selected) colors.vermilion else colors.divider,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = layout.dp(52f).coerceAtLeast(layout.minTouchTarget))
                        .clickable { onSelectTheme(opt.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(layout.dp(2f))) {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) colors.vermilion else colors.ink,
                            )
                            Text(
                                text = opt.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkFaint,
                            )
                        }
                        if (selected) {
                            Text(
                                text = "Đang dùng",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.vermilion,
                            )
                        }
                    }
                }
            }

            ToolsSheetActionRow(
                icon = LichIcons.Search,
                iconTint = colors.vermilion,
                label = "Tìm kiếm & Nhảy nhanh tới ngày",
                onClick = {
                    onDismiss()
                    onOpenSearch()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.Grid,
                iconTint = colors.vermilion,
                label = "Xem tất cả tiện ích",
                onClick = {
                    onDismiss()
                    onOpenToolsHub()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.SwapHoriz,
                iconTint = colors.vermilion,
                label = "Đổi ngày Dương – Âm & Tính ngày",
                onClick = {
                    onDismiss()
                    onOpenConverter()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.Bookmark,
                iconTint = colors.vermilion,
                label = "Ngày lễ & Đếm ngược",
                onClick = {
                    onDismiss()
                    onOpenHolidays()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.Clock,
                iconTint = colors.jade,
                label = "Tra cứu Giờ Hoàng Đạo",
                onClick = {
                    onDismiss()
                    onOpenHours()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.CalendarMonth,
                iconTint = colors.vermilion,
                label = "Lịch Tuần Âm – Dương",
                onClick = {
                    onDismiss()
                    onOpenWeek()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.CalendarMonth,
                iconTint = colors.gold,
                label = "Tổng quan 12 Tháng (Lịch Năm)",
                onClick = {
                    onDismiss()
                    onOpenYear()
                },
            )

            ToolsSheetActionRow(
                icon = LichIcons.CalendarToday,
                iconTint = colors.ink,
                label = "Về ngày Hôm nay",
                onClick = {
                    onJumpToday()
                    onDismiss()
                },
            )

            Spacer(Modifier.height(layout.spaceLg))
        }
    }
}

@Composable
private fun ToolsSheetActionRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paperShade.copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.dp(10f)),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(layout.dp(18f)),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
            )
        }
    }
}
