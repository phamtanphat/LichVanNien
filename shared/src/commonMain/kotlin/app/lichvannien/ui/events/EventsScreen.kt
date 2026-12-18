package app.lichvannien.ui.events

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun EventsScreen(
    viewModel: EventsViewModel,
    onOpenCreateEvent: () -> Unit = { viewModel.onRequestUpcomingScreen("Tạo & Sửa sự kiện") },
    onOpenEvent: (UpcomingEventItem) -> Unit = { viewModel.onRequestUpcomingScreen("Chi tiết sự kiện") },
    onOpenPastEvents: () -> Unit = { viewModel.onRequestUpcomingScreen("Sự kiện đã qua") },
    onOpenAlarmClock: () -> Unit = { viewModel.onRequestUpcomingScreen("Báo thức Âm · Dương") },
    onOpenSearch: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxSize(),
        ) {
            EventsHeaderBar(
                onOpenSearch = onOpenSearch,
                onOpenPastEvents = onOpenPastEvents,
                onOpenCreateEvent = onOpenCreateEvent,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "segment_bar") {
                    EventsSegmentSelector(
                        selected = uiState.selectedSegment,
                        onSelect = viewModel::onSelectSegment,
                    )
                }

                if (uiState.showPermissionBanner) {
                    item(key = "permission_banner") {
                        NotificationPermissionBanner()
                    }
                }

                when (uiState.selectedSegment) {
                    EventsTabSegment.UPCOMING -> upcomingSegmentItems(
                        uiState = uiState,
                        viewModel = viewModel,
                        inkFaintColor = colors.inkFaint,
                        onOpenCreateEvent = onOpenCreateEvent,
                        onOpenEvent = onOpenEvent,
                        onOpenAlarmClock = onOpenAlarmClock,
                        onOpenPastEvents = onOpenPastEvents,
                    )

                    EventsTabSegment.TODOS -> todosSegmentItems(
                        uiState = uiState,
                        viewModel = viewModel,
                    )

                    EventsTabSegment.COUNTDOWNS -> countdownsSegmentItems(
                        uiState = uiState,
                        viewModel = viewModel,
                        onOpenEvent = onOpenEvent,
                    )
                }

                item(key = "bottom_pad") {
                    Spacer(Modifier.height(layout.dp(88f)))
                }
            }
        }
    }

    val notice = uiState.statusNotice
    if (notice != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissNotice,
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.inkFaint,
            title = { Text("Sắp ra mắt", style = MaterialTheme.typography.titleMedium) },
            text = { Text(notice, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissNotice) {
                    Text("Đã hiểu", color = colors.vermilion)
                }
            },
        )
    }
}

private fun LazyListScope.upcomingSegmentItems(
    uiState: EventsUiState,
    viewModel: EventsViewModel,
    inkFaintColor: androidx.compose.ui.graphics.Color,
    onOpenCreateEvent: () -> Unit,
    onOpenEvent: (UpcomingEventItem) -> Unit,
    onOpenAlarmClock: () -> Unit,
    onOpenPastEvents: () -> Unit,
) {
    if (uiState.upcomingEvents.isEmpty()) {
        item(key = "empty_upcoming") {
            EmptyEventsCard(
                title = "Chưa có sự kiện sắp tới",
                subtitle = "Ghi lại ngày Giỗ, Sinh nhật, Lễ Tết hoặc tạo nhanh việc cần làm bên dưới.",
                ctaLabel = "Tạo sự kiện mới",
                onCtaClick = onOpenCreateEvent,
            )
        }
    } else {
        itemsIndexed(
            items = uiState.upcomingEvents,
            key = { _, item -> "up_${item.id}_${item.occurrenceDate.jdn}" },
        ) { index, item ->
            UpcomingEventCard(
                item = item,
                category = item.categoryId?.let(uiState.categoriesById::get),
                isHero = index == 0,
                onOpenEvent = { onOpenEvent(item) },
                onTogglePin = viewModel::onToggleCountdown,
            )
        }
    }

    item(key = "inline_todos_header") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Việc cần làm",
                style = MaterialTheme.typography.labelLarge,
                color = inkFaintColor,
            )
            Text(
                text = "${uiState.completedTodoCount} / ${uiState.todos.size}",
                style = MaterialTheme.typography.labelMedium,
                color = inkFaintColor,
            )
        }
    }

    item(key = "inline_quick_todo") {
        QuickTodoInputBar(
            draft = uiState.quickTodoDraft,
            onDraftChanged = viewModel::onQuickTodoDraftChanged,
            onSubmit = viewModel::onSubmitQuickTodo,
        )
    }

    if (uiState.todos.isNotEmpty()) {
        item(key = "inline_todo_list") {
            TodoChecklistCard(
                todos = uiState.todos.take(5),
                onToggleTodo = viewModel::onToggleTodo,
                onDeleteTodo = viewModel::onDeleteTodo,
            )
        }
    }

    item(key = "quick_shortcuts") {
        EventsSecondaryShortcutRow(
            onOpenAlarmClock = onOpenAlarmClock,
            onOpenPastEvents = onOpenPastEvents,
        )
    }
}

private fun LazyListScope.todosSegmentItems(
    uiState: EventsUiState,
    viewModel: EventsViewModel,
) {
    item(key = "todos_quick_input") {
        QuickTodoInputBar(
            draft = uiState.quickTodoDraft,
            onDraftChanged = viewModel::onQuickTodoDraftChanged,
            onSubmit = viewModel::onSubmitQuickTodo,
        )
    }

    if (uiState.todos.isEmpty()) {
        item(key = "empty_todos") {
            EmptyEventsCard(
                title = "Danh sách việc trống",
                subtitle = "Nhập công việc ở ô trên để theo dõi kế hoạch trong ngày.",
            )
        }
    } else {
        item(key = "full_todos_card") {
            TodoChecklistCard(
                todos = uiState.todos,
                onToggleTodo = viewModel::onToggleTodo,
                onDeleteTodo = viewModel::onDeleteTodo,
            )
        }
    }
}

private fun LazyListScope.countdownsSegmentItems(
    uiState: EventsUiState,
    viewModel: EventsViewModel,
    onOpenEvent: (UpcomingEventItem) -> Unit,
) {
    if (uiState.countdownEvents.isEmpty()) {
        item(key = "empty_countdowns") {
            EmptyEventsCard(
                title = "Chưa ghim sự kiện đếm ngược",
                subtitle = "Bấm biểu tượng dấu trang trên bất kỳ sự kiện sắp tới nào để ghim đếm ngược.",
            )
        }
    } else {
        itemsIndexed(
            items = uiState.countdownEvents,
            key = { _, item -> "cd_${item.id}" },
        ) { index, item ->
            UpcomingEventCard(
                item = item,
                category = item.categoryId?.let(uiState.categoriesById::get),
                isHero = index == 0,
                onOpenEvent = { onOpenEvent(item) },
                onTogglePin = viewModel::onToggleCountdown,
            )
        }
    }
}

@Composable
private fun EventsHeaderBar(
    onOpenSearch: () -> Unit,
    onOpenPastEvents: () -> Unit,
    onOpenCreateEvent: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Sự kiện",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.ink,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            Surface(
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                modifier = Modifier
                    .size(layout.minTouchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenSearch),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = LichIcons.Search,
                        contentDescription = "Tìm kiếm sự kiện",
                        tint = colors.ink,
                        modifier = Modifier.size(layout.cornerActionIconSize),
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                modifier = Modifier
                    .size(layout.minTouchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenPastEvents),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = LichIcons.Clock,
                        contentDescription = "Sự kiện đã qua",
                        tint = colors.ink,
                        modifier = Modifier.size(layout.cornerActionIconSize),
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = colors.vermilion,
                modifier = Modifier
                    .size(layout.minTouchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenCreateEvent),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = LichIcons.Plus,
                        contentDescription = "Tạo sự kiện mới",
                        tint = colors.surface,
                        modifier = Modifier.size(layout.cornerActionIconSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationPermissionBanner() {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.gold.copy(alpha = 0.14f),
        border = BorderStroke(layout.borderStrokeWidth, colors.gold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Icon(
                imageVector = LichIcons.Bell,
                contentDescription = null,
                tint = colors.gold,
                modifier = Modifier.size(layout.dp(18f)),
            )
            Text(
                text = "Hãy bật quyền Thông báo trong Cài đặt thiết bị để nhận nhắc nhở sự kiện đúng giờ.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink,
            )
        }
    }
}

@Composable
private fun EventsSecondaryShortcutRow(
    onOpenAlarmClock: () -> Unit,
    onOpenPastEvents: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        Surface(
            shape = RoundedCornerShape(layout.cardCornerRadius),
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.cardCornerRadius))
                .clickable(role = Role.Button, onClick = onOpenAlarmClock),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(layout.spaceMd)) {
                Text(
                    text = "Báo thức Âm",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(layout.cardCornerRadius),
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.cardCornerRadius))
                .clickable(role = Role.Button, onClick = onOpenPastEvents),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(layout.spaceMd)) {
                Text(
                    text = "Sự kiện đã qua",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink,
                )
            }
        }
    }
}

@Composable
private fun EmptyEventsCard(
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
                textAlign = TextAlign.Center,
            )
            if (ctaLabel != null && onCtaClick != null) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onCtaClick),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                    ) {
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.surface,
                        )
                    }
                }
            }
        }
    }
}
