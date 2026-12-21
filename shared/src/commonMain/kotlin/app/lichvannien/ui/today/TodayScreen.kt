package app.lichvannien.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.nav.DateJumpState
import app.lichvannien.ui.theme.LocalLichTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    dateJumpState: DateJumpState,
    onOpenDayDetail: (IsoDate) -> Unit = {},
    onOpenConverter: (IsoDate) -> Unit = {},
    onOpenHolidays: () -> Unit = {},
    onOpenHours: (IsoDate) -> Unit = {},
    onOpenWeek: (IsoDate) -> Unit = {},
    onOpenYear: (Int) -> Unit = {},
    onOpenToolsHub: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onOpenQuotes: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val pendingJump by dateJumpState.pendingDate.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = uiState.selectedDate.toPagerIndex(),
        pageCount = { IsoDate.TOTAL_DAYS },
    )

    // Sync pager swipes -> ViewModel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                viewModel.onDateSelected(IsoDate.fromPagerIndex(page))
            }
    }

    // Handle external date jumps (from Month, Converter, etc.)
    LaunchedEffect(pendingJump) {
        val target = pendingJump ?: return@LaunchedEffect
        val targetPage = target.toPagerIndex()
        if (pagerState.currentPage != targetPage) {
            pagerState.scrollToPage(targetPage)
        }
        viewModel.onDateSelected(target)
        dateJumpState.consume()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding(),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            val date = IsoDate.fromPagerIndex(page)
            TodayPane(
                date = date,
                loadAlmanac = viewModel::loadAlmanac,
                onBlockClick = { block ->
                    when (block.type) {
                        "day-number", "lunar-date", "lunar-day-number", "can-chi", "solar-term" ->
                            onOpenDayDetail(date)
                        "good-hours" ->
                            onOpenHours(date)
                        "month-year" ->
                            onOpenConverter(date)
                        "quote" ->
                            onOpenQuotes()
                        else -> Unit
                    }
                },
            )
        }

        // Top corner controls anchored to the centered content width so they stay aligned on tablets
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxWidth()
                .padding(layout.cornerActionInset),
        ) {
            CornerActionButton(
                icon = LichIcons.Menu,
                contentDescription = "Mở tùy chọn tờ lịch",
                onClick = viewModel::openToolsSheet,
                modifier = Modifier.align(Alignment.TopStart),
            )

            CornerActionButton(
                icon = LichIcons.Share,
                contentDescription = "Chia sẻ tờ lịch",
                onClick = viewModel::openShareDialog,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }

        // Bottom day stepper + "Hôm nay" jump pill when scrolled away from today
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    horizontal = layout.spaceLg,
                    vertical = layout.navBarVerticalPadding,
                ),
            horizontalArrangement = Arrangement.spacedBy(layout.dp(10f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CornerActionButton(
                icon = LichIcons.ChevronLeft,
                contentDescription = "Ngày hôm qua",
                onClick = {
                    val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                    scope.launch { pagerState.animateScrollToPage(prev) }
                },
            )
            if (!uiState.isViewingToday) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button) {
                            val todayPage = uiState.todayDate.toPagerIndex()
                            scope.launch { pagerState.animateScrollToPage(todayPage) }
                            viewModel.jumpToToday()
                        },
                ) {
                    Box(
                        modifier = Modifier.padding(
                            horizontal = layout.dp(18f),
                            vertical = layout.spaceMd,
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Hôm nay",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.surface,
                        )
                    }
                }
            }
            CornerActionButton(
                icon = LichIcons.ChevronRight,
                contentDescription = "Ngày mai",
                onClick = {
                    val next = (pagerState.currentPage + 1).coerceAtMost(IsoDate.TOTAL_DAYS - 1)
                    scope.launch { pagerState.animateScrollToPage(next) }
                },
            )
        }
    }

    TodayDialogs(
        uiState = uiState,
        viewModel = viewModel,
        onJumpToday = {
            val todayPage = uiState.todayDate.toPagerIndex()
            scope.launch { pagerState.animateScrollToPage(todayPage) }
            viewModel.jumpToToday()
        },
        onOpenConverter = { onOpenConverter(uiState.selectedDate) },
        onOpenHolidays = onOpenHolidays,
        onOpenHours = { onOpenHours(uiState.selectedDate) },
        onOpenWeek = { onOpenWeek(uiState.selectedDate) },
        onOpenYear = { onOpenYear(uiState.selectedDate.year) },
        onOpenToolsHub = onOpenToolsHub,
        onOpenSearch = onOpenSearch,
    )
}

@Composable
private fun TodayDialogs(
    uiState: TodayUiState,
    viewModel: TodayViewModel,
    onJumpToday: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenHolidays: () -> Unit,
    onOpenHours: () -> Unit,
    onOpenWeek: () -> Unit,
    onOpenYear: () -> Unit,
    onOpenToolsHub: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    if (uiState.isToolsSheetOpen) {
        TodayToolsSheet(
            activeThemeId = uiState.activeThemeId,
            onSelectTheme = viewModel::selectThemePreset,
            onJumpToday = onJumpToday,
            onOpenToolsHub = onOpenToolsHub,
            onOpenConverter = onOpenConverter,
            onOpenHolidays = onOpenHolidays,
            onOpenHours = onOpenHours,
            onOpenWeek = onOpenWeek,
            onOpenYear = onOpenYear,
            onOpenSearch = onOpenSearch,
            onDismiss = viewModel::dismissToolsSheet,
        )
    }

    if (uiState.isShareDialogOpen) {
        val summary = uiState.currentAlmanac?.let(viewModel::buildShareSummary)
            ?: "Đang tải nội dung tờ lịch..."
        AlertDialog(
            onDismissRequest = viewModel::dismissShareDialog,
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.ink,
            title = { Text("Chia sẻ tờ lịch", style = MaterialTheme.typography.titleMedium) },
            text = { Text(summary, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissShareDialog) {
                    Text("Đóng", color = colors.vermilion)
                }
            },
        )
    }

    val notice = uiState.statusNotice
    if (notice != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearNotice,
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.inkFaint,
            title = { Text("Thông báo", style = MaterialTheme.typography.titleMedium) },
            text = { Text(notice, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::clearNotice) {
                    Text("Đã hiểu", color = colors.vermilion)
                }
            },
        )
    }
}

@Composable
private fun CornerActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = CircleShape,
        color = colors.surface.copy(alpha = 0.92f),
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.8f)),
        shadowElevation = layout.dp(2f),
        modifier = modifier
            .size(layout.cornerActionSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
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
