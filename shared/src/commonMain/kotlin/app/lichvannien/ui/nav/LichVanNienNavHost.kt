package app.lichvannien.ui.nav

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.lichvannien.ui.theme.LocalLichTheme
import app.lichvannien.ui.today.TodayScreen
import app.lichvannien.ui.today.TodayViewModel

@Composable
fun LichVanNienNavHost(
    todayViewModel: TodayViewModel,
    dateJumpState: DateJumpState,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(TopDestination.Today) }

    AdaptiveNavChrome(
        selectedTab = selectedTab,
        onSelectTab = { selectedTab = it },
        modifier = modifier,
    ) {
        when (selectedTab) {
            TopDestination.Today -> TodayScreen(
                viewModel = todayViewModel,
                dateJumpState = dateJumpState,
            )

            TopDestination.Month -> UpcomingPhaseStub(
                title = "Lịch Tháng",
                subtitle = "Màn hình Lịch Tháng song song Dương – Âm sẽ ra mắt ở Phase 03.",
            )

            TopDestination.Events -> UpcomingPhaseStub(
                title = "Sự kiện & Kỷ niệm",
                subtitle = "Quản lý sự kiện Dương/Âm lịch và nhắc nhở sẽ ra mắt ở Phase 12.",
            )

            TopDestination.Settings -> UpcomingPhaseStub(
                title = "Cài đặt & Giao diện",
                subtitle = "Kho 49 chủ đề và tuỳ chỉnh chi tiết sẽ ra mắt ở Phase 54. " +
                    "Bạn có thể đổi nhanh Giấy Dó / Lịch Bloc / Mực Đêm ngay trong nút ☰ ở màn Hôm nay.",
            )
        }
    }
}

@Composable
private fun UpcomingPhaseStub(
    title: String,
    subtitle: String,
) {
    val colors = LocalLichTheme.current.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.divider),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkFaint,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
