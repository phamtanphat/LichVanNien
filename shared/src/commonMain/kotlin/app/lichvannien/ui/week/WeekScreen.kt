package app.lichvannien.ui.week

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun WeekScreen(
    initialDate: IsoDate,
    viewModel: WeekViewModel,
    onBack: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    onOpenInMonth: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(initialDate) {
        viewModel.openDate(initialDate)
    }

    val pagerState = rememberPagerState(
        initialPage = uiState.visibleWeekIndex,
        pageCount = { BuildWeekModel.TOTAL_WEEKS },
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                viewModel.onVisibleWeekChanged(page)
            }
    }

    LaunchedEffect(uiState.visibleWeekIndex) {
        if (pagerState.currentPage != uiState.visibleWeekIndex) {
            pagerState.animateScrollToPage(uiState.visibleWeekIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        WeekTopBar(
            title = uiState.activeSummary?.headerTitle ?: "Lịch Tuần",
            subtitle = uiState.activeSummary?.rangeSubtitle.orEmpty(),
            canStepPrev = uiState.canStepPrevWeek,
            canStepNext = uiState.canStepNextWeek,
            showTodayChip = !uiState.isViewingTodayWeek,
            onBack = onBack,
            onPrevWeek = {
                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                scope.launch { pagerState.animateScrollToPage(prev) }
            },
            onNextWeek = {
                val next = (pagerState.currentPage + 1).coerceAtMost(BuildWeekModel.TOTAL_WEEKS - 1)
                scope.launch { pagerState.animateScrollToPage(next) }
            },
            onJumpToday = viewModel::onJumpToToday,
            onJumpMonth = { onOpenInMonth(uiState.selectedDate) },
        )
        HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .widthIn(max = layout.contentMaxWidth)
                    .fillMaxSize()
                    .padding(top = layout.spaceSm),
                beyondViewportPageCount = 1,
            ) { page ->
                WeekPane(
                    weekIndex = page,
                    selectedDate = uiState.selectedDate,
                    todayDate = uiState.todayDate,
                    loadWeekSummary = viewModel::loadWeekSummary,
                    onSelectDate = viewModel::onSelectDate,
                    onOpenDayDetail = onOpenDayDetail,
                )
            }
        }
    }
}

@Composable
private fun WeekTopBar(
    title: String,
    subtitle: String,
    canStepPrev: Boolean,
    canStepNext: Boolean,
    showTodayChip: Boolean,
    onBack: () -> Unit,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onJumpToday: () -> Unit,
    onJumpMonth: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.paper),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.dp(56f))
                .padding(horizontal = layout.screenHorizontalPadding, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            WeekBarButton(LichIcons.ArrowBack, "Quay lại", onBack)
            WeekBarButton(LichIcons.ChevronLeft, "Tuần trước", onPrevWeek, enabled = canStepPrev)

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.inkFaint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            WeekBarButton(LichIcons.ChevronRight, "Tuần sau", onNextWeek, enabled = canStepNext)

            if (showTodayChip) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onJumpToday),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                    ) {
                        Text(
                            text = "Hôm nay",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.paper,
                        )
                    }
                }
            }

            WeekBarButton(LichIcons.CalendarMonth, "Mở Lịch Tháng", onJumpMonth)
        }
    }
}

@Composable
private fun WeekBarButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(layout.minTouchTarget)
            .alpha(if (enabled) 1f else 0.38f)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.ink,
                modifier = Modifier.size(layout.cornerActionIconSize),
            )
        }
    }
}
