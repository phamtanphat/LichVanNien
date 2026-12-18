package app.lichvannien.ui.alarm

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import app.lichvannien.domain.alarm.AlarmModel
import app.lichvannien.domain.alarm.AlarmRepeatMode
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun AlarmClockScreen(
    viewModel: AlarmClockViewModel,
    onBack: () -> Unit,
    onOpenAlarmEdit: (alarmId: String?) -> Unit = { viewModel.onRequestUpcomingEditor() },
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(Unit) {
        viewModel.refreshPermission()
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
            AlarmClockTopBar(
                onBack = onBack,
                onAddAlarm = { onOpenAlarmEdit(null) },
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "hero_next_alarm") {
                    NextAlarmHeroCard(uiState = uiState)
                }

                if (!uiState.canScheduleExactAlarms) {
                    item(key = "exact_alarm_banner") {
                        ExactAlarmPermissionCard(
                            onGrantClick = viewModel::onRequestExactAlarmPermission,
                        )
                    }
                }

                item(key = "mung1_ram_preset") {
                    Mung1RamPresetCard(
                        enabled = uiState.isMung1RamPresetEnabled,
                        onToggle = viewModel::onToggleMung1RamPreset,
                    )
                }

                if (uiState.alarms.isEmpty() && !uiState.isLoading) {
                    item(key = "empty_alarms") {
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
                                    text = "Chưa có báo thức nào",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink,
                                )
                                Text(
                                    text = "Bật nhanh lịch nhắc Mùng 1 & Rằm ở trên hoặc thêm báo thức mới.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkFaint,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.alarms,
                        key = { it.id },
                    ) { alarm ->
                        AlarmRowCard(
                            alarm = alarm,
                            onClick = { onOpenAlarmEdit(alarm.id) },
                            onToggle = { viewModel.onToggleAlarm(alarm.id) },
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
private fun AlarmClockTopBar(
    onBack: () -> Unit,
    onAddAlarm: () -> Unit,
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
                text = "Báo thức Âm · Dương",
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
                .clickable(role = Role.Button, onClick = onAddAlarm),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.Plus,
                    contentDescription = "Thêm báo thức",
                    tint = colors.surface,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
            }
        }
    }
}

@Composable
private fun NextAlarmHeroCard(uiState: AlarmClockUiState) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val next = uiState.nextTrigger
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Text(
                text = "Chuông kế tiếp",
                style = MaterialTheme.typography.labelLarge,
                color = colors.inkFaint,
            )
            Text(
                text = uiState.nextCountdownVi ?: "Tất cả báo thức đang tắt",
                style = MaterialTheme.typography.titleLarge,
                color = if (next != null) colors.vermilion else colors.inkFaint,
            )
            if (next != null) {
                Text(
                    text = "${next.alarm.formattedTime()} · ${next.date.formatDisplayVi()} · ${next.alarm.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ExactAlarmPermissionCard(onGrantClick: () -> Unit) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.gold.copy(alpha = 0.14f),
        border = BorderStroke(layout.borderStrokeWidth, colors.gold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = "Cấp quyền Báo thức chính xác để chuông kêu đúng giờ ngay cả khi máy đang ngủ.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = RoundedCornerShape(layout.pillCornerRadius),
                color = colors.vermilion,
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.minTouchTarget)
                    .clip(RoundedCornerShape(layout.pillCornerRadius))
                    .clickable(role = Role.Button, onClick = onGrantClick),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = layout.spaceMd),
                ) {
                    Text(
                        text = "Bật ngay",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.surface,
                    )
                }
            }
        }
    }
}

@Composable
private fun Mung1RamPresetCard(
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = layout.borderStrokeWidth,
            color = if (enabled) colors.vermilion.copy(alpha = 0.45f) else colors.divider,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Switch, onClick = onToggle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(layout.dp(2f))) {
                Text(
                    text = "Nhắc Mùng 1 & Rằm lúc 06:00",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                )
                Text(
                    text = "Tự động chuyển sang ngày Dương tương ứng mỗi tháng Âm lịch",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.surface,
                    checkedTrackColor = colors.vermilion,
                ),
            )
        }
    }
}

@Composable
private fun AlarmRowCard(
    alarm: AlarmModel,
    onClick: () -> Unit,
    onToggle: () -> Unit,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(layout.dp(4f))) {
                Text(
                    text = alarm.formattedTime(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (alarm.isEnabled) colors.ink else colors.inkFaint,
                )
                Text(
                    text = alarm.label.ifBlank { "Báo thức" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (alarm.isEnabled) colors.ink else colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = if (alarm.repeatMode == AlarmRepeatMode.LUNAR_DAYS) {
                        colors.vermilion.copy(alpha = 0.12f)
                    } else {
                        colors.paper
                    },
                ) {
                    Text(
                        text = alarm.repeatSummaryVi(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (alarm.repeatMode == AlarmRepeatMode.LUNAR_DAYS) {
                            colors.vermilion
                        } else {
                            colors.inkFaint
                        },
                        modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(3f)),
                    )
                }
            }

            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.surface,
                    checkedTrackColor = colors.vermilion,
                ),
            )
        }
    }
}
