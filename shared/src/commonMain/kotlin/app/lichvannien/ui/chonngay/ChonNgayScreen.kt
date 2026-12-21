package app.lichvannien.ui.chonngay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.lichvannien.core.fengshui.DaySuitability
import app.lichvannien.core.fengshui.ScoredDayCandidate
import app.lichvannien.core.fengshui.ViecChonNgay
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun ChonNgayScreen(
    viewModel: ChonNgayViewModel,
    onBack: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    onCreateEvent: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.paper,
        topBar = {
            ChonNgayTopBar(
                windowDays = state.windowDays,
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TaskSelectorRow(
                    tasks = state.tasks,
                    selectedId = state.selectedTaskId,
                    onSelect = viewModel::selectTask,
                )
            }

            item {
                FilterControlsCard(
                    state = state,
                    onSelectWindow = viewModel::selectWindowDays,
                    onAdvanceWindow = viewModel::advanceWindow,
                    onResetToday = viewModel::resetToToday,
                    onToggleHideTaboos = viewModel::toggleHideHardTaboos,
                    onToggleOwnerAge = viewModel::toggleFilterByOwnerAge,
                    onUpdateOwnerYear = viewModel::updateOwnerBirthYear,
                )
            }

            item {
                val goodCount = state.candidates.count { it.suitability == DaySuitability.AUSPICIOUS }
                Text(
                    text = "Tìm thấy $goodCount ngày Đại Cát trong ${state.candidates.size} ngày từ " +
                        "${state.startDate.day}/${state.startDate.month}/${state.startDate.year}",
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }

            items(
                items = state.candidates.take(30),
                key = { it.solar.jdn },
            ) { candidate ->
                CandidateDayCard(
                    candidate = candidate,
                    onOpenDayDetail = { onOpenDayDetail(candidate.solar) },
                    onCreateEvent = { onCreateEvent(candidate.solar) },
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ChonNgayTopBar(
    windowDays: Int,
    onBack: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = LichIcons.ChevronLeft,
                contentDescription = "Quay lại",
                tint = colors.ink,
            )
        }
        Text(
            text = "Chọn ngày tốt",
            style = typography.titleLarge,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(colors.paperShade)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = "$windowDays ngày",
                style = typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.vermilion,
            )
        }
    }
}

@Composable
private fun TaskSelectorRow(
    tasks: List<ViecChonNgay>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tasks.forEach { task ->
            val selected = task.id == selectedId
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) colors.vermilion else colors.surface)
                    .border(
                        width = 1.dp,
                        color = if (selected) colors.vermilion else colors.divider,
                        shape = RoundedCornerShape(999.dp),
                    )
                    .clickable { onSelect(task.id) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = task.shortTitleVi,
                    style = typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (selected) colors.paper else colors.ink,
                )
            }
        }
    }
}

@Composable
private fun FilterControlsCard(
    state: ChonNgayUiState,
    onSelectWindow: (Int) -> Unit,
    onAdvanceWindow: () -> Unit,
    onResetToday: () -> Unit,
    onToggleHideTaboos: (Boolean) -> Unit,
    onToggleOwnerAge: (Boolean) -> Unit,
    onUpdateOwnerYear: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(30, 60, 90).forEach { days ->
                val selected = state.windowDays == days
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) colors.vermilion else colors.paperShade)
                        .clickable { onSelectWindow(days) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "$days ngày",
                        style = typography.labelMedium,
                        color = if (selected) colors.paper else colors.ink,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onResetToday) {
                Text("Hôm nay", color = colors.inkFaint)
            }
            TextButton(onClick = onAdvanceWindow) {
                Text("Quét tiếp", color = colors.vermilion)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ẩn ngày Bách Kỵ",
                    style = typography.bodyMedium,
                    color = colors.ink,
                )
                Text(
                    text = "Loại Tam Nương, Nguyệt Kỵ, Sát Chủ, Thọ Tử",
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
            Switch(
                checked = state.hideHardTaboos,
                onCheckedChange = onToggleHideTaboos,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chiếu hợp tuổi gia chủ",
                    style = typography.bodyMedium,
                    color = colors.ink,
                )
                Text(
                    text = "Cảnh báo ngày Lục Xung, ưu tiên Tam Hợp",
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
            Switch(
                checked = state.filterByOwnerAge,
                onCheckedChange = onToggleOwnerAge,
            )
        }

        if (state.filterByOwnerAge) {
            OutlinedTextField(
                value = state.ownerBirthYearText,
                onValueChange = onUpdateOwnerYear,
                label = { Text("Năm sinh gia chủ (VD: 1994)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CandidateDayCard(
    candidate: ScoredDayCandidate,
    onOpenDayDetail: () -> Unit,
    onCreateEvent: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography
    val accent = when (candidate.suitability) {
        DaySuitability.AUSPICIOUS -> colors.jade
        DaySuitability.NORMAL -> colors.gold
        DaySuitability.AVOID -> colors.vermilion
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${candidate.solar.day}/${candidate.solar.month}/${candidate.solar.year} · " +
                        "Âm ${candidate.lunar.day}/${candidate.lunar.month}",
                    style = typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = colors.ink,
                )
                Text(
                    text = "Ngày ${candidate.dayCanChi.label} · Trực ${candidate.trucName} · ${candidate.suitability.labelVi}",
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "${candidate.score}đ",
                    style = typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = accent,
                )
            }
        }

        if (candidate.positiveReasons.isNotEmpty() || candidate.negativeReasons.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                candidate.positiveReasons.forEach { reason ->
                    ReasonChip(text = reason, tint = colors.jade)
                }
                candidate.negativeReasons.forEach { reason ->
                    ReasonChip(text = reason, tint = colors.vermilion)
                }
            }
        }

        if (candidate.topGoodHours.isNotEmpty()) {
            val hoursLine = candidate.topGoodHours.joinToString(" · ") { "${it.chiName} (${it.rangeLabel})" }
            Text(
                text = "Giờ đẹp: $hoursLine",
                style = typography.bodySmall,
                color = colors.inkFaint,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onOpenDayDetail) {
                Text("Xem chi tiết", color = colors.ink)
            }
            TextButton(onClick = onCreateEvent) {
                Text("Tạo sự kiện", color = colors.vermilion)
            }
        }
    }
}

@Composable
private fun ReasonChip(
    text: String,
    tint: androidx.compose.ui.graphics.Color,
) {
    val typography = MaterialTheme.typography
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = typography.labelSmall,
            color = tint,
        )
    }
}
