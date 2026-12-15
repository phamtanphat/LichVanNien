package app.lichvannien.ui.hours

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.FullHourSlot
import app.lichvannien.core.lunar.GioChapNote
import app.lichvannien.core.lunar.HourCountdownStatus
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun HoursScreen(
    initialDate: IsoDate,
    viewModel: HoursViewModel,
    onBack: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(initialDate) {
        viewModel.openDate(initialDate)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        HoursTopBar(
            selectedDate = uiState.selectedDate,
            canStepPrev = uiState.canStepPrevious,
            canStepNext = uiState.canStepNext,
            showTodayChip = !uiState.isViewingToday,
            onBack = onBack,
            onPrevDay = viewModel::onPreviousDay,
            onNextDay = viewModel::onNextDay,
            onJumpToday = viewModel::onJumpToToday,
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
                val countdown = uiState.countdown
                if (countdown != null) {
                    item(key = "countdown-banner") {
                        LiveHourCountdownBanner(countdown = countdown)
                    }
                }

                item(key = "day-summary") {
                    DayHoursSummaryCard(
                        state = uiState,
                        onOpenDayDetail = { onOpenDayDetail(uiState.selectedDate) },
                    )
                }

                item(key = "filter-toggle") {
                    HoursFilterBar(
                        showHoangDaoOnly = uiState.showHoangDaoOnly,
                        onSelectOnlyGood = viewModel::onToggleHoangDaoOnly,
                    )
                }

                items(
                    items = uiState.visibleHours,
                    key = { "hour-${it.slot.chiIndex}" },
                ) { slot ->
                    HourTimelineCard(
                        item = slot,
                        isActiveNow = uiState.activeChiIndex == slot.slot.chiIndex,
                    )
                }

                item(key = "gio-chap") {
                    GioChapExplainerCard(note = uiState.gioChapNote)
                }

                item(key = "bottom-spacer") {
                    Spacer(Modifier.height(layout.spaceLg))
                }
            }
        }
    }
}

@Composable
private fun LiveHourCountdownBanner(countdown: HourCountdownStatus) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val accent = if (countdown.isCurrentlyGood) colors.jade else colors.gold
    val active = countdown.activeSlot
    val next = countdown.nextGoodSlot
    val hours = countdown.minutesUntilNextGood / 60
    val mins = countdown.minutesUntilNextGood % 60
    val countdownLabel = when {
        countdown.isCurrentlyGood -> "Đang trong Giờ Hoàng Đạo"
        hours > 0 && mins > 0 -> "Giờ tốt kế tiếp: ${next.canChi.label} (${formatHourSpan(next)}) · sau ${hours}g ${mins}p"
        hours > 0 -> "Giờ tốt kế tiếp: ${next.canChi.label} (${formatHourSpan(next)}) · sau ${hours}g"
        else -> "Giờ tốt kế tiếp: ${next.canChi.label} (${formatHourSpan(next)}) · sau ${mins}p"
    }

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(layout.borderStrokeWidth, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                Icon(
                    imageVector = LichIcons.Clock,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(layout.dp(18f)),
                )
                Text(
                    text = "Giờ hiện tại: ${active.canChi.label} (${formatHourSpan(active)})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                )
            }
            Text(
                text = countdownLabel + if (countdown.crossesMidnight) " (ngày mai)" else "",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = accent,
            )
        }
    }
}

@Composable
private fun DayHoursSummaryCard(
    state: HoursUiState,
    onOpenDayDetail: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.85f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.dp(3f)),
            ) {
                Text(
                    text = "${state.dayCanChiLabel} · ${state.lunarLabel}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                Text(
                    text = "Hỷ Thần: ${state.hyThan} · Tài Thần: ${state.taiThan}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkFaint,
                )
            }
            Surface(
                shape = RoundedCornerShape(layout.pillCornerRadius),
                color = colors.paper,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.minTouchTarget)
                    .clip(RoundedCornerShape(layout.pillCornerRadius))
                    .clickable(role = Role.Button, onClick = onOpenDayDetail),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = layout.spaceMd),
                ) {
                    Text(
                        text = "Chi tiết →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.vermilion,
                    )
                }
            }
        }
    }
}

@Composable
private fun HoursFilterBar(
    showHoangDaoOnly: Boolean,
    onSelectOnlyGood: (Boolean) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .background(colors.paperShade)
            .padding(layout.spaceXs),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
    ) {
        HoursSegment("Tất cả 12 giờ", !showHoangDaoOnly, { onSelectOnlyGood(false) }, Modifier.weight(1f))
        HoursSegment("Chỉ 6 Giờ Hoàng Đạo", showHoangDaoOnly, { onSelectOnlyGood(true) }, Modifier.weight(1f))
    }
}

@Composable
private fun HoursSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.surface else Color.Transparent,
        shadowElevation = if (selected) layout.dp(1f) else layout.dp(0f),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = layout.spaceSm)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) colors.ink else colors.inkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HourTimelineCard(
    item: FullHourSlot,
    isActiveNow: Boolean,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val isGood = item.slot.isHoangDao
    val qualityAccent = if (isGood) colors.jade else colors.seal
    val borderColor = when {
        isActiveNow && isGood -> colors.jade
        isActiveNow -> colors.inkFaint
        isGood -> colors.jade.copy(alpha = 0.4f)
        else -> colors.divider.copy(alpha = 0.75f)
    }

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = if (isActiveNow) qualityAccent.copy(alpha = 0.08f) else colors.surface,
        border = BorderStroke(
            width = if (isActiveNow) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = borderColor,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Surface(
                shape = RoundedCornerShape(layout.spaceMd),
                color = colors.paper,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
            ) {
                Text(
                    text = formatHourSpan(item),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = layout.dp(10f), vertical = layout.spaceSm),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.dp(3f)),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.canChi.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )
                    Text(
                        text = if (isGood) "Hoàng Đạo" else "Hắc Đạo",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = qualityAccent,
                    )
                    if (isActiveNow) {
                        Text(
                            text = "· Hiện tại",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.vermilion,
                        )
                    }
                }
                Text(
                    text = "${item.slot.deityName} · Lục Nhâm: ${item.lucNham.nameVi} (${item.lucNham.summaryVi})",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun GioChapExplainerCard(note: GioChapNote) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.gold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Text(
                text = "Lưu ý Giờ Chập (23:00–01:00)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink,
            )
            Text(
                text = note.explanationVi,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = layout.sp(20f)),
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun HoursTopBar(
    selectedDate: IsoDate,
    canStepPrev: Boolean,
    canStepNext: Boolean,
    showTodayChip: Boolean,
    onBack: () -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val dateLabel = "${selectedDate.day.toString().padStart(2, '0')}/" +
        "${selectedDate.month.toString().padStart(2, '0')}/${selectedDate.year}"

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
            HoursBarButton(LichIcons.ArrowBack, "Quay lại", onBack)

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                HoursBarButton(LichIcons.ChevronLeft, "Ngày trước", onPrevDay, enabled = canStepPrev)
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = layout.spaceSm),
                )
                HoursBarButton(LichIcons.ChevronRight, "Ngày sau", onNextDay, enabled = canStepNext)
            }

            if (showTodayChip) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onJumpToday),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                    ) {
                        Text(
                            text = "Hôm nay",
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
private fun HoursBarButton(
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

private fun formatHourSpan(item: FullHourSlot): String {
    val s = item.slot.startHour.toString().padStart(2, '0')
    val e = item.slot.endHour.toString().padStart(2, '0')
    return "$s:00–$e:00"
}
