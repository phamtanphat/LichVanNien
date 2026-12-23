package app.lichvannien.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.data.profile.PersonalProfile
import app.lichvannien.data.profile.ProfileIdentitySummary
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun PersonalProfileScreen(
    viewModel: PersonalProfileViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxSize(),
        ) {
            ProfileTopBar(
                onBack = onBack,
                onSave = viewModel::onSaveProfile,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = colors.paperShade,
                    border = BorderStroke(layout.dp(1f), colors.divider),
                ) {
                    Text(
                        text = "Thông tin ngày giờ sinh chỉ dùng để tự điền nhanh khi Xem tuổi, " +
                            "La bàn Bát Trạch và Tử Vi. Dữ liệu lưu hoàn toàn cục bộ trên thiết bị.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkFaint,
                        modifier = Modifier.padding(layout.spaceMd),
                    )
                }

                if (uiState.statusNotice != null) {
                    Text(
                        text = uiState.statusNotice.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.jade,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.seal,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                OutlinedTextField(
                    value = uiState.displayName,
                    onValueChange = viewModel::onNameChanged,
                    label = { Text("Họ tên (tùy chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                GenderToggleRow(
                    selected = uiState.gender,
                    onSelect = viewModel::onSelectGender,
                )

                BirthDateInputSection(
                    uiState = uiState,
                    onToggleLunar = viewModel::onToggleCalendarMode,
                    onDayChanged = viewModel::onDayChanged,
                    onMonthChanged = viewModel::onMonthChanged,
                    onYearChanged = viewModel::onYearChanged,
                    onToggleLeap = viewModel::onToggleLeapMonth,
                )

                BirthHourSelector(
                    selectedChi = uiState.birthHourChiIndex,
                    onSelect = viewModel::onSelectBirthHour,
                )

                val summary = uiState.summary
                if (summary != null) {
                    IdentitySummaryCard(
                        summary = summary,
                        gender = uiState.gender,
                    )
                }

                if (uiState.hasSavedProfile) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = layout.dp(48f))
                            .clip(RoundedCornerShape(layout.cardCornerRadius))
                            .clickable(role = Role.Button, onClick = viewModel::onClearProfile),
                        shape = RoundedCornerShape(layout.cardCornerRadius),
                        color = colors.surface,
                        border = BorderStroke(layout.dp(1f), colors.seal),
                    ) {
                        Box(
                            modifier = Modifier.padding(layout.spaceMd),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Xóa hồ sơ trên thiết bị",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.seal,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(layout.dp(32f)))
            }
        }
    }
}

@Composable
private fun ProfileTopBar(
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
                text = "Hồ sơ ngày sinh",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
        }

        Surface(
            modifier = Modifier
                .defaultMinSize(minHeight = layout.dp(38f))
                .clip(RoundedCornerShape(layout.dp(18f)))
                .clickable(role = Role.Button, onClick = onSave),
            shape = RoundedCornerShape(layout.dp(18f)),
            color = colors.vermilion,
        ) {
            Box(
                modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Lưu hồ sơ",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.surface,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun GenderToggleRow(
    selected: ProfileGender,
    onSelect: (ProfileGender) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
        Text(
            text = "Giới tính (tính Cung Phi Bát Trạch & Tử Vi)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.ink,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            ProfileGender.entries.forEach { gender ->
                val isSelected = gender == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = layout.dp(44f))
                        .clip(RoundedCornerShape(layout.cardCornerRadius))
                        .clickable(role = Role.RadioButton, onClick = { onSelect(gender) }),
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = if (isSelected) colors.vermilion else colors.surface,
                    border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = gender.labelVi,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) colors.surface else colors.ink,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BirthDateInputSection(
    uiState: PersonalProfileUiState,
    onToggleLunar: (Boolean) -> Unit,
    onDayChanged: (String) -> Unit,
    onMonthChanged: (String) -> Unit,
    onYearChanged: (String) -> Unit,
    onToggleLeap: (Boolean) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            ProfileCalendarChip(
                label = "Dương lịch",
                selected = !uiState.isLunarInput,
                onClick = { onToggleLunar(false) },
                modifier = Modifier.weight(1f),
            )
            ProfileCalendarChip(
                label = "Âm lịch",
                selected = uiState.isLunarInput,
                onClick = { onToggleLunar(true) },
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            OutlinedTextField(
                value = uiState.dayInput,
                onValueChange = onDayChanged,
                label = { Text("Ngày") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = uiState.monthInput,
                onValueChange = onMonthChanged,
                label = { Text("Tháng") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = uiState.yearInput,
                onValueChange = onYearChanged,
                label = { Text("Năm") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.3f),
            )
        }

        if (uiState.isLunarInput) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onToggleLeap(!uiState.isLeapMonthInput) },
            ) {
                Checkbox(
                    checked = uiState.isLeapMonthInput,
                    onCheckedChange = onToggleLeap,
                )
                Text(
                    text = "Tháng nhuận Âm lịch",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
            }
        }
    }
}

@Composable
private fun ProfileCalendarChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = layout.dp(40f))
            .clip(RoundedCornerShape(layout.dp(18f)))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(layout.dp(18f)),
        color = if (selected) colors.gold.copy(alpha = 0.24f) else colors.surface,
        border = BorderStroke(layout.dp(1f), if (selected) colors.gold else colors.divider),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.ink,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun BirthHourSelector(
    selectedChi: Int?,
    onSelect: (Int?) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
        Text(
            text = "Giờ sinh (tùy chọn)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.ink,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            HourOptionChip(
                label = "Không rõ giờ sinh",
                selected = selectedChi == null,
                onClick = { onSelect(null) },
            )
            PersonalProfile.BIRTH_HOUR_LABELS.forEachIndexed { idx, label ->
                HourOptionChip(
                    label = label,
                    selected = selectedChi == idx,
                    onClick = { onSelect(idx) },
                )
            }
        }
    }
}

@Composable
private fun HourOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = layout.dp(36f))
            .clip(RoundedCornerShape(layout.dp(16f)))
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(layout.dp(16f)),
        color = if (selected) colors.vermilion else colors.surface,
        border = if (selected) null else BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) colors.surface else colors.ink,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun IdentitySummaryCard(
    summary: ProfileIdentitySummary,
    gender: ProfileGender,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val lunarLeapText = if (summary.lunarDate.isLeap) " (nhuận)" else ""

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1.2f), colors.gold),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = "Bản Mệnh · Bát Tự · Cung Phi",
                style = MaterialTheme.typography.labelMedium,
                color = colors.vermilion,
                fontWeight = FontWeight.Bold,
            )
            ProfileMetricRow(
                label = "Âm lịch",
                value = "${summary.lunarDate.day}/${summary.lunarDate.month}$lunarLeapText/${summary.lunarDate.year} (${summary.fourPillars.year.label})",
            )
            ProfileMetricRow(
                label = "Mệnh Nạp Âm",
                value = "${summary.yearNapAm.nameVi} (Hành ${summary.yearNapAm.element.labelVi})",
            )
            ProfileMetricRow(
                label = "Cung Phi (${gender.labelVi})",
                value = "${summary.cungPhi.labelVi} (${summary.cungPhi.element.labelVi}) · ${summary.cungPhi.group.labelVi}",
            )
            ProfileMetricRow(
                label = "Tứ Trụ",
                value = buildString {
                    append("Năm ${summary.fourPillars.year.label}")
                    append(" · Tháng ${summary.fourPillars.month.label}")
                    append(" · Ngày ${summary.fourPillars.day.label}")
                    if (summary.birthHourCanChi != null) {
                        append(" · Giờ ${summary.birthHourCanChi.label}")
                    }
                },
            )
        }
    }
}

@Composable
private fun ProfileMetricRow(label: String, value: String) {
    val colors = LocalLichTheme.current.colors
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkFaint,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
