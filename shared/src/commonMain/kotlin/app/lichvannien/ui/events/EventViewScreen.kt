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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.data.events.ChecklistItemModel
import app.lichvannien.domain.events.SeriesEditScope
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun EventViewScreen(
    eventId: String,
    occurrenceIso: String?,
    viewModel: EventViewViewModel,
    onBack: () -> Unit,
    onEdit: (eventId: String, occurrenceIso: String) -> Unit,
    onDeleted: () -> Unit,
    onOpenPrayer: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(eventId, occurrenceIso) {
        viewModel.loadEvent(eventId, occurrenceIso)
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onDeleted()
        }
    }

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
            EventViewTopBar(
                onBack = onBack,
                onShare = viewModel::onShareEvent,
                onEdit = { onEdit(uiState.eventId, uiState.occurrenceIso) },
                actionsEnabled = !uiState.notFound && !uiState.isLoading,
            )

            if (uiState.notFound) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(layout.spaceXl),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Không tìm thấy sự kiện này.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkFaint,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
                ) {
                    item(key = "hero_card") {
                        EventViewHeroCard(
                            uiState = uiState,
                            onTogglePin = viewModel::onToggleCountdownPin,
                        )
                    }

                    item(key = "details_card") {
                        EventMetadataCard(uiState = uiState)
                    }

                    if (uiState.checklist.isNotEmpty()) {
                        item(key = "checklist_card") {
                            EventChecklistSection(
                                items = uiState.checklist,
                                occurrenceIso = uiState.occurrenceIso,
                                completedCount = uiState.completedChecklistCount,
                                onToggleItem = viewModel::onToggleChecklistItem,
                                onOpenPrayer = onOpenPrayer,
                            )
                        }
                    }

                    item(key = "actions_card") {
                        EventViewActionsRow(
                            onShare = viewModel::onShareEvent,
                            onDelete = viewModel::onRequestDelete,
                        )
                    }

                    item(key = "bottom_pad") {
                        Spacer(Modifier.height(layout.dp(64f)))
                    }
                }
            }
        }
    }

    if (uiState.showDeleteDialog) {
        EventDeleteDialog(
            isRecurring = uiState.isRecurring,
            onDismiss = viewModel::onDismissDeleteDialog,
            onConfirm = viewModel::onConfirmDelete,
        )
    }

    val statusMsg = uiState.statusMessage
    if (statusMsg != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissStatusMessage,
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.inkFaint,
            title = { Text("Chia sẻ sự kiện", style = MaterialTheme.typography.titleMedium) },
            text = { Text(statusMsg, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissStatusMessage) {
                    Text("Đóng", color = colors.vermilion)
                }
            },
        )
    }
}

@Composable
private fun EventViewTopBar(
    onBack: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    actionsEnabled: Boolean,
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
        Surface(
            shape = CircleShape,
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            if (actionsEnabled) {
                Surface(
                    shape = CircleShape,
                    color = colors.surface,
                    border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                    modifier = Modifier
                        .size(layout.minTouchTarget)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onShare),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = LichIcons.Share,
                            contentDescription = "Chia sẻ sự kiện",
                            tint = colors.ink,
                            modifier = Modifier.size(layout.cornerActionIconSize),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onEdit),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceLg),
                    ) {
                        Text(
                            text = "Sửa",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.surface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventViewHeroCard(
    uiState: EventViewUiState,
    onTogglePin: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val deltaLabel = when {
        uiState.daysDelta == 0 -> "Hôm nay"
        uiState.daysDelta == 1 -> "Ngày mai"
        uiState.daysDelta > 1 -> "Còn ${uiState.daysDelta} ngày"
        else -> "Đã qua ${-uiState.daysDelta} ngày"
    }

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
                    Surface(
                        shape = RoundedCornerShape(layout.pillCornerRadius),
                        color = colors.vermilion.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = deltaLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.vermilion,
                            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(4f)),
                        )
                    }
                    uiState.category?.let { cat ->
                        Surface(
                            shape = RoundedCornerShape(layout.pillCornerRadius),
                            color = colors.paper,
                            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                        ) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkFaint,
                                modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(4f)),
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(layout.minTouchTarget)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onTogglePin),
                ) {
                    Icon(
                        imageVector = if (uiState.isCountdownPinned) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                        contentDescription = "Ghim đếm ngược",
                        tint = if (uiState.isCountdownPinned) colors.vermilion else colors.inkFaint,
                        modifier = Modifier.size(layout.cornerActionIconSize),
                    )
                }
            }

            Text(
                text = uiState.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
            )

            Text(
                text = "Dương lịch: ${uiState.occurrenceDate.formatDisplayVi()}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink,
            )

            uiState.lunarDate?.let { lunar ->
                val leapText = if (lunar.isLeap) " (nhuận)" else ""
                Text(
                    text = "Âm lịch: ${lunar.day}/${lunar.month}$leapText năm ${lunar.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.vermilion,
                )
            }
        }
    }
}

@Composable
private fun EventMetadataCard(uiState: EventViewUiState) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val reminderLabel = when (val min = uiState.reminderMinutesBefore) {
        null -> "Không nhắc"
        0 -> "Đúng giờ"
        60 -> "Trước 1 giờ"
        1440 -> "Trước 1 ngày"
        4320 -> "Trước 3 ngày"
        else -> "Trước $min phút"
    }

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            MetadataRow(label = "Lặp lại", value = uiState.repeatRule.labelVi)
            MetadataRow(label = "Nhắc nhở", value = reminderLabel)
            if (!uiState.location.isNullOrBlank()) {
                MetadataRow(label = "Địa điểm", value = uiState.location)
            }
            if (!uiState.notes.isNullOrBlank()) {
                HorizontalDivider(color = colors.divider)
                Text(
                    text = "Ghi chú",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkFaint,
                )
                Text(
                    text = uiState.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
            }
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    val colors = LocalLichTheme.current.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkFaint,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
        )
    }
}

@Composable
private fun EventChecklistSection(
    items: List<ChecklistItemModel>,
    occurrenceIso: String,
    completedCount: Int,
    onToggleItem: (String) -> Unit,
    onOpenPrayer: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val progress = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size.toFloat()

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Danh sách chuẩn bị",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                )
                Text(
                    text = "$completedCount/${items.size} hoàn thành",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.vermilion,
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                color = colors.vermilion,
                trackColor = colors.divider,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(layout.dp(6f))
                    .clip(RoundedCornerShape(layout.pillCornerRadius)),
            )

            items.forEachIndexed { idx, item ->
                val isDone = item.isDoneForOccurrence(occurrenceIso)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.cardCornerRadius))
                        .clickable(role = Role.Checkbox, onClick = { onToggleItem(item.id) })
                        .padding(vertical = layout.spaceXs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isDone) colors.jade else colors.paper,
                        border = BorderStroke(
                            width = layout.borderStrokeWidth,
                            color = if (isDone) colors.jade else colors.divider,
                        ),
                        modifier = Modifier.size(layout.dp(24f)),
                    ) {
                        if (isDone) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = LichIcons.Check,
                                    contentDescription = null,
                                    tint = colors.surface,
                                    modifier = Modifier.size(layout.dp(15f)),
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDone) colors.inkFaint else colors.ink,
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.offsetDays != null && item.offsetDays > 0) {
                            Text(
                                text = "Chuẩn bị trước ${item.offsetDays} ngày",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkFaint,
                            )
                        }
                    }

                    val linkedPrayerId = item.prayerId?.takeIf { it.isNotBlank() }
                    if (linkedPrayerId != null) {
                        Text(
                            text = "Văn khấn",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.vermilion,
                            modifier = Modifier
                                .clip(RoundedCornerShape(layout.dp(10f)))
                                .clickable(role = Role.Button, onClick = { onOpenPrayer(linkedPrayerId) })
                                .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
                        )
                    }
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(color = colors.divider)
                }
            }
        }
    }
}

@Composable
private fun EventViewActionsRow(
    onShare: () -> Unit,
    onDelete: () -> Unit,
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
                .clickable(role = Role.Button, onClick = onShare),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(layout.spaceMd)) {
                Text(
                    text = "Chia sẻ sự kiện",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(layout.cardCornerRadius),
            color = colors.seal.copy(alpha = 0.12f),
            border = BorderStroke(layout.borderStrokeWidth, colors.seal.copy(alpha = 0.4f)),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.cardCornerRadius))
                .clickable(role = Role.Button, onClick = onDelete),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(layout.spaceMd)) {
                Text(
                    text = "Xóa sự kiện",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.seal,
                )
            }
        }
    }
}

@Composable
private fun EventDeleteDialog(
    isRecurring: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (SeriesEditScope) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.ink,
        textContentColor = colors.inkFaint,
        title = {
            Text(
                text = if (isRecurring) "Xóa sự kiện lặp lại" else "Xác nhận xóa sự kiện",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            if (isRecurring) {
                Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                    Text(
                        text = "Chọn phạm vi xóa cho sự kiện này:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    SeriesEditScope.entries.forEach { scope ->
                        Surface(
                            shape = RoundedCornerShape(layout.cardCornerRadius),
                            color = colors.paper,
                            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = layout.minTouchTarget)
                                .clip(RoundedCornerShape(layout.cardCornerRadius))
                                .clickable(role = Role.Button, onClick = { onConfirm(scope) }),
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = layout.spaceMd),
                            ) {
                                Text(
                                    text = scope.labelVi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (scope == SeriesEditScope.ALL_IN_SERIES) colors.seal else colors.ink,
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Sự kiện này sẽ bị xóa khỏi lịch và danh sách nhắc nhở.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            if (!isRecurring) {
                TextButton(onClick = { onConfirm(SeriesEditScope.ALL_IN_SERIES) }) {
                    Text("Xóa", color = colors.seal)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = colors.inkFaint)
            }
        },
    )
}
