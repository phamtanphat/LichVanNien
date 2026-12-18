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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import app.lichvannien.domain.alarm.AlarmRepeatMode
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun AlarmEditScreen(
    alarmId: String?,
    viewModel: AlarmEditViewModel,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(alarmId) {
        viewModel.load(alarmId)
    }

    LaunchedEffect(uiState.isSaved, uiState.isDeleted) {
        if (uiState.isSaved || uiState.isDeleted) {
            viewModel.consumeCompletion()
            onCompleted()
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
            AlarmEditTopBar(
                isEditing = uiState.isEditing,
                onBack = onBack,
                onSave = viewModel::onSave,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "time_picker") {
                    AlarmTimeStepperCard(
                        hour = uiState.hour,
                        minute = uiState.minute,
                        previewText = uiState.nextTriggerPreviewVi,
                        onStepHour = viewModel::onStepHour,
                        onStepMinute = viewModel::onStepMinute,
                    )
                }

                item(key = "repeat_mode") {
                    AlarmRepeatSection(
                        uiState = uiState,
                        onSelectMode = viewModel::onSelectRepeatMode,
                        onToggleWeekday = viewModel::onToggleWeekday,
                        onToggleLunarDay = viewModel::onToggleLunarDay,
                        onToggleEndOfMonth = viewModel::onToggleEndOfLunarMonth,
                    )
                }

                item(key = "label_and_options") {
                    AlarmOptionsCard(
                        label = uiState.label,
                        snoozeMinutes = uiState.snoozeMinutes,
                        vibrate = uiState.vibrate,
                        onLabelChanged = viewModel::onLabelChanged,
                        onSelectSnooze = viewModel::onSelectSnooze,
                        onToggleVibrate = viewModel::onToggleVibrate,
                    )
                }

                if (uiState.isEditing) {
                    item(key = "delete_btn") {
                        Surface(
                            shape = RoundedCornerShape(layout.cardCornerRadius),
                            color = colors.seal.copy(alpha = 0.12f),
                            border = BorderStroke(layout.borderStrokeWidth, colors.seal.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = layout.minTouchTarget)
                                .clip(RoundedCornerShape(layout.cardCornerRadius))
                                .clickable(role = Role.Button, onClick = viewModel::onDelete),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(layout.spaceMd)) {
                                Text(
                                    text = "Xóa báo thức này",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.seal,
                                )
                            }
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
private fun AlarmEditTopBar(
    isEditing: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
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
                text = if (isEditing) "Sửa báo thức" else "Tạo báo thức",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
            )
        }

        Surface(
            shape = RoundedCornerShape(layout.pillCornerRadius),
            color = colors.vermilion,
            modifier = Modifier
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .clickable(role = Role.Button, onClick = onSave),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = layout.spaceLg),
            ) {
                Text(
                    text = "Lưu",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.surface,
                )
            }
        }
    }
}

@Composable
private fun AlarmTimeStepperCard(
    hour: Int,
    minute: Int,
    previewText: String,
    onStepHour: (Int) -> Unit,
    onStepMinute: (Int) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(layout.spaceLg),
            ) {
                TimeUnitStepper(
                    label = "Giờ",
                    value = hour.toString().padStart(2, '0'),
                    onIncrement = { onStepHour(1) },
                    onDecrement = { onStepHour(-1) },
                )
                Text(
                    text = ":",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.vermilion,
                )
                TimeUnitStepper(
                    label = "Phút",
                    value = minute.toString().padStart(2, '0'),
                    onIncrement = { onStepMinute(5) },
                    onDecrement = { onStepMinute(-5) },
                )
            }

            Text(
                text = previewText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.vermilion,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TimeUnitStepper(
    label: String,
    value: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.inkFaint)
        Surface(
            shape = CircleShape,
            color = colors.paper,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onIncrement),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("+", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 40.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = colors.ink,
        )
        Surface(
            shape = CircleShape,
            color = colors.paper,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDecrement),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("−", style = MaterialTheme.typography.titleLarge, color = colors.ink)
            }
        }
    }
}

@Composable
private fun AlarmRepeatSection(
    uiState: AlarmEditUiState,
    onSelectMode: (AlarmRepeatMode) -> Unit,
    onToggleWeekday: (Int) -> Unit,
    onToggleLunarDay: (Int) -> Unit,
    onToggleEndOfMonth: (Boolean) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Text(
                text = "Lịch lặp lại",
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                ModePill(
                    label = "Thứ Dương lịch",
                    selected = uiState.repeatMode == AlarmRepeatMode.SOLAR_WEEKDAYS,
                    onClick = { onSelectMode(AlarmRepeatMode.SOLAR_WEEKDAYS) },
                    modifier = Modifier.weight(1f),
                )
                ModePill(
                    label = "Ngày Âm lịch",
                    selected = uiState.repeatMode == AlarmRepeatMode.LUNAR_DAYS,
                    onClick = { onSelectMode(AlarmRepeatMode.LUNAR_DAYS) },
                    modifier = Modifier.weight(1f),
                )
            }

            if (uiState.repeatMode == AlarmRepeatMode.SOLAR_WEEKDAYS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val labels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
                    labels.forEachIndexed { idx, dayLabel ->
                        val dayOfWeek = idx + 1
                        val selected = (uiState.weekdaysMask and (1 shl idx)) != 0
                        Surface(
                            shape = CircleShape,
                            color = if (selected) colors.vermilion else colors.paper,
                            border = BorderStroke(
                                width = layout.borderStrokeWidth,
                                color = if (selected) colors.vermilion else colors.divider,
                            ),
                            modifier = Modifier
                                .size(layout.dp(42f))
                                .clip(CircleShape)
                                .clickable(role = Role.Checkbox, onClick = { onToggleWeekday(dayOfWeek) }),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.surface else colors.ink,
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    ModePill(
                        label = "Mùng 1",
                        selected = 1 in uiState.lunarDays,
                        onClick = { onToggleLunarDay(1) },
                        modifier = Modifier.weight(1f),
                    )
                    ModePill(
                        label = "Rằm (15)",
                        selected = 15 in uiState.lunarDays,
                        onClick = { onToggleLunarDay(15) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cuối tháng Âm (29 hoặc 30)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.ink,
                        )
                        Text(
                            text = "Tự động kêu ngày 29 nếu tháng thiếu",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkFaint,
                        )
                    }
                    Switch(
                        checked = uiState.includeEndOfLunarMonth,
                        onCheckedChange = onToggleEndOfMonth,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.surface,
                            checkedTrackColor = colors.vermilion,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun AlarmOptionsCard(
    label: String,
    snoozeMinutes: Int,
    vibrate: Boolean,
    onLabelChanged: (String) -> Unit,
    onSelectSnooze: (Int) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            OutlinedTextField(
                value = label,
                onValueChange = onLabelChanged,
                label = { Text("Nhãn báo thức") },
                placeholder = { Text("Ví dụ: Thắp hương Rằm") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.vermilion,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Báo lại sau",
                style = MaterialTheme.typography.labelLarge,
                color = colors.inkFaint,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                listOf(5, 10, 15).forEach { mins ->
                    ModePill(
                        label = "$mins phút",
                        selected = snoozeMinutes == mins,
                        onClick = { onSelectSnooze(mins) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Rung khi đổ chuông",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
                Switch(
                    checked = vibrate,
                    onCheckedChange = onToggleVibrate,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.surface,
                        checkedTrackColor = colors.vermilion,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.vermilion else colors.paper,
        border = BorderStroke(
            width = layout.borderStrokeWidth,
            color = if (selected) colors.vermilion else colors.divider,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = layout.spaceSm)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.surface else colors.ink,
            )
        }
    }
}
