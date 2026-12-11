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
import androidx.compose.ui.unit.dp
import app.lichvannien.ui.common.LichIcons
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
    onDismiss: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = LichIcons.Palette,
                    contentDescription = null,
                    tint = colors.vermilion,
                    modifier = Modifier.size(20.dp),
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
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) colors.vermilion.copy(alpha = 0.10f) else colors.paper,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) colors.vermilion else colors.divider,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clickable { onSelectTheme(opt.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                shape = RoundedCornerShape(16.dp),
                color = colors.paperShade.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable {
                        onJumpToday()
                        onDismiss()
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = LichIcons.CalendarToday,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Về ngày Hôm nay",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
