package app.lichvannien.ui.lamnha

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import app.lichvannien.core.fengshui.BorrowedAgeOption
import app.lichvannien.core.fengshui.LamNhaEvaluation
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun LamNhaScreen(
    viewModel: LamNhaViewModel,
    onBack: () -> Unit,
    onOpenChonNgay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.paper,
        topBar = {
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
                    text = "Xem tuổi làm nhà",
                    style = typography.titleLarge,
                    color = colors.ink,
                    modifier = Modifier.weight(1f),
                )
            }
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
                BirthAndBuildYearCard(
                    birthYearText = state.birthYearText,
                    buildYear = state.buildYear,
                    evaluation = state.evaluation,
                    onUpdateBirthYear = viewModel::updateBirthYear,
                    onStepBuildYear = viewModel::stepBuildYear,
                )
            }

            val eval = state.evaluation
            if (eval != null) {
                item { OverallVerdictBanner(eval = eval, onOpenChonNgay = onOpenChonNgay) }
                item {
                    RuleVerdictCard(
                        title = "1. Hạn Tam Tai",
                        verdict = eval.tamTai.labelVi,
                        description = eval.tamTai.descriptionVi,
                        isBad = eval.tamTai.isBad,
                    )
                }
                item {
                    RuleVerdictCard(
                        title = "2. Hạn Kim Lâu (Tuổi mụ ${eval.tuoiMu})",
                        verdict = eval.kimLau.labelVi,
                        description = eval.kimLau.descriptionVi,
                        isBad = eval.kimLau.isBad,
                    )
                }
                item {
                    RuleVerdictCard(
                        title = "3. Hạn Hoang Ốc",
                        verdict = eval.hoangOc.labelVi,
                        description = eval.hoangOc.descriptionVi,
                        isBad = eval.hoangOc.isBad,
                    )
                }
                item {
                    TenYearForecastCard(
                        forecast = state.tenYearForecast,
                        selectedYear = state.buildYear,
                        onSelectYear = viewModel::selectBuildYear,
                    )
                }
                item {
                    BorrowedAgesCard(
                        buildYear = state.buildYear,
                        options = state.borrowedAges,
                        expanded = state.showBorrowedAges,
                        onToggle = viewModel::toggleBorrowedAges,
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun BirthAndBuildYearCard(
    birthYearText: String,
    buildYear: Int,
    evaluation: LamNhaEvaluation?,
    onUpdateBirthYear: (String) -> Unit,
    onStepBuildYear: (Int) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = birthYearText,
            onValueChange = onUpdateBirthYear,
            label = { Text("Năm sinh gia chủ (Âm lịch)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (evaluation != null) {
            Text(
                text = "Tuổi ${evaluation.birthCanChi.label} · ${evaluation.birthNapAm.nameVi} · Tuổi mụ ${evaluation.tuoiMu}",
                style = typography.bodySmall,
                color = colors.inkFaint,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Năm khởi công:",
                style = typography.bodyMedium,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onStepBuildYear(-1) }) {
                Icon(LichIcons.ChevronLeft, contentDescription = "Năm trước", tint = colors.ink)
            }
            Text(
                text = "$buildYear ${evaluation?.buildCanChi?.label.orEmpty()}".trim(),
                style = typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.vermilion,
            )
            IconButton(onClick = { onStepBuildYear(1) }) {
                Icon(LichIcons.ChevronRight, contentDescription = "Năm sau", tint = colors.ink)
            }
        }
    }
}

@Composable
private fun OverallVerdictBanner(
    eval: LamNhaEvaluation,
    onOpenChonNgay: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography
    val accent = if (eval.isAllClear) colors.jade else colors.seal

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = if (eval.isAllClear) "Năm đẹp · Thuận lợi khởi công" else "Cần cân nhắc · Nên mượn tuổi",
            style = typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
        )
        Text(
            text = eval.summaryVi,
            style = typography.bodyMedium,
            color = colors.ink,
        )
        Button(
            onClick = onOpenChonNgay,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.vermilion,
                contentColor = colors.paper,
            ),
        ) {
            Text("Chọn ngày động thổ")
        }
    }
}

@Composable
private fun RuleVerdictCard(
    title: String,
    verdict: String,
    description: String,
    isBad: Boolean,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography
    val accent = if (isBad) colors.seal else colors.jade

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = typography.labelLarge,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = verdict,
                    style = typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                )
            }
        }
        Text(
            text = description,
            style = typography.bodySmall,
            color = colors.inkFaint,
        )
    }
}

@Composable
private fun TenYearForecastCard(
    forecast: List<LamNhaEvaluation>,
    selectedYear: Int,
    onSelectYear: (Int) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography
    val goodYears = forecast.filter { it.isAllClear }.map { it.buildYear }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Dự báo 10 năm tới",
            style = typography.titleMedium,
            color = colors.ink,
        )
        Text(
            text = if (goodYears.isEmpty()) {
                "10 năm tới chưa có năm hoàn toàn trống 3 hạn; bạn có thể mượn tuổi người thân."
            } else {
                "Năm đẹp gần nhất: ${goodYears.joinToString(", ")}"
            },
            style = typography.bodySmall,
            color = colors.inkFaint,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            forecast.forEach { item ->
                val accent = if (item.isAllClear) colors.jade else colors.inkFaint
                val isSelected = item.buildYear == selectedYear
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) accent.copy(alpha = 0.2f) else colors.paperShade)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (item.isAllClear) colors.jade.copy(alpha = 0.5f) else colors.divider,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelectYear(item.buildYear) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "${item.buildYear}",
                        style = typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun BorrowedAgesCard(
    buildYear: Int,
    options: List<BorrowedAgeOption>,
    expanded: Boolean,
    onToggle: () -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Gợi ý mượn tuổi năm $buildYear (${options.size} tuổi)",
                style = typography.titleMedium,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onToggle) {
                Text(if (expanded) "Thu gọn" else "Xem danh sách", color = colors.vermilion)
            }
        }
        val visible = if (expanded) options else options.take(4)
        visible.forEach { opt ->
            Text(
                text = "• ${opt.birthYear} (${opt.canChi.label}) · Tuổi mụ ${opt.tuoiMu} · ${opt.hoangOc.labelVi}",
                style = typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.ink,
            )
        }
    }
}
