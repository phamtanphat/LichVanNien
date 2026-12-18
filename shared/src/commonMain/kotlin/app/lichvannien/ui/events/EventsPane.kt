package app.lichvannien.ui.events

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.data.events.EventCategoryModel
import app.lichvannien.data.events.TodoItemModel
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun EventsSegmentSelector(
    selected: EventsTabSegment,
    onSelect: (EventsTabSegment) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = colors.paperShade,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(layout.dp(4f)),
            horizontalArrangement = Arrangement.spacedBy(layout.dp(4f)),
        ) {
            EventsTabSegment.entries.forEach { seg ->
                val isActive = seg == selected
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = if (isActive) colors.surface else colors.paperShade.copy(alpha = 0f),
                    shadowElevation = if (isActive) layout.dp(1f) else layout.dp(0f),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = layout.dp(42f))
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Tab) { onSelect(seg) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = seg.labelVi,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) colors.vermilion else colors.inkFaint,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingEventCard(
    item: UpcomingEventItem,
    category: EventCategoryModel?,
    isHero: Boolean,
    onOpenEvent: (UpcomingEventItem) -> Unit,
    onTogglePin: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val badgeText = buildString {
        append(if (item.isLunar) "Âm lịch" else "Dương lịch")
        if (item.repeatRule != "NONE") append(" · Hằng năm")
        category?.let { append(" · ${it.name}") }
    }
    val dateSubtitle = buildString {
        if (item.isLunar) {
            append("${item.lunarDate.day}/${item.lunarDate.month} Âm · ")
        }
        append(item.occurrenceDate.formatDisplayVi())
    }

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = if (isHero) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (isHero) colors.vermilion.copy(alpha = 0.45f) else colors.divider,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.surfaceCornerRadius))
            .clickable(role = Role.Button) { onOpenEvent(item) },
    ) {
        Row(
            modifier = Modifier.padding(
                start = layout.spaceLg,
                end = layout.spaceSm,
                top = layout.spaceMd,
                bottom = layout.spaceMd,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.dp(6f)),
            ) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = if (item.isLunar) colors.vermilion.copy(alpha = 0.12f) else colors.jade.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isLunar) colors.vermilion else colors.jade,
                        modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(3f)),
                    )
                }

                Text(
                    text = item.title,
                    style = if (isHero) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = dateSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
            ) {
                Text(
                    text = if (item.daysRemaining == 0) "Hôm nay" else item.daysRemaining.toString(),
                    style = if (item.daysRemaining == 0) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.headlineSmall
                    },
                    color = colors.vermilion,
                    fontWeight = FontWeight.Bold,
                )
                if (item.daysRemaining > 0) {
                    Text(
                        text = "ngày",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(layout.minTouchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onTogglePin(item.id) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (item.isCountdownPinned) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                    contentDescription = if (item.isCountdownPinned) "Bỏ ghim đếm ngược" else "Ghim đếm ngược",
                    tint = if (item.isCountdownPinned) colors.vermilion else colors.inkFaint,
                    modifier = Modifier.size(layout.dp(18f)),
                )
            }
        }
    }
}

@Composable
fun QuickTodoInputBar(
    draft: String,
    onDraftChanged: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChanged,
            singleLine = true,
            shape = RoundedCornerShape(layout.cardCornerRadius),
            placeholder = {
                Text(
                    text = "Thêm việc cần làm nhanh...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkFaint,
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.vermilion,
                unfocusedBorderColor = colors.divider,
                focusedTextColor = colors.ink,
                unfocusedTextColor = colors.ink,
                cursorColor = colors.vermilion,
            ),
            modifier = Modifier.weight(1f),
        )

        Surface(
            shape = RoundedCornerShape(layout.cardCornerRadius),
            color = if (draft.isNotBlank()) colors.vermilion else colors.paperShade,
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.cardCornerRadius))
                .clickable(enabled = draft.isNotBlank(), role = Role.Button, onClick = onSubmit),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.Plus,
                    contentDescription = "Thêm việc cần làm",
                    tint = if (draft.isNotBlank()) colors.surface else colors.inkFaint,
                    modifier = Modifier.size(layout.dp(20f)),
                )
            }
        }
    }
}

@Composable
fun TodoChecklistCard(
    todos: List<TodoItemModel>,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            todos.forEachIndexed { index, todo ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clickable(role = Role.Checkbox) { onToggleTodo(todo.id) }
                        .padding(start = layout.spaceSm, end = layout.spaceSm, top = layout.dp(4f), bottom = layout.dp(4f)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    Box(
                        modifier = Modifier.size(layout.minTouchTarget),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(layout.dp(7f)),
                            color = if (todo.isDone) colors.jade else colors.paper,
                            border = BorderStroke(
                                width = layout.borderStrokeWidth,
                                color = if (todo.isDone) colors.jade else colors.inkFaint,
                            ),
                            modifier = Modifier.size(layout.dp(22f)),
                        ) {
                            if (todo.isDone) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = LichIcons.Check,
                                        contentDescription = null,
                                        tint = colors.surface,
                                        modifier = Modifier.size(layout.dp(14f)),
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = todo.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (todo.isDone) colors.inkFaint else colors.ink,
                            textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        )
                        Text(
                            text = todo.dateKey,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkFaint,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(layout.minTouchTarget)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onDeleteTodo(todo.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LichIcons.Close,
                            contentDescription = "Xóa việc cần làm",
                            tint = colors.inkFaint,
                            modifier = Modifier.size(layout.dp(16f)),
                        )
                    }
                }
                if (index < todos.lastIndex) {
                    HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))
                }
            }
        }
    }
}
