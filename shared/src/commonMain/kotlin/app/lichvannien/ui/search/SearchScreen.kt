package app.lichvannien.ui.search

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.search.DateJumpMatch
import app.lichvannien.domain.search.SearchCategoryFilter
import app.lichvannien.domain.search.VietnameseTextNormalizer
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme
import app.lichvannien.ui.tools.ToolEntry

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    onJumpToMonth: (IsoDate) -> Unit,
    onOpenEvent: (eventId: String, occurrenceIso: String) -> Unit,
    onOpenNoteEdit: (IsoDate) -> Unit,
    onOpenMemoryEdit: (String) -> Unit,
    onOpenTool: (ToolEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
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
            SearchTopBar(
                query = uiState.query,
                focusRequester = focusRequester,
                onBack = onBack,
                onQueryChanged = viewModel::onQueryChanged,
                onClearQuery = viewModel::onClearQuery,
            )

            SearchFilterRow(
                selected = uiState.selectedFilter,
                onSelect = viewModel::onSelectFilter,
            )

            if (uiState.query.isBlank()) {
                SearchSuggestionsContent(
                    recentQueries = uiState.recentQueries,
                    onPickQuery = { picked ->
                        viewModel.onSubmitQuery(picked)
                    },
                )
            } else {
                SearchResultsList(
                    uiState = uiState,
                    onOpenDayDetail = { date ->
                        viewModel.onSubmitQuery()
                        onOpenDayDetail(date)
                    },
                    onJumpToMonth = { date ->
                        viewModel.onSubmitQuery()
                        onJumpToMonth(date)
                    },
                    onOpenEvent = { id, iso ->
                        viewModel.onSubmitQuery()
                        onOpenEvent(id, iso)
                    },
                    onOpenNoteEdit = { date ->
                        viewModel.onSubmitQuery()
                        onOpenNoteEdit(date)
                    },
                    onOpenMemoryEdit = { id ->
                        viewModel.onSubmitQuery()
                        onOpenMemoryEdit(id)
                    },
                    onOpenTool = { tool ->
                        viewModel.onSubmitQuery()
                        onOpenTool(tool)
                    },
                )
            }
        }
    }
}

@Composable
private fun SearchTopBar(
    query: String,
    focusRequester: FocusRequester,
    onBack: () -> Unit,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
) {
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

        Surface(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = layout.dp(48f)),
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
                Icon(
                    imageVector = LichIcons.Search,
                    contentDescription = null,
                    tint = colors.inkFaint,
                    modifier = Modifier.size(layout.dp(18f)),
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Tìm ngày (15/8 âm), sự kiện, ghi chú, tiện ích...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkFaint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChanged,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.ink),
                        cursorBrush = SolidColor(colors.vermilion),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                }

                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(layout.dp(32f))
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onClearQuery),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LichIcons.Close,
                            contentDescription = "Xóa từ khóa",
                            tint = colors.inkFaint,
                            modifier = Modifier.size(layout.dp(16f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFilterRow(
    selected: SearchCategoryFilter,
    onSelect: (SearchCategoryFilter) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceXs),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        SearchCategoryFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(20f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(filter) }),
                shape = RoundedCornerShape(layout.dp(20f)),
                color = if (isSelected) colors.vermilion else colors.surface,
                border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = filter.labelVi,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) colors.surface else colors.ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestionsContent(
    recentQueries: List<String>,
    onPickQuery: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
        verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
    ) {
        if (recentQueries.isNotEmpty()) {
            Text(
                text = "Tìm gần đây",
                style = MaterialTheme.typography.labelLarge,
                color = colors.inkFaint,
            )
            SuggestionChipGroup(
                items = recentQueries,
                onPick = onPickQuery,
            )
        }

        Text(
            text = "Gợi ý tra cứu nhanh",
            style = MaterialTheme.typography.labelLarge,
            color = colors.inkFaint,
        )
        SuggestionChipGroup(
            items = SearchUiState.SUGGESTED_QUERIES,
            onPick = onPickQuery,
        )
    }
}

@Composable
private fun SuggestionChipGroup(
    items: List<String>,
    onPick: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        items.forEach { text ->
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(40f))
                    .clip(RoundedCornerShape(layout.dp(16f)))
                    .clickable(role = Role.Button, onClick = { onPick(text) }),
                shape = RoundedCornerShape(layout.dp(16f)),
                color = colors.surface,
                border = BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultsList(
    uiState: SearchUiState,
    onOpenDayDetail: (IsoDate) -> Unit,
    onJumpToMonth: (IsoDate) -> Unit,
    onOpenEvent: (String, String) -> Unit,
    onOpenNoteEdit: (IsoDate) -> Unit,
    onOpenMemoryEdit: (String) -> Unit,
    onOpenTool: (ToolEntry) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val query = uiState.query

    if (!uiState.isSearching && !uiState.hasVisibleResults) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(layout.spaceXl),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Không tìm thấy kết quả phù hợp cho \"$query\".",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkFaint,
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceMd),
        verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        if (uiState.showDateJump) {
            val match = uiState.results.dateJump
            if (match != null) {
                item(key = "date_jump_card") {
                    DateJumpCard(
                        match = match,
                        onOpenDayDetail = { onOpenDayDetail(match.solarDate) },
                        onJumpToMonth = { onJumpToMonth(match.solarDate) },
                    )
                }
            }
        }

        if (uiState.showHolidays) {
            item(key = "header_holidays") {
                SectionLabel("Ngày lễ (${uiState.results.holidays.size})")
            }
            items(uiState.results.holidays, key = { "holiday_${it.stableKey}" }) { item ->
                val sub = "${item.solarDate.formatIso()} · Âm ${item.lunarDate.day}/${item.lunarDate.month}"
                SearchResultRow(
                    title = buildHighlightedText(item.holiday.name, query, colors.vermilion),
                    subtitle = sub,
                    badge = if (item.holiday.isLunar) "Âm lịch" else "Dương lịch",
                    onClick = { onOpenDayDetail(item.solarDate) },
                )
            }
        }

        if (uiState.showEvents) {
            if (uiState.results.events.isNotEmpty()) {
                item(key = "header_events") {
                    SectionLabel("Sự kiện (${uiState.results.events.size})")
                }
                items(uiState.results.events, key = { "event_${it.id}" }) { event ->
                    SearchResultRow(
                        title = buildHighlightedText(event.title, query, colors.vermilion),
                        subtitle = "${event.occurrenceDate.formatIso()} · Âm ${event.lunarDate.day}/${event.lunarDate.month}",
                        badge = "Sự kiện",
                        onClick = { onOpenEvent(event.id, event.occurrenceDate.formatIso()) },
                    )
                }
            }
            if (uiState.results.todos.isNotEmpty()) {
                item(key = "header_todos") {
                    SectionLabel("Việc cần làm (${uiState.results.todos.size})")
                }
                items(uiState.results.todos, key = { "todo_${it.id}" }) { todo ->
                    SearchResultRow(
                        title = buildHighlightedText(todo.title, query, colors.vermilion),
                        subtitle = todo.dateKey,
                        badge = if (todo.isDone) "Đã xong" else "Cần làm",
                        onClick = {
                            val date = IsoDate.parseIsoOrNull(todo.dateKey) ?: IsoDate.todayInVietnam()
                            onOpenDayDetail(date)
                        },
                    )
                }
            }
        }

        if (uiState.showNotes) {
            if (uiState.results.dailyNotes.isNotEmpty()) {
                item(key = "header_notes") {
                    SectionLabel("Ghi chú ngày (${uiState.results.dailyNotes.size})")
                }
                items(uiState.results.dailyNotes, key = { "note_${it.id}" }) { note ->
                    SearchResultRow(
                        title = buildHighlightedText(note.previewSnippet(90), query, colors.vermilion),
                        subtitle = "${note.dateKey} · Âm ${note.lunarDate.day}/${note.lunarDate.month}",
                        badge = "Ghi chú",
                        onClick = { onOpenNoteEdit(note.date) },
                    )
                }
            }
            if (uiState.results.memories.isNotEmpty()) {
                item(key = "header_memories") {
                    SectionLabel("Ký ức (${uiState.results.memories.size})")
                }
                items(uiState.results.memories, key = { "memory_${it.id}" }) { memory ->
                    SearchResultRow(
                        title = buildHighlightedText(memory.content.take(90), query, colors.vermilion),
                        subtitle = "${memory.date.formatIso()} · ${memory.tag.labelVi}",
                        badge = "Ký ức",
                        onClick = { onOpenMemoryEdit(memory.id) },
                    )
                }
            }
        }

        if (uiState.showTools) {
            item(key = "header_tools") {
                SectionLabel("Tiện ích (${uiState.results.tools.size})")
            }
            items(uiState.results.tools, key = { "tool_${it.id}" }) { tool ->
                SearchResultRow(
                    title = buildHighlightedText(tool.titleVi, query, colors.vermilion),
                    subtitle = tool.subtitleVi,
                    badge = if (tool.isAvailable) "Mở" else "Sắp ra mắt",
                    onClick = { onOpenTool(tool) },
                )
            }
        }

        item(key = "search_bottom_pad") {
            Spacer(Modifier.height(layout.dp(32f)))
        }
    }
}

@Composable
private fun DateJumpCard(
    match: DateJumpMatch,
    onOpenDayDetail: () -> Unit,
    onJumpToMonth: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1.25f), colors.vermilion),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = "NHẢY THẲNG TỚI NGÀY",
                style = MaterialTheme.typography.labelSmall,
                color = colors.vermilion,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = match.labelVi,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.dp(40f))
                        .clip(RoundedCornerShape(layout.dp(12f)))
                        .clickable(role = Role.Button, onClick = onOpenDayDetail),
                    shape = RoundedCornerShape(layout.dp(12f)),
                    color = colors.vermilion,
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Xem chi tiết ngày",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.surface,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.dp(40f))
                        .clip(RoundedCornerShape(layout.dp(12f)))
                        .clickable(role = Role.Button, onClick = onJumpToMonth),
                    shape = RoundedCornerShape(layout.dp(12f)),
                    color = colors.surface,
                    border = BorderStroke(layout.dp(1f), colors.divider),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Mở lịch tháng",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ink,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = colors.inkFaint,
        modifier = Modifier.padding(top = layout.spaceSm),
    )
}

@Composable
private fun SearchResultRow(
    title: AnnotatedString,
    subtitle: String,
    badge: String,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(56f))
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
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
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = colors.vermilion,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private fun buildHighlightedText(
    source: String,
    query: String,
    highlightColor: Color,
): AnnotatedString {
    val range = VietnameseTextNormalizer.findHighlightRange(source, query)
        ?: return AnnotatedString(source)
    return buildAnnotatedString {
        if (range.first > 0) {
            append(source.substring(0, range.first))
        }
        withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold)) {
            append(source.substring(range.first, range.last + 1))
        }
        if (range.last + 1 < source.length) {
            append(source.substring(range.last + 1))
        }
    }
}
