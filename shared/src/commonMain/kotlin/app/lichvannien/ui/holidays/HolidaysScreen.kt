package app.lichvannien.ui.holidays

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.ResolvedHolidayItem
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HolidaysScreen(
    viewModel: HolidaysViewModel,
    onBack: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        HolidaysTopBar(
            selectedYear = uiState.selectedYear,
            canStepPrev = uiState.canStepPrevYear,
            canStepNext = uiState.canStepNextYear,
            showCurrentYearChip = !uiState.isCurrentYear,
            onBack = onBack,
            onPrevYear = viewModel::onPreviousYear,
            onNextYear = viewModel::onNextYear,
            onJumpCurrentYear = viewModel::onJumpCurrentYear,
        )
        HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = layout.contentMaxWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = layout.screenHorizontalPadding,
                    vertical = layout.spaceLg,
                ),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "controls") {
                    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChanged,
                            singleLine = true,
                            placeholder = { Text("Tìm ngày lễ, sự kiện...", color = colors.inkFaint) },
                            shape = RoundedCornerShape(layout.cardCornerRadius),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.vermilion,
                                unfocusedBorderColor = colors.divider,
                                focusedTextColor = colors.ink,
                                unfocusedTextColor = colors.ink,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                        ) {
                            HolidayFilterMode.entries.forEach { mode ->
                                val selected = uiState.filterMode == mode
                                Surface(
                                    shape = RoundedCornerShape(layout.pillCornerRadius),
                                    color = if (selected) colors.vermilion else colors.surface,
                                    border = BorderStroke(
                                        layout.borderStrokeWidth,
                                        if (selected) colors.vermilion else colors.divider,
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = layout.minTouchTarget)
                                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                                        .clickable(role = Role.Tab) { viewModel.onSelectFilter(mode) },
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                                    ) {
                                        Text(
                                            text = mode.labelVi,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            color = if (selected) colors.paper else colors.ink,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.filteredItems.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            shape = RoundedCornerShape(layout.surfaceCornerRadius),
                            color = colors.surface,
                            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Không tìm thấy ngày lễ phù hợp.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkFaint,
                                modifier = Modifier.padding(layout.spaceLg),
                            )
                        }
                    }
                } else {
                    if (uiState.filterMode != HolidayFilterMode.PINNED && uiState.pinnedSection.isNotEmpty()) {
                        holidaySection(
                            prefix = "pinned",
                            title = "Đã ghim (${uiState.pinnedSection.size})",
                            items = uiState.pinnedSection,
                            onTogglePin = viewModel::onTogglePin,
                            onOpenDayDetail = onOpenDayDetail,
                        )
                    }
                    if (uiState.upcomingSection.isNotEmpty()) {
                        holidaySection(
                            prefix = "upcoming",
                            title = "Sắp tới (${uiState.upcomingSection.size})",
                            items = uiState.upcomingSection,
                            onTogglePin = viewModel::onTogglePin,
                            onOpenDayDetail = onOpenDayDetail,
                        )
                    }
                    if (uiState.pastSection.isNotEmpty()) {
                        holidaySection(
                            prefix = "past",
                            title = "Đã qua (${uiState.pastSection.size})",
                            items = uiState.pastSection,
                            onTogglePin = viewModel::onTogglePin,
                            onOpenDayDetail = onOpenDayDetail,
                        )
                    }
                }

                item(key = "bottom-spacer") {
                    Spacer(Modifier.height(layout.spaceLg))
                }
            }
        }
    }
}

private fun LazyListScope.holidaySection(
    prefix: String,
    title: String,
    items: List<ResolvedHolidayItem>,
    onTogglePin: (Int) -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
) {
    item(key = "header-$prefix") {
        val colors = LocalLichTheme.current.colors
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.inkFaint,
        )
    }
    items(
        items = items,
        key = { "$prefix:${it.stableKey}" },
    ) { item ->
        HolidayItemCard(
            item = item,
            onTogglePin = { onTogglePin(item.holiday.id) },
            onClick = { onOpenDayDetail(item.solarDate) },
        )
    }
}

@Composable
private fun HolidayItemCard(
    item: ResolvedHolidayItem,
    onTogglePin: () -> Unit,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val solarLabel = "${item.solarDate.day.toString().padStart(2, '0')}/" +
        item.solarDate.month.toString().padStart(2, '0')
    val lunarLabel = if (item.isShortGiaoThuaAdjusted) {
        "${item.lunarDate.day}/${item.lunarDate.month} ÂL (Tháng thiếu)"
    } else {
        "${item.lunarDate.day}/${item.lunarDate.month} ÂL"
    }
    val countdownText = when {
        item.daysFromToday == 0 -> "Hôm nay"
        item.daysFromToday > 0 -> "Còn ${item.daysFromToday} ngày"
        else -> "Đã qua ${-item.daysFromToday} ngày"
    }
    val countdownAccent = when {
        item.daysFromToday == 0 -> colors.vermilion
        item.daysFromToday in 1..14 -> colors.vermilion
        item.daysFromToday > 14 -> colors.jade
        else -> colors.inkFaint
    }

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            layout.borderStrokeWidth,
            if (item.holiday.isHoliday) colors.vermilion.copy(alpha = 0.45f) else colors.divider.copy(alpha = 0.8f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = layout.spaceMd, end = layout.spaceXs, top = layout.spaceMd, bottom = layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Surface(
                shape = RoundedCornerShape(layout.spaceMd),
                color = if (item.holiday.isHoliday) colors.vermilion.copy(alpha = 0.12f) else colors.paper,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = layout.dp(10f), vertical = layout.spaceSm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = solarLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (item.holiday.isHoliday) colors.vermilion else colors.ink,
                    )
                    Text(
                        text = item.solarDate.weekdayVi().removePrefix("Thứ ").replace("Chủ Nhật", "CN"),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.dp(3f)),
            ) {
                Text(
                    text = item.holiday.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = lunarLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.inkFaint,
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                    )
                    Text(
                        text = countdownText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = countdownAccent,
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(layout.minTouchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Checkbox, onClick = onTogglePin),
            ) {
                Icon(
                    imageVector = if (item.isPinned) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                    contentDescription = if (item.isPinned) "Bỏ ghim ${item.holiday.name}" else "Ghim ${item.holiday.name}",
                    tint = if (item.isPinned) colors.vermilion else colors.inkFaint,
                    modifier = Modifier.size(layout.dp(20f)),
                )
            }
        }
    }
}

@Composable
private fun HolidaysTopBar(
    selectedYear: Int,
    canStepPrev: Boolean,
    canStepNext: Boolean,
    showCurrentYearChip: Boolean,
    onBack: () -> Unit,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit,
    onJumpCurrentYear: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.paper),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.dp(56f))
                .padding(horizontal = layout.screenHorizontalPadding, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            HolidayBarButton(
                icon = LichIcons.ArrowBack,
                contentDescription = "Quay lại",
                onClick = onBack,
            )

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                HolidayBarButton(
                    icon = LichIcons.ChevronLeft,
                    contentDescription = "Năm trước",
                    enabled = canStepPrev,
                    onClick = onPrevYear,
                )
                Text(
                    text = "Ngày lễ $selectedYear",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = layout.spaceSm),
                )
                HolidayBarButton(
                    icon = LichIcons.ChevronRight,
                    contentDescription = "Năm sau",
                    enabled = canStepNext,
                    onClick = onNextYear,
                )
            }

            if (showCurrentYearChip) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onJumpCurrentYear),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                    ) {
                        Text(
                            text = "Năm nay",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.paper,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayBarButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(layout.minTouchTarget)
            .alpha(if (enabled) 1f else 0.38f)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.ink,
                modifier = Modifier.size(layout.cornerActionIconSize),
            )
        }
    }
}
