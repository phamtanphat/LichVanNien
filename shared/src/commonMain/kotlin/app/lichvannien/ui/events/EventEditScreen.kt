package app.lichvannien.ui.events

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import app.lichvannien.domain.events.RepeatRule
import app.lichvannien.domain.events.SeriesEditScope
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

private val REMINDER_PRESETS: List<Pair<Int?, String>> = listOf(
    null to "Không nhắc",
    0 to "Đúng giờ",
    60 to "Trước 1 giờ",
    1440 to "Trước 1 ngày",
    10080 to "Trước 1 tuần",
)

private val WEEKDAY_CHIPS: List<Pair<Int, String>> = listOf(
    1 to "T2",
    2 to "T3",
    3 to "T4",
    4 to "T5",
    5 to "T6",
    6 to "T7",
    7 to "CN",
)

@Composable
fun EventEditScreen(
    eventId: String?,
    occurrenceIso: String?,
    viewModel: EventEditViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(eventId, occurrenceIso) {
        viewModel.loadForSession(eventId, occurrenceIso)
    }

    LaunchedEffect(uiState.savedEventId) {
        if (uiState.savedEventId != null) {
            viewModel.consumeSavedEvent()
            onSaved()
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
            EventEditTopBar(
                isEditing = uiState.isEditing,
                onBack = onBack,
                onSave = viewModel::onRequestSave,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceMd),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                item(key = "title_and_calendar") {
                    EventTitleAndDateCard(uiState = uiState, viewModel = viewModel)
                }

                item(key = "repeat_section") {
                    EventRepeatCard(uiState = uiState, viewModel = viewModel)
                }

                if (uiState.templates.isNotEmpty()) {
                    item(key = "templates_section") {
                        PlanTemplatePickerCard(uiState = uiState, viewModel = viewModel)
                    }
                }

                item(key = "options_section") {
                    EventOptionsCard(uiState = uiState, viewModel = viewModel)
                }

                item(key = "bottom_pad") {
                    Spacer(Modifier.height(layout.spaceXl))
                }
            }
        }
    }

    if (uiState.showSeriesScopeDialog) {
        SeriesEditScopeDialog(
            onSelect = viewModel::onConfirmSeriesScope,
            onDismiss = viewModel::onDismissSeriesDialog,
        )
    }
}

@Composable
private fun EventEditTopBar(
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
            text = if (isEditing) "Sửa sự kiện" else "Sự kiện mới",
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
        )

        Surface(
            shape = RoundedCornerShape(layout.pillCornerRadius),
            color = colors.vermilion,
            modifier = Modifier
                .defaultMinSize(minWidth = layout.dp(68f), minHeight = layout.minTouchTarget)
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
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun EventTitleAndDateCard(
    uiState: EventEditUiState,
    viewModel: EventEditViewModel,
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
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChanged,
                singleLine = true,
                isError = uiState.validationError != null,
                placeholder = { Text("Tên sự kiện (ví dụ: Giỗ Ông Nội)", color = colors.inkFaint) },
                supportingText = uiState.validationError?.let { err -> { Text(err, color = colors.vermilion) } },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.vermilion,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink,
                    cursorColor = colors.vermilion,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                CalendarModePill(
                    label = "Dương lịch",
                    selected = !uiState.isLunar,
                    onClick = { viewModel.onToggleLunarMode(false) },
                    modifier = Modifier.weight(1f),
                )
                CalendarModePill(
                    label = "Âm lịch",
                    selected = uiState.isLunar,
                    onClick = { viewModel.onToggleLunarMode(true) },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                DateStepperBox(
                    label = if (uiState.isLunar) "Ngày Âm" else "Ngày",
                    valueText = if (uiState.isLunar) uiState.lunarDay.toString() else uiState.selectedDate.day.toString(),
                    onDecrement = { viewModel.onStepDay(-1) },
                    onIncrement = { viewModel.onStepDay(1) },
                    modifier = Modifier.weight(1f),
                )
                DateStepperBox(
                    label = if (uiState.isLunar) "Tháng Âm" else "Tháng",
                    valueText = if (uiState.isLunar) uiState.lunarMonth.toString() else uiState.selectedDate.month.toString(),
                    onDecrement = { viewModel.onStepMonth(-1) },
                    onIncrement = { viewModel.onStepMonth(1) },
                    modifier = Modifier.weight(1f),
                )
                DateStepperBox(
                    label = "Năm",
                    valueText = if (uiState.isLunar) uiState.lunarYear.toString() else uiState.selectedDate.year.toString(),
                    onDecrement = { viewModel.onStepYear(-1) },
                    onIncrement = { viewModel.onStepYear(1) },
                    modifier = Modifier.weight(1f),
                )
            }

            if (uiState.isLunar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Ưu tiên tháng nhuận (nếu có)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink,
                    )
                    Switch(
                        checked = uiState.includeLeapMonth,
                        onCheckedChange = viewModel::onToggleLeapMonth,
                        colors = SwitchDefaults.colors(checkedThumbColor = colors.surface, checkedTrackColor = colors.vermilion),
                    )
                }
            }

            Text(
                text = "Ngày Dương quy đổi: ${uiState.resolvedSolarDate.formatDisplayVi()}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventRepeatCard(
    uiState: EventEditUiState,
    viewModel: EventEditViewModel,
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
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text("Lặp lại", style = MaterialTheme.typography.labelLarge, color = colors.inkFaint)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                RepeatRule.entries.forEach { rule ->
                    SelectableChip(
                        label = rule.labelVi,
                        selected = uiState.repeatRule == rule,
                        onClick = { viewModel.onSelectRepeatRule(rule) },
                    )
                }
            }

            if (uiState.repeatRule == RepeatRule.WEEKLY) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(layout.dp(6f)),
                ) {
                    WEEKDAY_CHIPS.forEach { (dow, label) ->
                        val active = (uiState.weeklyDaysMask and (1 shl (dow - 1))) != 0
                        SelectableChip(
                            label = label,
                            selected = active,
                            onClick = { viewModel.onToggleWeekdayBit(dow) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanTemplatePickerCard(
    uiState: EventEditUiState,
    viewModel: EventEditViewModel,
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
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Mẫu chuẩn bị (${uiState.templates.size})", style = MaterialTheme.typography.labelLarge, color = colors.inkFaint)
                if (uiState.selectedTemplateSlug != null) {
                    Text(
                        text = "Bỏ chọn",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.vermilion,
                        modifier = Modifier.clickable(onClick = viewModel::onClearTemplate),
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                items(uiState.templates, key = { it.slug }) { tpl ->
                    SelectableChip(
                        label = "${tpl.nameVi} (${tpl.tasks.size})",
                        selected = uiState.selectedTemplateSlug == tpl.slug,
                        onClick = { viewModel.onApplyTemplate(tpl) },
                    )
                }
            }

            if (uiState.checklistItems.isNotEmpty()) {
                Text(
                    text = "Đã tạo sẵn ${uiState.checklistItems.size} đầu việc chuẩn bị cho sự kiện này.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.jade,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventOptionsCard(
    uiState: EventEditUiState,
    viewModel: EventEditViewModel,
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
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            if (uiState.categories.isNotEmpty()) {
                Text("Phân loại", style = MaterialTheme.typography.labelLarge, color = colors.inkFaint)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    uiState.categories.forEach { cat ->
                        SelectableChip(
                            label = cat.name,
                            selected = uiState.categoryId == cat.id,
                            onClick = { viewModel.onSelectCategory(cat.id) },
                        )
                    }
                }
            }

            Text("Nhắc trước", style = MaterialTheme.typography.labelLarge, color = colors.inkFaint)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                REMINDER_PRESETS.forEach { (minutes, label) ->
                    SelectableChip(
                        label = label,
                        selected = uiState.reminderMinutesBefore == minutes,
                        onClick = { viewModel.onSelectReminder(minutes) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Ghim đếm ngược", style = MaterialTheme.typography.bodyMedium, color = colors.ink)
                Switch(
                    checked = uiState.pinCountdown,
                    onCheckedChange = viewModel::onTogglePinCountdown,
                    colors = SwitchDefaults.colors(checkedThumbColor = colors.surface, checkedTrackColor = colors.vermilion),
                )
            }

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = viewModel::onNotesChanged,
                minLines = 2,
                maxLines = 4,
                placeholder = { Text("Ghi chú thêm (tùy chọn)...", color = colors.inkFaint) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.vermilion,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink,
                    cursorColor = colors.vermilion,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CalendarModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.vermilion.copy(alpha = 0.14f) else colors.paperShade,
        border = BorderStroke(
            width = if (selected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (selected) colors.vermilion else colors.divider,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.RadioButton, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.vermilion else colors.inkFaint,
            )
        }
    }
}

@Composable
private fun DateStepperBox(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paper,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceSm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.dp(4f)),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(layout.dp(4f)),
            ) {
                Box(
                    modifier = Modifier
                        .size(layout.dp(32f))
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDecrement),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("-", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                }
                Text(valueText, style = MaterialTheme.typography.titleSmall, color = colors.ink, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .size(layout.dp(32f))
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onIncrement),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                }
            }
        }
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.vermilion.copy(alpha = 0.14f) else colors.paperShade,
        border = BorderStroke(
            width = if (selected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (selected) colors.vermilion else colors.divider,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = layout.dp(40f))
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.dp(6f)),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.vermilion else colors.ink,
            )
        }
    }
}

@Composable
private fun SeriesEditScopeDialog(
    onSelect: (SeriesEditScope) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.ink,
        title = { Text("Áp dụng thay đổi chuỗi lặp", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                SeriesEditScope.entries.forEach { scope ->
                    Surface(
                        shape = RoundedCornerShape(layout.cardCornerRadius),
                        color = colors.paper,
                        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = layout.minTouchTarget)
                            .clip(RoundedCornerShape(layout.cardCornerRadius))
                            .clickable(role = Role.Button) { onSelect(scope) },
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.padding(horizontal = layout.spaceMd),
                        ) {
                            Text(scope.labelVi, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = colors.inkFaint)
            }
        },
    )
}
