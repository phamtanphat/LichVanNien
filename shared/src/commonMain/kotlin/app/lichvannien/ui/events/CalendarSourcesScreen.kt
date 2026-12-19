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
import androidx.compose.material3.Switch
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
import app.lichvannien.data.calendar.CalendarSourceModel
import app.lichvannien.domain.ics.SuggestedFeed
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun CalendarSourcesScreen(
    viewModel: CalendarSourcesViewModel,
    onBack: () -> Unit,
    onOpenImportIcs: () -> Unit,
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
            CalendarSourcesTopBar(
                isRefreshing = uiState.isRefreshing,
                onBack = onBack,
                onRefreshAll = viewModel::onRefreshAll,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                if (uiState.errorNotice != null) {
                    item(key = "err_banner") {
                        SourceStatusBanner(text = uiState.errorNotice.orEmpty(), isError = true)
                    }
                }
                if (uiState.statusNotice != null) {
                    item(key = "ok_banner") {
                        SourceStatusBanner(text = uiState.statusNotice.orEmpty(), isError = false)
                    }
                }

                item(key = "add_url_card") {
                    AddFeedSubscriptionCard(
                        url = uiState.newFeedUrl,
                        name = uiState.newFeedName,
                        isBusy = uiState.isRefreshing,
                        onUrlChanged = viewModel::onNewFeedUrlChanged,
                        onNameChanged = viewModel::onNewFeedNameChanged,
                        onSubscribe = viewModel::onSubscribeCustomFeed,
                        onOpenImportIcs = onOpenImportIcs,
                    )
                }

                item(key = "device_cals_header") {
                    SourcesSectionTitle("Lịch trên thiết bị")
                }
                item(key = "device_cals_body") {
                    DeviceCalendarsCard(
                        hasPermission = uiState.hasCalendarPermission,
                        calendars = uiState.deviceCalendars,
                    )
                }

                if (uiState.subscribedSources.isNotEmpty()) {
                    item(key = "subscribed_header") {
                        SourcesSectionTitle("Nguồn .ics đang đăng ký (${uiState.subscribedSources.size})")
                    }
                    items(uiState.subscribedSources, key = { "src_${it.id}" }) { source ->
                        SubscribedSourceRow(
                            source = source,
                            onToggleEnabled = { enabled -> viewModel.onToggleSourceEnabled(source.id, enabled) },
                            onDelete = { viewModel.onDeleteSource(source.id) },
                        )
                    }
                }

                item(key = "suggested_header") {
                    SourcesSectionTitle("7 Nguồn ngày lễ gợi ý")
                }
                items(uiState.suggestedFeeds, key = { "sug_${it.id}" }) { feed ->
                    SuggestedFeedRow(
                        feed = feed,
                        isSubscribed = feed.url in uiState.subscribedUrls,
                        onToggle = { viewModel.onToggleSuggestedFeed(feed) },
                    )
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(layout.dp(32f)))
                }
            }
        }
    }
}

@Composable
private fun CalendarSourcesTopBar(
    isRefreshing: Boolean,
    onBack: () -> Unit,
    onRefreshAll: () -> Unit,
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
                text = "Nguồn lịch ngoài",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
        }

        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = layout.dp(38f))
                .clip(RoundedCornerShape(layout.dp(12f)))
                .clickable(enabled = !isRefreshing, role = Role.Button, onClick = onRefreshAll),
            shape = RoundedCornerShape(layout.dp(12f)),
            color = colors.surface,
            border = BorderStroke(layout.dp(1f), colors.divider),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isRefreshing) "Đang tải..." else "Làm mới",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.vermilion,
                )
            }
        }
    }
}

@Composable
private fun AddFeedSubscriptionCard(
    url: String,
    name: String,
    isBusy: Boolean,
    onUrlChanged: (String) -> Unit,
    onNameChanged: (String) -> Unit,
    onSubscribe: () -> Unit,
    onOpenImportIcs: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = "Đăng ký lịch qua URL (.ics / webcal)",
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
                value = url,
                onValueChange = onUrlChanged,
                label = { Text("https:// hoặc webcal://") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = name,
                onValueChange = onNameChanged,
                label = { Text("Tên hiển thị (tùy chọn)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = layout.dp(46f))
                        .clip(RoundedCornerShape(layout.dp(12f)))
                        .clickable(enabled = !isBusy && url.isNotBlank(), role = Role.Button, onClick = onSubscribe),
                    shape = RoundedCornerShape(layout.dp(12f)),
                    color = if (url.isNotBlank()) colors.vermilion else colors.divider,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Đăng ký nguồn",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.surface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.dp(46f))
                        .clip(RoundedCornerShape(layout.dp(12f)))
                        .clickable(role = Role.Button, onClick = onOpenImportIcs),
                    shape = RoundedCornerShape(layout.dp(12f)),
                    color = colors.paper,
                    border = BorderStroke(layout.dp(1f), colors.divider),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nhập .ics",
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
private fun DeviceCalendarsCard(
    hasPermission: Boolean,
    calendars: List<app.lichvannien.platform.DeviceCalendarInfo>,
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
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            if (!hasPermission) {
                Text(
                    text = "Chưa cấp quyền đọc Lịch hệ thống (tùy chọn).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
                Text(
                    text = "Các nguồn .ics bên dưới vẫn hoạt động đầy đủ mà không cần quyền Lịch thiết bị.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            } else if (calendars.isEmpty()) {
                Text(
                    text = "Không tìm thấy lịch nào trên thiết bị.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkFaint,
                )
            } else {
                calendars.forEach { cal ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = layout.dp(44f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cal.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (cal.accountName.isNotBlank()) {
                                Text(
                                    text = cal.accountName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkFaint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = if (cal.isVisible) "Đang hiện" else "Đang ẩn",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.jade,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscribedSourceRow(
    source: CalendarSourceModel,
    onToggleEnabled: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(56f)),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = source.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = source.url,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Switch(checked = source.enabled, onCheckedChange = onToggleEnabled)
            Text(
                text = "Gỡ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.vermilion,
                modifier = Modifier
                    .clip(RoundedCornerShape(layout.dp(8f)))
                    .clickable(role = Role.Button, onClick = onDelete)
                    .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
            )
        }
    }
}

@Composable
private fun SuggestedFeedRow(
    feed: SuggestedFeed,
    isSubscribed: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.dp(56f))
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Switch, onClick = onToggle),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = if (isSubscribed) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (isSubscribed) colors.vermilion else colors.divider,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.paper,
                border = BorderStroke(layout.dp(1f), colors.divider),
                modifier = Modifier.size(layout.dp(36f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = feed.regionCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.vermilion,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = feed.nameVi,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink,
                )
                Text(
                    text = feed.subtitleVi,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (isSubscribed) "Đã bật" else "Bật",
                style = MaterialTheme.typography.labelLarge,
                color = if (isSubscribed) colors.jade else colors.vermilion,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun SourcesSectionTitle(text: String) {
    val colors = LocalLichTheme.current.colors
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = colors.inkFaint,
    )
}

@Composable
private fun SourceStatusBanner(text: String, isError: Boolean) {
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
