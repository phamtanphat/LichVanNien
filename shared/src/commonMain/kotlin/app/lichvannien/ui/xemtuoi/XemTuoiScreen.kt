package app.lichvannien.ui.xemtuoi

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import app.lichvannien.core.fengshui.CompatibilityContext
import app.lichvannien.core.fengshui.CompatibilityFactor
import app.lichvannien.core.fengshui.CompatibilityTone
import app.lichvannien.core.fengshui.PairCompatibilityResult
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.core.fengshui.YearBoundaryMode
import app.lichvannien.data.events.AcquaintanceModel
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun XemTuoiScreen(
    viewModel: XemTuoiViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.paper,
        topBar = {
            XemTuoiTopBar(
                boundaryMode = state.boundaryMode,
                onBack = onBack,
                onToggleBoundary = {
                    val next = if (state.boundaryMode == YearBoundaryMode.TET) {
                        YearBoundaryMode.LAP_XUAN
                    } else {
                        YearBoundaryMode.TET
                    }
                    viewModel.selectBoundaryMode(next)
                },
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
                ModeSegmentedRow(
                    selected = state.mode,
                    onSelect = viewModel::selectMode,
                )
            }

            item {
                Text(
                    text = state.boundaryMode.descriptionVi,
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }

            if (state.statusMessage != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.jade.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = state.statusMessage.orEmpty(),
                            style = typography.bodySmall,
                            color = colors.jade,
                        )
                    }
                }
            }

            if (state.mode == CompatibilityContext.GROUP) {
                item {
                    XemNhomPane(
                        state = state,
                        onUpdateDraft = viewModel::updateNewMemberDraft,
                        onAddManual = viewModel::addManualGroupMember,
                        onAddAcquaintance = viewModel::addAcquaintanceToGroup,
                        onRemoveMember = viewModel::removeGroupMember,
                        onSelectPair = viewModel::selectGroupPair,
                    )
                }
            } else {
                item {
                    PersonInputCard(
                        title = "Người thứ nhất",
                        draft = state.personA,
                        actionLabel = if (state.hasPersonalProfile) "Lấy từ Hồ sơ của tôi" else null,
                        onAction = viewModel::autofillFromMyProfile,
                        onUpdate = viewModel::updatePersonA,
                    )
                }
                item {
                    PersonInputCard(
                        title = "Người đối chiếu",
                        draft = state.personB,
                        actionLabel = "Lưu danh bạ",
                        onAction = viewModel::savePersonBToAcquaintances,
                        onUpdate = viewModel::updatePersonB,
                        savedAcquaintances = state.savedAcquaintances,
                        onPickAcquaintance = viewModel::pickAcquaintanceForPersonB,
                        onDeleteAcquaintance = viewModel::deleteAcquaintance,
                    )
                }
                val result = state.pairResult
                if (result != null) {
                    item { PairHeroScoreCard(result = result) }
                    item { PairFactorsCard(factors = result.factors) }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun XemTuoiTopBar(
    boundaryMode: YearBoundaryMode,
    onBack: () -> Unit,
    onToggleBoundary: () -> Unit,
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
            text = "Xem tuổi hợp",
            style = typography.titleLarge,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(colors.paperShade)
                .border(1.dp, colors.divider, RoundedCornerShape(999.dp))
                .clickable(onClick = onToggleBoundary)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = boundaryMode.shortLabelVi,
                style = typography.labelMedium,
                color = colors.vermilion,
            )
        }
    }
}

@Composable
private fun ModeSegmentedRow(
    selected: CompatibilityContext,
    onSelect: (CompatibilityContext) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.paperShade)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CompatibilityContext.entries.forEach { ctx ->
            val isSelected = ctx == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) colors.surface else colors.paperShade)
                    .clickable { onSelect(ctx) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = ctx.labelVi,
                    style = typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) colors.vermilion else colors.inkFaint,
                )
            }
        }
    }
}

@Composable
private fun PersonInputCard(
    title: String,
    draft: PersonDraft,
    actionLabel: String?,
    onAction: () -> Unit,
    onUpdate: ((PersonDraft) -> PersonDraft) -> Unit,
    savedAcquaintances: List<AcquaintanceModel> = emptyList(),
    onPickAcquaintance: ((AcquaintanceModel) -> Unit)? = null,
    onDeleteAcquaintance: ((String) -> Unit)? = null,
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
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = typography.titleMedium,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel, color = colors.vermilion)
                }
            }
        }

        if (savedAcquaintances.isNotEmpty() && onPickAcquaintance != null) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                savedAcquaintances.forEach { acq ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.paperShade)
                            .border(1.dp, colors.divider, RoundedCornerShape(999.dp))
                            .clickable { onPickAcquaintance(acq) }
                            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = acq.name,
                            style = typography.bodySmall,
                            color = colors.ink,
                        )
                        if (onDeleteAcquaintance != null) {
                            IconButton(
                                onClick = { onDeleteAcquaintance(acq.id) },
                                modifier = Modifier.size(24.dp),
                            ) {
                                Icon(
                                    imageVector = LichIcons.Close,
                                    contentDescription = "Xóa ${acq.name}",
                                    tint = colors.inkFaint,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = draft.name,
            onValueChange = { text -> onUpdate { it.copy(name = text) } },
            label = { Text("Tên gọi") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft.dayText,
                onValueChange = { v -> onUpdate { it.copy(dayText = v.filter(Char::isDigit).take(2)) } },
                label = { Text("Ngày") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = draft.monthText,
                onValueChange = { v -> onUpdate { it.copy(monthText = v.filter(Char::isDigit).take(2)) } },
                label = { Text("Tháng") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = draft.yearText,
                onValueChange = { v -> onUpdate { it.copy(yearText = v.filter(Char::isDigit).take(4)) } },
                label = { Text("Năm") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1.3f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileGender.entries.forEach { g ->
                val selected = draft.gender == g
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) colors.vermilion else colors.paperShade)
                        .clickable { onUpdate { it.copy(gender = g) } }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = g.labelVi,
                        style = typography.labelMedium,
                        color = if (selected) colors.paper else colors.ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun PairHeroScoreCard(result: PairCompatibilityResult) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography
    val accent = when (result.verdict.tone) {
        CompatibilityTone.GOOD -> colors.jade
        CompatibilityTone.NEUTRAL -> colors.gold
        CompatibilityTone.CAUTION -> colors.vermilion
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "${result.totalScore}/100",
                style = typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = accent,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.verdict.labelVi,
                    style = typography.titleMedium,
                    color = colors.ink,
                )
                Text(
                    text = "${result.personA.yearCanChi.label} (${result.personA.napAm.nameVi}) · " +
                        "${result.personB.yearCanChi.label} (${result.personB.napAm.nameVi})",
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
        }
        Text(
            text = result.adviceVi,
            style = typography.bodyMedium,
            color = colors.ink,
        )
    }
}

@Composable
private fun PairFactorsCard(factors: List<CompatibilityFactor>) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Chi tiết 5 trục đánh giá",
            style = typography.titleMedium,
            color = colors.ink,
        )
        factors.forEach { factor ->
            val accent = when (factor.tone) {
                CompatibilityTone.GOOD -> colors.jade
                CompatibilityTone.NEUTRAL -> colors.gold
                CompatibilityTone.CAUTION -> colors.vermilion
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = factor.titleVi,
                        style = typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${factor.relationLabelVi} · ${factor.score}/${factor.maxScore}",
                        style = typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = accent,
                    )
                }
                LinearProgressIndicator(
                    progress = { (factor.score.toFloat() / factor.maxScore.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = accent,
                    trackColor = colors.paperShade,
                )
                Text(
                    text = factor.explanationVi,
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
        }
    }
}
