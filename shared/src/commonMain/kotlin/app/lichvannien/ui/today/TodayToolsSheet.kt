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
    onOpenConverter: () -> Unit = {},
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

            Surface(
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = colors.paperShade.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = layout.minTouchTarget)
                    .clickable {
                        onDismiss()
                        onOpenConverter()
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.dp(10f)),
                ) {
                    Icon(
                        imageVector = LichIcons.SwapHoriz,
                        contentDescription = null,
                        tint = colors.vermilion,
                        modifier = Modifier.size(layout.dp(18f)),
                    )
                    Text(
                        text = "Đổi ngày Dương – Âm & Tính ngày",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = colors.paperShade.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = layout.minTouchTarget)
                    .clickable {
                        onJumpToday()
                        onDismiss()
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.dp(10f)),
                ) {
                    Icon(
                        imageVector = LichIcons.CalendarToday,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(layout.dp(18f)),
                    )
                    Text(
                        text = "Về ngày Hôm nay",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink,
                    )
                }
            }

            Spacer(Modifier.height(layout.spaceLg))
        }
    }
}
