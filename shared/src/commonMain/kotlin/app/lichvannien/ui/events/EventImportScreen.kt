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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.domain.ics.ImportTargetMode
import app.lichvannien.domain.ics.ParsedIcsEvent
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun EventImportScreen(
    viewModel: EventImportViewModel,
    onBack: () -> Unit,
    onImportCompleted: () -> Unit,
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
            EventImportTopBar(onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "import_tabs") {
                    ImportTabSelector(
                        selected = uiState.selectedTab,
                        onSelect = viewModel::onSelectTab,
                    )
                }

                item(key = "import_input") {
                    ImportInputCard(
                        uiState = uiState,
                        onRawIcsChanged = viewModel::onRawIcsChanged,
                        onFeedUrlChanged = viewModel::onFeedUrlChanged,
                        onParseRaw = { viewModel.onParseRawInput() },
                        onValidateUrl = viewModel::onValidateFeedUrl,
                        onLoadSample = viewModel::onLoadSampleIcs,
                    )
                }

                if (uiState.errorMessage != null) {
                    item(key = "error_banner") {
                        ImportNoticeCard(
                            text = uiState.errorMessage.orEmpty(),
                            isError = true,
                        )
                    }
                }

                if (uiState.statusMessage != null) {
                    item(key = "status_banner") {
                        ImportNoticeCard(
                            text = uiState.statusMessage.orEmpty(),
                            isError = false,
                        )
                    }
                }

                if (uiState.parsedEvents.isNotEmpty()) {
                    item(key = "target_mode") {
                        TargetModeSelector(
                            selected = uiState.targetMode,
                            onSelect = viewModel::onSelectTargetMode,
                        )
                    }

                    item(key = "preview_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Xem trước (${uiState.selectedCount}/${uiState.parsedEvents.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink,
                            )
                            Text(
                                text = if (uiState.allSelected) "Bỏ chọn tất cả" else "Chọn tất cả",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.vermilion,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(layout.dp(8f)))
                                    .clickable(role = Role.Button, onClick = viewModel::onToggleSelectAll)
                                    .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
                            )
                        }
                    }

                    items(uiState.parsedEvents, key = { EventImportUiState.eventKey(it) }) { event ->
                        val key = EventImportUiState.eventKey(event)
                        ParsedEventPreviewRow(
                            event = event,
                            selected = key in uiState.selectedKeys,
                            onToggle = { viewModel.onToggleEventSelection(key) },
                        )
                    }
                }

                item(key = "bottom_space") {
                    Spacer(Modifier.height(layout.dp(24f)))
                }
            }

            if (uiState.parsedEvents.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(layout.spaceLg)
                        .defaultMinSize(minHeight = layout.dp(50f))
                        .clip(RoundedCornerShape(layout.cardCornerRadius))
                        .clickable(
                            enabled = uiState.selectedCount > 0 && !uiState.isImporting,
                            role = Role.Button,
                            onClick = { viewModel.onCommitImport { onImportCompleted() } },
                        ),
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = if (uiState.selectedCount > 0) colors.vermilion else colors.divider,
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = layout.spaceMd),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (uiState.isImporting) {
                                "Đang nhập..."
                            } else {
                                "Nhập ${uiState.selectedCount} sự kiện"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.surface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventImportTopBar(onBack: () -> Unit) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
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
        Column {
            Text(
                text = "Nhập lịch .ics",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Hỗ trợ RFC 5545, giới hạn an toàn 2 MiB",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun ImportTabSelector(
    selected: EventImportTab,
    onSelect: (EventImportTab) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        EventImportTab.entries.forEach { tab ->
            val isSelected = tab == selected
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = layout.dp(40f))
                    .clip(RoundedCornerShape(layout.dp(12f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(tab) }),
                shape = RoundedCornerShape(layout.dp(12f)),
                color = if (isSelected) colors.vermilion else colors.surface,
                border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab.labelVi,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) colors.surface else colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportInputCard(
    uiState: EventImportUiState,
    onRawIcsChanged: (String) -> Unit,
    onFeedUrlChanged: (String) -> Unit,
    onParseRaw: () -> Unit,
    onValidateUrl: () -> Unit,
    onLoadSample: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            when (uiState.selectedTab) {
                EventImportTab.PASTE_TEXT -> {
                    OutlinedTextField(
                        value = uiState.rawIcsInput,
                        onValueChange = onRawIcsChanged,
                        label = { Text("Nội dung tệp .ics (BEGIN:VCALENDAR...)") },
                        minLines = 5,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    PrimaryInlineButton(label = "Phân tích & Xem trước", onClick = onParseRaw)
                }

                EventImportTab.URL_FEED -> {
                    OutlinedTextField(
                        value = uiState.feedUrlInput,
                        onValueChange = onFeedUrlChanged,
                        label = { Text("Đường dẫn https:// hoặc webcal://") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    PrimaryInlineButton(label = "Kiểm tra đường dẫn an toàn", onClick = onValidateUrl)
                }

                EventImportTab.SAMPLE_FILE -> {
                    Text(
                        text = "Nạp nhanh bộ sự kiện iCalendar mẫu để kiểm thử quy tắc lặp RRULE và múi giờ UTC+7.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkFaint,
                    )
                    PrimaryInlineButton(label = "Nạp lịch .ics mẫu", onClick = onLoadSample)
                }
            }
        }
    }
}

@Composable
private fun PrimaryInlineButton(label: String, onClick: () -> Unit) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(48f))
            .clip(RoundedCornerShape(layout.dp(12f)))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(layout.dp(12f)),
        color = colors.vermilion,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.surface,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TargetModeSelector(
    selected: ImportTargetMode,
    onSelect: (ImportTargetMode) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
        Text(
            text = "Nơi lưu sự kiện",
            style = MaterialTheme.typography.labelLarge,
            color = colors.inkFaint,
        )
        ImportTargetMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = layout.dp(48f))
                    .clip(RoundedCornerShape(layout.cardCornerRadius))
                    .clickable(role = Role.RadioButton, onClick = { onSelect(mode) }),
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = if (isSelected) colors.vermilion.copy(alpha = 0.08f) else colors.surface,
                border = BorderStroke(
                    width = if (isSelected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
                    color = if (isSelected) colors.vermilion else colors.divider,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = mode.labelVi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = LichIcons.Check,
                            contentDescription = null,
                            tint = colors.vermilion,
                            modifier = Modifier.size(layout.dp(18f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParsedEventPreviewRow(
    event: ParsedIcsEvent,
    selected: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(56f))
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Checkbox, onClick = onToggle),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = if (selected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (selected) colors.vermilion else colors.divider,
        ),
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
                    text = event.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = buildString {
                    append(event.startDate.formatIso())
                    if (event.isAllDay) append(" · Cả ngày")
                    event.rruleSummaryVi?.let { append(" · $it") }
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }

            if (event.isDuplicateUid) {
                Text(
                    text = "Đã tồn tại",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.gold,
                    fontWeight = FontWeight.SemiBold,
                )
            } else if (selected) {
                Icon(
                    imageVector = LichIcons.Check,
                    contentDescription = "Đã chọn",
                    tint = colors.vermilion,
                    modifier = Modifier.size(layout.dp(18f)),
                )
            }
        }
    }
}

@Composable
private fun ImportNoticeCard(text: String, isError: Boolean) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val accent = if (isError) colors.vermilion else colors.jade
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(layout.dp(1f), accent.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.ink,
            modifier = Modifier.padding(layout.spaceMd),
        )
    }
}
