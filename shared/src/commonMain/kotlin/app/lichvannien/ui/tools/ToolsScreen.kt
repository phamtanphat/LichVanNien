package app.lichvannien.ui.tools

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun ToolsScreen(
    viewModel: ToolsViewModel,
    onBack: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenHolidays: () -> Unit,
    onOpenHours: () -> Unit,
    onOpenWeek: () -> Unit,
    onOpenYear: () -> Unit,
    onOpenAlarmClock: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onOpenMemory: () -> Unit = {},
    onOpenEventImport: () -> Unit = {},
    onOpenCalendarSources: () -> Unit = {},
    onOpenImportedEvents: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    val launchTool: (ToolEntry) -> Unit = { entry ->
        viewModel.onToolOpened(entry)
        when (entry.action) {
            ToolAction.OPEN_CONVERTER -> onOpenConverter()
            ToolAction.OPEN_HOLIDAYS -> onOpenHolidays()
            ToolAction.OPEN_HOURS -> onOpenHours()
            ToolAction.OPEN_WEEK -> onOpenWeek()
            ToolAction.OPEN_YEAR -> onOpenYear()
            ToolAction.OPEN_ALARM_CLOCK -> onOpenAlarmClock()
            ToolAction.OPEN_NOTES -> onOpenNotes()
            ToolAction.OPEN_MEMORY -> onOpenMemory()
            ToolAction.OPEN_EVENT_IMPORT -> onOpenEventImport()
            ToolAction.OPEN_CALENDAR_SOURCES -> onOpenCalendarSources()
            ToolAction.OPEN_IMPORTED_EVENTS -> onOpenImportedEvents()
            ToolAction.UPCOMING -> Unit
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
            ToolsTopBar(onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = layout.spaceLg,
                    vertical = layout.spaceMd,
                ),
                verticalArrangement = Arrangement.spacedBy(layout.spaceLg),
            ) {
                item(key = "search_bar") {
                    ToolsSearchField(
                        query = uiState.searchQuery,
                        onQueryChanged = viewModel::onSearchQueryChanged,
                        onClear = viewModel::onClearSearch,
                    )
                }

                if (uiState.searchQuery.isBlank() && uiState.frequentTools.isNotEmpty()) {
                    item(key = "frequent_section") {
                        FrequentToolsSection(
                            frequentTools = uiState.frequentTools,
                            onSelectTool = launchTool,
                        )
                    }
                }

                if (uiState.categoryGroups.isEmpty()) {
                    item(key = "empty_search") {
                        EmptyToolsSearchCard(query = uiState.searchQuery)
                    }
                } else {
                    items(
                        items = uiState.categoryGroups,
                        key = { it.category.name },
                    ) { group ->
                        ToolCategorySection(
                            group = group,
                            pinnedIds = uiState.pinnedToolIds,
                            onSelectTool = launchTool,
                            onTogglePin = viewModel::onTogglePin,
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(layout.spaceXl))
                }
            }
        }
    }

    val notice = uiState.upcomingNotice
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
private fun ToolsTopBar(onBack: () -> Unit) {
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

        Text(
            text = "Tiện ích",
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
        )

        Spacer(Modifier.size(layout.minTouchTarget))
    }
}

@Composable
private fun ToolsSearchField(
    query: String,
    onQueryChanged: (String) -> Unit,
    onClear: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        singleLine = true,
        shape = RoundedCornerShape(layout.cardCornerRadius),
        leadingIcon = {
            Icon(
                imageVector = LichIcons.Search,
                contentDescription = null,
                tint = colors.inkFaint,
                modifier = Modifier.size(layout.dp(18f)),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Box(
                    modifier = Modifier
                        .size(layout.minTouchTarget)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onClear),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LichIcons.Close,
                        contentDescription = "Xóa tìm kiếm",
                        tint = colors.inkFaint,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                }
            }
        } else {
            null
        },
        placeholder = {
            Text(
                text = "Tìm tiện ích (ví dụ: doi ngay, gio tot, van khan)...",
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
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun FrequentToolsSection(
    frequentTools: List<RankedTool>,
    onSelectTool: (ToolEntry) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val columns = 3
    val rows = frequentTools.chunked(columns)

    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
        Text(
            text = "Hay dùng & Đã ghim",
            style = MaterialTheme.typography.labelLarge,
            color = colors.inkFaint,
        )
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                rowItems.forEach { ranked ->
                    FrequentToolTile(
                        ranked = ranked,
                        onClick = { onSelectTool(ranked.tool) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FrequentToolTile(
    ranked: RankedTool,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val entry = ranked.tool
    val tint = if (entry.isAvailable) colors.vermilion else colors.inkFaint

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = if (ranked.isPinned) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (ranked.isPinned) colors.vermilion.copy(alpha = 0.55f) else colors.divider,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = layout.dp(68f))
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.spaceMd),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.dp(6f)),
        ) {
            Icon(
                imageVector = resolveToolIcon(entry.iconKey),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(layout.dp(20f)),
            )
            Text(
                text = entry.shortLabelVi,
                style = MaterialTheme.typography.labelLarge,
                color = if (entry.isAvailable) colors.ink else colors.inkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ToolCategorySection(
    group: ToolCategoryGroup,
    pinnedIds: Set<String>,
    onSelectTool: (ToolEntry) -> Unit,
    onTogglePin: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
        Text(
            text = group.category.titleVi,
            style = MaterialTheme.typography.labelLarge,
            color = colors.inkFaint,
        )
        Surface(
            shape = RoundedCornerShape(layout.surfaceCornerRadius),
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                group.tools.forEachIndexed { index, entry ->
                    ToolListRow(
                        entry = entry,
                        isPinned = entry.id in pinnedIds,
                        onClick = { onSelectTool(entry) },
                        onTogglePin = { onTogglePin(entry.id) },
                    )
                    if (index < group.tools.lastIndex) {
                        HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolListRow(
    entry: ToolEntry,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val iconTint = if (entry.isAvailable) colors.vermilion else colors.inkFaint

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(58f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = layout.spaceLg, end = layout.spaceSm, top = layout.spaceSm, bottom = layout.spaceSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
    ) {
        Surface(
            shape = RoundedCornerShape(layout.dp(12f)),
            color = if (entry.isAvailable) colors.vermilion.copy(alpha = 0.10f) else colors.paperShade,
            modifier = Modifier.size(layout.dp(38f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = resolveToolIcon(entry.iconKey),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(layout.dp(19f)),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
        ) {
            Text(
                text = entry.titleVi,
                style = MaterialTheme.typography.titleSmall,
                color = if (entry.isAvailable) colors.ink else colors.ink.copy(alpha = 0.72f),
            )
            Text(
                text = entry.subtitleVi,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (!entry.isAvailable) {
            Surface(
                shape = RoundedCornerShape(layout.pillCornerRadius),
                color = colors.paperShade,
            ) {
                Text(
                    text = "Sắp ra mắt",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkFaint,
                    modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(4f)),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onTogglePin),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPinned) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                contentDescription = if (isPinned) "Bỏ ghim tiện ích" else "Ghim tiện ích",
                tint = if (isPinned) colors.vermilion else colors.inkFaint,
                modifier = Modifier.size(layout.dp(18f)),
            )
        }
    }
}

@Composable
private fun EmptyToolsSearchCard(query: String) {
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
                text = "Không tìm thấy tiện ích phù hợp",
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
            )
            Text(
                text = "Không có kết quả cho '$query'. Thử tìm đổi ngày, giờ tốt hoặc ngày lễ.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun resolveToolIcon(key: ToolIconKey): ImageVector = when (key) {
    ToolIconKey.SWAP -> LichIcons.SwapHoriz
    ToolIconKey.BOOKMARK -> LichIcons.Bookmark
    ToolIconKey.CLOCK -> LichIcons.Clock
    ToolIconKey.CALENDAR -> LichIcons.CalendarMonth
    ToolIconKey.COMPASS -> LichIcons.Compass
    ToolIconKey.BOOK -> LichIcons.Book
    ToolIconKey.SPARKLES -> LichIcons.Sparkles
    ToolIconKey.PALETTE -> LichIcons.Palette
    ToolIconKey.EVENTS -> LichIcons.Events
}
