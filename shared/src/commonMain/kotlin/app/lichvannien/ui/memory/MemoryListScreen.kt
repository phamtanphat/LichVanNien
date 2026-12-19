package app.lichvannien.ui.memory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.ai.StoryAnalysis
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun MemoryListScreen(
    viewModel: MemoryListViewModel,
    onBack: () -> Unit,
    onOpenMemoryEdit: (memoryId: String?) -> Unit = { viewModel.onRequestUpcomingEditor() },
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
            MemoryListTopBar(
                onBack = onBack,
                onAddMemory = { onOpenMemoryEdit(null) },
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "memory_search") {
                    MemorySearchBar(
                        query = uiState.query,
                        onQueryChanged = viewModel::onQueryChanged,
                    )
                }

                item(key = "tag_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    ) {
                        MemoryTagChip(
                            label = "Tất cả",
                            selected = uiState.selectedTag == null,
                            onClick = { viewModel.onSelectTag(null) },
                        )
                        MemoryTag.entries.forEach { tag ->
                            MemoryTagChip(
                                label = tag.labelVi,
                                selected = uiState.selectedTag == tag,
                                onClick = { viewModel.onSelectTag(tag) },
                            )
                        }
                    }
                }

                item(key = "offline_analysis") {
                    OfflineAnalysisBanner(
                        analysis = uiState.analysis,
                        onAnalyze = viewModel::onAnalyzeMemories,
                    )
                }

                if (uiState.memories.isEmpty() && !uiState.isLoading) {
                    item(key = "empty_memory") {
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
                                    text = "Chưa có dòng ký ức nào",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink,
                                )
                                Text(
                                    text = "Ghi nhanh cảm xúc, giấc mơ hoặc điều biết ơn — mọi dữ liệu lưu riêng tư trên thiết bị.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkFaint,
                                )
                                Surface(
                                    shape = RoundedCornerShape(layout.pillCornerRadius),
                                    color = colors.vermilion,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = layout.minTouchTarget)
                                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                                        .clickable(role = Role.Button) { onOpenMemoryEdit(null) },
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = layout.spaceLg),
                                    ) {
                                        Text(
                                            text = "Ghi nhanh ngay",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.surface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(items = uiState.memories, key = { it.id }) { entry ->
                        MemoryEntryCard(
                            entry = entry,
                            onClick = { onOpenMemoryEdit(entry.id) },
                            onDelete = { viewModel.onDeleteMemory(entry.id) },
                        )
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
            title = { Text("Thông báo", style = MaterialTheme.typography.titleMedium) },
            text = { Text(notice, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissNotice) {
                    Text("Đóng", color = colors.vermilion)
                }
            },
        )
    }
}

@Composable
private fun MemoryListTopBar(
    onBack: () -> Unit,
    onAddMemory: () -> Unit,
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
            Text(
                text = "Sổ Ký ức & Ghi nhanh",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
            )
        }

        Surface(
            shape = CircleShape,
            color = colors.vermilion,
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onAddMemory),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.Plus,
                    contentDescription = "Ghi nhanh mới",
                    tint = colors.surface,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
            }
        }
    }
}

@Composable
private fun MemorySearchBar(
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
                        text = "Tìm ký ức, giấc mơ, ý tưởng…",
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
        }
    }
}

@Composable
private fun MemoryTagChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.vermilion else colors.surface,
        border = BorderStroke(
            width = layout.borderStrokeWidth,
            color = if (selected) colors.vermilion else colors.divider,
        ),
        modifier = Modifier
            .defaultMinSize(minHeight = layout.dp(40f))
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.surface else colors.ink,
            )
        }
    }
}

@Composable
private fun OfflineAnalysisBanner(
    analysis: StoryAnalysis?,
    onAnalyze: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                ) {
                    Icon(
                        imageVector = LichIcons.Sparkles,
                        contentDescription = null,
                        tint = colors.vermilion,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                    Text(
                        text = "Tổng hợp chủ đề (Ngoại tuyến)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.paper,
                    border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.dp(36f))
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onAnalyze),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceSm),
                    ) {
                        Text(
                            text = "Phân tích",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.vermilion,
                        )
                    }
                }
            }
            if (analysis != null) {
                Text(
                    text = "${analysis.moodLabelVi} · ${analysis.reflectionVi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            } else {
                Text(
                    text = "Xử lý 100% trên thiết bị, không gửi dữ liệu ra ngoài.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
        }
    }
}

@Composable
private fun MemoryEntryCard(
    entry: MemoryEntry,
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(layout.pillCornerRadius),
                        color = colors.vermilion.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = entry.tag.labelVi,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.vermilion,
                            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(3f)),
                        )
                    }
                    Text(
                        text = "${entry.date.formatDisplayVi()} · Âm ${entry.lunarDate.day}/${entry.lunarDate.month}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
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
                        contentDescription = "Xóa ký ức",
                        tint = colors.inkFaint,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                }
            }
            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
