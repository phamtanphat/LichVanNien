package app.lichvannien.ui.events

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.data.calendar.ImportedOccurrenceModel
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun ImportedEventsScreen(
    viewModel: ImportedEventsViewModel,
    onBack: () -> Unit,
    onOpenSources: () -> Unit,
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
            ImportedEventsTopBar(
                onBack = onBack,
                onOpenSources = onOpenSources,
            )

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                label = { Text("Tìm trong lịch đã nhập...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.spaceLg),
            )

            SourceFilterChipsRow(
                sources = uiState.sources,
                selectedSourceId = uiState.selectedSourceId,
                onSelect = viewModel::onSelectSource,
            )

            if (uiState.statusNotice != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = layout.spaceLg, vertical = layout.spaceXs),
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = colors.jade.copy(alpha = 0.12f),
                    border = BorderStroke(layout.dp(1f), colors.jade.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = uiState.statusNotice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.ink,
                        modifier = Modifier.padding(layout.spaceMd),
                    )
                }
            }

            if (uiState.occurrences.isEmpty()) {
                EmptyImportedEventsView(
                    hasSources = uiState.sources.isNotEmpty(),
                    onOpenSources = onOpenSources,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    items(
                        uiState.occurrences,
                        key = { "${it.sourceId}|${it.uid}|${it.recurrenceId}|${it.startUtc}" },
                    ) { occ ->
                        ImportedOccurrenceCard(
                            occurrence = occ,
                            sourceName = uiState.sourcesById[occ.sourceId]?.name ?: "Lịch ngoài",
                            onInspect = { viewModel.onInspectOccurrence(occ) },
                            onClone = { viewModel.onCloneToPersonalEvent(occ) },
                        )
                    }
                    item(key = "bottom_pad") {
                        Spacer(Modifier.height(layout.dp(32f)))
                    }
                }
            }
        }
    }

    val inspected = uiState.selectedOccurrence
    if (inspected != null) {
        ImportedOccurrenceDetailDialog(
            occurrence = inspected,
            sourceName = uiState.sourcesById[inspected.sourceId]?.name ?: "Lịch ngoài",
            onDismiss = { viewModel.onInspectOccurrence(null) },
            onClone = { viewModel.onCloneToPersonalEvent(inspected) },
        )
    }
}

@Composable
private fun ImportedEventsTopBar(
    onBack: () -> Unit,
    onOpenSources: () -> Unit,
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
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = layout.dp(44f), minHeight = layout.dp(44f))
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LichIcons.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.dp(22f)),
                )
            }
            Text(
                text = "Sự kiện lịch ngoài",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
        }
        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = layout.dp(38f))
                .clip(RoundedCornerShape(layout.dp(12f)))
                .clickable(role = Role.Button, onClick = onOpenSources),
            shape = RoundedCornerShape(layout.dp(12f)),
            color = colors.surface,
            border = BorderStroke(layout.dp(1f), colors.divider),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Nguồn lịch",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.vermilion,
                )
            }
        }
    }
}

@Composable
private fun SourceFilterChipsRow(
    sources: List<CalendarSourceModel>,
    selectedSourceId: String?,
    onSelect: (String?) -> Unit,
) {
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        SourceFilterChip(
            label = "Tất cả nguồn",
            selected = selectedSourceId == null,
            onClick = { onSelect(null) },
        )
        sources.forEach { src ->
            SourceFilterChip(
                label = src.name,
                selected = selectedSourceId == src.id,
                onClick = { onSelect(src.id) },
            )
        }
    }
}

@Composable
private fun SourceFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = layout.dp(36f))
            .clip(RoundedCornerShape(layout.dp(18f)))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(layout.dp(18f)),
        color = if (selected) colors.vermilion else colors.surface,
        border = if (selected) null else BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.surface else colors.ink,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun ImportedOccurrenceCard(
    occurrence: ImportedOccurrenceModel,
    sourceName: String,
    onInspect: () -> Unit,
    onClone: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(60f))
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onInspect),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
            ) {
                Text(
                    text = occurrence.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val dateText = occurrence.startCivilDate ?: "Lịch ngoài"
                Text(
                    text = "$dateText · $sourceName",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "Sao chép",
                style = MaterialTheme.typography.labelMedium,
                color = colors.vermilion,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(layout.dp(8f)))
                    .clickable(role = Role.Button, onClick = onClone)
                    .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
            )
        }
    }
}

@Composable
private fun EmptyImportedEventsView(
    hasSources: Boolean,
    onOpenSources: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(layout.spaceXl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (hasSources) {
                "Không có sự kiện nào khớp bộ lọc."
            } else {
                "Chưa có nguồn lịch ngoài nào được bật."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink,
        )
        Spacer(Modifier.height(layout.spaceMd))
        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = layout.dp(46f))
                .clip(RoundedCornerShape(layout.dp(12f)))
                .clickable(role = Role.Button, onClick = onOpenSources),
            shape = RoundedCornerShape(layout.dp(12f)),
            color = colors.vermilion,
        ) {
            Box(
                modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Quản lý Nguồn lịch",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.surface,
                )
            }
        }
    }
}

@Composable
private fun ImportedOccurrenceDetailDialog(
    occurrence: ImportedOccurrenceModel,
    sourceName: String,
    onDismiss: () -> Unit,
    onClone: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val body = buildString {
        appendLine("Nguồn: $sourceName")
        occurrence.startCivilDate?.let { appendLine("Ngày: $it") }
        occurrence.location?.let { appendLine("Địa điểm: $it") }
        occurrence.notes?.let {
            appendLine()
            append(it)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.ink,
        textContentColor = colors.ink,
        title = { Text(occurrence.title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(body.trim(), style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onClone) {
                Text("Sao chép vào Sự kiện cá nhân", color = colors.vermilion)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = colors.inkFaint)
            }
        },
    )
}
