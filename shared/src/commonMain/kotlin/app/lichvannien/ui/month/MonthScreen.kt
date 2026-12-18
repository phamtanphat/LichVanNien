package app.lichvannien.ui.month

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.nav.DateJumpState
import app.lichvannien.ui.theme.LocalLichTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun MonthScreen(
    viewModel: MonthViewModel,
    dateJumpState: DateJumpState,
    onOpenDayDetail: (IsoDate) -> Unit,
    onOpenConverter: (IsoDate) -> Unit = {},
    onOpenYearOverview: (Int) -> Unit = {},
    onOpenSearch: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val pendingJump by dateJumpState.pendingDate.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val scope = rememberCoroutineScope()

    var lunarSubtitle by remember { mutableStateOf("") }

    val pagerState = rememberPagerState(
        initialPage = uiState.visibleYearMonth.toPagerIndex(),
        pageCount = { YearMonthKey.TOTAL_MONTHS },
    )

    // Sync pager swipes -> ViewModel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                viewModel.onVisibleMonthChanged(YearMonthKey.fromPagerIndex(page))
            }
    }

    // Sync programmatic month changes (adjacent-month tap / "Hôm nay") -> pager
    LaunchedEffect(uiState.visibleYearMonth) {
        val targetPage = uiState.visibleYearMonth.toPagerIndex()
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    // Handle external date jumps
    LaunchedEffect(pendingJump) {
        val target = pendingJump ?: return@LaunchedEffect
        viewModel.onDateSelected(target)
        dateJumpState.consume()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .padding(horizontal = layout.screenHorizontalPadding),
    ) {
        MonthTopHeaderBar(
            yearMonth = uiState.visibleYearMonth,
            lunarSubtitle = lunarSubtitle,
            showTodayChip = !uiState.isViewingToday,
            onPrevMonth = {
                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                scope.launch { pagerState.animateScrollToPage(prev) }
            },
            onNextMonth = {
                val next = (pagerState.currentPage + 1).coerceAtMost(YearMonthKey.TOTAL_MONTHS - 1)
                scope.launch { pagerState.animateScrollToPage(next) }
            },
            onJumpToday = viewModel::jumpToToday,
            onOpenConverter = { onOpenConverter(uiState.selectedDate) },
            onOpenYearOverview = { onOpenYearOverview(uiState.visibleYearMonth.year) },
            onOpenSearch = onOpenSearch,
        )

        val pagerBlock: @Composable (Modifier) -> Unit = { mod ->
            HorizontalPager(
                state = pagerState,
                modifier = mod,
                beyondViewportPageCount = 1,
            ) { page ->
                val ym = YearMonthKey.fromPagerIndex(page)
                MonthPane(
                    yearMonth = ym,
                    selectedDate = uiState.selectedDate,
                    todayDate = uiState.todayDate,
                    loadMonthGrid = viewModel::loadMonthGrid,
                    onSelectDate = viewModel::onDateSelected,
                    onSubtitleResolved = { sub ->
                        if (ym == uiState.visibleYearMonth) lunarSubtitle = sub
                    },
                )
            }
        }

        val panelBlock: @Composable (Modifier) -> Unit = { mod ->
            DayEventsPanel(
                panel = uiState.selectedDayPanel,
                onOpenDayDetail = { onOpenDayDetail(uiState.selectedDate) },
                onAddEvent = {
                    viewModel.showNotice("Tạo & quản lý sự kiện cá nhân sẽ mở ở Phase 13.")
                },
                modifier = mod,
            )
        }

        if (layout.useTwoPaneSplit) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = layout.spaceLg),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceLg),
                verticalAlignment = Alignment.Top,
            ) {
                pagerBlock(Modifier.weight(layout.primaryPaneWeight))
                Column(
                    modifier = Modifier
                        .weight(layout.secondaryPaneWeight)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    panelBlock(Modifier.fillMaxWidth())
                    Spacer(Modifier.height(layout.spaceLg))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                pagerBlock(Modifier.fillMaxWidth())
                panelBlock(Modifier.fillMaxWidth())
                Spacer(Modifier.height(layout.spaceLg))
            }
        }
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
private fun MonthTopHeaderBar(
    yearMonth: YearMonthKey,
    lunarSubtitle: String,
    showTodayChip: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenYearOverview: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(56f))
            .padding(vertical = layout.spaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
    ) {
        HeaderIconButton(
            icon = LichIcons.ChevronLeft,
            contentDescription = "Tháng trước",
            onClick = onPrevMonth,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.cardCornerRadius))
                .clickable(role = Role.Button, onClick = onOpenYearOverview),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Tháng ${yearMonth.month}, ${yearMonth.year}",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = layout.sp(18f),
                ),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (lunarSubtitle.isNotEmpty()) {
                Text(
                    text = lunarSubtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = layout.sp(11f)),
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        HeaderIconButton(
            icon = LichIcons.ChevronRight,
            contentDescription = "Tháng sau",
            onClick = onNextMonth,
        )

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
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Hôm nay",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.paper,
                        maxLines = 1,
                    )
                }
            }
        }

        HeaderIconButton(
            icon = LichIcons.Search,
            contentDescription = "Tìm kiếm toàn ứng dụng",
            onClick = onOpenSearch,
        )

        HeaderIconButton(
            icon = LichIcons.SwapHoriz,
            contentDescription = "Đổi ngày Dương Âm",
            onClick = onOpenConverter,
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(layout.minTouchTarget)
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
