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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import app.lichvannien.domain.events.PastEventOccurrence
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun PastEventsScreen(
    viewModel: PastEventsViewModel,
    onBack: () -> Unit,
    onOpenEvent: (eventId: String, occurrenceIso: String) -> Unit,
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
            PastEventsTopBar(
                totalCount = uiState.totalCount,
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "search_bar") {
                    PastEventsSearchBar(
                        query = uiState.query,
                        onQueryChanged = viewModel::onQueryChanged,
                    )
                }

                if (uiState.categories.isNotEmpty()) {
                    item(key = "category_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                        ) {
                            PastFilterChip(
                                label = "Tất cả",
                                selected = uiState.selectedCategoryId == null,
                                onClick = { viewModel.onSelectCategory(null) },
                            )
                            uiState.categories.forEach { cat ->
                                PastFilterChip(
                                    label = cat.name,
                                    selected = uiState.selectedCategoryId == cat.id,
                                    onClick = { viewModel.onSelectCategory(cat.id) },
                                )
                            }
                        }
                    }
                }

                if (uiState.groups.isEmpty() && !uiState.isLoading) {
                    item(key = "empty_past") {
                        Surface(
                            shape = RoundedCornerShape(layout.surfaceCornerRadius),
                            color = colors.surface,
                            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(layout.spaceXl),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
                            ) {
                                Text(
                                    text = "Chưa có sự kiện đã qua",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink,
                                )
                                Text(
                                    text = "Các sự kiện trong ${uiState.windowMonths / 12} năm gần đây sẽ xuất hiện tại đây.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkFaint,
                                )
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
                            items = group.items,
                            key = { "past_${it.eventId}_${it.occurrenceDate.jdn}" },
                        ) { item ->
                            PastEventRowCard(
                                item = item,
                                categoryName = item.categoryId?.let(uiState.categoriesById::get)?.name,
                                onClick = { onOpenEvent(item.eventId, item.occurrenceDate.formatIso()) },
                            )
                        }
                    }
                }

                item(key = "load_more") {
                    Surface(
                        shape = RoundedCornerShape(layout.cardCornerRadius),
                        color = colors.surface,
                        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = layout.minTouchTarget)
                            .clip(RoundedCornerShape(layout.cardCornerRadius))
                            .clickable(role = Role.Button, onClick = viewModel::onLoadMoreYear),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(layout.spaceMd),
                        ) {
                            Text(
                                text = "Xem thêm 1 năm trước (đang xem ${uiState.windowMonths / 12} năm)",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.vermilion,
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
}

@Composable
private fun PastEventsTopBar(
    totalCount: Int,
    onBack: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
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

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Sự kiện đã qua",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
            )
            Text(
                text = "$totalCount lượt sự kiện",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun PastEventsSearchBar(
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
                        text = "Tìm sự kiện đã qua...",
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
private fun PastFilterChip(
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
private fun PastEventRowCard(
    item: PastEventOccurrence,
    categoryName: String?,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val elapsedLabel = when {
        item.daysElapsed >= 365 -> "${item.daysElapsed / 365} năm trước"
        item.daysElapsed >= 30 -> "${item.daysElapsed / 30} tháng trước"
        else -> "${item.daysElapsed} ngày trước"
    }

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(layout.dp(2f))) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val dateSubtitle = buildString {
                    append(item.occurrenceDate.formatDisplayVi())
                    append(" · Âm ")
                    append(item.lunarDate.day)
                    append('/')
                    append(item.lunarDate.month)
                    if (!categoryName.isNullOrBlank()) {
                        append(" · ")
                        append(categoryName)
                    }
                }
                Text(
                    text = dateSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = RoundedCornerShape(layout.pillCornerRadius),
                color = colors.paper,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            ) {
                Text(
                    text = elapsedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkFaint,
                    modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(4f)),
                )
            }
        }
    }
}
