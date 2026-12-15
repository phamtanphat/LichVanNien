package app.lichvannien.ui.detail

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun DayDetailScreen(
    initialDate: IsoDate,
    viewModel: DayDetailViewModel,
    onBack: () -> Unit,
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
        DayDetailTopBar(
            selectedDate = uiState.selectedDate,
            canStepPrevious = uiState.canStepPrevious,
            canStepNext = uiState.canStepNext,
            showTodayChip = !uiState.isViewingToday,
            onBack = onBack,
            onPreviousDay = viewModel::onPreviousDay,
            onNextDay = viewModel::onNextDay,
            onJumpToday = viewModel::onJumpToToday,
            onShare = viewModel::openShareDialog,
        )
        HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

        val full = uiState.almanac
        if (full == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Đang tải chi tiết lịch pháp...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkFaint,
                )
            }
        } else {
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
                    item(key = "hero") {
                        DualHeroAlmanacCard(almanac = full)
                    }
                    item(key = "pillars") {
                        PillarsAndDirectionsCard(almanac = full)
                    }
                    item(key = "hours") {
                        HoursAlmanacCard(
                            allHours = full.allHours,
                            showAllTwelve = uiState.showAllTwelveHours,
                            onToggleAllTwelve = viewModel::onToggleAllTwelveHours,
                        )
                    }
                    item(key = "truc-mansion") {
                        TrucAndMansionCard(
                            almanac = full,
                            isMansionExpanded = uiState.isMansionExpanded,
                            onToggleMansionExpanded = viewModel::onToggleMansionExpanded,
                        )
                    }
                    item(key = "stars") {
                        StarsAlmanacCard(
                            goodStars = full.goodStars,
                            badStars = full.badStars,
                            isExpanded = uiState.isAllStarsExpanded,
                            onToggleExpanded = viewModel::onToggleAllStarsExpanded,
                        )
                    }
                    item(key = "holidays-notes") {
                        HolidaysAndNotesCard(
                            almanac = full,
                            userItems = uiState.userItems,
                            pinnedHolidayIds = uiState.pinnedHolidayIds,
                            onToggleHolidayPin = viewModel::onToggleHolidayPin,
                        )
                    }
                    item(key = "bottom-spacer") {
                        Spacer(Modifier.height(layout.spaceLg))
                    }
                }
            }
        }
    }

    if (uiState.isShareDialogOpen) {
        AlertDialog(
            onDismissRequest = viewModel::dismissShareDialog,
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.ink,
            title = { Text("Chia sẻ lịch pháp", style = MaterialTheme.typography.titleMedium) },
            text = { Text(viewModel.buildShareSummary(), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissShareDialog) {
                    Text("Đóng", color = colors.vermilion)
                }
            },
        )
    }
}

@Composable
private fun DayDetailTopBar(
    selectedDate: IsoDate,
    canStepPrevious: Boolean,
    canStepNext: Boolean,
    showTodayChip: Boolean,
    onBack: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToday: () -> Unit,
    onShare: () -> Unit,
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
            TopBarCircleButton(
                icon = LichIcons.ArrowBack,
                contentDescription = "Quay lại",
                onClick = onBack,
            )

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                TopBarCircleButton(
                    icon = LichIcons.ChevronLeft,
                    contentDescription = "Ngày hôm trước",
                    enabled = canStepPrevious,
                    onClick = onPreviousDay,
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = layout.spaceSm),
                )
                TopBarCircleButton(
                    icon = LichIcons.ChevronRight,
                    contentDescription = "Ngày hôm sau",
                    enabled = canStepNext,
                    onClick = onNextDay,
                )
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
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Hôm nay",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.paper,
                            maxLines = 1,
                        )
                    }
                }
            }

            TopBarCircleButton(
                icon = LichIcons.Share,
                contentDescription = "Chia sẻ lịch pháp ngày",
                onClick = onShare,
            )
        }
    }
}

@Composable
private fun TopBarCircleButton(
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
