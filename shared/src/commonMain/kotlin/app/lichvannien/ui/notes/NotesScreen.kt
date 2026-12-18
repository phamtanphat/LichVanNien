package app.lichvannien.ui.notes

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.notes.DayNoteModel
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun NotesScreen(
    viewModel: NotesViewModel,
    onBack: () -> Unit,
    onOpenNoteEdit: (IsoDate) -> Unit = { viewModel.onRequestUpcomingEditor() },
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(Unit) {
        viewModel.refresh()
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
            NotesTopBar(
                totalCount = uiState.totalCount,
                onBack = onBack,
                onWriteToday = { onOpenNoteEdit(IsoDate.todayInVietnam()) },
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "notes_search") {
                    NotesSearchBar(
                        query = uiState.query,
                        onQueryChanged = viewModel::onQueryChanged,
                    )
                }

                if (uiState.groups.isEmpty() && !uiState.isLoading) {
                    item(key = "notes_empty") {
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
                                    text = "Sổ ghi chú đang trống",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink,
                                )
                                Text(
                                    text = "Lưu lại nhật ký, việc quan trọng hoặc chiêm nghiệm gắn theo từng ngày Dương – Âm.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkFaint,
                                )
                                Surface(
                                    shape = RoundedCornerShape(layout.pillCornerRadius),
                                    color = colors.vermilion,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = layout.minTouchTarget)
                                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                                        .clickable(role = Role.Button) { onOpenNoteEdit(IsoDate.todayInVietnam()) },
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = layout.spaceLg),
                                    ) {
                                        Text(
                                            text = "Viết ghi chú hôm nay",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.surface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    uiState.groups.forEach { group ->
                        item(key = "hdr_${group.year}_${group.month}") {
                            Text(
                                text = group.headerVi,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkFaint,
                            )
                        }
                        items(
                            items = group.notes,
                            key = { it.id },
                        ) { note ->
                            DailyNoteCard(
                                note = note,
                                onClick = { onOpenNoteEdit(note.date) },
                                onDelete = { viewModel.onDeleteNote(note.date) },
                            )
                        }
                    }
                }

                item(key = "bottom_pad") {
                    Spacer(Modifier.height(layout.dp(64f)))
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

@Composable
private fun NotesTopBar(
    totalCount: Int,
    onBack: () -> Unit,
    onWriteToday: () -> Unit,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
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
            Column {
                Text(
                    text = "Sổ Ghi chú",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                )
                Text(
                    text = "$totalCount trang ghi chép",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkFaint,
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = colors.vermilion,
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onWriteToday),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.Plus,
                    contentDescription = "Viết ghi chú hôm nay",
                    tint = colors.surface,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
            }
        }
    }
}

@Composable
private fun NotesSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .padding(horizontal = layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Icon(
                imageVector = LichIcons.Search,
                contentDescription = null,
                tint = colors.inkFaint,
                modifier = Modifier.size(layout.dp(18f)),
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Tìm trong ghi chú theo ngày...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkFaint,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.ink),
                    cursorBrush = SolidColor(colors.vermilion),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(layout.minTouchTarget)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = { onQueryChanged("") }),
                ) {
                    Icon(
                        imageVector = LichIcons.Close,
                        contentDescription = "Xóa tìm kiếm",
                        tint = colors.inkFaint,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyNoteCard(
    note: DayNoteModel,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                    Text(
                        text = note.date.formatDisplayVi(),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink,
                    )
                    Text(
                        text = "Âm ${note.lunarDate.day}/${note.lunarDate.month}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.vermilion,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(layout.minTouchTarget)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDelete),
                ) {
                    Icon(
                        imageVector = LichIcons.Close,
                        contentDescription = "Xóa ghi chú",
                        tint = colors.inkFaint,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                }
            }

            Text(
                text = note.previewSnippet(),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkFaint,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
